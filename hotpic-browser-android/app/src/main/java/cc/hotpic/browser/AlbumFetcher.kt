package cc.hotpic.browser

import okhttp3.OkHttpClient
import okhttp3.Request
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * Reads an album page over plain HTTP instead of driving the shared WebView engine.
 *
 * Album pages are server-rendered: the grid list and the JSON-LD gallery are already
 * in the HTML, so there is no reason to queue behind the engine's single navigation
 * slot (which is what left v1.1.x/1.2.0 albums stuck on "Loading album…").
 *
 * Blocking; call it off the main thread.
 */
object AlbumFetcher {

    data class Fetched(
        val pageUrl: String,
        val title: String,
        val links: List<AlbumLink>,
        val media: List<MediaItem>
    )

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    fun fetch(albumUrl: String, referer: String): Fetched? {
        if (!Trust.isSiteUrl(albumUrl)) return null
        val html = get(albumUrl, referer) ?: return null
        val document = try {
            Jsoup.parse(html, albumUrl)
        } catch (error: Throwable) {
            return null
        }
        return Fetched(
            pageUrl = albumUrl,
            title = titleOf(document, albumUrl),
            links = linksOf(document, albumUrl),
            media = mediaOf(document)
        )
    }

    private fun titleOf(document: Document, albumUrl: String): String {
        val heading = document.selectFirst("main.hp-album-main h1, .hp-album-head__title h1, main h1, h1")
        val text = heading?.text()?.trim().orEmpty()
        if (text.isNotEmpty()) return text
        val raw = document.title().trim()
        return if (raw.isEmpty()) "HotPic album" else raw.split(" - ", " | ").first().trim()
    }

    /**
     * The album's table of contents: one link per file, plus the thumbnail the grid
     * shows for it. Related-album cards live outside the grid and are never read.
     */
    private fun linksOf(document: Document, albumUrl: String): List<AlbumLink> {
        val gallery = document.selectFirst("main.hp-album-main .hp-album-grid")
            ?: document.selectFirst(".hp-album-main .hp-album-grid")
            ?: document.selectFirst("#album-grid")
            ?: document.selectFirst(".album-grid")
            ?: document.selectFirst("#album-images")
            ?: document.selectFirst(".album-gallery")
            ?: return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<AlbumLink>(64)
        for (anchor in gallery.select("a[href]")) {
            var page = anchor.absUrl("href")
            if (page.isEmpty()) page = anchor.attr("href")
            if (!Trust.isSiteUrl(page)) continue
            if (!ITEM_ROUTE.containsMatchIn(page)) continue
            if (!seen.add(page)) continue
            val image = anchor.selectFirst("img")
            val thumb = thumbOf(image)
            val kind = if (VIDEO_ROUTE.containsMatchIn(page)) KIND_VIDEO else KIND_IMAGE
            val title = image?.attr("alt")?.trim()?.takeIf { it.isNotEmpty() }
            out.add(AlbumLink(page = page, thumb = thumb, kind = kind, title = title))
            if (out.size >= MAX_LINKS) break
        }
        return out
    }

    private fun thumbOf(image: org.jsoup.nodes.Element?): String? {
        if (image == null) return null
        val candidates = listOf(
            "data-src", "data-original", "data-lazy-src", "data-full", "src"
        )
        for (attribute in candidates) {
            val value = image.attr(attribute).trim()
            if (value.isEmpty()) continue
            val absolute = if (value.startsWith("http") || value.startsWith("//")) {
                if (value.startsWith("//")) "https:$value" else value
            } else {
                image.absUrl(attribute).ifEmpty { value }
            }
            val canonical = canonicalMediaUrl(absolute) ?: continue
            if (Trust.isMediaUrl(canonical)) return canonical
        }
        val srcset = image.attr("srcset").trim()
        if (srcset.isNotEmpty()) {
            val first = srcset.split(",").firstOrNull()?.trim()?.split(" ")?.firstOrNull()
            if (first != null) return canonicalMediaUrl(first)
        }
        return null
    }

    /** JSON-LD gallery records are the fallback when a page has no grid markup. */
    private fun mediaOf(document: Document): List<MediaItem> {
        val out = ArrayList<MediaItem>(32)
        val seen = HashSet<String>()
        for (script in document.select("script[type=application/ld+json]")) {
            val text = script.data()
            if (text.isBlank()) continue
            for (match in CONTENT_URL.findAll(text)) {
                val canonical = canonicalMediaUrl(unescape(match.groupValues[1])) ?: continue
                if (!Trust.isMediaUrl(canonical)) continue
                val path = canonical.lowercase(Locale.US)
                if (path.contains("/thumb/") || path.contains("/thumbnail/")) continue
                if (!EXTENSION.containsMatchIn(path)) continue
                if (!seen.add(canonical)) continue
                val kind = detectMediaKind(canonical) ?: continue
                out.add(MediaItem(url = canonical, kind = kind))
                if (out.size >= MAX_MEDIA) return out
            }
        }
        return out
    }

    private fun unescape(raw: String): String {
        return raw.replace("\\/", "/").replace("&amp;", "&").replace("\\u0026", "&")
    }

    private fun get(url: String, referer: String): String? {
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
                val text = response.body?.string() ?: return null
                if (text.isEmpty() || !text.contains("<html", ignoreCase = true)) null else text
            }
        } catch (error: Throwable) {
            null
        }
    }

    private val ITEM_ROUTE = Regex(
        "^https?://[^/]+/(?:i|x|v|image|photo|picture|video|watch|post|pic|view)/[A-Za-z0-9_-]{2,}",
        RegexOption.IGNORE_CASE
    )
    private val VIDEO_ROUTE = Regex("^https?://[^/]+/(?:v|video|videos|watch)/", RegexOption.IGNORE_CASE)
    private val CONTENT_URL = Regex(
        "\"(?:contentUrl|contentURL|url)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
    private val EXTENSION = Regex("\\.(?:jpe?g|png|webp|gif|avif|mp4|webm|mov|m3u8)(?:[?#]|$)", RegexOption.IGNORE_CASE)
    private const val MAX_LINKS = 1500
    private const val MAX_MEDIA = 400
}
