package cc.hotpic.browser

import android.content.ContentUris
import android.net.Uri
import android.os.Build
import android.provider.MediaStore

/**
 * What a file in `Download/HotPic/` is, judged from nothing but its mime type.
 *
 * Kept apart from [SavedFile] so the rule can be tested without an Android `Uri`: this is
 * the decision that decides whether a tap plays a file or offers it to another app, and a
 * wrong answer silently hides something that is on the phone.
 */
object SavedKind {

    fun isVideo(mime: String): Boolean = mime.startsWith("video/")

    fun isImage(mime: String): Boolean = mime.startsWith("image/")

    fun isPlayable(mime: String): Boolean = isVideo(mime) || isImage(mime)

    fun shape(mime: String): String = when {
        isVideo(mime) -> "Video"
        isImage(mime) -> "Photo"
        mime.contains("zip") -> "Archive"
        else -> "File"
    }
}

/** One file the app filed into the phone's Downloads folder. */
data class SavedFile(
    val uri: Uri,
    val name: String,
    val size: Long,
    val addedAt: Long,
    val mime: String,
    val folder: String
) {
    val isVideo: Boolean get() = SavedKind.isVideo(mime)

    /** A picture or a clip: the two kinds this app's own reader can show. */
    val isPlayable: Boolean get() = SavedKind.isPlayable(mime)

    /** What to call it in the list, for the files that are neither. */
    val shape: String get() = SavedKind.shape(mime)

    fun toMedia(): MediaItem = MediaItem(
        url = uri.toString(),
        kind = if (isVideo) KIND_VIDEO else KIND_IMAGE,
        title = name,
        provisional = false
    )
}

/**
 * The files the downloader put in `Download/HotPic/`, read back from the phone.
 *
 * The list of downloads in [DownloadStore] is a record of *work*; this is the shelf. A
 * file keeps existing after the app is reinstalled, after the history is cleared, and
 * after the download that made it is long forgotten — which is why the folder browser
 * asks the phone instead of its own memory.
 */
object SavedFiles {

    private const val FOLDER = "HotPic"

    /** A hard ceiling: this is a list to scroll, not a database. */
    private const val LIMIT = 500

    fun all(): List<SavedFile> {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) fromDownloads() else fromFiles()
        } catch (error: Throwable) {
            CrashGuard.note("saved-files-read-failed")
            emptyList()
        }
    }

    private fun fromDownloads(): List<SavedFile> {
        val resolver = HotPicApp.instance?.contentResolver ?: return emptyList()
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Downloads._ID,
            MediaStore.Downloads.DISPLAY_NAME,
            MediaStore.Downloads.SIZE,
            MediaStore.Downloads.DATE_ADDED,
            MediaStore.Downloads.MIME_TYPE,
            MediaStore.Downloads.RELATIVE_PATH
        )
        // The folder with or without a trailing slash — and nothing else. A `LIKE
        // 'Download/HotPic%'` would also have matched a sibling called `HotPicOld`, which
        // is a different app's folder, not this one's.
        val selection = "(${MediaStore.Downloads.RELATIVE_PATH} LIKE ? OR " +
            "${MediaStore.Downloads.RELATIVE_PATH} = ?)"
        val args = arrayOf("Download/$FOLDER/%", "Download/$FOLDER")
        val out = ArrayList<SavedFile>()
        resolver.query(
            collection,
            projection,
            selection,
            args,
            "${MediaStore.Downloads.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idAt = cursor.getColumnIndexOrThrow(MediaStore.Downloads._ID)
            val nameAt = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DISPLAY_NAME)
            val sizeAt = cursor.getColumnIndexOrThrow(MediaStore.Downloads.SIZE)
            val dateAt = cursor.getColumnIndexOrThrow(MediaStore.Downloads.DATE_ADDED)
            val mimeAt = cursor.getColumnIndexOrThrow(MediaStore.Downloads.MIME_TYPE)
            val pathAt = cursor.getColumnIndexOrThrow(MediaStore.Downloads.RELATIVE_PATH)
            while (cursor.moveToNext() && out.size < LIMIT) {
                val id = cursor.getLong(idAt)
                val name = cursor.getString(nameAt) ?: continue
                val mime = cursor.getString(mimeAt).orEmpty()
                val folder = cursor.getString(pathAt).orEmpty()
                // A folder sits in Downloads next to the files; it is not a playable item.
                if (!mime.contains('/')) continue
                out.add(
                    SavedFile(
                        uri = ContentUris.withAppendedId(collection, id),
                        name = name,
                        size = cursor.getLong(sizeAt),
                        addedAt = cursor.getLong(dateAt) * 1000L,
                        mime = mime,
                        folder = folder
                    )
                )
            }
        }
        return out
    }

    /** Android 8/9: the file's own path is the only index there is. */
    private fun fromFiles(): List<SavedFile> {
        val resolver = HotPicApp.instance?.contentResolver ?: return emptyList()
        val collection = MediaStore.Files.getContentUri("external")
        @Suppress("DEPRECATION")
        val dataColumn = MediaStore.Files.FileColumns.DATA
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_ADDED,
            MediaStore.Files.FileColumns.MIME_TYPE,
            dataColumn
        )
        @Suppress("DEPRECATION")
        val selection = "$dataColumn LIKE ?"
        val args = arrayOf("%/Download/$FOLDER/%")
        val out = ArrayList<SavedFile>()
        resolver.query(collection, projection, selection, args, null)?.use { cursor ->
            val idAt = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns._ID)
            val nameAt = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DISPLAY_NAME)
            val sizeAt = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.SIZE)
            val dateAt = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.DATE_ADDED)
            val mimeAt = cursor.getColumnIndexOrThrow(MediaStore.Files.FileColumns.MIME_TYPE)
            while (cursor.moveToNext() && out.size < LIMIT) {
                val mime = cursor.getString(mimeAt).orEmpty()
                if (!mime.contains('/')) continue
                out.add(
                    SavedFile(
                        uri = ContentUris.withAppendedId(collection, cursor.getLong(idAt)),
                        name = cursor.getString(nameAt) ?: continue,
                        size = cursor.getLong(sizeAt),
                        addedAt = cursor.getLong(dateAt) * 1000L,
                        mime = mime,
                        folder = "Download/$FOLDER/"
                    )
                )
            }
        }
        return out
    }

    /** Deletes one file. Only files this app filed can be removed this way. */
    fun delete(file: SavedFile): Boolean {
        return try {
            (HotPicApp.instance?.contentResolver?.delete(file.uri, null, null) ?: 0) > 0
        } catch (error: Throwable) {
            CrashGuard.note("saved-file-delete-failed")
            false
        }
    }
}
