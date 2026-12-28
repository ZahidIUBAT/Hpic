package cc.hotpic.browser

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import okhttp3.Request
import java.io.BufferedOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingDeque
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

/**
 * Saves favourited albums into the app's private storage.
 *
 * Deliberately *not* [DownloadService]: nothing here touches MediaStore, the gallery or
 * `Download/`. The pictures and clips end up in `filesDir/offline/<album>/`, which is
 * unreadable to other apps, invisible to the gallery and survives "clear cache" — the
 * point is to have the album with you, not to export it.
 *
 * Work is queued by album address, three files at a time, and a file already on the phone
 * is skipped, so re-favouriting (or a restart) continues instead of starting again.
 */
class OfflineService : Service() {

    private val cancelled = java.util.concurrent.atomic.AtomicBoolean(false)
    private val running = java.util.concurrent.atomic.AtomicBoolean(false)
    private val active = java.util.Collections.synchronizedSet(HashSet<okhttp3.Call>())

    override fun onCreate() {
        super.onCreate()
        CrashGuard.note("offline-service")
        ensureChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_CANCEL -> {
                cancelled.set(true)
                for (call in active.toList()) {
                    try {
                        call.cancel()
                    } catch (error: Throwable) {
                        // Already finished.
                    }
                }
                notifyText("Offline saving stopped")
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                val url = intent.getStringExtra(EXTRA_URL)
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "HotPic album"
                val favourite = intent.getBooleanExtra(EXTRA_FAVOURITE, false)
                if (url.isNullOrBlank() || !Trust.isSiteUrl(url)) {
                    // A malformed intent is not a reason to stop: other albums may be
                    // queued behind it, and stopping here left them queued forever.
                    CrashGuard.note("offline-bad-intent")
                } else {
                    enqueue(url, title, favourite)
                }
            }
        }
        startForegroundNotice()
        if (!running.get()) startWorker()
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        // The process may keep running long after this service does. Anything left in the
        // queue is work nobody will do, and an album left in `known` can never be
        // requested again - so both are emptied here.
        alive = false
        running.set(false)
        known.clear()
        queue.clear()
        super.onDestroy()
    }

    private fun startWorker() {
        running.set(true)
        alive = true
        cancelled.set(false)
        Thread {
            try {
                while (!cancelled.get()) {
                    val job = queue.pollFirst() ?: break
                    // The album was bookmarked when this was queued and is not now: the
                    // user asked for it to be dropped, so it is dropped before any bytes
                    // are spent on it.
                    if (job.favourite && !Bookmarks.has(job.url)) {
                        CrashGuard.note("offline-job-unfavourited")
                        finished(job.url)
                        notifyText("${job.title} is no longer saved")
                        continue
                    }
                    save(job.url, job.title)
                }
            } catch (error: Throwable) {
                CrashGuard.report(this, error)
            } finally {
                running.set(false)
                if (!cancelled.get() && queue.isNotEmpty()) {
                    // A job arrived while this one was finishing; keep the service up.
                    startWorker()
                } else {
                    alive = false
                    ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_DETACH)
                    stopSelf()
                }
            }
        }.start()
    }

    // ------------------------------------------------------------------ saving

    private fun save(albumUrl: String, title: String) {
        val dir = Offline.begin(albumUrl, title, albumUrl)
        if (dir == null) {
            finished(albumUrl)
            notifyText("Could not save $title: no storage")
            return
        }
        notifyProgress("Saving $title", 0, 0, 0)

        val collected = collectMedia(albumUrl)
        val media = collected.entries
        if (media.isEmpty()) {
            // Nothing came back. Only drop the entry when there was nothing saved in the
            // first place — a repair pass that ran without a network must not delete an
            // album the user has already got, files and all.
            if (!Offline.isSaved(albumUrl)) {
                Offline.remove(albumUrl)
                notifyText("Nothing to save in $title")
            } else {
                notifyText("$title kept as it was")
            }
            finished(albumUrl)
            return
        }

        val total = media.size
        val done = AtomicInteger(0)
        /** Files that ended up on disk and in the index — what "complete" must count. */
        val kept = AtomicInteger(0)
        val bytes = AtomicLong(0)
        val latch = CountDownLatch(total)
        val workers = Executors.newFixedThreadPool(WORKERS)
        // A clear-all while this album is being saved invalidates everything below it.
        val epoch = Offline.epoch()

        for ((index, entry) in media.withIndex()) {
            workers.execute {
                try {
                    if (cancelled.get()) return@execute
                    val item = entry.media
                    val name = "%03d.%s".format(index, item.extension())
                    val target = File(dir, name)
                    val size = if (target.isFile && target.length() > 0) {
                        target.length()
                    } else {
                        fetch(item.url, albumUrl, target)
                    }
                    // A video's bytes must be a video. Some item pages answer with the
                    // clip's poster, and saving that produced a "video" that plays as a
                    // still picture with a 0:00 duration. Drop it and let the album be
                    // marked incomplete so the real file is fetched next time.
                    // Only a *confident* picture is refused: an unfamiliar container must
                    // still be kept, or a working clip would be re-fetched forever.
                    val keep = size > 0 && (item.kind != KIND_VIDEO || !MediaSniff.isPicture(target))
                    if (size > 0 && !keep) {
                        target.delete()
                        CrashGuard.note("offline-poster-for-video")
                    }
                    if (keep && (cancelled.get() || Offline.epoch() != epoch)) {
                        // The library was cleared while this file was in flight. Dropping
                        // the file is the whole point: a worker that writes after a
                        // clear-all is how saved albums came back from the dead.
                        target.delete()
                        CrashGuard.note("offline-cleared-mid-save")
                        return@execute
                    }
                    if (keep) {
                        // The cover as well: without it a saved album's grid needs the
                        // network for every tile, which is the one thing "offline" is not.
                        val coverName = "cover-%03d.webp".format(index)
                        val cover = File(dir, coverName)
                        val coverSize = if (cover.isFile && cover.length() > 0) {
                            cover.length()
                        } else {
                            val poster = entry.poster
                            if (poster.isNullOrBlank()) 0L else fetch(poster, albumUrl, cover)
                        }
                        Offline.add(
                            albumUrl,
                            OfflineFile(
                                url = item.url,
                                name = name,
                                bytes = size,
                                kind = item.kind,
                                page = entry.page,
                                poster = entry.poster,
                                title = entry.title,
                                cover = if (coverSize > 0) coverName else null
                            )
                        )
                        bytes.addAndGet(size + coverSize)
                        kept.incrementAndGet()
                    }
                } catch (error: Throwable) {
                    CrashGuard.note("offline-file-failed")
                } finally {
                    val count = done.incrementAndGet()
                    if (count % 3 == 0 || count == total) {
                        notifyProgress(
                            "Saving $title",
                            count,
                            total,
                            (count * 100) / total.coerceAtLeast(1)
                        )
                    }
                    latch.countDown()
                }
            }
        }
        try {
            latch.await()
        } catch (error: Throwable) {
            CrashGuard.note("offline-wait-failed")
        }
        workers.shutdown()

        // The index is written in batches while files land; make sure the last batch is on
        // disk before the entry is marked finished.
        Offline.flush()
        if (Offline.epoch() != epoch) {
            // Cleared while we were saving: do not re-add the album to the empty library.
            CrashGuard.note("offline-cleared-before-finish")
            finished(albumUrl)
            return
        }
        // Every file, not every attempt: a refused fetch still counts down the latch, and
        // counting attempts is how an album with a missing file came to say "Offline".
        val complete = !cancelled.get() && kept.get() == total
        if (complete && collected.complete) {
            // A full re-read: drop whatever the album no longer has, so a sync really
            // updates the copy instead of only ever adding to it.
            val names = media.mapIndexed { index, entry ->
                "%03d.%s".format(index, entry.media.extension())
            }.toSet()
            Offline.reconcile(albumUrl, names)
        }
        Offline.finish(albumUrl, complete)
        val saved = Offline.get(albumUrl)
        val size = saved?.bytes ?: bytes.get()
        val files = saved?.items?.size ?: done.get()
        if (complete) {
            notifyText("$title saved offline · $files files · ${Settings.formatBytes(size)}")
        } else {
            notifyText("$title partly saved · $files files")
        }
        // Let the same album be requested again after a partial run or a new page.
        finished(albumUrl)
    }

    /** What a page turned out to contain, and whether that is the whole album. */
    private class Collected(val entries: List<Entry>, val complete: Boolean)

    /** One thing to save: the file, the page it belongs to, and its cover. */
    private class Entry(
        val media: MediaItem,
        val page: String?,
        val poster: String?,
        val title: String?
    )

    /**
     * Every real file on the album page — and, when the page is only an index of
     * sub-albums, the files the first few of those carry.
     *
     * The album's own gallery record lists the files in order while the grid lists the
     * pages, so the two are paired here: that pairing is what later lets the app answer
     * "this `/i/<id>` tile is this file on the phone".
     */
    private fun collectMedia(albumUrl: String): Collected {
        val fetched = try {
            AlbumFetcher.fetch(albumUrl, Trust.HOME_URL)
        } catch (error: Throwable) {
            null
        } ?: return Collected(emptyList(), false)
        val out = LinkedHashMap<String, Entry>()
        addEntries(out, fetched)
        var complete = true
        if (out.isEmpty() && fetched.links.isNotEmpty()) {
            if (fetched.links.size > MAX_CHILD_ALBUMS) complete = false
            var read = 0
            for (link in fetched.links.take(MAX_CHILD_ALBUMS)) {
                if (cancelled.get()) {
                    complete = false
                    break
                }
                val child = try {
                    AlbumFetcher.fetch(link.page, albumUrl)
                } catch (error: Throwable) {
                    null
                }
                if (child == null) {
                    complete = false
                    continue
                }
                read++
                addEntries(out, child)
            }
            if (read == 0) complete = false
        }
        return Collected(out.values.toList(), complete)
    }

    private fun addEntries(out: MutableMap<String, Entry>, fetched: AlbumFetcher.Fetched) {
        val files = fetched.media
        val links = fetched.links
        if (links.isNotEmpty() && files.isNotEmpty()) {
            // The grid lists item *pages* and the structured data lists *files*. They come
            // from different extractors, so pairing them by position attached one album's
            // file to another tile's page the moment the two orders disagreed. The file name
            // is the one identifier both sides carry (the site's thumbnail is derived from
            // it), so that is what pairs them; position is only trusted when the two lists
            // are exactly the same length, which is the old behaviour as a last resort.
            val byName = HashMap<String, MediaItem>(files.size * 2)
            for (file in files) {
                val name = nameOf(file.url) ?: continue
                if (!byName.containsKey(name)) byName[name] = file
            }
            val sameLength = files.size == links.size
            for ((index, link) in links.withIndex()) {
                val matched = nameOf(link.thumb)?.let { byName[it] }
                val file = matched ?: if (sameLength) files.getOrNull(index) else null
                if (file == null) continue
                if (file.isStreamManifest()) continue
                val media = if (file.kind == link.kind) file else MediaItem(url = file.url, kind = link.kind)
                out[Offline.key(media.url)] = Entry(media, link.page, link.thumb, link.title)
            }
        }
        for (item in files) {
            if (item.isStreamManifest()) continue
            val key = Offline.key(item.url)
            if (out.containsKey(key)) continue
            out[key] = Entry(item, item.page, item.poster, item.title)
        }
    }

    /** The name a file and its thumbnail share, without folder or extension. */
    private fun nameOf(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val segment = Trust.parse(url)?.lastPathSegment ?: return null
        val decoded = android.net.Uri.decode(segment)
        val stem = decoded.substringBeforeLast('.', decoded).lowercase()
        return stem.takeIf { it.isNotBlank() }
    }

    /** @return bytes written, or 0 when the answer was not a file. */
    private fun fetch(url: String, referer: String, target: File): Long {
        if (!Trust.isSiteUrl(url) && !Trust.isMediaUrl(url)) return 0
        target.parentFile?.mkdirs()
        val request = Request.Builder()
            .url(url)
            .header("Referer", if (Trust.isSiteUrl(referer)) referer else Trust.HOME_URL)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", "*/*")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        val call = Http.downloadClient.newCall(request)
        active.add(call)
        try {
            call.execute().use { response ->
                if (!response.isSuccessful) return 0
                val type = response.header("Content-Type")?.lowercase() ?: ""
                // The site answers a missing file with a page, not an error: never keep that.
                if (type.contains("text/html")) return 0
                val body = response.body ?: return 0
                val length = body.contentLength()
                if (length == 0L) return 0
                val part = File(target.parentFile, target.name + ".part")
                val written = body.byteStream().use { input ->
                    BufferedOutputStream(FileOutputStream(part)).use { output ->
                        input.copyTo(output, 128 * 1024)
                        output.flush()
                    }
                    part.length()
                }
                if (written <= 0) {
                    part.delete()
                    return 0
                }
                if (target.isFile) target.delete()
                return if (part.renameTo(target)) written else 0
            }
        } catch (error: Throwable) {
            CrashGuard.note("offline-http-failed")
            return 0
        } finally {
            active.remove(call)
        }
    }

    // ------------------------------------------------------------------ notice

    private fun startForegroundNotice() {
        ServiceCompat.startForeground(
            this,
            NOTIFICATION_ID,
            build("Saving for offline", "Starting…", 0, 0, 0),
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
        val channel = NotificationChannel(CHANNEL_ID, "Offline albums", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Albums kept on the phone for watching without a connection"
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    private fun notifyProgress(title: String, done: Int, total: Int, progress: Int) {
        try {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            manager.notify(
                NOTIFICATION_ID,
                build(title, if (total > 0) "$done of $total files" else "Reading album…", done, total, progress)
            )
        } catch (error: Throwable) {
            CrashGuard.note("offline-notify-failed")
        }
    }

    private fun notifyText(text: String) {
        try {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            val done = NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .setContentTitle(text)
                .setAutoCancel(true)
                .setSilent(true)
                .build()
            manager.notify(NOTIFICATION_ID + 1, done)
        } catch (error: Throwable) {
            CrashGuard.note("offline-notify-failed")
        }
    }

    private fun build(title: String, text: String, done: Int, total: Int, progress: Int): Notification {
        val open = PendingIntent.getActivity(
            this,
            0,
            Intent(this, DownloadsActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val cancel = PendingIntent.getService(
            this,
            1,
            Intent(this, OfflineService::class.java).setAction(ACTION_CANCEL),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(title)
            .setContentText(text)
            .setProgress(100, progress, progress <= 0)
            .setOngoing(true)
            .setSilent(true)
            .setContentIntent(open)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancel)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "offline"
        private const val NOTIFICATION_ID = 4207
        private const val WORKERS = 3

        /** A page that is only an index of sub-albums: how many children to read. */
        private const val MAX_CHILD_ALBUMS = 12

        const val ACTION_START = "cc.hotpic.browser.OFFLINE_START"
        const val ACTION_CANCEL = "cc.hotpic.browser.OFFLINE_CANCEL"
        const val EXTRA_URL = "album_url"
        const val EXTRA_TITLE = "album_title"
        const val EXTRA_FAVOURITE = "album_favourite"

        private val queue = LinkedBlockingDeque<Job>()
        private val known = java.util.Collections.synchronizedSet(HashSet<String>())

        @Volatile
        private var alive = false

        fun isRunning(): Boolean = alive

        fun isQueued(albumUrl: String): Boolean = known.contains(albumUrl)

        /**
         * Queues an album and makes sure the service is up. Safe to call repeatedly.
         *
         * @param favourite true when the job exists because the album is bookmarked, which
         *     is what lets the worker drop the job if the bookmark goes away before it
         *     starts.
         */
        fun request(context: Context, albumUrl: String, title: String, favourite: Boolean = false) {
            // An album saved before this build can carry an http address; it is upgraded
            // rather than dropped, because the album is the same album.
            val albumUrl = Trust.secure(albumUrl) ?: albumUrl
            if (!Trust.isSiteUrl(albumUrl)) return
            // De-duplicate only while a worker is actually running. The old check trusted
            // `known` on its own, so one cancelled or killed run left every album it had
            // touched marked "queued" for the life of the process - starring an album
            // then did nothing at all, which is what "auto save doesn't work" looked like.
            if (alive && known.contains(albumUrl)) return
            known.add(albumUrl)
            queue.addLast(Job(albumUrl, title.ifBlank { "HotPic album" }, favourite))
            try {
                val intent = Intent(context, OfflineService::class.java)
                    .setAction(ACTION_START)
                    .putExtra(EXTRA_URL, albumUrl)
                    .putExtra(EXTRA_TITLE, title)
                    .putExtra(EXTRA_FAVOURITE, favourite)
                ContextCompat.startForegroundService(context, intent)
            } catch (error: Throwable) {
                known.remove(albumUrl)
                CrashGuard.note("offline-start-failed")
            }
        }

        /** Called by the service once a job is finished or given up on. */
        fun finished(albumUrl: String) {
            known.remove(albumUrl)
        }

        /** One album waiting to be saved. */
        class Job(val url: String, val title: String, val favourite: Boolean)

        /**
         * Stops whatever is running, for a clear-all.
         *
         * The worker is told to stop before the library is emptied, so it cannot write a
         * file or an index entry back into a library the user has just cleared.
         */
        fun stop(context: Context?) {
            if (context == null) return
            try {
                val intent = Intent(context, OfflineService::class.java).setAction(ACTION_CANCEL)
                context.startService(intent)
            } catch (error: Throwable) {
                CrashGuard.note("offline-stop-failed")
            }
        }
    }

    private fun enqueue(url: String, title: String, favourite: Boolean) {
        // onStartCommand carries the job itself; the queue is filled by request().
        if (known.add(url)) queue.addLast(Job(url, title.ifBlank { "HotPic album" }, favourite))
        alive = true
    }
}
