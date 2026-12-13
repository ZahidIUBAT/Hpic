package cc.hotpic.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ContentValues
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaScannerConnection
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.IBinder
import android.provider.MediaStore
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Foreground downloader for whole albums.
 *
 * Every picture and video is fetched as its own file over its own connection
 * (three at a time) and written straight into the gallery folder
 * `Download/HotPic/<album>/` — no ZIP, no intermediate archive, so the first
 * files are usable while the rest are still arriving.
 *
 * All requests carry the HotPic referer and the app user agent, because the
 * media CDN rejects bare requests.
 */
class DownloadService : Service() {

    private val running = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    private val activeCalls: MutableSet<Call> = Collections.synchronizedSet(HashSet<Call>())

    private val lock = Any()
    private var savedBytes = 0L
    private var totalBytes = 0L

    private val client: OkHttpClient get() = Http.downloadClient

    override fun onCreate() {
        super.onCreate()
        CrashGuard.note("download-service")
        DownloadStore.attach(this)
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancel()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                if (running.get()) {
                    toast("A download is already running")
                    return START_NOT_STICKY
                }
                startForegroundNotice()
                val title = intent.getStringExtra(EXTRA_TITLE)?.ifBlank { null } ?: "HotPic album"
                val referer = intent.getStringExtra(EXTRA_REFERER)?.takeIf { Trust.isSiteUrl(it) }
                    ?: Trust.HOME_URL
                val items = parse(intent.getStringExtra(EXTRA_ITEMS))
                if (items.isEmpty()) {
                    toast("Nothing to download")
                    stopSelf()
                    return START_NOT_STICKY
                }
                start(title, referer, items)
                return START_NOT_STICKY
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        cancelled.set(true)
        super.onDestroy()
    }

    // ------------------------------------------------------------------ setup

    private fun startForegroundNotice() {
        val notification = buildNotification("Preparing download", 0, 0, 0)
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            notification,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            } else {
                0
            }
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(CHANNEL_ID, "Downloads", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Album downloads"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(title: String, done: Int, total: Int, progress: Int): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, DownloadsActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancelIntent = PendingIntent.getService(
            this,
            1,
            Intent(this, DownloadService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(if (total > 0) "$done of $total files" else "Starting…")
            .setProgress(100, progress, progress <= 0)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelIntent)
            .build()
    }

    // ------------------------------------------------------------------ job

    private fun start(album: String, referer: String, items: List<MediaItem>) {
        running.set(true)
        cancelled.set(false)
        savedBytes = 0
        totalBytes = 0
        DownloadStore.begin(album, items)
        val folder = sanitizeFileName(album).ifBlank { "HotPic album" }.take(60)

        Thread {
            val workers = Executors.newFixedThreadPool(WORKERS)
            val index = AtomicInteger(0)
            val saved = AtomicInteger(0)
            val failed = AtomicInteger(0)
            val latch = CountDownLatch(WORKERS)

            repeat(WORKERS) {
                workers.execute {
                    try {
                        while (!cancelled.get()) {
                            val position = index.getAndIncrement()
                            if (position >= items.size) break
                            val item = items[position]
                            if (download(item, folder, referer)) saved.incrementAndGet() else failed.incrementAndGet()
                            publishProgress(album, saved.get() + failed.get(), items.size)
                        }
                    } finally {
                        latch.countDown()
                    }
                }
            }
            latch.await()
            workers.shutdownNow()

            val folderLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                "Download/HotPic/$folder"
            } else {
                "Download/HotPic/$folder"
            }
            val savedCount = saved.get()
            val failedCount = failed.get()
            DownloadStore.finish(album, savedCount, failedCount, folderLabel)
            running.set(false)
            notifyFinished(album, savedCount, failedCount, folderLabel)
            stopSelf()
        }.start()
    }

    private fun download(item: MediaItem, folder: String, referer: String): Boolean {
        if (item.isStreamManifest()) {
            DownloadStore.failed(item.url, "Streaming playlist — play it instead")
            return false
        }
        // The album grid only knows thumbnails; read the item page for the real file.
        var source = item
        if (item.provisional && item.page != null) {
            val resolved = ItemResolver.resolve(item.page, referer)
            if (resolved != null) {
                source = item.copy(url = resolved.url, kind = resolved.kind, provisional = false)
            }
        }
        DownloadStore.activate(item.url)

        // The site lists media on its own host but serves it from a CDN (and the other
        // way round for older albums). If one host refuses, the same path on the other
        // is tried before giving up: a blocked CDN must not lose the file.
        val attempts = LinkedHashSet<String>()
        attempts.add(source.url)
        Trust.originalVariant(source.url)?.let { attempts.add(it) }
        Trust.cdnVariant(source.url)?.let { attempts.add(it) }

        var lastError = "Download failed"
        for (url in attempts) {
            if (cancelled.get()) break
            val attempt = source.copy(url = url)
            val error = transfer(item, attempt, folder, referer)
            if (error == null) return true
            lastError = error
        }
        DownloadStore.failed(item.url, lastError)
        return false
    }

    /** @return null on success, or a short reason why this host did not work. */
    private fun transfer(item: MediaItem, source: MediaItem, folder: String, referer: String): String? {
        val name = uniqueName(source, folder)
        var target: Uri? = null
        var output: OutputStream? = null
        var ok = false
        var failure: String? = null
        val call = client.newCall(
            Request.Builder()
                .url(source.url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
        )
        try {
            target = createTarget(source, folder, name)
            val response = call.execute()
            response.use { res ->
                if (!res.isSuccessful) {
                    failure = "HTTP ${res.code}"
                    return@use
                }
                val body = res.body
                if (body == null) {
                    failure = "empty answer"
                    return@use
                }
                val length = body.contentLength().coerceAtLeast(0)
                activeCalls.add(call)
                output = openTarget(target)
                body.byteStream().use { input ->
                    val buffer = ByteArray(COPY_BUFFER)
                    var written = 0L
                    var lastUpdate = 0L
                    while (true) {
                        if (cancelled.get()) throw IllegalStateException("cancelled")
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        written += read
                        val now = System.currentTimeMillis()
                        if (now - lastUpdate > 300) {
                            lastUpdate = now
                            DownloadStore.progress(item.url, written, length)
                            noteBytes(read.toLong())
                        }
                    }
                }
                if (written == 0L) failure = "empty file"
            }
            if (failure == null) ok = true
        } catch (error: Exception) {
            failure = error.message ?: "Download failed"
        } finally {
            activeCalls.remove(call)
            try {
                output?.close()
            } catch (error: Exception) {
                // Nothing left to report.
            }
            if (ok) {
                publishTarget(target)
                DownloadStore.done(item.url)
            } else {
                discardTarget(target)
            }
        }
        return if (ok) null else failure
    }

    private fun uniqueName(item: MediaItem, folder: String): String {
        val raw = Trust.parse(item.url)?.lastPathSegment
            ?.let { android.net.Uri.decode(it) }
            ?.let { sanitizeFileName(it) }
            ?.takeIf { it.contains('.') && it.length <= 80 }
        val base = raw ?: item.suggestedName(0)
        val stem = base.substringBeforeLast('.', base)
        val extension = base.substringAfterLast('.', item.extension())
        var candidate = base
        var counter = 2
        while (exists(folder, candidate)) {
            candidate = "$stem (${counter++}).$extension"
            if (counter > 99) break
        }
        return candidate
    }

    private fun exists(folder: String, name: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val projection = arrayOf(MediaStore.MediaColumns._ID)
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND " +
                "${MediaStore.MediaColumns.RELATIVE_PATH}=?"
            val relative = "Download/HotPic/$folder/"
            contentResolver.query(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                arrayOf(name, relative),
                null
            )?.use { cursor ->
                return cursor.count > 0
            }
            return false
        }
        return legacyFolder(folder).let { File(it, name).exists() }
    }

    private fun createTarget(item: MediaItem, folder: String, name: String): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, item.mimeType())
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Download/HotPic/$folder")
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val uri = contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("MediaStore refused the file")
            return uri
        }
        val directory = legacyFolder(folder)
        if (!directory.exists() && !directory.mkdirs()) {
            throw IllegalStateException("Can't create the download folder")
        }
        return Uri.fromFile(File(directory, name))
    }

    private fun openTarget(uri: Uri): OutputStream {
        if (uri.scheme == "file") {
            @Suppress("DEPRECATION")
            val path = uri.path
            if (path == null) throw IllegalStateException("no file path")
            return FileOutputStream(File(path)).buffered(COPY_BUFFER)
        }
        val stream = contentResolver.openOutputStream(uri, "w")
            ?: throw IllegalStateException("Can't open the destination")
        return stream.buffered(COPY_BUFFER)
    }

    private fun publishTarget(uri: Uri?) {
        if (uri == null) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            try {
                contentResolver.update(uri, values, null, null)
            } catch (error: Exception) {
                // The entry simply stays pending; nothing else to do.
            }
        } else if (uri.scheme == "file") {
            val path = uri.path ?: return
            MediaScannerConnection.scanFile(this, arrayOf(path), null, null)
        }
    }

    private fun discardTarget(uri: Uri?) {
        if (uri == null) return
        try {
            if (uri.scheme == "file") {
                uri.path?.let { File(it).delete() }
            } else {
                contentResolver.delete(uri, null, null)
            }
        } catch (error: Exception) {
            // Best effort cleanup.
        }
    }

    private fun legacyFolder(folder: String): File {
        @Suppress("DEPRECATION")
        val root = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        return File(File(root, "HotPic"), folder)
    }

    // ------------------------------------------------------------------ progress

    private fun noteBytes(delta: Long) {
        synchronized(lock) {
            savedBytes += delta
        }
    }

    private fun publishProgress(album: String, completed: Int, total: Int) {
        val progress = if (total > 0) (completed * 100) / total else 0
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, buildNotification(album, completed, total, progress))
    }

    private fun notifyFinished(album: String, saved: Int, failed: Int, folder: String) {
        val done = Intent(this, DownloadsActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pending = PendingIntent.getActivity(
            this,
            0,
            done,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val text = when {
            saved == 0 -> "Nothing was saved"
            failed == 0 -> "$saved file${if (saved == 1) "" else "s"} saved to $folder"
            else -> "$saved saved · $failed failed"
        }
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(album)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pending)
            .build()
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, notification)
        toast(text)
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
    }

    private fun cancel() {
        cancelled.set(true)
        synchronized(activeCalls) {
            for (call in activeCalls) call.cancel()
        }
        activeCalls.clear()
    }

    private val mainHandler by lazy { android.os.Handler(android.os.Looper.getMainLooper()) }

    /**
     * Toasts need a Looper. Download workers are plain threads, so hop to the main
     * thread; calling Toast.makeText off-main throws on Android 11+.
     */
    private fun toast(message: String) {
        mainHandler.post {
            try {
                android.widget.Toast.makeText(applicationContext, message, android.widget.Toast.LENGTH_SHORT).show()
            } catch (error: Throwable) {
                // A toast is a nicety, never a reason to crash.
            }
        }
    }

    private fun parse(json: String?): List<MediaItem> {
        if (json.isNullOrBlank()) return emptyList()
        return try {
            MediaItem.listFromJson(JSONArray(json)).filter { !it.isStreamManifest() }
        } catch (error: Exception) {
            emptyList()
        }
    }

    companion object {
        const val ACTION_START = "cc.hotpic.browser.action.START_DOWNLOAD"
        const val ACTION_CANCEL = "cc.hotpic.browser.action.CANCEL_DOWNLOAD"

        const val EXTRA_TITLE = "download_title"
        const val EXTRA_REFERER = "download_referer"
        const val EXTRA_ITEMS = "download_items"

        private const val CHANNEL_ID = "hotpic_downloads"
        private const val NOTIFICATION_ID = 4301
        private const val WORKERS = 3
        private const val COPY_BUFFER = 128 * 1024
    }
}
