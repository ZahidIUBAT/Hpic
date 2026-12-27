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
        /** Files that were missing or damaged and were put back in the queue. */
        val badFiles: Int = 0
    )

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
            var badFiles = 0
            val failed = ArrayList<String>()
            var total = 0
            try {
                val cards = Bookmarks.all()
                total = cards.size
                for ((index, card) in cards.withIndex()) {
                    main.post {
                        onProgress(Progress(index, total, card.title, files, badFiles))
                    }
                    if (!Trust.isSiteUrl(card.url)) {
                        failed.add(card.title)
                        continue
                    }
                    val before = Repository.cached(card.url)
                    val now = Repository.refreshAlbumNow(card.url)
                    if (now == null) {
                        failed.add(card.title)
                        continue
                    }
                    val updated = before == null ||
                        before.items.size != now.items.size ||
                        before.items.map { it.url } != now.items.map { it.url }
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
                    if (hasCopy) {
                        main.post {
                            onProgress(
                                Progress(index, total, now.title, files, badFiles, checking = true)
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
                            badFiles += bad
                        }
                    }
                    main.post {
                        onProgress(Progress(index + 1, total, now.title, files, badFiles))
                    }
                    val needsCopy = !hasCopy || (saved != null && Offline.needsRepair(saved))
                    if ((hasCopy || Settings.offlineFavourites) &&
                        (updated || needsCopy || bad > 0)
                    ) {
                        OfflineService.request(app, card.url, now.title)
                        queued++
                    }
                }
                main.post {
                    onProgress(Progress(total, total, "Finished", files, badFiles))
                    onDone(Result(total, changed, failed, queued, files, badFiles))
                }
            } catch (error: Throwable) {
                CrashGuard.report(app, error)
                main.post {
                    onDone(Result(total, changed, failed, queued, files, badFiles))
                }
            } finally {
                running = false
            }
        }.start()
        return true
    }
}
