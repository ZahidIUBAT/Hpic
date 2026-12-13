package cc.hotpic.browser

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import org.json.JSONArray

/**
 * Small front door for downloads: asks for the legacy storage permission when
 * needed, then hands the file list to [DownloadService], which saves every
 * picture and video separately into a folder of its own.
 */
object DownloadFlow {

    const val REQUEST_STORAGE = 8109

    private var pendingAlbum: String? = null
    private var pendingReferer: String = Trust.HOME_URL
    private var pendingItems: List<MediaItem> = emptyList()
    private var pendingZip = false
    private var needsStorage = false

    val isBusy: Boolean get() = DownloadStore.albumInProgress != null

    fun start(
        activity: Activity,
        album: String,
        referer: String,
        items: List<MediaItem>,
        zip: Boolean = false
    ): Boolean {
        val files = items.filter { !it.isStreamManifest() }
        if (files.isEmpty()) {
            activity.toast("Nothing to download here")
            return false
        }
        if (isBusy) {
            activity.toast("A download is already running")
            return false
        }
        pendingAlbum = album.ifBlank { "HotPic album" }
        pendingReferer = referer.takeIf { Trust.isSiteUrl(it) } ?: Trust.HOME_URL
        pendingItems = files
        pendingZip = zip
        val missing = ArrayList<String>(2)
        needsStorage = needsStoragePermission(activity)
        if (needsStorage) missing.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationsAllowed(activity)) {
            missing.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        if (missing.isEmpty()) {
            launch(activity)
            return true
        }
        activity.requestPermissions(missing.toTypedArray(), REQUEST_STORAGE)
        return true
    }

    fun handleResult(activity: Activity, requestCode: Int, grantResults: IntArray): Boolean {
        if (requestCode != REQUEST_STORAGE) return false
        val storageGranted = !needsStorage || (
            grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
            )
        if (!storageGranted) {
            activity.toast("Storage permission is needed to save files")
            clear()
            return true
        }
        launch(activity)
        return true
    }

    private fun needsStoragePermission(activity: Activity): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) return false
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.WRITE_EXTERNAL_STORAGE
        ) != PackageManager.PERMISSION_GRANTED
    }

    private fun notificationsAllowed(activity: Activity): Boolean {
        return ContextCompat.checkSelfPermission(
            activity,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun launch(activity: Activity) {
        val album = pendingAlbum
        val items = pendingItems
        if (album == null || items.isEmpty()) {
            clear()
            return
        }
        val array = JSONArray()
        for (item in items) array.put(item.toJson())
        val intent = Intent(activity, DownloadService::class.java)
            .setAction(DownloadService.ACTION_START)
            .putExtra(DownloadService.EXTRA_TITLE, album)
            .putExtra(DownloadService.EXTRA_REFERER, pendingReferer)
            .putExtra(DownloadService.EXTRA_ITEMS, array.toString())
            .putExtra(DownloadService.EXTRA_ZIP, pendingZip)
        ContextCompat.startForegroundService(activity, intent)
        activity.toast(
            if (pendingZip) "Building one ZIP from ${items.size} files…"
            else "Saving ${items.size} file${if (items.size == 1) "" else "s"}…"
        )
        clear()
    }

    private fun clear() {
        pendingZip = false
        pendingAlbum = null
        pendingItems = emptyList()
        pendingReferer = Trust.HOME_URL
    }
}
