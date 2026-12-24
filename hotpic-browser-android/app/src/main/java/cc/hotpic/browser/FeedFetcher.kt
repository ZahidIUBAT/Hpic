package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element

/**
 * Reads album *lists* over plain HTTP.
 *
 * The feed and the section pages are server-rendered — the album cards are in the HTML
 * the site sends. Driving a WebView for them cost a navigation, a settle delay and a
 * script injection before a single card appeared; parsing the HTML costs one request.
 * The engine stays as the fallback for pages that really are rendered by script.
 *
 * Blocking; call it off the main thread.
 */
object FeedFetcher {

    data class Page(
        val url: String,
        val title: String,
        val cards: List<AlbumCard>,
        val nav: Map<String, String>,
        val tags: List<TagLink>,
        /** The site's own "next page" link for this list, when it publishes one. */
        val next: String? = null
    )

    private val ALBUM_PATH = Regex("^/album/[A-Za-z0-9_-]+/?$")
    private val ITEM_PATH = Regex(
        "^/(?:i|x|v|p|pic|picture|image|photo|post|watch|view|video|videos)/[A-Za-z0-9_-]+/?$"
    )
    private val TAG_PATH = Regex("^/t/([A-Za-z0-9_-]+)/?$")
    private val NAV_WORDS = setOf(
        "home", "albums", "album", "all", "recent", "latest", "new", "popular",
        "trending", "random", "search", "explore", "gallery", "login", "sign in", "account"
    )
    private val COUNT = Regex("(\\d+)\\s*(?:photos?|pics?|pictures?|images?|files?|videos?|items?|media)", RegexOption.IGNORE_CASE)

    fun fetch(url: String, referer: String): Page? {
        if (!Trust.isSiteUrl(url)) return null
        val result = Http.get(url, referer) ?: return null
        if (result.code !in 200..299 || result.body.isBlank()) return null
        val document = try {
            Jsoup.parse(result.body, url)
        } catch (error: Throwable) {
            return null
        }
        val albums = cardsOf(document, url)
        return Page(
            url = url,
            title = titleOf(document),
            // A search result is often a wall of single pictures, not albums: when a
            // page lists no album links at all, its item links become the cards, so a
            // search that answers with photos is still an answer.
            cards = albums.ifEmpty { itemCardsOf(document, url) },
            nav = navOf(document),
            tags = tagsOf(document),
            next = nextOf(document, url)
        )
    }

    /**
     * The next page of a list, in the order a browser would find it.
     *
     * The site renders its pager server-side, so the trustworthy answer is its own
     * markup: `rel=next` first, then a pager link that says next, then any link whose
     * address carries a page number higher than this one.
     */
    private fun nextOf(document: Document, pageUrl: String): String? {
        val current = pageNumber(pageUrl) ?: 0
        try {
            document.selectFirst("a[rel=next], link[rel=next]")?.let { element ->
                val href = element.absUrl("href").ifBlank { element.attr("href") }
                if (Trust.isSiteUrl(href) && href != pageUrl) return href
            }
            for (selector in listOf(
                "a.next", "a.next-page", ".pagination a", ".pager a", ".hp-pager a",
                "li.next a", "a[aria-label~=(?i)next]"
            )) {
                for (element in document.select(selector)) {
                    val text = element.text().trim().lowercase()
                    val label = element.attr("aria-label").lowercase()
                    val rel = element.attr("rel").lowercase()
                    val href = element.absUrl("href").ifBlank { element.attr("href") }
                    if (!Trust.isSiteUrl(href)) continue
                    val isNext = text == "next" || text == "\u203a" || text == "\u00bb" ||
                        text == ">" || label.contains("next") || rel == "next"
                    if (!isNext) continue
                    if (href != pageUrl) return href
                }
            }
            // Last resort: the pager lists numbered links; take the next number up.
            var best: String? = null
            var bestNumber = current
            for (element in document.select(".pagination a, .pager a, .hp-pager a, a[href*=\"page=\"], a[href*=\"/page/\"]")) {
                val href = element.absUrl("href").ifBlank { element.attr("href") }
                if (!Trust.isSiteUrl(href)) continue
                val number = pageNumber(href) ?: continue
                if (number <= current) continue
                if (best == null || number < bestNumber) {
                    best = href
                    bestNumber = number
                }
            }
            return best
        } catch (error: Throwable) {
            return null
        }
    }

    /** The page number an address carries: `?page=2`, `/page/2`, `?paged=2`. */
    private fun pageNumber(url: String): Int? {
        val match = Regex("[?&](?:page|paged|p)=(\\d+)").find(url)
            ?: Regex("/page/(\\d+)/?$").find(url)
            ?: Regex("[?&]pageNum=(\\d+)").find(url)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    private fun titleOf(document: Document): String {
        val heading = document.selectFirst("main h1, .hp-album-head__title h1, h1")
        val text = heading?.text()?.trim().orEmpty()
        if (text.isNotEmpty() && text.length <= 90) return text
        val raw = document.title().trim()
        if (raw.isEmpty()) return "HotPic"
        return raw.split(" - ", " | ").first().trim()
    }

    private fun cardsOf(document: Document, base: String): List<AlbumCard> {
        val found = LinkedHashMap<String, AlbumCard>()
        for (anchor in document.select("a[href]")) {
            val href = anchor.attr("abs:href")
            if (href.isBlank()) continue
            if (!Trust.isSiteUrl(href)) continue
            val path = Trust.parse(href)?.path ?: continue
            if (!ALBUM_PATH.matches(path)) continue
            val key = path.lowercase()
            val cover = coverOf(anchor)
            val title = titleOf(anchor)
            val count = COUNT.find(anchor.text())?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 0
            val existing = found[key]
            if (existing == null) {
                found[key] = AlbumCard(url = href, title = title, cover = cover, count = count)
            } else {
                if (existing.cover == null && cover != null) {
                    found[key] = existing.copy(cover = cover)
                }
                if (existing.count == 0 && count > 0) {
                    val updated = found[key] ?: existing
                    found[key] = updated.copy(count = count)
                }
            }
            if (found.size >= 240) break
        }
        return found.values.toList()
    }

    private fun titleOf(anchor: Element): String {
        val heading = anchor.selectFirst("h1,h2,h3,h4,h5,[class*=title],[class*=name]")
        val candidates = listOf(
            anchor.attr("title"),
            heading?.text().orEmpty(),
            anchor.selectFirst("img")?.attr("alt").orEmpty(),
            anchor.text()
        )
        for (candidate in candidates) {
            val clean = clean(candidate)
            if (clean.isNotEmpty() && clean.length <= 110) return clean
        }
        return "Album"
    }

    private fun clean(raw: String): String {
        return raw.replace(Regex("\\s+"), " ").trim()
    }

    /**
     * Single pictures and videos as cards.
     *
     * The site's search answers with item pages (`/i/<id>`, `/v/<id>`) rather than
     * albums, so an album-only reader sees an empty page where a browser sees results.
     * Each item becomes a one-file card; tapping it opens the file itself.
     */
    private fun itemCardsOf(document: Document, base: String): List<AlbumCard> {
        val found = LinkedHashMap<String, AlbumCard>()
        for (anchor in document.select("a[href]")) {
            val href = anchor.attr("abs:href")
            if (href.isBlank() || !Trust.isSiteUrl(href)) continue
            val path = Trust.parse(href)?.path ?: continue
            if (!ITEM_PATH.matches(path)) continue
            val cover = coverOf(anchor)
            // A link with neither a picture nor a name is navigation, not a result.
            if (cover == null && clean(anchor.text()).isEmpty()) continue
            val key = path.lowercase()
            if (found.containsKey(key)) continue
            val title = titleOf(anchor).ifBlank {
                if (path.contains("/v/") || path.contains("/video/")) "Video" else "Photo"
            }
            found[key] = AlbumCard(url = href, title = title, cover = cover, count = 1)
            if (found.size >= 120) break
        }
        return found.values.toList()
    }

    private fun coverOf(anchor: Element): String? {
        var image = anchor.selectFirst("img")
        if (image == null) {
            val parent = anchor.parent()
            if (parent != null) image = parent.selectFirst("img")
        }
        if (image == null) return null
        val nodes = listOf(
            image.attr("data-src"),
            image.attr("data-original"),
            image.attr("data-lazy-src"),
            image.attr("src"),
            firstFromSrcset(image.attr("srcset"))
        )
        for (node in nodes) {
            if (node.isBlank()) continue
            val absolute = absolute(node, anchor)
            if (absolute != null && Trust.isMediaUrl(absolute)) return absolute
        }
        return null
    }

    private fun firstFromSrcset(value: String): String {
        if (value.isBlank()) return ""
        return value.split(',').firstOrNull()?.trim()?.substringBefore(' ').orEmpty()
    }

    private fun absolute(raw: String, context: Element): String? {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("http")) return trimmed
        if (trimmed.startsWith("//")) return "https:$trimmed"
        val base = context.baseUri().ifBlank { Trust.HOME_URL }
        return try {
            java.net.URI(base).resolve(trimmed).toString()
        } catch (error: Throwable) {
            null
        }
    }

    private fun navOf(document: Document): Map<String, String> {
        val out = LinkedHashMap<String, String>()
        for (anchor in document.select("a[href]")) {
            val label = clean(anchor.text()).lowercase()
            if (label.isEmpty() || label.length > 24 || label !in NAV_WORDS) continue
            val href = anchor.attr("abs:href")
            if (!Trust.isSiteUrl(href)) continue
            if (!out.containsKey(label)) out[label] = href
        }
        return out
    }

    private fun tagsOf(document: Document): List<TagLink> {
        val out = LinkedHashMap<String, TagLink>()
        for (anchor in document.select("a[href]")) {
            val href = anchor.attr("abs:href")
            if (!Trust.isSiteUrl(href)) continue
            val path = Trust.parse(href)?.path ?: continue
            val match = TAG_PATH.find(path) ?: continue
            if (out.containsKey(href)) continue
            val label = clean(anchor.text()).ifBlank { match.groupValues[1] }
            out[href] = TagLink(label = label, url = href)
            if (out.size >= 120) break
        }
        return out.values.toList()
    }
}

/**
 * The last feed, on disk.
 *
 * A cold start used to be a spinner: the grid only existed once the network answered.
 * Keeping the cards means the home screen paints immediately and refreshes behind the
 * user, which is the difference between "an app" and "a browser".
 */
object FeedStore {

    private const val LAST_URL = "feed:last-url"
    private const val TAGS_KEY = "struct:tags"
    private const val NAV_KEY = "struct:nav"
    private const val PAGE_PREFIX = "struct:page:"

    /** Anything older than this is shown, then refreshed underneath. */
    const val FRESH_MS = 30L * 60L * 1000L

    /** Tags the site has shown so far, kept across launches. */
    fun saveTags(tags: List<TagLink>) {
        if (tags.isEmpty()) return
        try {
            val array = JSONArray()
            tags.forEach { tag -> array.put(JSONObject().put("label", tag.label).put("url", tag.url)) }
            DiskCache.writeText(TAGS_KEY, array.toString())
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    fun tags(): List<TagLink> {
        val text = DiskCache.readText(TAGS_KEY) ?: return emptyList()
        return try {
            val array = JSONArray(text)
            val out = ArrayList<TagLink>(array.length())
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val url = item.optString("url")
                if (!Trust.isSiteUrl(url)) continue
                out.add(TagLink(label = item.optString("label"), url = url))
            }
            out
        } catch (error: Throwable) {
            emptyList()
        }
    }

    fun saveNav(nav: Map<String, String>) {
        if (nav.isEmpty()) return
        try {
            val json = JSONObject()
            nav.forEach { (key, value) -> json.put(key, value) }
            DiskCache.writeText(NAV_KEY, json.toString())
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    fun nav(): Map<String, String> {
        val text = DiskCache.readText(NAV_KEY) ?: return emptyMap()
        return try {
            val json = JSONObject(text)
            val out = LinkedHashMap<String, String>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = json.optString(key)
                if (Trust.isSiteUrl(value)) out[key] = value
            }
            out
        } catch (error: Throwable) {
            emptyMap()
        }
    }

    /** One section page (cards, title, nav, tags) on disk, keyed by its address. */
    fun savePage(url: String, title: String, cards: List<AlbumCard>, nav: Map<String, String>, tags: List<TagLink>) {
        if (url.isBlank() || cards.isEmpty()) return
        try {
            DiskCache.writeText(PAGE_PREFIX + url, encode(url, title, cards, nav, tags))
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    fun readPage(url: String): Snapshot? {
        val text = DiskCache.readText(PAGE_PREFIX + url) ?: return null
        val snapshot = decode(text, url) ?: return null
        // A cached page must be the page it was asked for; a different address means the
        // stored copy belongs to something else, which is a miss.
        val stored = snapshot.url
        if (stored.isNotBlank() && !stored.trimEnd('/').equals(url.trimEnd('/'), ignoreCase = true)) {
            return null
        }
        return snapshot
    }

    fun save(url: String, title: String, cards: List<AlbumCard>, nav: Map<String, String>, tags: List<TagLink>) {
        if (cards.isEmpty()) return
        try {
            DiskCache.writeText(key(url), encode(url, title, cards, nav, tags))
            DiskCache.writeText(LAST_URL, url)
            savePage(url, title, cards, nav, tags)
            saveTags(tags)
            saveNav(nav)
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    private fun encode(
        url: String,
        title: String,
        cards: List<AlbumCard>,
        nav: Map<String, String>,
        tags: List<TagLink>
    ): String {
        val json = JSONObject()
            .put("url", url)
            .put("title", title)
            .put("at", System.currentTimeMillis())
            .put("cards", JSONArray().apply { cards.forEach { put(it.toJson()) } })
            .put("nav", JSONObject().apply { nav.forEach { (key, value) -> put(key, value) } })
            .put(
                "tags",
                JSONArray().apply {
                    tags.forEach { tag ->
                        put(JSONObject().put("label", tag.label).put("url", tag.url))
                    }
                }
            )
        return json.toString()
    }

    fun last(): Snapshot? {
        val url = DiskCache.readText(LAST_URL) ?: return null
        return read(url)
    }

    fun read(url: String): Snapshot? {
        val text = DiskCache.readText(key(url)) ?: return null
        return decode(text, url)
    }

    private fun decode(text: String, url: String): Snapshot? {
        return try {
            val json = JSONObject(text)
            val array = json.optJSONArray("cards") ?: return null
            val cards = ArrayList<AlbumCard>(array.length())
            for (index in 0 until array.length()) {
                AlbumCard.fromJson(array.optJSONObject(index))?.let { cards.add(it) }
            }
            if (cards.isEmpty()) return null
            val navJson = json.optJSONObject("nav")
            val nav = LinkedHashMap<String, String>()
            if (navJson != null) {
                val keys = navJson.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val value = navJson.optString(key)
                    if (Trust.isSiteUrl(value)) nav[key] = value
                }
            }
            val tagsJson = json.optJSONArray("tags")
            val tags = ArrayList<TagLink>()
            if (tagsJson != null) {
                for (index in 0 until tagsJson.length()) {
                    val item = tagsJson.optJSONObject(index) ?: continue
                    val tagUrl = item.optString("url")
                    if (!Trust.isSiteUrl(tagUrl)) continue
                    tags.add(TagLink(item.optString("label"), tagUrl))
                }
            }
            Snapshot(
                url = json.optString("url").ifBlank { url },
                title = json.optString("title"),
                cards = cards,
                nav = nav,
                tags = tags,
                at = json.optLong("at", 0L)
            )
        } catch (error: Throwable) {
            null
        }
    }

    data class Snapshot(
        val url: String,
        val title: String,
        val cards: List<AlbumCard>,
        val nav: Map<String, String>,
        val tags: List<TagLink>,
        val at: Long
    )

    private fun key(url: String): String = "feed:$url"
}
