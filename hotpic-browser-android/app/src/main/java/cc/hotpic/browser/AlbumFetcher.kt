package cc.hotpic.browser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import java.util.Locale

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
        val media: List<MediaItem>,
        val details: String = "",
        /** The album's own tags, in page order, as links this app can open. */
        val tags: List<TagLink> = emptyList(),
        /** Who uploaded it, when the page shows and links a name. */
        val author: Author? = null
    )

    fun fetch(albumUrl: String, referer: String): Fetched? {
        if (!Trust.isSiteUrl(albumUrl)) return null
        val result = get(albumUrl, referer) ?: return null
        // The site redirects an expired or forbidden album somewhere else — often to the
        // home page or to another album. Reading that page as if it were this album is
        // how one album's pictures appear under another album's name, so a different
        // album id after redirects is a refusal, not a result.
        val served = result.finalUrl.ifBlank { albumUrl }
        val wanted = albumId(albumUrl)
        val got = albumId(served)
        if (wanted != null && got != wanted) {
            ResolveLog.note(albumUrl, "redirected to ${served.take(120)}")
            return null
        }
        val html = result.body
        if (html.isEmpty() || !html.contains("<html", ignoreCase = true)) return null
        val document = try {
            Jsoup.parse(html, served)
        } catch (error: Throwable) {
            return null
        }
        return Fetched(
            pageUrl = if (got != null) served else albumUrl,
            title = titleOf(document, albumUrl),
            links = linksOf(document, albumUrl),
            media = mediaOf(document),
            details = detailsOf(document),
            tags = tagsOf(document),
            author = authorOf(document)
        )
    }

    /**
     * The uploader, from the profile link the album page carries.
     *
     * The site links a profile as `/u/<name>`; the shaped selectors below also catch the
     * older `/user/`, `/profile/`, and plain `rel="author"` markup, so a change of markup
     * on the site does not simply lose the byline. The address is validated as a profile
     * path — `/uploads/...` also contains `/u/` and must not be mistaken for one.
     */
    private fun authorOf(document: Document): Author? {
        val selectors = listOf(
            "main.hp-album-main a[href]",
            ".hp-album-main a[href]",
            "a[rel=author]",
            "[itemprop=author] a[href]",
            "a[href]"
        )
        for (selector in selectors) {
            for (anchor in document.select(selector)) {
                val raw = anchor.absUrl("href").ifEmpty { anchor.attr("href") }
                if (raw.isBlank() || !Trust.isSiteUrl(raw)) continue
                // The path identifies the profile; a query or fragment after it (`?tab=albums`,
                // `#uploads`) is not part of the username. Matching the raw address meant the
                // byline - and with it the uploader row - vanished from every album whose
                // profile link carried one.
                val clean = raw.substringBefore('#').substringBefore('?').trimEnd('/')
                if (!PROFILE_PATH.containsMatchIn(clean)) continue
                val name = anchor.text().trim().ifEmpty { anchor.attr("title").trim() }
                if (name.isEmpty() || name.length > 48) continue
                if (name.equals("Uploader", true) || name.equals("Profile", true)) continue
                return Author(name = name, url = clean)
            }
        }
        return null
    }

    /** A profile path, not merely a word containing `/u/`. */
    private val PROFILE_PATH = Regex("/(?:u|user|users|profile|author|uploader)/[A-Za-z0-9_%.-]+/?$",
        RegexOption.IGNORE_CASE)

    /** The album's tags as openable links (`/t/<slug>`), deduplicated by address. */
    private fun tagsOf(document: Document): List<TagLink> {
        val out = LinkedHashMap<String, TagLink>()
        for (anchor in document.select("a[href*=/t/]")) {
            val url = anchor.absUrl("href").ifEmpty { anchor.attr("href") }
            if (url.isBlank() || !Trust.isSiteUrl(url)) continue
            if (!url.contains("/t/")) continue
            val label = anchor.text().trim()
            if (label.isEmpty() || label.length > 32) continue
            out.putIfAbsent(url, TagLink(label, url))
        }
        return out.values.toList()
    }

    /** Author, tags and any counts the page states about itself. */
    private fun detailsOf(document: Document): String {
        val lines = StringBuilder()
        document.selectFirst("a[href*=/u/]")?.text()?.trim()?.takeIf { it.isNotEmpty() }?.let {
            lines.append("By ").append(it).append('\n')
        }
        val head = document.selectFirst("main.hp-album-main")
        val counts = head?.select(".hp-album-head__meta, .hp-album-meta, .meta")?.text()?.trim()
        if (!counts.isNullOrEmpty() && counts.length < 120) lines.append(counts).append('\n')
        val tags = document.select("a[href*=/t/]").map { it.text().trim() }.filter { it.isNotEmpty() }.distinct()
        if (tags.isNotEmpty()) lines.append("Tags: ").append(tags.take(8).joinToString(", ")).append('\n')
        val description = document.selectFirst("meta[property=og:description]")?.attr("content")?.trim()
        if (!description.isNullOrEmpty() && description.length < 200) lines.append(description).append('\n')
        return lines.toString().trim()
    }

    private fun titleOf(document: Document, albumUrl: String): String {
        val heading = document.selectFirst("main.hp-album-main h1, .hp-album-head__title h1, main h1, h1")
        val text = heading?.text()?.trim().orEmpty()
        if (text.isNotEmpty()) return text
        val raw = document.title().trim()
        if (raw.isEmpty()) return "HotPic album"
        // Only the site's own suffix is dropped. Splitting on every separator turned
        // "Tokyo - Night" into "Tokyo" and "My album - Part 1 - HotPic" into "My album".
        return raw.replace(SITE_TITLE_SUFFIX, "").trim().ifEmpty { "HotPic album" }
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
            ?: document.selectFirst(".album-images")
            ?: document.selectFirst(".album-gallery")
            ?: document.selectFirst(".image-gallery")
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
            val video = if (image == null) anchor.selectFirst("video[poster]") else null
            val thumb = thumbOf(image) ?: posterOf(video)
            val kind = if (VIDEO_ROUTE.containsMatchIn(page) || looksLikeVideo(anchor)) KIND_VIDEO else KIND_IMAGE
            val title = image?.attr("alt")?.trim()?.takeIf { it.isNotEmpty() }
            out.add(AlbumLink(page = page, thumb = thumb, kind = kind, title = title))
            if (out.size >= MAX_LINKS) {
                // A cap must be visible in the diagnostic report, not silent.
                CrashGuard.note("album-links-capped")
                break
            }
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

    /** Videos in a grid are marked with a player, a play badge or a duration. */
    private fun looksLikeVideo(anchor: org.jsoup.nodes.Element): Boolean {
        if (anchor.selectFirst("video, .play, .play-icon, .is-video, [class*=play], [data-video]") != null) return true
        val text = anchor.text()
        return DURATION.containsMatchIn(text)
    }

    private fun posterOf(video: org.jsoup.nodes.Element?): String? {
        if (video == null) return null
        val raw = video.attr("poster").trim()
        if (raw.isEmpty()) return null
        val absolute = if (raw.startsWith("//")) "https:$raw" else video.absUrl("poster").ifEmpty { raw }
        return canonicalMediaUrl(absolute)
    }

    /** JSON-LD gallery records are the fallback when a page has no grid markup. */
    private fun mediaOf(document: Document): List<MediaItem> {
        val out = ArrayList<MediaItem>(32)
        val seen = HashSet<String>()
        for (script in document.select("script[type=application/ld+json]")) {
            val text = script.data()
            if (text.isBlank()) continue
            for (match in CONTENT_URL.findAll(text)) {
                val key = match.groupValues[1].lowercase(Locale.US)
                val canonical = canonicalMediaUrl(unescape(match.groupValues[2])) ?: continue
                if (!Trust.isMediaUrl(canonical)) continue
                // Only contentUrl/contentURL are declared to be the file. A bare "url" is any
                // address in the block - the page, the profile, the publisher's logo - and
                // a logo ending in .png passed every other filter and was collected as one of
                // the album's pictures.
                if (key == "url" && BRANDING_PATH.containsMatchIn(canonical)) continue
                val path = canonical.lowercase(Locale.US)
                if (path.contains("/thumb/") || path.contains("/thumbnail/")) continue
                if (!EXTENSION.containsMatchIn(path)) continue
                if (!seen.add(canonical)) continue
                val kind = detectMediaKind(canonical) ?: continue
                out.add(MediaItem(url = canonical, kind = kind))
                if (out.size >= MAX_MEDIA) {
                    CrashGuard.note("album-media-capped")
                    return out
                }
            }
        }
        return out
    }

    private fun unescape(raw: String): String {
        return raw.replace("\\/", "/").replace("&amp;", "&").replace("\\u0026", "&")
    }

    private fun get(url: String, referer: String): Http.Result? {
        val result = Http.get(url, referer) ?: return null
        if (result.code !in 200..299) return null
        if (result.body.isEmpty()) return null
        return result
    }

    /** The `/album/<id>` of an address, when it has one. */
    private fun albumId(url: String): String? {
        val path = Trust.parse(url)?.path ?: return null
        return Regex("^/album/([A-Za-z0-9_-]+)/?$").find(path)?.groupValues?.getOrNull(1)
    }

    private val ITEM_ROUTE = Regex(
        """^https?://[^/]+/(?:i|x|v|image|photo|picture|video|watch|post|pic|view)/[A-Za-z0-9_-]{2,}""",
        RegexOption.IGNORE_CASE
    )
    private val VIDEO_ROUTE = Regex("""^https?://[^/]+/(?:v|video|videos|watch)/""", RegexOption.IGNORE_CASE)
    private val CONTENT_URL = Regex(
        "\"(contentUrl|contentURL|url)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
    /** Branding, not album content: og-image, logo, avatar, banner, favicon, sprite. */
    private val BRANDING_PATH = Regex(
        "(?:^|/)(?:og[-_]?image|logo|logos|avatar|avatars|banner|banners|icon|icons|favicon|sprite|sprites)(?:[-_.][^/?#]*)?(?:[?#]|$)",
        RegexOption.IGNORE_CASE
    )
    /** " - HotPic", " | HotPic.cc", " — HotPic Album": the site's own suffix. */
    private val SITE_TITLE_SUFFIX = Regex(
        """\s*[-–—|·:]\s*HotPic(?:\.cc|\s+Album)?\s*$""",
        RegexOption.IGNORE_CASE
    )
    private val EXTENSION = Regex(
        """\.(?:jpe?g|png|webp|gif|avif|mp4|webm|mov|m3u8)(?:[?#]|$)""",
        RegexOption.IGNORE_CASE
    )
    private val DURATION = Regex("""\b\d{1,2}:\d{2}\b""")
    private const val MAX_LINKS = 1500
    private const val MAX_MEDIA = 400
}
