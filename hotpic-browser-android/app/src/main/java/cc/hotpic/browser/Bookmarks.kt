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
        // A card can carry an http address from an older build or an outside link; the
        // album is still this album, so it is upgraded rather than refused.
        if (!Trust.isSiteUrl(Trust.secure(card.url) ?: card.url)) return null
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
        // The saved list, or its last good copy when the live one cannot be parsed at all.
        // A non-empty file that is not the array it should be used to read as "no
        // bookmarks", which is how a damaged file deleted every saved album from view.
        val parsed = SafeFile.readValidated(file()) { raw ->
            val array = JSONArray(raw)
            val out = ArrayList<AlbumCard>()
            for (index in 0 until array.length()) {
                AlbumCard.fromJson(array.optJSONObject(index))?.let { out.add(it) }
            }
            out
        }
        if (parsed == null) CrashGuard.note("bookmarks-unreadable")
        val out = parsed ?: ArrayList<AlbumCard>()
        cache = out
        return out
    }

    /**
     * One write at a time, off the caller's thread.
     *
     * Starring an album is a click, and this used to write the file (with an fsync) on the
     * main thread inside that click. The list is still updated in memory before the write
     * is queued, so the star flips immediately; what moves is the disk work. A single
     * thread means the last snapshot queued is the last one written, in order.
     */
    private val writer = java.util.concurrent.Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "bookmarks-write").apply { isDaemon = true }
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
        val text = array.toString()
        val target = file()
        // Off the main thread there is nothing to protect: write now, so the file on disk
        // is never older than the change the caller has already made. Only a click needs
        // the queue, because only a click is on the thread that draws.
        val onMain = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
        if (!onMain) {
            if (!SafeFile.write(target, text)) CrashGuard.note("bookmarks-write-failed")
            return
        }
        try {
            writer.execute {
                if (!SafeFile.write(target, text)) {
                    CrashGuard.note("bookmarks-write-failed")
                }
            }
        } catch (error: Throwable) {
            // An executor that refuses work (a dying process) must not lose the change
            // silently: fall back to writing here.
            if (!SafeFile.write(target, text)) CrashGuard.note("bookmarks-write-failed")
        }
    }
}
