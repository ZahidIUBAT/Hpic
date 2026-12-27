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

    /**
     * True when this album is saved.
     *
     * Compared the way [Offline] compares albums (`hotpic.cc/album/x` is
     * `www.hotpic.cc/album/x/`), because the card that reaches this screen comes from a
     * different page than the one that saved it often enough to matter: the star then
     * showed "not saved" for an album that was, and pressing it added a duplicate.
     */
    fun has(url: String): Boolean = synchronized(lock) {
        val wanted = canonicalUrl(url)
        load().any { canonicalUrl(it.url) == wanted }
    }

    /**
     * @return true when the album is now saved, false when it was removed, null when the
     *     address was refused (not a HotPic album), so the caller can say what happened.
     *
     * The old signature used `false` for both "removed" and "refused", and the album screen
     * reported "Removed from bookmarks" for an address it had never saved - and removed the
     * offline copy of an album it had never stored.
     */
    fun toggle(card: AlbumCard): Boolean? {
        if (!Trust.isSiteUrl(card.url)) return null
        synchronized(lock) {
            val list = load()
            val wanted = canonicalUrl(card.url)
            val existing = list.indexOfFirst { canonicalUrl(it.url) == wanted }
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

    /**
     * Adds every card that is not already saved.
     *
     * Used by the import: an address that is already a bookmark keeps the entry it has,
     * because that one may carry a better cover or title than the imported line.
     *
     * @return how many cards were actually added.
     */
    fun addAll(cards: List<AlbumCard>): Int {
        if (cards.isEmpty()) return 0
        synchronized(lock) {
            val list = load()
            val known = list.map { canonicalUrl(it.url) }.toHashSet()
            var added = 0
            for (card in cards) {
                if (!Trust.isSiteUrl(card.url)) continue
                if (!known.add(canonicalUrl(card.url))) continue
                list.add(0, card)
                added++
            }
            if (added > 0) {
                while (list.size > MAX) list.removeAt(list.size - 1)
                store(list)
            }
            return added
        }
    }

    /** The same reduction the offline index uses, so a saved album is found either way. */
    private fun canonicalUrl(url: String): String = Offline.canonical(url)

    /** Replaces the stored card for this album, if it is still a bookmark. */
    fun update(card: AlbumCard) {
        synchronized(lock) {
            val list = load()
            val wanted = canonicalUrl(card.url)
            val index = list.indexOfFirst { canonicalUrl(it.url) == wanted }
            if (index < 0) return
            list[index] = card
            store(list)
        }
    }

    fun remove(url: String) {
        synchronized(lock) {
            val list = load()
            val wanted = canonicalUrl(url)
            if (list.removeAll { canonicalUrl(it.url) == wanted }) store(list)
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
