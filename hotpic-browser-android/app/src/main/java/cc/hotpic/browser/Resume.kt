package cc.hotpic.browser

import android.content.Context
import android.content.SharedPreferences

/**
 * Where each clip was left, so opening it again continues instead of starting over.
 *
 * Keyed by the media address reduced the way the offline index reduces it (path, not
 * host), so a file found on another CDN name is still the same file with the same place.
 *
 * Nothing here is a cache: the value is a position the user earned by watching, and it is
 * kept until the clip is finished, at which point continuing from the end is the one
 * answer nobody wants.
 */
object Resume {

    private const val PREFS = "resume"
    private const val KEY_PREFIX = "at:"

    /** Shorter than this is not "where I was", it is the beginning. */
    private const val MIN_KEEP_MS = 5_000L

    /** Close enough to the end that starting again from there is pointless. */
    private const val END_SLACK_MS = 10_000L

    /**
     * A ceiling on the store.
     *
     * Every clip ever opened would otherwise leave a key behind for the life of the
     * install. Positions are convenience, not a record, so past this point the oldest
     * batch is dropped wholesale rather than grown forever.
     */
    private const val MAX_ENTRIES = 400

    private fun prefs(): SharedPreferences? = try {
        HotPicApp.instance?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    } catch (error: Throwable) {
        null
    }

    private fun key(url: String?): String? {
        if (url.isNullOrBlank()) return null
        // A file on the phone is addressed by its whole uri, not by a path reduced the way
        // the offline index reduces a URL: `content://media/external/downloads/1234` and a
        // site path of `/1234` are two different files, and only one of them is a key.
        if (url.startsWith("content://") || url.startsWith("file://")) {
            return KEY_PREFIX + "local:" + url
        }
        val reduced = Offline.key(url)
        if (reduced.isBlank()) return null
        return KEY_PREFIX + reduced
    }

    /** The position to continue from, or 0 when this clip has none. */
    fun positionFor(url: String?): Long {
        val store = prefs() ?: return 0L
        val slot = key(url) ?: return 0L
        return try {
            store.getLong(slot, 0L).coerceAtLeast(0L)
        } catch (error: Throwable) {
            0L
        }
    }

    /**
     * Records [position] for [url].
     *
     * A position at the very end (or a finished clip) forgets the entry instead: the next
     * open should start at the beginning, not at the last frame.
     */
    fun remember(url: String?, position: Long, duration: Long) {
        val store = prefs() ?: return
        val slot = key(url) ?: return
        try {
            val nearEnd = duration > 0 && position >= duration - END_SLACK_MS
            if (position < MIN_KEEP_MS || nearEnd) {
                if (store.contains(slot)) store.edit().remove(slot).apply()
                return
            }
            if (!store.contains(slot) && store.all.size >= MAX_ENTRIES) {
                store.edit().clear().apply()
            }
            store.edit().putLong(slot, position).apply()
        } catch (error: Throwable) {
            // A position is a convenience; losing one is not worth a crash.
        }
    }

    fun forget(url: String?) {
        val store = prefs() ?: return
        val slot = key(url) ?: return
        try {
            store.edit().remove(slot).apply()
        } catch (error: Throwable) {
            // Nothing to do.
        }
    }

    /** Drops every remembered position, for the settings screen. */
    fun clear() {
        try {
            prefs()?.edit()?.clear()?.apply()
        } catch (error: Throwable) {
            // Nothing to do.
        }
    }

    /** How many clips currently have a saved position. */
    fun count(): Int {
        val store = prefs() ?: return 0
        return try {
            store.all.keys.count { it.startsWith(KEY_PREFIX) }
        } catch (error: Throwable) {
            0
        }
    }
}
