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
        val backup = File(directory, file.name + ".bak")
        val bytes = text.toByteArray(Charsets.UTF_8)
        // The new contents, flushed to the device rather than to the OS: the whole point
        // is a power loss, which a userspace flush does not survive.
        if (!writeSynced(temp, bytes)) {
            CrashGuard.note("safe-file-write-failed")
            delete(temp)
            return false
        }
        // One known-good copy of what is about to be replaced, written the same way. A
        // rename is atomic, but it does not help if the copy it replaces is itself the
        // only copy of a good file and the next read is what fails.
        if (file.isFile) {
            try {
                if (!writeSynced(backup, file.readBytes())) CrashGuard.note("safe-file-backup-failed")
            } catch (error: Throwable) {
                CrashGuard.note("safe-file-backup-failed")
            }
        }
        if (temp.renameTo(file)) return true
        // Some filesystems refuse a rename onto an existing name. Removing the old file
        // first keeps the replace a rename; if even that fails, say so and leave the
        // previous file (and its .bak) alone rather than truncating it in place.
        if (file.delete() && temp.renameTo(file)) return true
        CrashGuard.note("safe-file-rename-failed")
        delete(temp)
        return false
    }

    /** Writes [bytes] to [file] and drives them to the platter. */
    private fun writeSynced(file: File, bytes: ByteArray): Boolean {
        return try {
            FileOutputStream(file).use { stream ->
                stream.write(bytes)
                stream.flush()
                stream.fd.sync()
            }
            true
        } catch (error: Throwable) {
            false
        }
    }

    private fun delete(file: File) {
        try {
            file.delete()
        } catch (ignored: Throwable) {
            // Nothing to do.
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

    /**
     * The result of [decode] on [file], or on its last good copy when the live file cannot
     * be decoded at all.
     *
     * A file can be non-empty and still be rubbish — a half-written array from a device
     * that died before this class existed, a disk error, an editor. Handing that to a
     * parser that answers "empty list" is the same data loss as a truncated file, so the
     * caller passes its parser in and the fallback happens here, where the backup is known.
     *
     * @param decode returns null when the text is not usable.
     */
    fun <T : Any> readValidated(file: File?, decode: (String) -> T?): T? {
        if (file == null) return null
        val primary = readOne(file)
        if (primary != null) {
            val decoded = try {
                decode(primary)
            } catch (error: Throwable) {
                null
            }
            if (decoded != null) return decoded
            CrashGuard.note("safe-file-primary-unreadable")
        }
        val backup = readOne(File(file.parentFile, file.name + ".bak"))
        if (backup != null) {
            val decoded = try {
                decode(backup)
            } catch (error: Throwable) {
                null
            }
            if (decoded != null) {
                CrashGuard.note("safe-file-recovered-from-backup")
                return decoded
            }
        }
        return null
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
