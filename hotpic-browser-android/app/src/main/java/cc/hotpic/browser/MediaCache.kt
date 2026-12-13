package cc.hotpic.browser

import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

/**
 * The video cache.
 *
 * Every clip played in the reader is written to disk as it streams, so a second
 * watch costs no data and seeking is immediate. Size is set in the settings screen
 * (default 2 GB); the cache stays in the app's cache directory, so the system can
 * still take it back if the phone runs out of space.
 *
 * A [SimpleCache] may only be open once per directory per process, which is why this
 * is an object with a single instance behind a lock.
 */
object MediaCache {

    private const val DIR = "hp-video"
    private const val MAX_MB = 8000

    private var cache: SimpleCache? = null
    private var database: StandaloneDatabaseProvider? = null
    private val lock = Any()

    /**
     * Playback holds the cache open. A settings change must not yank SQLite out from
     * under a running player, so a requested close waits for the last release().
     */
    private var users = 0
    private var closePending = false

    private fun limitBytes(): Long {
        val mb = Settings.videoCacheMb.coerceIn(100, MAX_MB)
        return mb.toLong() * 1024L * 1024L
    }

    private fun open(): SimpleCache? {
        cache?.let { return it }
        synchronized(lock) {
            cache?.let { return it }
            val context = HotPicApp.instance ?: return null
            val dir = File(context.cacheDir, DIR)
            return try {
                dir.mkdirs()
                val provider = StandaloneDatabaseProvider(context)
                database = provider
                SimpleCache(dir, LeastRecentlyUsedCacheEvictor(limitBytes()), provider).also { cache = it }
            } catch (error: Throwable) {
                CrashGuard.note("video-cache-failed")
                null
            }
        }
    }

    /** Wraps the network source so anything read is also kept on disk. */
    fun wrap(upstream: DataSource.Factory): DataSource.Factory {
        val open = open() ?: return upstream
        return try {
            CacheDataSource.Factory()
                .setCache(open)
                .setUpstreamDataSourceFactory(upstream)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        } catch (error: Throwable) {
            upstream
        }
    }

    fun sizeBytes(): Long {
        val open = open() ?: return 0L
        return try {
            open.cacheSpace
        } catch (error: Throwable) {
            0L
        }
    }

    /** Wipes the cache without closing it, so playback keeps working. */
    fun clear() {
        val open = open() ?: return
        try {
            for (key in open.keys.toList()) {
                try {
                    open.removeResource(key)
                } catch (ignored: Throwable) {
                    // One locked entry is not worth failing the whole clear.
                }
            }
        } catch (error: Throwable) {
            CrashGuard.note("video-cache-clear-failed")
        }
    }

    /** A screen started using the cache (the reader calls this while it is alive). */
    fun beginUse() {
        synchronized(lock) { users++ }
    }

    /** The last user left; a pending close is applied now. */
    fun endUse() {
        val close = synchronized(lock) {
            users = (users - 1).coerceAtLeast(0)
            if (users == 0 && closePending) {
                closePending = false
                true
            } else {
                false
            }
        }
        if (close) release()
    }

    /** Closes the cache; the next playback reopens it with the current size limit. */
    fun release() {
        synchronized(lock) {
            if (users > 0) {
                // Someone is playing: close it when they are done.
                closePending = true
                return
            }
            val open = cache ?: return
            cache = null
            try {
                open.release()
            } catch (error: Throwable) {
                CrashGuard.note("video-cache-release-failed")
            }
        }
    }
}
