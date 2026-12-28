package cc.hotpic.browser

import java.io.File
import java.io.FileOutputStream

/**
 * Writes the app's own small databases (offline index, bookmarks) so a kill cannot lose them.
 *
 * `File.writeText` truncates the live file and then writes. A process death, a power cut or a
 * full disk in that window leaves half a JSON array — and the reader of a half-written index
 * has no way to tell it from "there are no offline albums", which is the worst possible
 * reading of a damaged file: every saved album disappears from the app while its bytes sit
 * on disk, unreachable.
 *
 * The write goes to a temporary file in the same directory, is flushed to the platter, and
 * only then replaces the real one. The previous contents are kept as `.bak`, and a read that
 * finds a file it cannot use falls back to that copy instead of reporting emptiness.
 */
object SafeFile {

    /** Writes [text] so that the previous contents survive a failure. */
    fun write(file: File?, text: String): Boolean {
        if (file == null) return false
        val directory = file.parentFile ?: return false
        try {
            if (!directory.isDirectory && !directory.mkdirs()) return false
        } catch (error: Throwable) {
            return false
        }
        val temp = File(directory, file.name + ".tmp")
        return try {
            FileOutputStream(temp).use { stream ->
                stream.write(text.toByteArray(Charsets.UTF_8))
                stream.flush()
                // Flushed to the device, not just to the OS: the point of the exercise is a
                // power loss, which is exactly what a userspace flush does not survive.
                stream.fd.sync()
            }
            // One known-good copy of what is about to be replaced. A rename is atomic, but a
            // storage error on the next read is not.
            if (file.isFile) {
                try {
                    file.copyTo(File(directory, file.name + ".bak"), overwrite = true)
                } catch (error: Throwable) {
                    CrashGuard.note("safe-file-backup-failed")
                }
            }
            if (temp.renameTo(file)) {
                true
            } else {
                // Some filesystems refuse the replace; writing straight through is still
                // better than losing the data, and the temp copy is removed either way.
                file.writeText(text)
                temp.delete()
                true
            }
        } catch (error: Throwable) {
            CrashGuard.note("safe-file-write-failed")
            try {
                temp.delete()
            } catch (ignored: Throwable) {
                // Nothing to do.
            }
            false
        }
    }

    /**
     * The text of [file], or of its last good copy when the file itself is unusable.
     *
     * Returns null when neither exists: a caller that gets null must not conclude "empty".
     */
    fun read(file: File?): String? {
        if (file == null) return null
        readOne(file)?.let { return it }
        return readOne(File(file.parentFile, file.name + ".bak"))
    }

    private fun readOne(file: File?): String? {
        if (file == null || !file.isFile) return null
        return try {
            file.readText().takeIf { it.isNotBlank() }
        } catch (error: Throwable) {
            CrashGuard.note("safe-file-read-failed")
            null
        }
    }
}
