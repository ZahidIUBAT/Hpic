package cc.hotpic.browser

import org.json.JSONArray
import java.io.File

/**
 * Albums the user saved, in the order they were saved.
 *
 * A bookmark is the same thing the grid shows — address, title, cover, file count —
 * so a saved album can be drawn without opening it. It is a small list, so the whole
 * thing is rewritten on every change; nothing here is large enough to need more.
 */
object Bookmarks {

    private const val FILE = "bookmarks.json"
    private const val MAX = 500

    private val lock = Any()
    private var cache: MutableList<AlbumCard>? = null

    private fun file(): File? {
        val base = HotPicApp.instance?.filesDir ?: return null
        return File(base, FILE)
    }

    fun all(): List<AlbumCard> = synchronized(lock) { load().toList() }

    fun count(): Int = synchronized(lock) { load().size }

    fun has(url: String): Boolean = synchronized(lock) { load().any { it.url == url } }

    /** @return true when the album is now saved, false when it was removed. */
    fun toggle(card: AlbumCard): Boolean {
        if (!Trust.isSiteUrl(card.url)) return false
        synchronized(lock) {
            val list = load()
            val existing = list.indexOfFirst { it.url == card.url }
            val saved: Boolean
            if (existing >= 0) {
                list.removeAt(existing)
                saved = false
            } else {
                list.add(0, card)
                while (list.size > MAX) list.removeAt(list.size - 1)
                saved = true
            }
            store(list)
            return saved
        }
    }

    /** Replaces the stored card for this album, if it is still a bookmark. */
    fun update(card: AlbumCard) {
        synchronized(lock) {
            val list = load()
            val index = list.indexOfFirst { it.url == card.url }
            if (index < 0) return
            list[index] = card
            store(list)
        }
    }

    fun remove(url: String) {
        synchronized(lock) {
            val list = load()
            if (list.removeAll { it.url == url }) store(list)
        }
    }

    private fun load(): MutableList<AlbumCard> {
        cache?.let { return it }
        val out = ArrayList<AlbumCard>()
        val raw = try {
            file()?.takeIf { it.isFile }?.readText()
        } catch (error: Throwable) {
            null
        }
        if (!raw.isNullOrBlank()) {
            try {
                val array = JSONArray(raw)
                for (index in 0 until array.length()) {
                    AlbumCard.fromJson(array.optJSONObject(index))?.let { out.add(it) }
                }
            } catch (error: Throwable) {
                CrashGuard.note("bookmarks-unreadable")
            }
        }
        cache = out
        return out
    }

    private fun store(list: List<AlbumCard>) {
        val array = JSONArray()
        for (card in list) {
            try {
                array.put(card.toJson())
            } catch (error: Throwable) {
                // Skip the entry, keep the rest.
            }
        }
        try {
            file()?.writeText(array.toString())
        } catch (error: Throwable) {
            CrashGuard.note("bookmarks-write-failed")
        }
    }
}
