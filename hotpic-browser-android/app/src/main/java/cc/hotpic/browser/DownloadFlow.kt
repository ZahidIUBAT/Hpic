package cc.hotpic.browser

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject

/**
 * Owns the "pick a destination, then hand off to the download service" dance so
 * the browser and the gallery share exactly the same code path.
 */
object DownloadFlow {

    const val REQUEST_ZIP = 8101
    const val REQUEST_SINGLE = 8102

    private var zipItems: List<MediaItem> = emptyList()
    private var zipReferer: String = Trust.HOME_URL
    private var zipTitle: String = "HotPic album"
    private var singleItem: MediaItem? = null
    private var singleReferer: String = Trust.HOME_URL

    fun startZip(activity: Activity, payload: AlbumPayload, items: List<MediaItem>) {
        if (items.isEmpty()) {
            activity.toast("Nothing to download here")
            return
        }
        zipItems = items
        zipReferer = payload.pageUrl
        zipTitle = payload.title.ifBlank { "HotPic album" }
        val stem = sanitizeFileName(zipTitle).ifBlank { "HotPic album" }.take(60)
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "application/zip"
            putExtra(Intent.EXTRA_TITLE, "$stem.zip")
        }
        try {
            activity.startActivityForResult(intent, REQUEST_ZIP)
        } catch (error: Exception) {
            activity.toast("No system file picker available")
        }
    }

    fun startSingle(activity: Activity, item: MediaItem) {
        if (item.isStreamManifest()) {
            // HLS/DASH playlists are playable streams, not files: saving them would
            // only produce a text playlist instead of a video.
            activity.toast("Streaming video plays in the built-in player")
            return
        }
        singleItem = item
        singleReferer = item.page?.takeIf { Trust.isSiteUrl(it) } ?: Trust.HOME_URL
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = item.mimeType()
            putExtra(Intent.EXTRA_TITLE, item.suggestedName(0))
        }
        try {
            activity.startActivityForResult(intent, REQUEST_SINGLE)
        } catch (error: Exception) {
            activity.toast("No system file picker available")
        }
    }

    /** Returns true when the result belonged to the download flow. */
    fun handleResult(activity: Activity, requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode != REQUEST_ZIP && requestCode != REQUEST_SINGLE) return false
        val uri = data?.data
        if (resultCode != Activity.RESULT_OK || uri == null) {
            clear()
            return true
        }
        if (requestCode == REQUEST_ZIP) {
            val items = zipItems
            if (items.isEmpty()) {
                activity.toast("Nothing to download")
            } else {
                launch(activity, uri, items, zipReferer, zipTitle, zip = true)
            }
        } else {
            val item = singleItem
            if (item == null) {
                activity.toast("Nothing to download")
            } else {
                launch(activity, uri, listOf(item), singleReferer, "HotPic file", zip = false)
            }
        }
        clear()
        return true
    }

    private fun launch(
        activity: Activity,
        output: Uri,
        items: List<MediaItem>,
        referer: String,
        title: String,
        zip: Boolean
    ) {
        val array = JSONArray()
        items.forEachIndexed { index, item ->
            val row = JSONObject()
            row.put("url", item.url)
            row.put("kind", item.kind)
            row.put("name", item.suggestedName(index))
            array.put(row)
        }
        val intent = Intent(activity, DownloadService::class.java).apply {
            action = DownloadService.ACTION_START
            putExtra(DownloadService.EXTRA_OUTPUT_URI, output.toString())
            putExtra(DownloadService.EXTRA_REFERER, referer)
            putExtra(DownloadService.EXTRA_TITLE, title)
            putExtra(DownloadService.EXTRA_ITEMS_JSON, array.toString())
            putExtra(DownloadService.EXTRA_ZIP, zip)
        }
        try {
            ContextCompat.startForegroundService(activity, intent)
            activity.toast(if (zip) "Album download started" else "Download started")
        } catch (error: Exception) {
            activity.toast("Could not start the downloader: ${error.message ?: "unknown error"}")
        }
    }

    private fun clear() {
        zipItems = emptyList()
        singleItem = null
    }
}
