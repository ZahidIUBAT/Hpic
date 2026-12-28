package cc.hotpic.browser

import android.content.Context
import android.os.Handler
import android.os.Looper

/**
 * One tap that brings every favourite up to date, **file by file**.
 *
 * Per bookmarked album three things happen, in this order:
 *
 * 1. the page is re-read, so new items appear and removed ones disappear;
 * 2. every file the album should have on this phone is checked — present, the right size,
 *    and really the kind of file it claims to be (a clip that is a saved poster is the
 *    fault that reads as "the video won't play", and no album-level check ever finds it);
 * 3. anything missing or damaged is queued for the offline copy, which re-reads the album
 *    and fetches exactly what is gone.
 *
 * It runs on its own thread and reports both counters — albums and files — so the screen
 * can show a real progress bar rather than a spinner.
 */
object FavouriteSync {

    /** One step of the run: album n of m (the bar), and the files checked so far. */
    data class Progress(
        val album: Int,
        val albums: Int,
        val title: String,
        val filesChecked: Int,
        val badFiles: Int,
        /** True while the album's own files are being checked, not read. */
        val checking: Boolean = false
    )

    data class Result(
        val albums: Int,
        val changed: Int,
        val failed: List<String>,
        val queued: Int,
        /** Files the albums should have on this phone, counted once per file. */
        val files: Int = 0,
        /** Files that are not on the phone at all and were queued. */
        val missingFiles: Int = 0,
        /** Files that were there but unusable, deleted and queued again. */
        val damagedFiles: Int = 0
    ) {
        val badFiles: Int get() = missingFiles + damagedFiles
    }

    @Volatile
    private var running = false

    fun isRunning(): Boolean = running

    fun start(
        context: Context,
        onProgress: (Progress) -> Unit,
        onDone: (Result) -> Unit
    ): Boolean {
        if (running) return false
        running = true
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())
        Thread {
            var changed = 0
            var queued = 0
            var files = 0
            var missingFiles = 0
            var damagedFiles = 0
            val failed = ArrayList<String>()
            var total = 0
            try {
                val cards = Bookmarks.all()
                total = cards.size
                for ((index, card) in cards.withIndex()) {
                    main.post {
                        onProgress(Progress(index, total, card.title, files, missingFiles + damagedFiles))
                    }
                    if (!Trust.isSiteUrl(card.url)) {
                        failed.add(card.title)
                        continue
                    }
                    val before = Repository.cached(card.url)
                    // resolve = false: the sync needs the item *list*, not every item page
                    // read. Fifty albums are re-read per tap; a thousand page reads behind
                    // them is not work anybody asked for.
                    val now = Repository.refreshAlbumNow(card.url, resolve = false)
                    if (now == null) {
                        failed.add(card.title)
                        continue
                    }
                    // Compare what the album *is*, not how far it has been read: the
                    // cached copy holds resolved file addresses while a fresh read holds
                    // item pages, so comparing urls reported all fifty-five albums as
                    // "changed" on every sync.
                    val updated = before == null ||
                        before.items.size != now.items.size ||
                        before.items.map { it.page ?: it.url } != now.items.map { it.page ?: it.url }
                    if (updated) {
                        changed++
                        // Keep the bookmark's own card (title, cover, count) in step with
                        // the album it stands for.
                        val cover = now.items.firstOrNull()?.thumbUrl()
                            ?: now.items.firstOrNull()?.url
                        Bookmarks.update(
                            AlbumCard(
                                url = card.url,
                                title = now.title,
                                cover = cover,
                                count = now.items.size
                            )
                        )
                    }
                    val saved = Offline.get(card.url)
                    val hasCopy = saved != null && saved.items.isNotEmpty()
                    // Every file, not just the album — but only for an album that is
                    // actually on the phone. "Missing" files in an album that was never
                    // saved are not damage, they are simply not there.
                    var bad = 0
                    var missing = 0
                    var damaged = 0
                    if (hasCopy) {
                        main.post {
                            onProgress(
                                Progress(
                                    index, total, now.title, files,
                                    missingFiles + damagedFiles, checking = true
                                )
                            )
                        }
                        val audit = try {
                            Offline.audit(card.url, now.items)
                        } catch (error: Throwable) {
                            CrashGuard.note("favourite-audit-failed")
                            null
                        }
                        if (audit != null) {
                            files += audit.total
                            bad = audit.bad
                            missing = audit.missing
                            damaged = audit.damaged
                            missingFiles += missing
                            damagedFiles += damaged
                        }
                    }
                    main.post {
                        onProgress(Progress(index + 1, total, now.title, files, missingFiles + damagedFiles))
                    }
                    val needsCopy = !hasCopy || (saved != null && Offline.needsRepair(saved))
                    if ((hasCopy || Settings.offlineFavourites) &&
                        (updated || needsCopy || bad > 0)
                    ) {
                        OfflineService.request(app, card.url, now.title, favourite = true)
                        queued++
                    }
                }
                main.post {
                    onProgress(Progress(total, total, "Finished", files, missingFiles + damagedFiles))
                    onDone(Result(total, changed, failed, queued, files, missingFiles, damagedFiles))
                }
            } catch (error: Throwable) {
                CrashGuard.report(app, error)
                main.post {
                    onDone(Result(total, changed, failed, queued, files, missingFiles, damagedFiles))
                }
            } finally {
                running = false
            }
        }.start()
        return true
    }
}
