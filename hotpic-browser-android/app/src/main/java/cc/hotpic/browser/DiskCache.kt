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

    private const val MAX_FILES = 900
    private const val MAX_BYTES = 80L * 1024 * 1024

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

    private fun trim() {
        val root = dir ?: return
        val files = root.listFiles() ?: return
        var total = files.sumOf { it.length() }
        if (files.size <= MAX_FILES && total <= MAX_BYTES) return
        val ordered = files.sortedBy { it.lastModified() }
        var remaining = files.size
        for (file in ordered) {
            if (remaining <= MAX_FILES && total <= MAX_BYTES) break
            val length = file.length()
            if (file.delete()) {
                remaining--
                total -= length
            }
        }
    }
}
