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
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.channels.FileChannel
import java.util.Collections
import java.util.concurrent.Callable
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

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

    /** How many of this job's files came out of the offline library, not the network. */
    private val reusedFromPhone = AtomicInteger(0)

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
                if (intent.getBooleanExtra(EXTRA_ZIP, false)) {
                    startZip(title, referer, items)
                } else {
                    start(title, referer, items)
                }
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
        reusedFromPhone.set(0)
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
            notifyFinished(album, savedCount, failedCount, folderLabel, reusedFromPhone.get())
            stopSelf()
        }.start()
    }

    /**
     * One archive instead of a folder of files.
     *
     * Each file is fetched to a temporary file first and only then added to the ZIP, so
     * a broken connection cannot leave a corrupt entry inside an otherwise good archive.
     * Fetching runs several files at a time and the archive is written in order, so the
     * download is not slower for being a ZIP.
     */
    private fun startZip(album: String, referer: String, items: List<MediaItem>) {
        running.set(true)
        cancelled.set(false)
        savedBytes = 0
        totalBytes = 0
        reusedFromPhone.set(0)
        DownloadStore.begin(album, items)
        val base = sanitizeFileName(album).ifBlank { "HotPic album" }.take(60)
        val archive = uniqueArchiveName("$base.zip")

        Thread {
            val tempDir = File(cacheDir, "zip").apply { mkdirs() }
            var target: Uri? = null
            var saved = 0
            var failed = 0
            var fromPhone = 0
            try {
                val file = createTargetFor("application/zip", "", archive)
                target = file
                val zip = ZipOutputStream(BufferedOutputStream(openTarget(file), COPY_BUFFER))
                // Files are fetched in parallel and written in order: the archive stays
                // sequential (as ZIP requires), but the network is not idle between
                // entries, which is where a ZIP used to lose its speed.
                val pool = Executors.newFixedThreadPool(WORKERS)
                try {
                    val futures = items.mapIndexed { index, item ->
                        pool.submit(Callable {
                            zipPiece(index, item, tempDir, referer)
                        })
                    }
                    val used = HashSet<String>()
                    for ((position, future) in futures.withIndex()) {
                        if (cancelled.get()) {
                            futures.forEach { it.cancel(true) }
                            break
                        }
                        val item = items[position]
                        DownloadStore.activate(item.url)
                        val piece = try {
                            future.get()
                        } catch (error: Throwable) {
                            null
                        }
                        if (piece != null && piece.error == null && piece.temp.isFile && piece.temp.length() > 0) {
                            try {
                                zip.putNextEntry(ZipEntry(entryNameFor(piece.source, used, piece.name)))
                                piece.temp.inputStream().buffered(COPY_BUFFER).use { input ->
                                    input.copyTo(zip, COPY_BUFFER)
                                }
                                zip.closeEntry()
                                saved++
                                if (piece.fromPhone) fromPhone++
                                DownloadStore.done(item.url)
                            } catch (io: Exception) {
                                failed++
                                DownloadStore.failed(item.url, io.message ?: "Could not add to the ZIP")
                            }
                        } else {
                            failed++
                            DownloadStore.failed(item.url, piece?.error ?: "Download failed")
                        }
                        piece?.temp?.delete()
                        publishProgress(album, position + 1, items.size)
                    }
                } finally {
                    // Shut the pool down whichever way the loop left: an exception while
                    // writing an entry used to leave its workers running until the process
                    // died, and they hold the temp files open.
                    try {
                        pool.shutdownNow()
                    } catch (error: Exception) {
                        // Already down.
                    }
                    try {
                        zip.close()
                    } catch (error: Exception) {
                        // A close failure is reported through the saved count.
                    }
                }
                if (saved == 0 || cancelled.get()) {
                    discardTarget(target)
                } else if (!publishTarget(target)) {
                    // The archive exists only as a pending, invisible entry: the phone
                    // refused to file it. Saying "saved" here is the lie this whole path
                    // was fixed to stop telling.
                    discardTarget(target)
                    failed += saved
                    saved = 0
                }
            } catch (error: Throwable) {
                discardTarget(target)
                failed = items.size
            } finally {
                try {
                    tempDir.listFiles()?.forEach { it.delete() }
                } catch (error: Exception) {
                    // Cache folder: the system can always take it back.
                }
            }
            val where = "Download/HotPic/$archive"
            DownloadStore.finish(album, saved, failed, where)
            running.set(false)
            notifyFinished(album, saved, failed, where, fromPhone)
            stopSelf()
        }.start()
    }

    /** One file on its way into the archive. */
    private class ZipPiece(
        val source: MediaItem,
        val temp: File,
        val error: String?,
        /** Copied out of the offline library instead of the network. */
        val fromPhone: Boolean = false,
        /** The saved file's own name, which is a better entry name than a page slug. */
        val name: String? = null
    )

    /** Resolves and fetches one entry to a temporary file (runs on a pool thread). */
    private fun zipPiece(index: Int, item: MediaItem, tempDir: File, referer: String): ZipPiece {
        var source = item
        if (item.provisional && item.page != null) {
            val resolved = ItemResolver.resolve(item.page, referer)
            if (resolved != null) {
                source = item.copy(url = resolved.url, kind = resolved.kind, provisional = false)
            }
        }
        val temp = File(tempDir, "entry-$index.tmp")
        // An album kept for offline use already holds this file: copying it in is instant
        // and costs no data. Saving such an album as a ZIP used to fetch every byte again.
        val local = savedCopy(referer, source.url, item.url)
        if (local != null && copyInto(local, temp)) {
            return ZipPiece(source, temp, null, fromPhone = true, name = sanitizeFileName(local.name))
        }
        val attempts = LinkedHashSet<String>()
        attempts.add(source.url)
        Trust.originalVariant(source.url)?.let { attempts.add(it) }
        Trust.cdnVariant(source.url)?.let { attempts.add(it) }
        var error: String? = "Download failed"
        for (url in attempts) {
            if (cancelled.get()) break
            val attempt = fetchToTemp(source.copy(url = url), referer, temp)
            if (attempt == null) {
                error = null
                break
            }
            error = attempt
        }
        return ZipPiece(source, temp, error)
    }

    /** Streams one file into a temporary file; null on success, else the reason. */
    private fun fetchToTemp(source: MediaItem, referer: String, temp: File): String? {
        val call = client.newCall(
            Request.Builder()
                .url(source.url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Accept-Language", "en-US,en;q=0.9")
                .build()
        )
        var failure: String? = null
        try {
            val response = call.execute()
            response.use { res ->
                if (!res.isSuccessful) {
                    failure = "HTTP ${res.code}"
                    return@use
                }
                val body = res.body ?: run {
                    failure = "empty answer"
                    return@use
                }
                activeCalls.add(call)
                var written = 0L
                body.byteStream().use { input ->
                    temp.outputStream().buffered(COPY_BUFFER).use { output ->
                        val buffer = ByteArray(COPY_BUFFER)
                        while (true) {
                            if (cancelled.get()) throw IllegalStateException("cancelled")
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            written += read
                            noteBytes(read.toLong())
                        }
                    }
                }
                if (written == 0L) failure = "empty file"
            }
        } catch (error: Exception) {
            failure = error.message ?: "Download failed"
        } finally {
            activeCalls.remove(call)
        }
        if (failure != null) {
            try {
                temp.delete()
            } catch (error: Exception) {
                // Nothing to do.
            }
        }
        return failure
    }

    private fun entryNameFor(item: MediaItem, used: MutableSet<String>, preferred: String? = null): String {
        val raw = preferred?.takeIf { it.isNotBlank() }
            ?: Trust.parse(item.url)?.lastPathSegment
                ?.let { android.net.Uri.decode(it) }
                ?.let { sanitizeFileName(it) }
                ?.takeIf { it.isNotBlank() }
            ?: item.suggestedName(0)
        var name = raw
        var counter = 2
        val stem = raw.substringBeforeLast('.', raw)
        val extension = raw.substringAfterLast('.', "")
        while (!used.add(name)) {
            name = if (extension.isEmpty()) {
                "$stem (${counter++})"
            } else {
                "$stem (${counter++}).$extension"
            }
            if (counter > 500) break
        }
        return name
    }

    private fun uniqueArchiveName(name: String): String {
        var candidate = name
        var counter = 2
        val stem = name.substringBeforeLast('.', name)
        while (exists("", candidate)) {
            candidate = "$stem (${counter++}).zip"
            if (counter > 99) break
        }
        return candidate
    }

    /**
     * A copy of this file that is already on the phone.
     *
     * A bookmarked album is kept for offline use, so its pictures and clips are in the
     * app's own store — the same files the player streams when there is no signal. Saving
     * that album again ("Download this album", "Save as one ZIP") re-fetched every byte
     * over the network. Both addresses are tried because the offline index is keyed by
     * path (host-independent): the unresolved tile and the resolved file are the same file.
     */
    private fun localCopyFor(vararg urls: String?): File? {
        for (url in urls) {
            val file = Offline.localFor(url)
            if (file != null && file.isFile && file.length() > 0) return file
        }
        return null
    }

    /**
     * The saved copy of one item, falling back to the album's own files by name.
     *
     * The exact lookup is by path and covers every normal case; the by-name lookup inside
     * the same album covers the addresses that arrive in another spelling (a query string,
     * another CDN, an encoded name). Without it those files were fetched again even though
     * the album was on the phone.
     */
    private fun savedCopy(albumPage: String?, vararg urls: String?): File? {
        localCopyFor(*urls)?.let { return it }
        for (url in urls) {
            val file = Offline.localIn(albumPage, url)
            if (file != null) {
                CrashGuard.note("save-used-saved-copy-by-name")
                return file
            }
        }
        return null
    }

    /** Copies a saved file into a temporary file; false when that failed. */
    private fun copyInto(source: File, temp: File): Boolean = try {
        source.inputStream().buffered(COPY_BUFFER).use { input ->
            temp.outputStream().buffered(COPY_BUFFER).use { output -> input.copyTo(output, COPY_BUFFER) }
        }
        temp.length() > 0
    } catch (error: Exception) {
        try {
            temp.delete()
        } catch (ignored: Exception) {
            // Cache folder.
        }
        false
    }

    /**
     * Copies a saved file into the album's download folder.
     *
     * @return null on success, else the reason the copy was refused (the caller then falls
     *     back to the network, so a damaged offline copy still ends in a saved file).
     */
    private fun copyLocal(source: File, item: MediaItem, folder: String): String? {
        // The saved file knows its own name and extension; an item that only carries its
        // page address does not, and used to be written out without one.
        val name = uniqueCopyName(source, item, folder)
        var target: Uri? = null
        return try {
            val mime = MediaTypes.byExtension(name.substringAfterLast('.', "")) ?: item.mimeType()
            target = createTargetFor(mime, folder, name)
            openTarget(target).use { output ->
                source.inputStream().buffered(COPY_BUFFER).use { input ->
                    input.copyTo(output, COPY_BUFFER)
                }
            }
            if (item.kind == KIND_VIDEO && looksLikePicture(target)) {
                discardTarget(target)
                "the saved copy is a picture, not the video"
            } else if (!publishTarget(target)) {
                discardTarget(target)
                "the phone refused to file the download"
            } else {
                DownloadStore.done(item.url)
                null
            }
        } catch (error: Exception) {
            discardTarget(target)
            error.message ?: "Could not copy the saved file"
        }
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

        // Already on the phone (the album was bookmarked with offline copies): copy it into
        // the download folder rather than asking the network for the same bytes again.
        val local = savedCopy(referer, source.url, item.url)
        var lastError = "Download failed"
        if (local != null) {
            val copied = copyLocal(local, source, folder)
            if (copied == null) {
                reusedFromPhone.incrementAndGet()
                return true
            }
            lastError = copied
        }

        // The site lists media on its own host but serves it from a CDN (and the other
        // way round for older albums). If one host refuses, the same path on the other
        // is tried before giving up: a blocked CDN must not lose the file.
        val attempts = LinkedHashSet<String>()
        attempts.add(source.url)
        Trust.originalVariant(source.url)?.let { attempts.add(it) }
        Trust.cdnVariant(source.url)?.let { attempts.add(it) }

        for (url in attempts) {
            if (cancelled.get()) break
            val attempt = source.copy(url = url)
            val error = transferFast(item, attempt, folder, referer)
            if (error == null) return true
            lastError = error
        }
        DownloadStore.failed(item.url, lastError)
        return false
    }

    /**
     * Chooses how a file is fetched.
     *
     * A file big enough to matter is asked for in three ranges at once, which is where
     * the extra speed comes from on a fast link: one connection rarely fills the pipe.
     * Anything small, or a server that ignores `Range`, goes through the single stream.
     */
    private fun transferFast(item: MediaItem, source: MediaItem, folder: String, referer: String): String? {
        if (!Settings.parallelFetch) return transfer(item, source, folder, referer)
        val total = probeTotal(source, referer)
        if (total == null || total < SEGMENT_MIN_BYTES) return transfer(item, source, folder, referer)
        val name = uniqueName(source, folder)
        return transferSegments(item, source, folder, name, referer, total)
    }

    /** Total size from a one-byte range request; null when ranges are not offered. */
    private fun probeTotal(source: MediaItem, referer: String): Long? {
        val call = client.newCall(
            Request.Builder()
                .url(source.url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Range", "bytes=0-0")
                .build()
        )
        // Registered before the connect, not after the headers: a cancel pressed while
        // this request is still waiting for an answer has to find it in the set.
        activeCalls.add(call)
        return try {
            val response = call.execute()
            response.use { res ->
                if (res.code != 206) {
                    null
                } else {
                    val range = res.header("Content-Range")
                    if (range == null) null
                    else Regex("/\\s*(\\d+)\\s*$").find(range)?.groupValues?.getOrNull(1)?.toLongOrNull()
                }
            }
        } catch (error: Throwable) {
            null
        } finally {
            activeCalls.remove(call)
        }
    }

    /** Splits a file into at most [SEGMENTS] ranges, each at least 512 KB. */
    private fun segmentsOf(total: Long): List<Pair<Long, Long>> {
        val count = SEGMENTS.coerceAtMost(((total / (512 * 1024)) + 1).toInt()).coerceAtLeast(1)
        val size = total / count
        val out = ArrayList<Pair<Long, Long>>(count)
        for (index in 0 until count) {
            val start = index * size
            val end = if (index == count - 1) total - 1 else start + size - 1
            out.add(start to end)
        }
        return out
    }

    /** Three connections into one temporary file, then one local copy to the gallery. */
    private fun transferSegments(
        item: MediaItem,
        source: MediaItem,
        folder: String,
        name: String,
        referer: String,
        total: Long
    ): String? {
        val tempDir = File(cacheDir, "parts").apply { mkdirs() }
        val temp = File(tempDir, "part-${System.nanoTime()}.bin")
        val parts = segmentsOf(total)
        var failure: String? = null
        var target: Uri? = null
        var published = false
        try {
            RandomAccessFile(temp, "rw").use { file ->
                file.setLength(total)
                val channel = file.channel
                val errors = Collections.synchronizedList(ArrayList<String>())
                val pool = Executors.newFixedThreadPool(parts.size)
                val latch = CountDownLatch(parts.size)
                for ((start, end) in parts) {
                    pool.execute {
                        try {
                            fetchRange(source.url, referer, start, end, total, channel)
                        } catch (error: Throwable) {
                            errors.add(error.message ?: "range failed")
                        } finally {
                            latch.countDown()
                        }
                    }
                }
                latch.await()
                pool.shutdownNow()
                if (errors.isNotEmpty()) failure = errors.first()
            }
            if (failure != null) return failure
            // A video's bytes must be a video: an item page that answered with the poster
            // would otherwise be saved as a clip that plays as a still picture.
            if (item.kind == KIND_VIDEO && MediaSniff.isPicture(temp)) {
                return "the site sent a picture instead of the video"
            }
            target = createTarget(item, folder, name)
            var ok = false
            try {
                openTarget(target).use { output ->
                    temp.inputStream().buffered(COPY_BUFFER).use { input ->
                        input.copyTo(output, COPY_BUFFER)
                    }
                }
                ok = true
            } catch (error: Throwable) {
                failure = error.message ?: "could not save the joined file"
            }
            if (ok) {
                if (!publishTarget(target)) {
                    failure = "the phone refused to file the download"
                } else {
                    DownloadStore.done(item.url)
                    published = true
                    return null
                }
            }
            return failure ?: "could not save the joined file"
        } catch (error: Throwable) {
            return error.message ?: "parallel download failed"
        } finally {
            if (!published) discardTarget(target)
            try {
                temp.delete()
            } catch (error: Exception) {
                // Cache file: nothing to report.
            }
        }
    }

    /**
     * Verifies a `Content-Range: bytes start-end/total` answer against what was asked for.
     *
     * The end is allowed to be short only on the last range, which some servers clamp to
     * the real file size; anything else is a different file, not a shorter one.
     */
    private fun checkRange(header: String?, start: Long, end: Long, total: Long) {
        if (header.isNullOrBlank()) throw IllegalStateException("range not declared")
        val match = Regex("bytes\\s+(\\d+)-(\\d+)/(\\d+|\\*)").find(header)
            ?: throw IllegalStateException("range unreadable")
        val from = match.groupValues[1].toLongOrNull() ?: throw IllegalStateException("range start")
        val to = match.groupValues[2].toLongOrNull() ?: throw IllegalStateException("range end")
        val size = match.groupValues[3]
        if (from != start) throw IllegalStateException("range starts at $from, asked $start")
        if (size != "*" && size.toLongOrNull() != total) {
            throw IllegalStateException("file is $size bytes, expected $total")
        }
        if (to < start || to >= total) throw IllegalStateException("range end $to outside file")
        if (to != end && end != total - 1) {
            throw IllegalStateException("range ends at $to, asked $end")
        }
    }

    /** One range of one file, written at its own offset. */
    private fun fetchRange(
        url: String,
        referer: String,
        start: Long,
        end: Long,
        total: Long,
        channel: FileChannel
    ) {
        val call = client.newCall(
            Request.Builder()
                .url(url)
                .header("Referer", referer)
                .header("User-Agent", SiteEngine.USER_AGENT)
                .header("Accept", "*/*")
                .header("Range", "bytes=$start-$end")
                .build()
        )
        activeCalls.add(call)
        var position = start
        try {
            val response = call.execute()
            response.use { res ->
                if (res.code != 206) throw IllegalStateException("HTTP ${res.code}")
                // The answer must be the range that was asked for. A proxy that returns a
                // different span still produces a plausible-looking file — with bytes at
                // the wrong offsets — which is a corrupt download that passes every later
                // check, because its length is right.
                checkRange(res.header("Content-Range"), start, end, total)
                val body = res.body ?: throw IllegalStateException("empty answer")
                body.byteStream().use { input ->
                    val buffer = ByteArray(COPY_BUFFER)
                    while (true) {
                        if (cancelled.get()) throw IllegalStateException("cancelled")
                        val read = input.read(buffer)
                        if (read <= 0) break
                        var offset = 0
                        while (offset < read) {
                            val chunk = ByteBuffer.wrap(buffer, offset, read - offset)
                            val written = channel.write(chunk, position + offset)
                            if (written <= 0) throw IllegalStateException("write failed")
                            offset += written
                        }
                        position += read
                        noteBytes(read.toLong())
                    }
                }
            }
            if (position < end + 1) throw IllegalStateException("short range")
        } finally {
            activeCalls.remove(call)
        }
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
        // Before execute(), so a cancel during connect or while waiting for headers has
        // something to interrupt. The range path always did this; this one did not.
        activeCalls.add(call)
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
                output = openTarget(target)
                var written = 0L
                body.byteStream().use { input ->
                    val buffer = ByteArray(COPY_BUFFER)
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
            if (failure == null && item.kind == KIND_VIDEO && looksLikePicture(target)) {
                failure = "the site sent a picture instead of the video"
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
                if (!publishTarget(target)) {
                    ok = false
                    failure = "the phone refused to file the download"
                } else {
                    DownloadStore.done(item.url)
                }
            }
            if (!ok) discardTarget(target)
        }
        return if (ok) null else failure
    }

    /** Reads the first bytes of a just-written file, to catch a picture saved as video. */
    private fun looksLikePicture(target: Uri?): Boolean {
        if (target == null) return false
        return try {
            val head = ByteArray(16)
            val read = contentResolver.openInputStream(target)?.use { it.read(head) } ?: return false
            MediaSniff.isPictureBytes(head, read)
        } catch (error: Throwable) {
            false
        }
    }

    /** A name for a copy: the saved file's own name, made unique in the folder. */
    private fun uniqueCopyName(source: File, item: MediaItem, folder: String): String {
        val raw = sanitizeFileName(source.name).takeIf { it.isNotBlank() } ?: item.suggestedName(0)
        val base = if (raw.contains('.')) raw else "$raw.${item.extension()}"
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
            // MediaStore stores the folder with or without its trailing slash depending
            // on the Android version, so both spellings are asked.
            val relative = relativePath(folder)
            for (spelling in linkedSetOf(relative, relative.trimEnd('/'))) {
                contentResolver.query(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    arrayOf(name, spelling),
                    null
                )?.use { cursor ->
                    if (cursor.count > 0) return true
                }
            }
            return false
        }
        return legacyFolder(folder).let { File(it, name).exists() }
    }

    private fun relativePath(folder: String): String =
        if (folder.isBlank()) "Download/HotPic/" else "Download/HotPic/$folder/"

    private fun createTarget(item: MediaItem, folder: String, name: String): Uri =
        createTargetFor(item.mimeType(), folder, name)

    private fun createTargetFor(mime: String, folder: String, name: String): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, name)
                put(MediaStore.MediaColumns.MIME_TYPE, mime)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relativePath(folder).trimEnd('/'))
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

    /**
     * Makes the finished file visible to the rest of the phone.
     *
     * @return false when the phone refused. A MediaStore entry left pending is invisible in
     *     every gallery and file manager while the app counts the file as saved - the download
     *     said "done" and there was nothing to open.
     */
    private fun publishTarget(uri: Uri?): Boolean {
        if (uri == null) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            return try {
                // update() answers 0 when nothing matched, which is a failure as well.
                contentResolver.update(uri, values, null, null) > 0
            } catch (error: Exception) {
                CrashGuard.note("download-publish-failed")
                false
            }
        }
        if (uri.scheme == "file") {
            val path = uri.path ?: return false
            MediaScannerConnection.scanFile(this, arrayOf(path), null, null)
            return true
        }
        return true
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

    private fun notifyFinished(album: String, saved: Int, failed: Int, folder: String, fromPhone: Int = 0) {
        val done = Intent(this, DownloadsActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val pending = PendingIntent.getActivity(
            this,
            0,
            done,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val reuse = if (fromPhone > 0) " · $fromPhone already on this phone" else ""
        val text = when {
            saved == 0 -> "Nothing was saved"
            failed == 0 -> "$saved file${if (saved == 1) "" else "s"} saved to $folder$reuse"
            else -> "$saved saved · $failed failed$reuse"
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
        const val EXTRA_ZIP = "download_zip"

        private const val CHANNEL_ID = "hotpic_downloads"
        private const val NOTIFICATION_ID = 4301
        private const val WORKERS = 4
        /** Ranges per file when the server offers them. */
        private const val SEGMENTS = 3
        private const val SEGMENT_MIN_BYTES = 1_500_000L
        private const val COPY_BUFFER = 128 * 1024
    }
}
