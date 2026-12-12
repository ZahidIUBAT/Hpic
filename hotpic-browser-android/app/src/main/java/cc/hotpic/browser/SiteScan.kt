package cc.hotpic.browser

import android.content.Context
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URI
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Best effort "full resolution" resolver.
 *
 * Album grids often show a resized copy while the item page links the original.
 * This fetches those item pages (HotPic hosts only), finds the biggest looking
 * media URL and swaps it into the item. Failures are ignored: the original URL
 * stays usable.
 */
object SiteScan {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val absolutePattern = Regex(
        "(?:https?:)?//[^\\s\"'<>()\\\\]+?\\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8)(?:\\?[^\\s\"'<>()\\\\]*)?",
        RegexOption.IGNORE_CASE
    )
    private val relativePattern = Regex(
        "[\"'](/[^\"'<>\\s]+?\\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8)(?:\\?[^\"'<>\\s]*)?)[\"']",
        RegexOption.IGNORE_CASE
    )
    private val thumbHint = Regex("(?:thumb|small|tiny|preview|lowres|avatar|icon|logo)", RegexOption.IGNORE_CASE)

    fun resolve(
        context: Context,
        items: List<MediaItem>,
        onProgress: (Int, Int) -> Unit,
        onDone: (List<MediaItem>, Int) -> Unit
    ) {
        val targets = items.indices.filter { index -> !items[index].page.isNullOrBlank() }.take(150)
        if (targets.isEmpty()) {
            onDone(items, 0)
            return
        }
        val userAgent = HotPicApp.userAgentOf(context)
        val updated = ArrayList(items)
        Thread({
            var improved = 0
            var done = 0
            for (index in targets) {
                val item = items[index]
                val page = item.page ?: continue
                if (!Trust.isSiteUrl(page)) continue
                done++
                onProgress(done, targets.size)
                val better = try {
                    findBestMedia(page, item.isVideo, userAgent)
                } catch (error: Exception) {
                    null
                }
                if (better != null && better != item.url) {
                    updated[index] = item.copy(url = better)
                    improved++
                }
            }
            onDone(updated, improved)
        }, "hotpic-hd-scan").start()
    }

    private fun findBestMedia(pageUrl: String, wantVideo: Boolean, userAgent: String): String? {
        val request = Request.Builder()
            .url(pageUrl)
            .header("User-Agent", userAgent)
            .header("Referer", Trust.HOME_URL)
            .header("Accept", "text/html,application/xhtml+xml")
            .build()
        val html = client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            val body = response.body ?: return null
            body.string()
        }
        if (html.length > 3_000_000) return null

        val candidates = LinkedHashSet<String>()
        collect(html, absolutePattern, pageUrl, candidates)
        collect(html, relativePattern, pageUrl, candidates)

        var fallback: String? = null
        for (candidate in candidates) {
            if (candidate.length > 2048) continue
            val kind = detectMediaKind(candidate) ?: continue
            if (wantVideo != (kind == KIND_VIDEO)) continue
            val path = Trust.parse(candidate)?.path.orEmpty()
            if (thumbHint.containsMatchIn(path)) {
                if (fallback == null && wantVideo) fallback = candidate
                continue
            }
            return candidate
        }
        return fallback
    }

    private fun collect(html: String, pattern: Regex, pageUrl: String, out: MutableSet<String>) {
        var count = 0
        for (match in pattern.findAll(html)) {
            if (count++ > 400) return
            val raw = match.groupValues.lastOrNull()?.replace("&amp;", "&") ?: continue
            val absolute = try {
                URI(pageUrl).resolve(raw.trim()).toString()
            } catch (error: Exception) {
                continue
            }
            if (!Trust.isMediaUrl(absolute)) continue
            out.add(absolute)
        }
    }

    fun describeScan(improved: Int, total: Int): String {
        return if (improved > 0) {
            String.format(Locale.US, "Resolved %d of %d files to full resolution", improved, total)
        } else {
            "No larger copies advertised on the item pages"
        }
    }
}
