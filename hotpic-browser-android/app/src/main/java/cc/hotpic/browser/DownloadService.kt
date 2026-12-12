package cc.hotpic.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONArray
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.io.RandomAccessFile
import java.util.Locale
import java.util.concurrent.Callable
import java.util.concurrent.CompletionService
import java.util.concurrent.ExecutorCompletionService
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.zip.CRC32
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * Foreground downloader.
 *
 * - Downloads the whole selection over at most six connections.
 * - Videos are split into validated 4 MiB HTTP ranges (with a streamed fallback).
 * - Everything is streamed to cache files, then written to the user-picked
 *   document as a store-only ZIP (album) or a single file.
 */
class DownloadService : Service() {

    private val running = AtomicBoolean(false)
    private val cancelled = AtomicBoolean(false)
    private val networkSlots = Semaphore(MAX_CONNECTIONS)
    private val lastUiUpdate = AtomicLong(0)

    @Volatile private var notificationTitle = "HotPic download"
    @Volatile private var lastNotificationTime = 0L

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(25, TimeUnit.SECONDS)
            .readTimeout(90, TimeUnit.SECONDS)
            .writeTimeout(90, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == ACTION_CANCEL) {
            cancelled.set(true)
            if (!running.get()) {
                // Started through startForegroundService: satisfy the contract first.
                startAsForeground(buildNotification("Cancelled", ongoing = false))
                stopSelf(startId)
            } else {
                publish("Cancelling\u2026", final = true)
            }
            return START_NOT_STICKY
        }
        if (action != ACTION_START) {
            startAsForeground(buildNotification("Idle", ongoing = false))
            stopSelf(startId)
            return START_NOT_STICKY
        }
        if (!running.compareAndSet(false, true)) {
            startAsForeground(buildNotification("A download is already running", ongoing = false))
            stopSelf(startId)
            return START_NOT_STICKY
        }

        cancelled.set(false)
        notificationTitle = intent.getStringExtra(EXTRA_TITLE)
            ?.takeIf { it.isNotBlank() }
            ?: "HotPic download"
        startAsForeground(buildNotification("Preparing files", ongoing = true))

        val output = intent.getStringExtra(EXTRA_OUTPUT_URI)
        val referer = intent.getStringExtra(EXTRA_REFERER)?.takeIf { Trust.isSiteUrl(it) } ?: Trust.HOME_URL
        val itemsJson = intent.getStringExtra(EXTRA_ITEMS_JSON)
        val zip = intent.getBooleanExtra(EXTRA_ZIP, true)

        Thread({
            try {
                if (output.isNullOrBlank()) throw IOException("No save location was chosen")
                val jobs = parseJobs(itemsJson)
                if (jobs.isEmpty()) throw IOException("No downloadable files in this selection")
                process(Uri.parse(output), referer, jobs, zip)
            } catch (error: Exception) {
                val message = "Download failed \u00b7 ${error.message ?: error.javaClass.simpleName}"
                publish(message, final = true)
                updateNotification(message, ongoing = false)
            } finally {
                running.set(false)
                cancelled.set(false)
                stopForeground(STOP_FOREGROUND_DETACH)
                stopSelf(startId)
            }
        }, "hotpic-download").start()

        return START_NOT_STICKY
    }

    private fun parseJobs(json: String?): List<Job> {
        val jobs = ArrayList<Job>()
        if (json.isNullOrBlank()) return jobs
        val array = try {
            JSONArray(json)
        } catch (error: Exception) {
            return jobs
        }
        var index = 0
        while (index < array.length() && jobs.size < 2000) {
            val row = array.optJSONObject(index)
            index++
            if (row == null) continue
            val url = row.optString("url").trim()
            if (url.isEmpty() || !Trust.isMediaUrl(url)) continue
            val kind = if (row.optString("kind") == KIND_VIDEO) KIND_VIDEO else KIND_IMAGE
            val fallbackName = if (kind == KIND_VIDEO) "video_$index.mp4" else "photo_$index.jpg"
            val name = sanitizeFileName(row.optString("name")).ifBlank { fallbackName }
            jobs.add(Job(url, kind, name))
        }
        return jobs
    }

    private fun process(output: Uri, referer: String, jobs: List<Job>, zip: Boolean) {
        val downloadable = ArrayList<Job>()
        var manifestSkipped = 0
        for (job in jobs) {
            if (isStreamManifest(job.url)) {
                manifestSkipped++
            } else {
                downloadable.add(job)
            }
        }
        if (downloadable.isEmpty()) {
            throw IOException("This selection only contains streaming manifests")
        }
        if (manifestSkipped > 0) {
            publish("Skipping $manifestSkipped streaming-only item(s)")
        }

        val tempDir = File(cacheDir, "hotpic-${System.currentTimeMillis()}")
        if (!tempDir.exists() && !tempDir.mkdirs()) {
            throw IOException("Could not create a temporary folder")
        }
        val pool: ExecutorService = Executors.newFixedThreadPool(MAX_CONNECTIONS)
        val segmentPool: ExecutorService = Executors.newFixedThreadPool(MAX_CONNECTIONS)
        val completion: CompletionService<Downloaded> = ExecutorCompletionService(pool)
        val completed = AtomicInteger(0)
        val lastMessage = AtomicLong(0)
        val results = arrayOfNulls<Downloaded>(downloadable.size)
        val failures = ArrayList<String>()

        try {
            downloadable.forEachIndexed { index, job ->
                completion.submit(Callable {
                    val target = File(tempDir, "item-$index.part")
                    try {
                        downloadOne(job, target, referer, segmentPool) { loaded, total ->
                            val now = System.currentTimeMillis()
                            if (now - lastMessage.get() >= 700) {
                                lastMessage.set(now)
                                val ofTotal = if (total > 0) "/${formatBytes(total)}" else ""
                                publish(
                                    "${completed.get()}/${downloadable.size} processed \u00b7 " +
                                        "#${index + 1} ${formatBytes(loaded)}$ofTotal"
                                )
                            }
                        }
                        Downloaded(index, job, target)
                    } catch (error: Exception) {
                        target.delete()
                        throw JobFailure(index, job.name, error)
                    }
                })
            }

            for (unused in downloadable.indices) {
                if (cancelled.get()) {
                    failures.add("cancelled")
                    break
                }
                try {
                    val result = completion.take().get()
                    results[result.index] = result
                    val count = completed.incrementAndGet()
                    publish("$count/${downloadable.size} processed")
                } catch (error: Exception) {
                    val cause = error.cause ?: error
                    completed.incrementAndGet()
                    if (cause is JobFailure) {
                        failures.add("${cause.fileName}: ${cause.cause?.message ?: "failed"}")
                    } else {
                        failures.add(cause.message ?: "failed")
                    }
                    publish("${completed.get()}/${downloadable.size} processed \u00b7 ${failures.size} failed")
                }
            }

            val ready = results.filterNotNull()
            if (ready.isEmpty()) {
                throw IOException(failures.firstOrNull() ?: "No files could be downloaded")
            }
            if (cancelled.get()) throw IOException("Download cancelled")

            if (zip) {
                publish("Writing ZIP \u00b7 ${ready.size} files")
                writeZip(output, ready.sortedBy { it.index })
                ready.forEach { it.file.delete() }
                val note = if (manifestSkipped > 0) " \u00b7 $manifestSkipped streams skipped" else ""
                val failureNote = if (failures.isNotEmpty()) " \u00b7 ${failures.size} failed" else ""
                val message = "ZIP ready \u00b7 ${ready.size}/${jobs.size} files$failureNote$note"
                publish(message, final = true)
                updateNotification(message, ongoing = false)
            } else {
                val single = ready.first()
                publish("Saving ${single.job.name}")
                copyToDocument(output, single.file)
                single.file.delete()
                val message = "Saved \u00b7 ${single.job.name}"
                publish(message, final = true)
                updateNotification(message, ongoing = false)
            }
        } finally {
            pool.shutdownNow()
            segmentPool.shutdownNow()
            tempDir.deleteRecursively()
        }
    }

    private fun downloadOne(
        job: Job,
        target: File,
        referer: String,
        segmentPool: ExecutorService,
        progress: (Long, Long) -> Unit
    ) {
        try {
            attempt(job.url, job, target, referer, segmentPool, progress)
        } catch (error: Exception) {
            // HotPic often exposes /uploads/ on both the site host and the CDN.
            val alternative = Trust.cdnVariant(job.url)
            if (alternative == null || alternative == job.url) throw error
            target.delete()
            attempt(alternative, job, target, referer, segmentPool, progress)
        }
    }

    private fun attempt(
        url: String,
        job: Job,
        target: File,
        referer: String,
        segmentPool: ExecutorService,
        progress: (Long, Long) -> Unit
    ) {
        val total = if (job.kind == KIND_VIDEO) probeRangeSize(url, referer) else null
        if (total != null && total > 0) {
            try {
                downloadByRanges(url, target, referer, total, segmentPool, progress)
                return
            } catch (error: Exception) {
                target.delete()
            }
        }
        downloadFull(url, target, referer, progress)
    }

    private fun probeRangeSize(url: String, referer: String): Long? {
        val request = request(url, referer).header("Range", "bytes=0-0").build()
        return try {
            withResponse(request) { response ->
                if (response.code != 206) return@withResponse null
                val header = response.header("Content-Range") ?: return@withResponse null
                val match = Regex("bytes\\s+0-0/(\\d+)", RegexOption.IGNORE_CASE).find(header)
                    ?: return@withResponse null
                match.groupValues[1].toLongOrNull()
            }
        } catch (error: Exception) {
            null
        }
    }

    private fun downloadByRanges(
        url: String,
        target: File,
        referer: String,
        total: Long,
        segmentPool: ExecutorService,
        progress: (Long, Long) -> Unit
    ) {
        RandomAccessFile(target, "rw").use { random ->
            random.setLength(total)
            val channel = random.channel
            val chunk = RANGE_CHUNK_BYTES
            val count = ((total + chunk - 1) / chunk).toInt().coerceAtLeast(1)
            val transferred = AtomicLong(0)
            val futures = (0 until count).map { part ->
                val start = part.toLong() * chunk
                val end = minOf(total - 1, start + chunk - 1)
                segmentPool.submit(Callable {
                    downloadRange(url, referer, start, end, total, channel, transferred, progress)
                })
            }
            try {
                futures.forEach { it.get() }
            } catch (error: Exception) {
                futures.forEach { it.cancel(true) }
                throw IOException("A video range failed: ${error.cause?.message ?: error.message}", error)
            }
            if (target.length() != total) throw IOException("Video size did not match the server")
        }
    }

    private fun downloadRange(
        url: String,
        referer: String,
        start: Long,
        end: Long,
        total: Long,
        channel: java.nio.channels.FileChannel,
        transferred: AtomicLong,
        progress: (Long, Long) -> Unit
    ) {
        var lastError: Exception? = null
        repeat(MAX_ATTEMPTS) { attemptIndex ->
            var thisAttempt = 0L
            try {
                val request = request(url, referer)
                    .header("Range", "bytes=$start-$end")
                    .header("Accept-Encoding", "identity")
                    .build()
                withResponse(request) { response ->
                    if (response.code != 206) {
                        throw IOException("Server returned HTTP ${response.code} for a byte range")
                    }
                    val expected = "bytes $start-$end/$total"
                    if (!expected.equals(response.header("Content-Range"), ignoreCase = true)) {
                        throw IOException("Server returned an unexpected Content-Range")
                    }
                    val body = response.body ?: throw IOException("Empty range response")
                    body.byteStream().use { input ->
                        val buffer = ByteArray(COPY_BUFFER_BYTES)
                        var position = start
                        while (true) {
                            if (Thread.currentThread().isInterrupted || cancelled.get()) {
                                throw IOException("Download cancelled")
                            }
                            val read = input.read(buffer)
                            if (read < 0) break
                            val byteBuffer = java.nio.ByteBuffer.wrap(buffer, 0, read)
                            while (byteBuffer.hasRemaining()) {
                                position += channel.write(byteBuffer, position)
                            }
                            thisAttempt += read
                            transferred.addAndGet(read.toLong())
                            progress(transferred.get(), total)
                        }
                    }
                    if (thisAttempt != end - start + 1) throw IOException("Range length mismatch")
                }
                return
            } catch (error: Exception) {
                transferred.addAndGet(-thisAttempt)
                lastError = error
                if (attemptIndex + 1 < MAX_ATTEMPTS) Thread.sleep(250L * (attemptIndex + 1))
            }
        }
        throw IOException(lastError?.message ?: "Range download failed", lastError)
    }

    private fun downloadFull(url: String, target: File, referer: String, progress: (Long, Long) -> Unit) {
        var lastError: Exception? = null
        repeat(MAX_ATTEMPTS) { attemptIndex ->
            target.delete()
            try {
                val request = request(url, referer).build()
                withResponse(request) { response ->
                    if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
                    val body = response.body ?: throw IOException("Empty response")
                    val total = body.contentLength()
                    var loaded = 0L
                    BufferedInputStream(body.byteStream()).use { input ->
                        FileOutputStream(target).use { output ->
                            val buffer = ByteArray(COPY_BUFFER_BYTES)
                            while (true) {
                                if (Thread.currentThread().isInterrupted || cancelled.get()) {
                                    throw IOException("Download cancelled")
                                }
                                val read = input.read(buffer)
                                if (read < 0) break
                                output.write(buffer, 0, read)
                                loaded += read
                                progress(loaded, total)
                            }
                            output.fd.sync()
                        }
                    }
                    if (target.length() <= 0L) throw IOException("Downloaded file was empty")
                }
                return
            } catch (error: Exception) {
                target.delete()
                lastError = error
                if (attemptIndex + 1 < MAX_ATTEMPTS) Thread.sleep(400L * (attemptIndex + 1))
            }
        }
        throw IOException(lastError?.message ?: "Download failed", lastError)
    }

    private fun request(url: String, referer: String): Request.Builder {
        if (!Trust.isMediaUrl(url)) throw IOException("Blocked an unsupported media host")
        return Request.Builder()
            .url(url)
            .header("Referer", referer)
            .header("Accept", "*/*")
            .header("Accept-Encoding", "identity")
            .header("User-Agent", HotPicApp.userAgentOf(this))
    }

    private fun <T> withResponse(request: Request, body: (Response) -> T): T {
        var acquired = false
        try {
            networkSlots.acquire()
            acquired = true
            client.newCall(request).execute().use { response ->
                val finalHost = response.request.url.host.lowercase(Locale.US)
                if (!Trust.isMediaHost(finalHost)) {
                    throw IOException("Media redirected to an unsupported host")
                }
                return body(response)
            }
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
            throw IOException("Download cancelled", error)
        } finally {
            if (acquired) networkSlots.release()
        }
    }

    private fun writeZip(output: Uri, results: List<Downloaded>) {
        val raw = contentResolver.openOutputStream(output, "w")
            ?: throw IOException("Could not open the chosen save location")
        BufferedOutputStream(raw, COPY_BUFFER_BYTES).use { buffered ->
            ZipOutputStream(buffered).use { zip ->
                val used = HashSet<String>()
                for (result in results) {
                    val name = uniqueName(result.job.name, used)
                    val size = result.file.length()
                    val crc = CRC32()
                    FileInputStream(result.file).use { input ->
                        val buffer = ByteArray(COPY_BUFFER_BYTES)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            crc.update(buffer, 0, read)
                        }
                    }
                    val entry = ZipEntry(name).apply {
                        method = ZipEntry.STORED
                        this.size = size
                        compressedSize = size
                        this.crc = crc.value
                        time = System.currentTimeMillis()
                    }
                    zip.putNextEntry(entry)
                    FileInputStream(result.file).use { input ->
                        val buffer = ByteArray(COPY_BUFFER_BYTES)
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            zip.write(buffer, 0, read)
                        }
                    }
                    zip.closeEntry()
                }
                zip.finish()
            }
        }
    }

    private fun copyToDocument(output: Uri, file: File) {
        val raw = contentResolver.openOutputStream(output, "w")
            ?: throw IOException("Could not open the chosen save location")
        BufferedOutputStream(raw, COPY_BUFFER_BYTES).use { buffered ->
            FileInputStream(file).use { input ->
                val buffer = ByteArray(COPY_BUFFER_BYTES)
                while (true) {
                    val read = input.read(buffer)
                    if (read < 0) break
                    buffered.write(buffer, 0, read)
                }
            }
            buffered.flush()
        }
    }

    private fun uniqueName(original: String, used: MutableSet<String>): String {
        val dot = original.lastIndexOf('.')
        val base = if (dot > 0) original.substring(0, dot) else original
        val ext = if (dot > 0) original.substring(dot) else ""
        var candidate = original
        var suffix = 2
        while (!used.add(candidate.lowercase(Locale.US))) {
            candidate = "${base}_$suffix$ext"
            suffix++
        }
        return candidate
    }

    private fun isStreamManifest(url: String): Boolean {
        val path = Trust.parse(url)?.path?.lowercase(Locale.US) ?: return false
        return path.endsWith(".m3u8") || path.endsWith(".mpd")
    }

    private fun formatBytes(value: Long): String {
        if (value < 1_000L) return "$value B"
        if (value < 1_000_000L) return "${value / 1000} kB"
        if (value < 1_000_000_000L) {
            return String.format(Locale.US, "%.1f MB", value / 1_000_000.0)
        }
        return String.format(Locale.US, "%.2f GB", value / 1_000_000_000.0)
    }

    private fun publish(message: String, final: Boolean = false) {
        val now = System.currentTimeMillis()
        if (final || now - lastUiUpdate.get() > 500) {
            lastUiUpdate.set(now)
            sendBroadcast(
                Intent(ACTION_PROGRESS)
                    .setPackage(packageName)
                    .putExtra(EXTRA_MESSAGE, message)
            )
            updateNotification(message, ongoing = !final)
        }
    }

    private fun startAsForeground(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ServiceCompat.startForeground(
                this,
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Downloads",
                NotificationManager.IMPORTANCE_LOW
            )
            channel.description = "Album and file download progress"
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String, ongoing: Boolean): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancel = PendingIntent.getService(
            this,
            1,
            Intent(this, DownloadService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(notificationTitle)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setOnlyAlertOnce(true)
            .setOngoing(ongoing)
            .setAutoCancel(!ongoing)
            .setPriority(NotificationCompat.PRIORITY_LOW)
        if (ongoing) {
            builder.addAction(android.R.drawable.ic_delete, "Cancel", cancel)
        }
        return builder.build()
    }

    private fun updateNotification(text: String, ongoing: Boolean) {
        val now = System.currentTimeMillis()
        if (ongoing && now - lastNotificationTime < 700L) return
        lastNotificationTime = now
        try {
            getSystemService(NotificationManager::class.java)
                .notify(NOTIFICATION_ID, buildNotification(text, ongoing))
        } catch (error: Exception) {
            // Notifications can be disabled; progress is also broadcast.
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private data class Job(val url: String, val kind: String, val name: String)

    private data class Downloaded(val index: Int, val job: Job, val file: File)

    private class JobFailure(val index: Int, val fileName: String, cause: Throwable) : Exception(cause)

    companion object {
        const val ACTION_START = "cc.hotpic.browser.action.START_DOWNLOAD"
        const val ACTION_CANCEL = "cc.hotpic.browser.action.CANCEL_DOWNLOAD"
        const val ACTION_PROGRESS = "cc.hotpic.browser.action.DOWNLOAD_PROGRESS"

        const val EXTRA_OUTPUT_URI = "output_uri"
        const val EXTRA_REFERER = "referer"
        const val EXTRA_TITLE = "title"
        const val EXTRA_ITEMS_JSON = "items_json"
        const val EXTRA_ZIP = "zip"
        const val EXTRA_MESSAGE = "message"

        private const val CHANNEL_ID = "hotpic_downloads"
        private const val NOTIFICATION_ID = 5801
        private const val MAX_CONNECTIONS = 6
        private const val MAX_ATTEMPTS = 3
        private const val RANGE_CHUNK_BYTES = 4L * 1024 * 1024
        private const val COPY_BUFFER_BYTES = 128 * 1024
    }
}
