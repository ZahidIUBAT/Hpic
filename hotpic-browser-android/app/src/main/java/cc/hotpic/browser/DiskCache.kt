package cc.hotpic.browser

import java.io.File

/**
 * Small on-disk cache for thumbnails and album descriptions, so a second visit to a
 * screen does not go back to the network.
 *
 * Everything lives under `cacheDir/hp` and is trimmed when it grows: this is a cache,
 * never a data store, and the system may delete it at any time.
 */
object DiskCache {

    private const val MAX_FILES = 40000
    /** Trimming lists the whole directory, so it runs at most this often. */
    private const val TRIM_EVERY_MS = 30_000L

    @Volatile
    private var lastTrim = 0L

    private fun maxBytes(): Long = Settings.imageCacheMb.toLong() * 1024L * 1024L

    /** File-name scheme. 2 = SHA-256 names; 1 was the colliding hash-length names. */
    private const val SCHEMA = "2"

    private val dir: File? by lazy {
        val base = HotPicApp.instance?.cacheDir ?: return@lazy null
        val root = File(base, "hp")
        try {
            root.mkdirs()
            val marker = File(root, ".schema")
            val current = if (marker.isFile) marker.readText().trim() else ""
            if (current != SCHEMA) {
                // Old names could collide, so an upgrade throws the old cache away rather
                // than risk serving one album's pictures for another. A cache is cheap;
                // a wrong album is not.
                root.listFiles()?.forEach { file -> if (file != marker) file.deleteRecursively() }
                marker.writeText(SCHEMA)
            }
        } catch (error: Throwable) {
            CrashGuard.note("cache-schema-failed")
        }
        root.takeIf { it.isDirectory }
    }

    /**
     * A file per key, named by a real digest.
     *
     * This used to be `String.hashCode() + "-" + length`, which was wrong in a way that
     * showed on screen: every album address has the same length, so any two that hashed
     * alike shared a file — one album's pictures could be served for another. A SHA-256
     * of the key makes that impossible.
     */
    private fun fileFor(key: String): File? {
        val root = dir ?: return null
        return File(root, digest(key))
    }

    private fun digest(key: String): String {
        return try {
            val bytes = java.security.MessageDigest.getInstance("SHA-256")
                .digest(key.toByteArray(Charsets.UTF_8))
            val hex = StringBuilder(bytes.size * 2)
            for (byte in bytes) hex.append(String.format("%02x", byte))
            hex.toString()
        } catch (error: Throwable) {
            // No digest available: fall back to the old scheme rather than lose the cache.
            key.hashCode().toUInt().toString(16) + "-" + key.length
        }
    }

    fun readText(key: String): String? {
        val file = fileFor(key) ?: return null
        return try {
            if (file.isFile && file.length() > 0) file.readText() else null
        } catch (error: Throwable) {
            null
        }
    }

    fun writeText(key: String, text: String) {
        val file = fileFor(key) ?: return
        try {
            file.writeText(text)
            trim()
        } catch (error: Throwable) {
            // A failed write only costs a cache miss.
        }
    }

    fun readBytes(key: String): ByteArray? {
        val file = fileFor(key) ?: return null
        return try {
            if (file.isFile && file.length() > 0) file.readBytes() else null
        } catch (error: Throwable) {
            null
        }
    }

    fun writeBytes(key: String, bytes: ByteArray) {
        val file = fileFor(key) ?: return
        try {
            file.writeBytes(bytes)
            trim()
        } catch (error: Throwable) {
            // Ignore: cache only.
        }
    }

    /** Applies the current ceiling immediately (settings screen). */
    fun trimNow() = trim(force = true)

    /** The size limit changed; make the next write trim again. */
    fun forgetTrim() {
        lastTrim = 0L
    }

    fun sizeBytes(): Long {
        val root = dir ?: return 0L
        return try {
            root.listFiles()?.sumOf { it.length() } ?: 0L
        } catch (error: Throwable) {
            0L
        }
    }

    fun count(): Int {
        val root = dir ?: return 0
        return try {
            root.listFiles()?.size ?: 0
        } catch (error: Throwable) {
            0
        }
    }

    fun clear() {
        val root = dir ?: return
        try {
            root.listFiles()?.forEach { it.delete() }
        } catch (error: Throwable) {
            CrashGuard.note("picture-cache-clear-failed")
        }
        lastTrim = 0L
    }

    /**
     * Trimming walks (and sorts) every cached file, so it is never allowed to run on the
     * thread that just wrote one: a decoder spent a few hundred milliseconds per trim
     * doing nothing but listing a directory of tens of thousands of files.
     */
    private val trimmer = java.util.concurrent.Executors.newSingleThreadExecutor()
    private val trimPending = java.util.concurrent.atomic.AtomicBoolean(false)

    private fun trim(force: Boolean = false) {
        if (trimPending.get()) return
        if (trimPending.compareAndSet(false, true)) {
            trimmer.execute {
                try {
                    trimNowBlocking(force)
                } catch (error: Throwable) {
                    CrashGuard.note("cache-trim-failed")
                } finally {
                    trimPending.set(false)
                }
            }
        }
    }

    private fun trimNowBlocking(force: Boolean) {
        val now = System.currentTimeMillis()
        if (!force && now - lastTrim < TRIM_EVERY_MS) return
        lastTrim = now
        val root = dir ?: return
        val files = root.listFiles() ?: return
        val limit = maxBytes()
        var total = files.sumOf { it.length() }
        if (files.size <= MAX_FILES && total <= limit) return
        val ordered = files.sortedBy { it.lastModified() }
        var remaining = files.size
        for (file in ordered) {
            if (remaining <= MAX_FILES && total <= limit) break
            val length = file.length()
            if (file.delete()) {
                remaining--
                total -= length
            }
        }
    }
}
