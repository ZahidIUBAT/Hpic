package cc.hotpic.browser

import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Describes what the app actually receives for an album URL.
 *
 * This exists because the site can answer with a challenge page, a redirect, an empty
 * shell or markup that no selector matches — and from a screenshot all four look like
 * "the album never loads". The report is plain text so it can be copied out of the app.
 */
object AlbumProbe {

    fun report(albumUrl: String, referer: String): String {
        val started = System.currentTimeMillis()
        val result = Http.get(albumUrl, referer)
        val took = System.currentTimeMillis() - started
        val cookies = Http.cookiesFor(albumUrl)

        val text = StringBuilder()
        text.append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) album probe\n")
        text.append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append('\n')
        text.append("album: ").append(albumUrl).append('\n')
        text.append("referer: ").append(referer).append('\n')
        text.append("cookies sent: ").append(if (cookies.isBlank()) "none" else "${cookies.length} chars").append('\n')

        if (result == null) {
            text.append("\n== http ==\nno answer at all (timeout, DNS or TLS failure)\n")
            return text.toString()
        }

        text.append("\n== http ==\n")
        text.append("code: ").append(result.code).append('\n')
        text.append("type: ").append(result.contentType.ifBlank { "unknown" }).append('\n')
        text.append("bytes: ").append(result.bytes).append(" in ").append(took).append(" ms\n")

        val body = result.body
        val challenge = CHALLENGE.firstOrNull { body.contains(it, ignoreCase = true) }
        if (challenge != null) {
            text.append("challenge page: \"").append(challenge).append("\"\n")
        }

        val document = try {
            Jsoup.parse(body, albumUrl)
        } catch (error: Throwable) {
            null
        }
        if (document == null) {
            text.append("\n== dom ==\nnot parseable as HTML\n")
            return text.toString()
        }

        text.append("\n== dom ==\n")
        text.append("title: ").append(document.title().take(80)).append('\n')

        for (selector in SELECTORS) {
            val found = document.selectFirst(selector) != null
            text.append(selector).append(": ").append(if (found) "yes" else "no").append('\n')
        }

        val anchors = document.select("a[href]")
        val itemLinks = anchors.count { link ->
            val absolute = link.absUrl("href")
            absolute.isNotEmpty() && ITEM_ROUTE.containsMatchIn(absolute)
        }
        text.append("anchors: ").append(anchors.size).append(", item links: ").append(itemLinks).append('\n')

        val samples = anchors.mapNotNull { it.absUrl("href").ifEmpty { null } }
            .filter { Trust.isSiteUrl(it) }
            .distinct()
            .take(12)
        if (samples.isNotEmpty()) {
            text.append("sample links:\n")
            for (sample in samples) text.append("  ").append(trimUrl(sample)).append('\n')
        }

        val jsonLd = document.select("script[type=application/ld+json]")
        val urls = ArrayList<String>()
        for (script in jsonLd) {
            for (match in URL_PATTERN.findAll(script.data())) {
                val url = match.groupValues[1].replace("\\/", "/")
                if (EXTENSION.containsMatchIn(url) && urls.size < 10) urls.add(url)
            }
        }
        text.append("json-ld blocks: ").append(jsonLd.size).append(", media urls: ").append(urls.size).append('\n')
        for (url in urls.take(6)) text.append("  ").append(url).append('\n')

        text.append("\n== item pages ==\n")
        text.append(ResolveLog.summary())

        text.append("\n== images ==\n")
        text.append(ImageLog.summary())

        if (itemLinks == 0 && urls.isEmpty()) {
            text.append("\n== body head ==\n")
            text.append(compact(body.take(900))).append('\n')
        }
        return text.toString()
    }

    private fun trimUrl(url: String): String {
        return url.take(120)
    }

    private fun compact(raw: String): String {
        return raw.replace(WHITESPACE, " ").trim()
    }

    private val SELECTORS = listOf(
        "main.hp-album-main .hp-album-grid",
        ".hp-album-grid",
        "#album-images",
        ".album-gallery",
        "main.hp-album-main",
        "main"
    )

    private val CHALLENGE = listOf(
        "Just a moment", "cf-browser-verification", "challenge-platform",
        "Checking your browser", "Attention Required", "Access denied",
        "Enable JavaScript", "ddos-guard"
    )

    private val ITEM_ROUTE = Regex(
        """^https?://[^/]+/(?:i|x|v|image|photo|picture|video|watch|post|pic|view)/[A-Za-z0-9_-]{2,}""",
        RegexOption.IGNORE_CASE
    )
    private val URL_PATTERN = Regex(
        "\"(?:contentUrl|contentURL|url)\"\\s*:\\s*\"([^\"]+)\"",
        RegexOption.IGNORE_CASE
    )
    private val WHITESPACE = Regex("""\s+""")
    private val EXTENSION = Regex(
        """\.(?:jpe?g|png|webp|gif|avif|mp4|webm|m3u8)(?:[?#]|$)""",
        RegexOption.IGNORE_CASE
    )
}
