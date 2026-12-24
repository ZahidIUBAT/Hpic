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
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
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

    // More decoders and a larger bitmap cache: the phone has the memory, and a grid
    // that waits for six threads is a grid that feels slow while scrolling.
    private val decoder = Executors.newFixedThreadPool(12)
    private val main = Handler(Looper.getMainLooper())
    private val cache = object : LruCache<String, Bitmap>(96 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    fun load(
        view: ImageView,
        primary: String?,
        alternate: String?,
        referer: String,
        sizePx: Int = 0,
        onBitmap: ((Bitmap?) -> Unit)? = null
    ) {
        val candidates = ArrayList<String>(2)
        if (!primary.isNullOrBlank()) candidates.addAll(variants(primary))
        if (!alternate.isNullOrBlank()) {
            for (candidate in variants(alternate)) if (candidate !in candidates) candidates.add(candidate)
        }
        if (candidates.isEmpty()) {
            ImageLog.skip("no url")
            onBitmap?.invoke(null)
            return
        }
        val key = candidates.joinToString("|") + "@" + sizePx
        if (onBitmap == null && view.tag == key) return

        cache.get(key)?.let { cached ->
            show(view, cached)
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
            val result = bitmap
            main.post {
                if (result != null) cache.put(key, result)
                if (onBitmap != null) {
                    onBitmap.invoke(result)
                } else if (view.tag == key && result != null) {
                    show(view, result)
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
    private fun show(view: ImageView, bitmap: Bitmap) {
        view.animate().cancel()
        view.alpha = 0.55f
        view.setImageBitmap(bitmap)
        view.animate().alpha(1f).setDuration(130L).start()
    }

    /** Drops the in-memory bitmaps so a cleared disk cache is really cleared. */
    fun forget() {
        cache.evictAll()
    }

    /** Warm the cache for a page the user is about to swipe to. */
    fun prefetch(url: String, referer: String) {
        // Nothing to warm from the network when the album is already here.
        if (Offline.isLocal(url)) return
        val key = variants(url).joinToString("|") + "@0"
        if (cache.get(key) != null) return
        decoder.execute {
            for (candidate in variants(url)) {
                val bitmap = fetch(candidate, referer, 0) ?: continue
                cache.put(key, bitmap)
                return@execute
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

    private fun fetch(rawUrl: String, referer: String, sizePx: Int): Bitmap? {
        // Any address still carrying a retired CDN name is moved to the live one first.
        val url = Trust.repairCdn(rawUrl) ?: rawUrl
        if (!Trust.isMediaUrl(url)) {
            // Keep the host in the log: "which host was refused" is the one fact that
            // explains a whole grid of blank tiles.
            ImageLog.fail(url, "host not allowed")
            return null
        }
        // A favourited album is on the phone: read that copy, never the network.
        Offline.localFor(url)?.let { file ->
            try {
                decode(file.readBytes(), sizePx)?.let { return it }
            } catch (error: Throwable) {
                CrashGuard.note("offline-read-failed")
            }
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
                return null
            }
            val type = res.header("Content-Type").orEmpty()
            val body = res.body ?: return null
            val bytes = try {
                body.bytes()
            } catch (error: Throwable) {
                ImageLog.fail(url, "read ${error.javaClass.simpleName}")
                return null
            }
            if (bytes.isEmpty()) {
                ImageLog.fail(url, "empty body")
                return null
            }
            // A block page arrives as HTML with a 200 status.
            if (!type.startsWith("image/") && type.isNotEmpty() && !type.contains("octet")) {
                ImageLog.fail(url, "${type.take(24)} ${bytes.size}b")
                return null
            }
            val bitmap = decode(bytes, sizePx)
            if (bitmap != null) DiskCache.writeBytes(diskKey, bytes)
            if (bitmap == null) {
                ImageLog.fail(url, "decode ${bytes.size}b ${type.take(16)}")
            } else {
                ImageLog.ok(url, "${bitmap.width}x${bitmap.height} ${bytes.size / 1024}kb")
            }
            return bitmap
        }
    }

    private fun decode(bytes: ByteArray, sizePx: Int): Bitmap? {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            // Never decode a full camera-sized image for a screen that cannot show it.
            val target = if (sizePx > 0) sizePx else 2048
            while (bounds.outWidth / (sample * 2) >= target) sample *= 2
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
