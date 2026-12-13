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
    private const val TRIM_EVERY_MS = 12_000L

    @Volatile
    private var lastTrim = 0L

    private fun maxBytes(): Long = Settings.imageCacheMb.toLong() * 1024L * 1024L

    private val dir: File? by lazy {
        val base = HotPicApp.instance?.cacheDir ?: return@lazy null
        File(base, "hp").apply { mkdirs() }.takeIf { it.isDirectory }
    }

    private fun fileFor(key: String): File? {
        val root = dir ?: return null
        val safe = key.hashCode().toUInt().toString(16) + "-" + key.length
        return File(root, safe)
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

    private fun trim(force: Boolean = false) {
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
