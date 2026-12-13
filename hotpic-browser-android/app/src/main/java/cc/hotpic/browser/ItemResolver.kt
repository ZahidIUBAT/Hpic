package cc.hotpic.browser

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.util.Collections
import java.util.Locale

/**
 * Reads one HotPic item page (`/i/<id>` or `/v/<id>`) and returns the real file.
 *
 * Which node holds the file differs per page type and per site version, so every known
 * source is tried in order of trust, and whatever was found is reported in [ResolveLog]
 * so a page that yields nothing can be diagnosed from the device.
 */
object ItemResolver {

    fun resolve(itemUrl: String, referer: String): MediaItem? {
        if (!Trust.isSiteUrl(itemUrl)) return null
        return try {
            resolveUnsafe(itemUrl, referer)
        } catch (error: Throwable) {
            ResolveLog.note(itemUrl, "crash: ${error.javaClass.simpleName}")
            null
        }
    }

    private fun resolveUnsafe(itemUrl: String, referer: String): MediaItem? {
        val result = Http.get(itemUrl, referer)
        if (result == null) {
            ResolveLog.note(itemUrl, "no answer")
            return null
        }
        if (result.code !in 200..299) {
            ResolveLog.note(itemUrl, "HTTP ${result.code}")
            return null
        }
        if (!result.body.contains("<html", ignoreCase = true)) {
            ResolveLog.note(itemUrl, "not html (${result.contentType})")
            return null
        }
        val document = try {
            Jsoup.parse(result.body, itemUrl)
        } catch (error: Throwable) {
            ResolveLog.note(itemUrl, "parse failed")
            return null
        }
        val isVideoRoute = VIDEO_ROUTE.containsMatchIn(itemUrl)
        val candidates = ArrayList<Candidate>(10)

        val itemId = itemUrl.trimEnd('/').substringAfterLast('/')

        // 1. The site's own download button: the canonical file.
        val button = document.selectFirst("#download-button[data-media], [data-media][data-extension], .download-button[data-media]")
        if (button != null) {
            val raw = button.attr("data-media")
            val extension = button.attr("data-extension").removePrefix(".").lowercase(Locale.US)
            val url = if (extension.isNotEmpty() && !HAS_EXTENSION.containsMatchIn(raw)) "$raw.$extension" else raw
            candidates.add(Candidate(url, 130))
        }
        document.selectFirst("a[download][href]")?.let { candidates.add(Candidate(it.attr("href"), 120)) }

        // 2. The primary media element. Lazy loaders keep the real path in data-* first.
        val mainNodes = document.select("#main-image, .image-outer img, .show-image img, #media img, main img")
        for (node in mainNodes) {
            for (attribute in LAZY_ATTRIBUTES) {
                val value = node.attr(attribute).trim()
                if (value.isNotEmpty()) candidates.add(Candidate(value, 125))
            }
        }

        // 3. Video players, preferring the one that belongs to this item id.
        for (video in document.select("video")) {
            val jid = video.attr("data-jid")
            val own = jid.isEmpty() || itemUrl.contains(jid)
            val score = if (own) 128 else 90
            if (jid.isNotEmpty() && !own) continue
            candidates.add(Candidate(video.attr("src"), score))
            for (source in video.select("source[src]")) candidates.add(Candidate(source.attr("src"), score - 2))
            video.attr("data-src").takeIf { it.isNotBlank() }?.let { candidates.add(Candidate(it, score - 3)) }
        }

        // 4. Player configuration. Video pages keep the file in a data-* attribute or in
        // inline JS rather than in a <video> tag, so scan both.
        for (node in document.select("[data-media],[data-file],[data-video],[data-mp4],[data-hls],[data-source]")) {
            for (attribute in DATA_ATTRIBUTES) {
                val value = node.attr(attribute).trim()
                if (value.isNotEmpty() && MEDIA_EXTENSION.containsMatchIn(value)) {
                    candidates.add(Candidate(value, 112))
                }
            }
        }
        for (script in document.select("script:not([src])")) {
            val code = script.data()
            if (code.isBlank() || code.length > 400_000) continue
            val owned = code.contains(itemId, ignoreCase = true)
            for (match in MEDIA_URL.findAll(code)) {
                candidates.add(Candidate(match.groupValues[1], if (owned) 108 else 92))
            }
        }

        // 5. Structured data and the share metadata.
        for (script in document.select("script[type=application/ld+json]")) {
            for (match in CONTENT_URL.findAll(script.data())) {
                candidates.add(Candidate(match.groupValues[1], 100))
            }
        }
        document.selectFirst("meta[property=og:video], meta[property=og:video:url]")
            ?.let { candidates.add(Candidate(it.attr("content"), 80)) }
        document.selectFirst("meta[property=og:image], meta[name=twitter:image]")
            ?.let { candidates.add(Candidate(it.attr("content"), 70)) }

        // The route is not a reliable kind: this site serves videos under /i/ too.
        val pageHasVideo = isVideoRoute ||
            document.selectFirst("video, [data-jid], .video-player, #player, .player") != null
        val file = pick(candidates, pageHasVideo)
        if (file == null) {
            ResolveLog.note(itemUrl, "no file (${candidates.size} candidates, ${document.title().take(40)})")
            return null
        }
        val poster = if (file.kind == KIND_VIDEO) posterOf(document) else null
        ResolveLog.note(itemUrl, "ok ${file.kind} ${file.url.takeLast(48)}")
        return file.copy(poster = poster)
    }

    /** A still for the player tile: the player's poster, else the page's share image. */
    private fun posterOf(document: Document): String? {
        val poster = document.selectFirst("video[poster]")?.attr("poster")
        val raw = poster?.takeIf { it.isNotBlank() }
            ?: document.selectFirst("meta[property=og:image], meta[name=twitter:image]")?.attr("content")
            ?: document.selectFirst("img[itemprop=thumbnailUrl]")?.attr("src")
            ?: return null
        return canonicalMediaUrl(raw)
    }

    /**
     * @param wantVideo true for pages with a player. Videos never fall back to an
     * image: `og:image` on those pages is the poster, not a downloadable file.
     */
    private fun pick(candidates: List<Candidate>, wantVideo: Boolean): MediaItem? {
        val ordered = candidates.filter { it.raw.isNotBlank() }.sortedByDescending { it.score }
        var best: MediaItem? = null
        var bestScore = -1
        for (candidate in ordered) {
            val canonical = canonicalMediaUrl(candidate.raw) ?: continue
            if (!Trust.isMediaUrl(canonical)) continue
            if (JUNK_PATH.containsMatchIn(canonical)) continue
            if (THUMB_PATH.containsMatchIn(canonical)) continue
            val kind = detectMediaKind(canonical) ?: continue
            val isVideo = kind == KIND_VIDEO
            if (wantVideo != isVideo) continue
            if (candidate.score <= bestScore) continue
            best = MediaItem(url = canonical, kind = kind)
            bestScore = candidate.score
            if (candidate.score >= 125) break
        }
        return best
    }

    private class Candidate(val raw: String, val score: Int)

    private val LAZY_ATTRIBUTES = listOf(
        "src", "data-src", "data-original", "data-full", "data-large", "data-image", "data-url"
    )
    private val DATA_ATTRIBUTES = listOf(
        "data-media", "data-file", "data-video", "data-mp4", "data-hls", "data-source"
    )
    private val VIDEO_ROUTE = Regex("""^https?://[^/]+/v(?:ideo)?/""", RegexOption.IGNORE_CASE)
    private val MEDIA_EXTENSION = Regex("""\.(?:mp4|m3u8|webm|mov)(?:[?#]|$)""", RegexOption.IGNORE_CASE)
    /** Absolute or protocol-relative media URL quoted inside an inline script. */
    private val MEDIA_URL = Regex(
        """((?:https?:)?//[^"'\s<>]+?\.(?:mp4|m3u8|webm|mov)(?:\?[^"'\s<>]*)?)""",
        RegexOption.IGNORE_CASE
    )
    private val HAS_EXTENSION = Regex("""\.[a-z0-9]{2,5}(?:[?#]|$)""", RegexOption.IGNORE_CASE)
    private val THUMB_PATH = Regex("""/thumb(?:nail)?s?/""", RegexOption.IGNORE_CASE)
    private val JUNK_PATH = Regex(
        """/(?:static|assets|theme|themes|logo|logos|icon|icons|avatar|avatars|emoji|smilies|banner|sponsor|ads?)/""",
        RegexOption.IGNORE_CASE
    )
    private val CONTENT_URL = Regex(
        "\"(?:contentUrl|contentURL)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
}

/** The last few item pages the app read, for the album probe. */
object ResolveLog {

    private const val MAX = 16
    private val entries = Collections.synchronizedList(ArrayList<String>())

    fun note(pageUrl: String, outcome: String) {
        val id = pageUrl.substringAfterLast('/')
        if (entries.size >= MAX) entries.removeAt(0)
        entries.add("$id → $outcome")
    }

    fun summary(): String {
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isEmpty()) return "no item pages read yet\n"
        val text = StringBuilder()
        for (line in recent) text.append("  ").append(line).append('\n')
        return text.toString()
    }
}
