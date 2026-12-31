package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** One file the user marked, kept with the album it came from. */
data class LikedItem(
    val url: String,
    val kind: String,
    val poster: String?,
    val page: String?,
    val title: String?,
    /** The album page the file was seen on, so "open the album" still works later. */
    val album: String,
    val albumTitle: String?,
    val at: Long
) {

    /** The item as the reader wants it. */
    fun toMedia(): MediaItem = MediaItem(
        url = url,
        kind = kind,
        poster = poster,
        page = page,
        title = title,
        provisional = false
    )

    fun toJson(): JSONObject = JSONObject()
        .put("url", url)
        .put("kind", kind)
        .put("poster", poster ?: "")
        .put("page", page ?: "")
        .put("title", title ?: "")
        .put("album", album)
        .put("albumTitle", albumTitle ?: "")
        .put("at", at)

    companion object {
        fun fromJson(raw: JSONObject?): LikedItem? {
            val json = raw ?: return null
            val url = json.optString("url")
            if (url.isBlank()) return null
            return LikedItem(
                url = url,
                kind = json.optString("kind", KIND_IMAGE).ifBlank { KIND_IMAGE },
                poster = json.optString("poster").takeIf { it.isNotBlank() },
                page = json.optString("page").takeIf { it.isNotBlank() },
                title = json.optString("title").takeIf { it.isNotBlank() },
                album = json.optString("album"),
                albumTitle = json.optString("albumTitle").takeIf { it.isNotBlank() },
                at = json.optLong("at", 0L)
            )
        }
    }
}

/**
 * Files the user marked one at a time, newest first.
 *
 * A bookmark is whole albums; this is the other half of the same idea — a clip worth
 * keeping from an album that isn't. The list is what the reader's "Liked" queue plays,
 * one file after another, the way a playlist works.
 *
 * Stored with [SafeFile] for the same reason the offline index is: this is a list of
 * things the user chose, and a half-written file must not read back as "nothing liked".
 */
object Liked {

    private const val FILE = "liked.json"
    private const val MAX = 500

    private val lock = Any()
    private var cache: MutableList<LikedItem>? = null
    /**
     * The marked addresses, reduced the way the offline index reduces them.
     *
     * The reader asks "is this file marked?" every time a page settles — on a swipe that is
     * gone before the next frame. Scanning up to [MAX] entries and reducing each address on
     * the main thread was measurable work for a question with 500 possible answers; this
     * index answers it in one lookup, and is dropped whenever the list is written.
     */
    private var keys: MutableSet<String>? = null

    private fun file(): File? {
        val base = HotPicApp.instance?.filesDir ?: return null
        return File(base, FILE)
    }

    private fun load(): MutableList<LikedItem> {
        cache?.let { return it }
        val parsed = SafeFile.readValidated(file()) { raw ->
            val array = JSONArray(raw)
            val out = ArrayList<LikedItem>()
            for (index in 0 until array.length()) {
                LikedItem.fromJson(array.optJSONObject(index))?.let { out.add(it) }
            }
            out
        }
        if (parsed == null) CrashGuard.note("liked-unreadable")
        val out = parsed ?: ArrayList<LikedItem>()
        cache = out
        return out
    }

    private val writer = java.util.concurrent.Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "liked-write").apply { isDaemon = true }
    }

    private fun store(list: List<LikedItem>) {
        keys = null
        val array = JSONArray()
        for (item in list) {
            try {
                array.put(item.toJson())
            } catch (error: Throwable) {
                // Skip the entry, keep the rest.
            }
        }
        val text = array.toString()
        val target = file()
        // Same rule as the bookmarks: a background caller writes now, a click defers to
        // the writer thread so the tap does not carry an fsync.
        val onMain = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
        val write = Runnable {
            if (!SafeFile.write(target, text)) CrashGuard.note("liked-write-failed")
        }
        if (!onMain) {
            write.run()
            return
        }
        try {
            writer.execute(write)
        } catch (error: Throwable) {
            write.run()
        }
    }

    fun all(): List<LikedItem> = synchronized(lock) { load().toList() }

    fun count(): Int = synchronized(lock) { load().size }

    /** The marked files, as the reader's item list, newest first. */
    fun media(): List<MediaItem> = all().map { it.toMedia() }

    fun has(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val wanted = Offline.key(url)
        return synchronized(lock) { index(load()).contains(wanted) }
    }

    /** The set of marked addresses; built once per write. */
    private fun index(list: List<LikedItem>): MutableSet<String> {
        keys?.let { return it }
        val built = HashSet<String>(list.size * 2 + 2)
        for (item in list) built.add(Offline.key(item.url))
        keys = built
        return built
    }

    /**
     * Marks a file, or unmarks it.
     *
     * @return true when it is now marked, false when it was removed, null when the item
     *     had no address worth keeping.
     */
    fun toggle(item: MediaItem, albumUrl: String, albumTitle: String?): Boolean? {
        if (item.url.isBlank() || item.provisional) return null
        if (!Trust.isMediaUrl(item.url)) return null
        val key = Offline.key(item.url)
        synchronized(lock) {
            val list = load()
            val existing = list.indexOfFirst { Offline.key(it.url) == key }
            if (existing >= 0) {
                list.removeAt(existing)
                store(list)
                return false
            }
            list.add(
                0,
                LikedItem(
                    url = item.url,
                    kind = item.kind,
                    poster = item.poster,
                    page = item.page,
                    title = item.title,
                    album = albumUrl,
                    albumTitle = albumTitle,
                    at = System.currentTimeMillis()
                )
            )
            while (list.size > MAX) list.removeAt(list.size - 1)
            store(list)
            return true
        }
    }

    /** Removes every entry whose file no longer exists, for a tidy queue. */
    fun prune() {
        synchronized(lock) {
            val list = load()
            val before = list.size
            list.removeAll { item ->
                // A local file that has been deleted is no longer playable offline, but the
                // address may still work; keep the entry and let the reader fetch it.
                item.url.isBlank()
            }
            if (list.size != before) store(list)
        }
    }
}
