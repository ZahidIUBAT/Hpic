package cc.hotpic.browser

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.Collections

/**
 * Live view of what the downloader is doing.
 *
 * The service writes here, the Downloads screen reads here, and a broadcast is
 * fired on every meaningful change so the list never has to poll blindly.
 */
object DownloadStore {

    const val ACTION_CHANGED = "cc.hotpic.browser.action.DOWNLOAD_CHANGED"
    const val ACTION_FINISHED = "cc.hotpic.browser.action.DOWNLOAD_FINISHED"
    const val EXTRA_ALBUM = "album"
    const val EXTRA_SAVED = "saved"
    const val EXTRA_FAILED = "failed"
    const val EXTRA_FOLDER = "folder"

    const val STATE_WAITING = 0
    const val STATE_ACTIVE = 1
    const val STATE_DONE = 2
    const val STATE_FAILED = 3

    data class Entry(
        val id: String,
        val name: String,
        val album: String,
        val state: Int,
        val bytes: Long,
        val total: Long,
        val message: String? = null
    ) {
        val progress: Int
            get() = when {
                state == STATE_DONE -> 100
                total > 0 -> ((bytes * 100) / total).toInt().coerceIn(0, 100)
                else -> 0
            }
    }

    private val entries = LinkedHashMap<String, Entry>()
    private val lock = Any()

    @Volatile
    private var context: Context? = null

    @Volatile
    var albumInProgress: String? = null
        private set

    fun attach(appContext: Context) {
        context = appContext.applicationContext
    }

    fun begin(album: String, items: List<MediaItem>) {
        synchronized(lock) {
            entries.clear()
            albumInProgress = album
            items.forEachIndexed { index, item ->
                val id = item.url
                entries[id] = Entry(
                    id = id,
                    name = displayName(item, index),
                    album = album,
                    state = STATE_WAITING,
                    bytes = 0,
                    total = 0
                )
            }
        }
        notifyChanged()
    }

    fun activate(id: String) {
        update(id) { it.copy(state = STATE_ACTIVE) }
    }

    fun progress(id: String, bytes: Long, total: Long) {
        update(id) { it.copy(bytes = bytes, total = total, state = STATE_ACTIVE) }
        notifyChanged()
    }

    fun done(id: String) {
        update(id) { it.copy(state = STATE_DONE, bytes = it.total.coerceAtLeast(it.bytes)) }
        notifyChanged()
    }

    fun failed(id: String, message: String?) {
        update(id) { it.copy(state = STATE_FAILED, message = message) }
        notifyChanged()
    }

    fun finish(album: String, saved: Int, failed: Int, folder: String?) {
        synchronized(lock) {
            albumInProgress = null
        }
        val ctx = context ?: return
        ctx.sendBroadcast(
            Intent(ACTION_FINISHED)
                .setPackage(ctx.packageName)
                .putExtra(EXTRA_ALBUM, album)
                .putExtra(EXTRA_SAVED, saved)
                .putExtra(EXTRA_FAILED, failed)
                .putExtra(EXTRA_FOLDER, folder)
        )
        notifyChanged()
    }

    fun snapshot(): List<Entry> {
        synchronized(lock) {
            return Collections.unmodifiableList(entries.values.toList())
        }
    }

    fun activeCount(): Int {
        synchronized(lock) {
            return entries.values.count { it.state == STATE_ACTIVE || it.state == STATE_WAITING }
        }
    }

    fun clear() {
        synchronized(lock) {
            entries.clear()
            albumInProgress = null
        }
        notifyChanged()
    }

    private const val NOTIFY_EVERY_MS = 400L
    private val handler = Handler(Looper.getMainLooper())
    private var lastNotify = 0L
    private var trailing: Runnable? = null

    private fun update(id: String, change: (Entry) -> Entry) {
        synchronized(lock) {
            val current = entries[id] ?: return
            entries[id] = change(current)
        }
    }

    /**
     * Tells the screens that a file's progress moved.
     *
     * A download reports every chunk, and every broadcast makes the album grid rebind its
     * visible cells; unthrottled that is a rebind per 64 KB of a video. Updates are
     * therefore at most one per [NOTIFY_EVERY_MS], with one trailing broadcast so the
     * last percentage always lands.
     */
    private fun notifyChanged() {
        val ctx = context ?: return
        val now = SystemClock.uptimeMillis()
        val wait = NOTIFY_EVERY_MS - (now - lastNotify)
        if (wait <= 0L) {
            lastNotify = now
            broadcast(ctx)
            return
        }
        if (trailing != null) return
        val runnable = Runnable {
            trailing = null
            lastNotify = SystemClock.uptimeMillis()
            context?.let { broadcast(it) }
        }
        trailing = runnable
        handler.postDelayed(runnable, wait)
    }

    private fun broadcast(ctx: Context) {
        try {
            ctx.sendBroadcast(Intent(ACTION_CHANGED).setPackage(ctx.packageName))
        } catch (error: Throwable) {
            CrashGuard.note("download-broadcast-failed")
        }
    }

    private fun displayName(item: MediaItem, index: Int): String {
        val fromUrl = Trust.parse(item.url)?.lastPathSegment
            ?.substringAfterLast('/')
            ?.let { android.net.Uri.decode(it) }
        if (!fromUrl.isNullOrBlank() && fromUrl.contains('.')) return sanitizeFileName(fromUrl).take(80)
        return item.suggestedName(index)
    }
}
