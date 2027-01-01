package cc.hotpic.browser

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import android.widget.ImageView
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Last few image results, so a screen that shows nothing can explain itself.
 * A blocked host, a 404 and a broken file all look the same on screen.
 */
object ImageLog {

    private const val MAX = 24

    /**
     * One formatter per thread.
     *
     * This is called for every thumbnail the grid asks for - a new `SimpleDateFormat` per
     * picture was an allocation (and a locale lookup) per tile while scrolling.
     */
    private val stampFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("HH:mm:ss", Locale.US)
    }
    private val entries = Collections.synchronizedList(ArrayList<String>())
    private val counts = Collections.synchronizedMap(HashMap<String, Int>())

    fun ok(url: String, detail: String) = record("ok $detail", url)

    fun fail(url: String, detail: String) = record("fail $detail", url)

    fun skip(reason: String) = record("skip: $reason", "")

    private fun record(tag: String, url: String) {
        val host = if (url.isBlank()) "-" else Trust.hostOf(url) ?: "?"
        val key = "$host $tag"
        counts[key] = (counts[key] ?: 0) + 1
        if (entries.size >= MAX) entries.removeAt(0)
        val stamp = stampFormat.get()?.format(Date()) ?: ""
        entries.add("$stamp $tag ${shorten(url)}")
    }

    fun summary(): String {
        val lines = StringBuilder()
        val totals = synchronized(counts) { counts.entries.sortedByDescending { it.value } }
        if (totals.isEmpty()) {
            lines.append("no image requests recorded\n")
        } else {
            for (entry in totals.take(10)) lines.append(entry.key).append(": ").append(entry.value).append('\n')
        }
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isNotEmpty()) {
            lines.append("recent:\n")
            for (line in recent.takeLast(10)) lines.append("  ").append(line).append('\n')
        }
        return lines.toString()
    }

    private fun shorten(url: String): String {
        if (url.isBlank()) return ""
        val clean = url.substringAfter("://", url)
        return if (clean.length <= 90) clean else clean.take(60) + "…" + clean.takeLast(24)
    }
}

/**
 * Thumbnail loader.
 *
 * Deliberately a plain HTTP GET plus BitmapFactory rather than an image library:
 * the app has to be able to report the exact status, content type and byte count of
 * every thumbnail it asks for, because "no pictures" on a page that loads in 300 ms
 * meant something the library was hiding.
 */
object Thumbs {

    // Decoders scale with the phone, not with an assumption: twelve threads on a 4-core
    // device contend for the same cores and hold twelve encoded responses at once.
    private val decoder = Executors.newFixedThreadPool(
        Runtime.getRuntime().availableProcessors().coerceIn(3, 8)
    )

    /**
     * Prefetching gets one thread of its own.
     *
     * It used to share [decoder] with the visible grid, and the repository prefetches forty
     * covers on every list it installs. On a four-core phone that queued every visible
     * cover behind forty network round trips — which is what "switching tabs is laggy"
     * measured: the tab had switched, and the tiles were still grey seconds later. One
     * thread for the work nobody is looking at leaves the pool for the work on screen.
     */
    private val prefetcher = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    /**
     * A fifth of the heap this process can actually get, between 24 and 48 MB.
     *
     * The first version asked ActivityManager for `largeMemoryClass` — the size the heap
     * *would* have if the manifest asked for `largeHeap`, which it does not. On a phone
     * whose large class is 512 MB that promised a 96 MB cache out of a heap of about half
     * that, and the process was killed while the grid was still filling. `maxMemory()` is
     * the number the runtime will really let this process have.
     */
    private val cacheLimitBytes: Int by lazy {
        val heap = try {
            Runtime.getRuntime().maxMemory()
        } catch (error: Throwable) {
            128L * 1024 * 1024
        }
        (heap / 5).coerceIn(24L * 1024 * 1024, 48L * 1024 * 1024).toInt()
    }

    private val cache = object : LruCache<String, Bitmap>(cacheLimitBytes) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    /**
     * Keys that will never work: a 404, an HTML answer, a file that is not a picture.
     * Asking again cannot change those, so they are not retried.
     */
    private val permanent = Collections.synchronizedSet(HashSet<String>())

    /** How many times a key has been attempted, so a stall gets one more chance. */
    private val attempts = Collections.synchronizedMap(HashMap<String, Int>())

    /** Prefetches already running, so a repeated request is not queued twice. */
    private val prefetching = Collections.synchronizedSet(HashSet<String>())
    private const val MAX_ATTEMPTS = 2

    /** Prefetch jobs queued or running, so a burst cannot grow without bound. */
    private val prefetchQueued = java.util.concurrent.atomic.AtomicInteger()

    fun load(
        view: ImageView,
        primary: String?,
        alternate: String?,
        referer: String,
        sizePx: Int = 0,
        /** A clip whose poster is missing: draw a frame of it instead. */
        frameFrom: String? = null,
        // Last, so a trailing lambda still means "here is the bitmap".
        onBitmap: ((Bitmap?) -> Unit)? = null
    ) {
        val candidates = ArrayList<String>(4)
        if (!primary.isNullOrBlank()) candidates.addAll(variants(primary))
        if (!alternate.isNullOrBlank()) {
            for (candidate in variants(alternate)) if (candidate !in candidates) candidates.add(candidate)
        }
        // Last chance before a cell is called blank: the site's own thumbnail for the
        // file, derived from its name (`/uploads/a/b/x.jpg` → `/thumb/x.webp`). Cheap,
        // small, and often the only address that answers.
        for (candidate in candidates.toList()) {
            Trust.thumbVariant(candidate)?.let { if (it !in candidates) candidates.add(it) }
        }
        if (candidates.isEmpty()) {
            // A tile with no address yet is normal while an album's pages are read.
            if (onBitmap != null) ImageLog.skip("no url")
            onBitmap?.invoke(null)
            return
        }
        val key = candidates.joinToString("|") + "@" + sizePx
        if (onBitmap == null && view.tag == key) return

        cache.get(key)?.let { cached ->
            // Came from memory: no ramp, because there is nothing to hide. The fade exists
            // to cover a decode; running it on a cache hit made every tab switch look like
            // it was loading something it already had.
            show(view, cached, fade = false)
            onBitmap?.invoke(cached)
            return
        }
        view.tag = key
        view.setImageResource(R.drawable.bg_photo_placeholder)

        decoder.execute {
            var bitmap: Bitmap? = null
            for (candidate in candidates) {
                bitmap = fetch(candidate, referer, sizePx)
                if (bitmap != null) break
            }
            if (bitmap == null && frameFrom != null && sizePx > 0) {
                bitmap = frame(frameFrom, referer, sizePx)
                if (bitmap != null) ImageLog.ok(frameFrom, "frame ${bitmap.width}x${bitmap.height}")
            }
            val result = bitmap
            main.post {
                if (result != null) {
                    cache.put(key, result)
                    if (onBitmap != null) {
                        onBitmap.invoke(result)
                    } else if (view.tag == key) {
                        show(view, result)
                    }
                    return@post
                }
                // Nothing arrived. A stalled, dropped or rate-limited request is worth one
                // more try; a 404 or an HTML answer is not. Leaving the tile latched with
                // a failed key is exactly what "scroll down and the files stop loading"
                // looked like: the tile can never ask again.
                if (onBitmap == null && view.tag == key) view.tag = null
                val hopeless = candidates.isNotEmpty() && candidates.all { permanent.contains(it) }
                val tries = (attempts[key] ?: 0) + 1
                if (attempts.size > 4000) attempts.clear()
                if (permanent.size > 6000) permanent.clear()
                attempts[key] = tries
                if (tries == MAX_ATTEMPTS && Trust.liveCdnHost() == null) {
                    // Every candidate failed and the CDN name is still the built-in guess:
                    // ask which numbered CDN answers, for the next attempt and the next
                    // screen. It runs in the background; nothing waits for it.
                    Trust.refreshCdnHost()
                }
                if (!hopeless && tries < MAX_ATTEMPTS) {
                    main.postDelayed({
                        val stillWanted = onBitmap != null || view.tag == null || view.tag == key
                        if (stillWanted) load(view, primary, alternate, referer, sizePx, frameFrom, onBitmap)
                    }, 1400L * tries)
                } else {
                    onBitmap?.invoke(null)
                }
            }
        }
    }

    /**
     * Puts a picture on screen without a flash.
     *
     * The decoder is asynchronous, so a recycled view would otherwise jump from the
     * placeholder straight to a full image. A short alpha ramp hides that jump; it is
     * cancelled the moment the view is rebound, so fast scrolling never shows stale art.
     */
    private fun show(view: ImageView, bitmap: Bitmap, fade: Boolean = true) {
        view.animate().cancel()
        if (!fade) {
            view.alpha = 1f
            view.setImageBitmap(bitmap)
            return
        }
        view.alpha = 0.55f
        view.setImageBitmap(bitmap)
        view.animate().alpha(1f).setDuration(130L).start()
    }

    /** Drops the in-memory bitmaps so a cleared disk cache is really cleared. */
    fun forget() {
        cache.evictAll()
        permanent.clear()
        attempts.clear()
    }

    /** Warm the cache for a page the user is about to swipe to. */
    fun prefetch(url: String, referer: String) {
        // Nothing to warm from the network when the album is already here.
        if (Offline.isLocal(url)) return
        val key = variants(url).joinToString("|") + "@0"
        if (cache.get(key) != null) return
        // The album screen calls this again on every merge; without this set the same
        // picture was queued once per merge, so the pool spent its time re-fetching.
        if (!prefetching.add(key)) return
        // A burst larger than this is not a prefetch, it is a queue of work nobody asked
        // for: drop it rather than let it grow behind the user's own scrolling.
        if (prefetchQueued.get() > 48) {
            prefetching.remove(key)
            return
        }
        prefetchQueued.incrementAndGet()
        prefetcher.execute {
            try {
                for (candidate in variants(url)) {
                    val bitmap = fetch(candidate, referer, 0) ?: continue
                    cache.put(key, bitmap)
                    return@execute
                }
            } finally {
                prefetchQueued.decrementAndGet()
                prefetching.remove(key)
            }
        }
    }

    /**
     * The address as given first, then the same path on the other host.
     *
     * The order matters: `hotpic.cc/uploads/...` answers with an HTML page of its own
     * (which is not a picture) on some networks, so asking the CDN copy first saves a
     * wasted round trip; on others the CDN name does not resolve at all and the site-host
     * copy, which redirects back to the CDN, is the one that works.
     */
    private fun variants(url: String): List<String> {
        val out = ArrayList<String>(2)
        // The CDN that is live today comes first: the site host answers /uploads/ with an
        // HTML page, and the retired CDN names do not resolve at all.
        val cdn = Trust.cdnVariant(url) ?: Trust.repairCdn(url)
        if (cdn != null && cdn != url) out.add(cdn)
        if (!out.contains(url)) out.add(url)
        Trust.originalVariant(url)?.let { if (!out.contains(it)) out.add(it) }
        return out
    }

    /** A picture that is already on this phone, read where it lives instead of by URL. */
    private fun local(address: String, sizePx: Int): Bitmap? {
        return try {
            val bytes = if (address.startsWith("file://")) {
                java.io.File(java.net.URI(address)).readBytes()
            } else {
                HotPicApp.instance?.contentResolver
                    ?.openInputStream(android.net.Uri.parse(address))
                    ?.use { it.readBytes() }
            }
            bytes?.let { decode(it, sizePx) }
        } catch (error: Throwable) {
            CrashGuard.note("local-image-read-failed")
            null
        }
    }

    /**
     * Reads a response into memory, but never more than [limit] bytes.
     *
     * Returns null when the answer is larger than a picture of this size could possibly be,
     * instead of trying anyway.
     */
    private fun readCapped(body: okhttp3.ResponseBody, limit: Int): ByteArray? {
        val declared = body.contentLength()
        if (declared > limit) return null
        val out = java.io.ByteArrayOutputStream(if (declared > 0) declared.toInt() else 64 * 1024)
        val buffer = ByteArray(16 * 1024)
        body.byteStream().use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                if (out.size() + read > limit) return null
                out.write(buffer, 0, read)
            }
        }
        return out.toByteArray()
    }

    /** A thumbnail this large is not a thumbnail. */
    private const val MAX_THUMB_BYTES = 8 * 1024 * 1024

    private fun fetch(rawUrl: String, referer: String, sizePx: Int): Bitmap? {
        // A file the app already filed on the phone: the folder browser opens these, so
        // the reader has to be able to draw them. Reading happens on the decoder thread,
        // which is what makes taking the whole file into memory here acceptable.
        if (rawUrl.startsWith("content://") || rawUrl.startsWith("file://")) {
            return local(rawUrl, sizePx)
        }
        // Any address still carrying a retired CDN name is moved to the live one first.
        val url = Trust.repairCdn(rawUrl) ?: rawUrl
        // A favourited album is on the phone: read that copy, never the network. This is
        // checked before the media-host rule, because a tile whose page has not been read
        // is addressed by its *page* ("/i/<id>"), which is not a media address at all —
        // and offline that tile still has a picture saved for it.
        Offline.localFor(url)?.let { file ->
            try {
                decode(file.readBytes(), sizePx)?.let { return it }
            } catch (error: Throwable) {
                CrashGuard.note("offline-read-failed")
            }
        }
        // A tile whose page has not been read yet is addressed by its *page*
        // (`/i/<id>`): that is not a file, and asking for it only ever answers HTML.
        // It is not a permanent failure either - the address changes as soon as the page
        // is read - so it is skipped without latching anything.
        if (Trust.isItemUrl(url)) {
            ImageLog.skip("item page, not a file")
            return null
        }
        if (!Trust.isMediaUrl(url)) {
            // Keep the host in the log: "which host was refused" is the one fact that
            // explains a whole grid of blank tiles.
            ImageLog.fail(url, "host not allowed")
            permanent.add(rawUrl)
            return null
        }
        val diskKey = "thumb:$url"
        DiskCache.readBytes(diskKey)?.let { bytes ->
            val cached = decode(bytes, sizePx)
            if (cached != null) return cached
        }
        // Three different requests before a tile is called blank: as-is, once more in
        // case the connection dropped, then without a Referer (some CDNs refuse a foreign
        // one). A real 404 is taken at face value — that answer will not change.
        var response: okhttp3.Response? = null
        var lastError: Throwable? = null
        val referers = arrayOf<String?>(referer, referer, null)
        for (attempt in referers.indices) {
            try {
                response = Http.imageClient
                    .newCall(Http.imageRequest(url, referers[attempt]))
                    .execute()
                val code = response.code
                if (code in 200..299 || code == 404) break
                response.close()
                response = null
                if (code == 403 || code == 401) lastError = java.io.IOException("HTTP $code")
            } catch (error: Throwable) {
                lastError = error
                response = null
            }
            if (attempt < referers.size - 1) {
                try {
                    Thread.sleep(220)
                } catch (ignored: InterruptedException) {
                    Thread.currentThread().interrupt()
                }
            }
        }
        if (response == null) {
            ImageLog.fail(url, lastError?.javaClass?.simpleName ?: "no answer")
            return null
        }
        response.use { res ->
            if (!res.isSuccessful) {
                ImageLog.fail(url, "HTTP ${res.code}")
                if (res.code == 404 || res.code == 410) permanent.add(rawUrl)
                return null
            }
            val type = res.header("Content-Type").orEmpty()
            val body = res.body ?: return null
            // A thumbnail that answers with 30 MB is not a thumbnail: it is a mislabelled
            // file, a CDN error page, or something worse. `body.bytes()` allocated whatever
            // arrived, and twelve of those at once is an OOM on a phone that was fine.
            val bytes = try {
                readCapped(body, MAX_THUMB_BYTES)
            } catch (error: Throwable) {
                ImageLog.fail(url, "read ${error.javaClass.simpleName}")
                return null
            }
            if (bytes == null) {
                ImageLog.fail(url, "over ${MAX_THUMB_BYTES / (1024 * 1024)} MB")
                // Not permanent: the same address may answer properly another time.
                return null
            }
            if (bytes.isEmpty()) {
                ImageLog.fail(url, "empty body")
                return null
            }
            // A block page arrives as HTML with a 200 status.
            if (!type.startsWith("image/") && type.isNotEmpty() && !type.contains("octet")) {
                ImageLog.fail(url, "${type.take(24)} ${bytes.size}b")
                permanent.add(rawUrl)
                return null
            }
            val bitmap = decode(bytes, sizePx)
            if (bitmap != null) DiskCache.writeBytes(diskKey, bytes)
            if (bitmap == null) {
                ImageLog.fail(url, "decode ${bytes.size}b ${type.take(16)}")
                permanent.add(rawUrl)
            } else {
                ImageLog.ok(url, "${bitmap.width}x${bitmap.height} ${bytes.size / 1024}kb")
            }
            return bitmap
        }
    }

    /**
     * A frame of a video, for grids whose poster is missing or broken.
     *
     * `MediaMetadataRetriever` takes headers, which this site requires: without the referer
     * the media host refuses the request, and the cell would stay blank forever. One frame
     * per address is enough — the result is cached like any other picture.
     */
    private fun frame(url: String, referer: String, sizePx: Int): Bitmap? {
        val key = "frame:$url@" + sizePx
        cache.get(key)?.let { return it }
        val local = Offline.localFor(url)
        val source = local?.absolutePath ?: (Trust.repairCdn(url) ?: url)
        if (local == null && !Trust.isMediaUrl(source)) return null
        val retriever = android.media.MediaMetadataRetriever()
        return try {
            if (local != null) {
                retriever.setDataSource(source)
            } else {
                val headers = HashMap<String, String>(2)
                headers["Referer"] = referer
                headers["User-Agent"] = SiteEngine.USER_AGENT
                retriever.setDataSource(source, headers)
            }
            val raw = retriever.getFrameAtTime(1_000_000L, android.media.MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
                ?: return null
            val width = if (raw.width > 0) raw.width else 1
            val target = if (sizePx > 0) sizePx else 512
            val height = (raw.height.toFloat() * target / width).toInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(raw, target, height, true)
            if (scaled !== raw) raw.recycle()
            cache.put(key, scaled)
            scaled
        } catch (error: Throwable) {
            ImageLog.fail(url, "frame ${error.javaClass.simpleName}")
            null
        } finally {
            try {
                retriever.release()
            } catch (error: Throwable) {
                // Nothing to report.
            }
        }
    }

    private fun decode(bytes: ByteArray, sizePx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            // Never decode a full camera-sized image for a screen that cannot show it.
            // Both axes count: a 400 × 6000 strip is small in width and enormous decoded,
            // which is why a width-only rule decoded it whole.
            val target = if (sizePx > 0) sizePx else 2048
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            var sample = 1
            while (longest / (sample * 2) >= target) sample *= 2
            val options = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        } catch (error: Throwable) {
            null
        }
    }
}
