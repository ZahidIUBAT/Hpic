package cc.hotpic.browser

import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Reads one HotPic item page and returns the real file behind it.
 *
 * Album grids only carry thumbnails: every entry links to `/i/<id>` (picture) or
 * `/v/<id>` (video), and the file itself lives on that page —
 * `#download-button[data-media]`, `#main-image` or the `<video data-jid>` player.
 * This is the same order of trust the site's own downloader script uses.
 *
 * Blocking, so it runs on a small background pool; never call it from the UI thread.
 */
object ItemResolver {

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    /**
     * @param itemUrl the `/i/…` or `/v/…` page.
     * @param referer the album page that listed it (the CDN checks this referer).
     */
    fun resolve(itemUrl: String, referer: String): MediaItem? {
        if (!Trust.isSiteUrl(itemUrl)) return null
        val html = fetch(itemUrl, referer) ?: return null
        val document = try {
            Jsoup.parse(html, itemUrl)
        } catch (error: Throwable) {
            return null
        }
        val isVideoRoute = VIDEO_ROUTE.containsMatchIn(itemUrl)
        val candidates = ArrayList<Candidate>(8)

        // 1. The site's own download button: the canonical file.
        val button = document.selectFirst("#download-button[data-media]")
        if (button != null) {
            val raw = button.attr("data-media")
            val extension = button.attr("data-extension").removePrefix(".").lowercase(Locale.US)
            var url = raw
            if (extension.isNotEmpty() && !HAS_EXTENSION.containsMatchIn(raw)) {
                url = "$raw.$extension"
            }
            candidates.add(Candidate(url, 120))
        }

        // 2. The primary media element.
        if (isVideoRoute) {
            val videos = document.select("video")
            for (video in videos) {
                val jid = video.attr("data-jid")
                val matches = jid.isNotEmpty() && itemUrl.contains(jid)
                if (jid.isNotEmpty() && !matches) continue
                candidates.add(Candidate(video.attr("src"), if (matches) 130 else 110))
                for (source in video.select("source[src]")) {
                    candidates.add(Candidate(source.attr("src"), if (matches) 125 else 105))
                }
            }
        } else {
            document.selectFirst("#main-image")?.let { candidates.add(Candidate(it.attr("src"), 130)) }
            document.selectFirst(".image-outer img, .show-image img")?.let {
                candidates.add(Candidate(it.attr("src"), 120))
            }
        }

        // 3. Structured data on the item page.
        for (script in document.select("script[type=application/ld+json]")) {
            val text = script.data()
            if (text.isBlank()) continue
            for (match in CONTENT_URL.findAll(text)) {
                candidates.add(Candidate(match.groupValues[1], 100))
            }
        }

        // 4. Last resort: the item page's social metadata.
        document.selectFirst("meta[property=og:video], meta[property=og:video:url]")?.let {
            candidates.add(Candidate(it.attr("content"), 60))
        }
        document.selectFirst("meta[property=og:image], meta[name=twitter:image]")?.let {
            candidates.add(Candidate(it.attr("content"), 50))
        }

        return pick(candidates, isVideoRoute)
    }

    private fun pick(candidates: List<Candidate>, videoRoute: Boolean): MediaItem? {
        var best: MediaItem? = null
        var bestScore = -1
        for (candidate in candidates.sortedByDescending { it.score }) {
            val canonical = canonicalMediaUrl(candidate.raw) ?: continue
            if (!Trust.isMediaUrl(canonical)) continue
            val kind = detectMediaKind(canonical) ?: if (videoRoute) KIND_VIDEO else KIND_IMAGE
            if (kind == KIND_IMAGE && THUMB_PATH.containsMatchIn(canonical)) continue
            if (videoRoute && kind == KIND_IMAGE) continue
            if (candidate.score <= bestScore) continue
            best = MediaItem(url = canonical, kind = kind)
            bestScore = candidate.score
            if (candidate.score >= 120) break
        }
        return best
    }

    private fun fetch(url: String, referer: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("Referer", referer)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        return try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body ?: return null
                val text = body.string()
                if (text.isEmpty() || !text.contains("<html", ignoreCase = true)) null else text
            }
        } catch (error: Throwable) {
            null
        }
    }

    private class Candidate(val raw: String, val score: Int)

    private val VIDEO_ROUTE = Regex("^https?://[^/]+/v(?:ideo)?/", RegexOption.IGNORE_CASE)
    private val HAS_EXTENSION = Regex("\\.[a-z0-9]{2,5}(?:[?#]|$)", RegexOption.IGNORE_CASE)
    private val THUMB_PATH = Regex("/thumb(?:nail)?s?/", RegexOption.IGNORE_CASE)
    private val CONTENT_URL = Regex(
        "\"(?:contentUrl|contentURL)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
}
