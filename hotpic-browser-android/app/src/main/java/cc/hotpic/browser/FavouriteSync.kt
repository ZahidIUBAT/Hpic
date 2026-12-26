package cc.hotpic.browser

import android.content.Context
import android.os.Handler
import android.os.Looper

/**
 * One tap that brings every favourite up to date.
 *
 * Two things happen per bookmarked album: the page is re-read (so new items appear and
 * removed ones disappear) and, when the album is kept offline, the copy on the phone is
 * re-fetched from that fresh list — new files added, changed ones replaced, files the
 * album no longer has deleted.
 *
 * It runs on its own thread, reports progress album by album, and never blocks the screen;
 * the offline downloads it queues are done by [OfflineService], which already knows how to
 * do three at a time with a notification.
 */
object FavouriteSync {

    data class Result(
        val albums: Int,
        val changed: Int,
        val failed: List<String>,
        val queued: Int
    )

    @Volatile
    private var running = false

    fun isRunning(): Boolean = running

    fun start(
        context: Context,
        onProgress: (done: Int, total: Int, title: String) -> Unit,
        onDone: (Result) -> Unit
    ): Boolean {
        if (running) return false
        running = true
        val app = context.applicationContext
        val main = Handler(Looper.getMainLooper())
        Thread {
            var changed = 0
            var queued = 0
            val failed = ArrayList<String>()
            var total = 0
            try {
                val cards = Bookmarks.all()
                total = cards.size
                for ((index, card) in cards.withIndex()) {
                    main.post { onProgress(index, total, card.title) }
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
                    val needsCopy = saved == null || saved.items.isEmpty() ||
                        Offline.needsRepair(saved)
                    if (Settings.offlineFavourites && (updated || needsCopy)) {
                        OfflineService.request(app, card.url, now.title)
                        queued++
                    }
                }
                main.post {
                    onProgress(total, total, "Finished")
                    onDone(Result(total, changed, failed, queued))
                }
            } catch (error: Throwable) {
                CrashGuard.report(app, error)
                main.post {
                    onDone(Result(total, changed, failed, queued))
                }
            } finally {
                running = false
            }
        }.start()
        return true
    }
}
