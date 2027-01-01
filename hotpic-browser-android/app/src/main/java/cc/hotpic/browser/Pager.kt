package cc.hotpic.browser

import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.URI

/**
 * Where the next page of a list is, worked out from the page that is already on screen.
 *
 * This exists because every previous pager in this app *guessed*: it tried `?page=2`, then
 * `/page/2`, then asked a WebView to scroll. Three reports of "pagination is still broken"
 * later, the honest position is that guessing cannot be verified from here — the site can
 * change its markup without a code change on our side — so the rules that decide the next
 * address live in one place, are written against the conventions list pages actually use,
 * and are covered by tests over markup rather than by hope.
 *
 * The order is deliberate, from the most explicit statement a page can make to the least:
 *
 * 1. `rel=next` — the page saying "this is the next one".
 * 2. A pager control whose *text* says next (`Next`, `›`, `»`, `Older`).
 * 3. A numbered pager, including one that keeps its number in an attribute rather than in
 *    the address (`data-page="3"`), which no earlier version could follow.
 * 4. A "load more" control, with its own address when it has one (`data-url`, `href`).
 * 5. Nothing — reported as nothing, rather than papered over with a guess.
 *
 * Deliberately free of Android and of [Trust]: it is a pure function of HTML and a base
 * address, so CI can test it in a plain JVM run.
 */
object Pager {

    /**
     * What a page says about the next one.
     *
     * [next] is an address to fetch; [more] is a control's address (a load-more endpoint,
     * which sometimes needs the page number appended); [rule] names the rule that produced
     * [next] or [more]; [trace] is one line per rule tried, for the diagnostics screen.
     */
    data class Discovery(
        val next: String? = null,
        val more: String? = null,
        val rule: String = "none",
        val trace: String = "pager: none found"
    )

    private val PAGE_IN_QUERY = Regex(
        "[?&](?:page|paged|pg|p|pageNum|pagenum|page_no|start)=(\\d+)",
        RegexOption.IGNORE_CASE
    )
    private val PAGE_IN_PATH = Regex("/page/(\\d+)/?$", RegexOption.IGNORE_CASE)
    private val NUMBER = Regex("^\\d{1,5}$")
    private val PAGE_ATTRIBUTES = listOf("data-page", "data-paged", "data-page-number", "data-pagenum")
    private val MORE_ATTRIBUTES = listOf("data-url", "data-href", "data-next", "data-endpoint", "data-action-url")

    /**
     * Where the list is after a page arrived.
     *
     * The address wins when it carries a number, because it is the only statement about
     * where the page sits in the list; otherwise the next number is the previous one plus
     * one. The app used to add one unconditionally, which drifted the moment a prefetched
     * page was applied out of order and made the pager ask for a page it already had.
     */
    fun advance(previous: Int, answeredUrl: String?): Int =
        pageNumber(answeredUrl) ?: (previous + 1)

    /** The page number an address carries: `?page=2`, `/page/2`, `?paged=2`, `?p=2`. */
    fun pageNumber(url: String?): Int? {
        if (url.isNullOrBlank()) return null
        val query = PAGE_IN_QUERY.find(url) ?: PAGE_IN_PATH.find(url)
        return query?.groupValues?.getOrNull(1)?.toIntOrNull()
    }

    /**
     * Addresses to try for page [number] of [url].
     *
     * The four spellings the site could plausibly use. Kept here, not in the repository,
     * because "which addresses count as page two" is the same question as "what did the
     * page itself say", and both belong in one tested place.
     */
    fun withPage(url: String, number: Int): List<String> {
        if (url.isBlank() || number <= 0) return emptyList()
        val out = LinkedHashSet<String>()
        val trimmed = url.trimEnd('/')
        // A list already carrying a page number gets that number *rewritten*, not a second
        // one appended: `?page=2&page=4` is a query no server promises to read the same way,
        // and it would have been the shape this app sent whenever a pager kept its numbers
        // in an attribute.
        val existing = PAGE_IN_QUERY.find(url)
        if (existing != null) {
            val lead = existing.value.first()
            val parameter = existing.value.drop(1).substringBefore('=')
            val rewritten = url.replaceRange(existing.range, "$lead$parameter=$number")
            out.add(rewritten)
        } else if (url.contains('?')) {
            out.add("$url&page=$number")
            out.add("$url&paged=$number")
        } else {
            out.add("$url?page=$number")
            out.add("$url?paged=$number")
            out.add("$trimmed/?page=$number")
        }
        out.add("$trimmed/page/$number")
        out.add("$trimmed/page/$number/")
        return out.toList()
    }

    fun discover(document: Document, pageUrl: String): Discovery {
        // A list with no number in its address is page one, not page zero: otherwise its
        // own "1" link counts as the next page and the pager walks in place.
        val current = pageNumber(pageUrl) ?: 1
        val lines = ArrayList<String>(5)

        fun href(element: Element): String {
            val raw = element.absUrl("href").ifBlank { element.attr("href") }
            return raw.trim()
        }

        fun usable(candidate: String?): Boolean =
            !candidate.isNullOrBlank() && sameSite(candidate, pageUrl) && !samePage(candidate, pageUrl)

        // 1. The page's own statement.
        try {
            val explicit = document.selectFirst("link[rel=next], a[rel=next]")
            val candidate = explicit?.let { href(it) }
            lines.add("rel=next -> ${candidate?.let { short(it) } ?: "none"}")
            if (usable(candidate)) return Discovery(candidate!!, null, "rel=next", lines.joinToString("\n"))
        } catch (error: Throwable) {
            lines.add("rel=next -> unreadable")
        }

        // 2. A pager control whose words say next.
        try {
            var sawControl = false
            for (element in document.select(
                "a.next, a.next-page, a.nextpostslink, li.next a, .pagination a, .pager a, .hp-pager a, " +
                    "a[aria-label], button, a[class*=next], a[id*=next]"
            )) {
                val text = element.text().trim().lowercase()
                val label = element.attr("aria-label").lowercase()
                val title = element.attr("title").lowercase()
                val rel = element.attr("rel").lowercase()
                val saysNext = rel == "next" || text == "next" || text == "next page" ||
                    text == "older" || text == "\u203a" || text == "\u00bb" || text == ">" ||
                    label.contains("next") || title.contains("next")
                if (!saysNext) continue
                sawControl = true
                val candidate = href(element)
                if (usable(candidate)) {
                    lines.add("pager next -> ${short(candidate)}")
                    return Discovery(candidate, null, "pager", lines.joinToString("\n"))
                }
            }
            lines.add("pager next -> ${if (sawControl) "control without an address" else "none"}")
        } catch (error: Throwable) {
            lines.add("pager next -> unreadable")
        }

        // 3. A numbered pager: the smallest number above this page, whether the address
        // carries it or an attribute does. The attribute case is the one that was invisible
        // to every earlier version: a pager drawn by script often links to `#` and keeps
        // the number in `data-page`.
        var best: String? = null
        var bestNumber = Int.MAX_VALUE
        try {
            val numberedSelector = "a[href], " + PAGE_ATTRIBUTES.joinToString(", ") { "[$it]" }
            for (element in document.select(numberedSelector)) {
                val attribute = PAGE_ATTRIBUTES.firstNotNullOfOrNull { name ->
                    element.attr(name).trim().takeIf { it.isNotEmpty() }
                }
                if (attribute != null && NUMBER.matches(attribute)) {
                    val number = attribute.toInt()
                    if (number > current && number < bestNumber) {
                        val synthesized = withPage(pageUrl, number).firstOrNull()
                        if (synthesized != null) {
                            best = synthesized
                            bestNumber = number
                        }
                    }
                    continue
                }
                val candidate = href(element)
                if (!sameSite(candidate, pageUrl)) continue
                val number = pageNumber(candidate) ?: continue
                if (number <= current || number >= bestNumber) continue
                if (!usable(candidate)) continue
                best = candidate
                bestNumber = number
            }
            lines.add("numbered -> ${best?.let { short(it) } ?: "none"}")
            if (best != null) return Discovery(best, null, "numbered", lines.joinToString("\n"))
        } catch (error: Throwable) {
            lines.add("numbered -> unreadable")
        }

        // 4. A "load more" control with its own address: the address is the answer, and it
        // is often not a page number at all (`?load=more`, an AJAX endpoint).
        try {
            var sawControl = false
            for (element in document.select("a, button, [data-url], [data-href], [data-next], [data-endpoint]")) {
                val marker = (element.className() + " " + element.id() + " " +
                    element.text().lowercase()).lowercase()
                val looksLikeMore = marker.contains("load-more") || marker.contains("loadmore") ||
                    marker.contains("load_more") || marker.contains("see-more") ||
                    marker.contains("more-btn") || marker.contains("show-more") ||
                    element.text().trim().equals("load more", true) ||
                    element.text().trim().equals("more", true)
                if (!looksLikeMore) continue
                sawControl = true
                val fromAttribute = MORE_ATTRIBUTES.firstNotNullOfOrNull { name ->
                    val raw = element.attr(name).trim()
                    if (raw.isEmpty() || raw == "#") return@firstNotNullOfOrNull null
                    // Resolved against the page's own address: a load-more control usually
                    // carries a path, and a path is not a site until it is made absolute.
                    element.absUrl(name).ifBlank { raw }
                }
                val candidate = fromAttribute ?: href(element).takeIf { it.isNotBlank() && it != "#" }
                if (candidate != null && sameSite(candidate, pageUrl) && !samePage(candidate, pageUrl)) {
                    lines.add("more -> ${short(candidate)}")
                    return Discovery(null, candidate, "more", lines.joinToString("\n"))
                }
            }
            lines.add("more -> ${if (sawControl) "control without an address" else "none"}")
        } catch (error: Throwable) {
            lines.add("more -> unreadable")
        }

        return Discovery(null, null, "none", lines.joinToString("\n"))
    }

    /**
     * How many of [cards] are not in [known].
     *
     * This is the one number that separates "the next page" from "the same page again",
     * and the distinction is the whole of the paging bug this app kept shipping: a list
     * that ignores `?page=2` answers with the page already on screen, and an app that calls
     * any non-empty answer progress stops there and reports "no more albums".
     */
    fun fresh(cards: List<String>, known: Set<String>): Int =
        cards.asSequence().filter { it !in known }.distinct().count()

    /**
     * Whether an answer is the *next page*, rather than this page with a few new albums on it.
     *
     * This is the distinction the phone's report finally made unavoidable. `/t/hotpic?page=2`
     * answered with the 49 albums already on screen plus two the site had published since the
     * cached copy was written; "any new album" counted that as page two, so the pager moved
     * to page three, where every address answered the same way, every address was then marked
     * useless, and the list never grew again.
     *
     * A real next page shares almost nothing with the page on screen. A front page that has
     * merely gained a few albums shares nearly all of it. The threshold is a third of the
     * answer, with a floor of three so a tiny list can still page.
     */
    fun isProgress(cards: List<String>, known: Set<String>): Boolean {
        if (cards.isEmpty()) return false
        // The numerator counts each album once — a page that lists the same album three
        // times carries one new album, not three. The denominator stays the number of slots
        // the page actually has, so a repeat cannot lower the bar it has to clear: three
        // slots holding one album need three new albums, and have one.
        val fresh = fresh(cards, known)
        // Never demand more than the page has: a two-album page two is still page two.
        return fresh >= minOf(maxOf(3, cards.size / 3), cards.size)
    }

    /**
     * The site asks the load-more control for the next batch; most such endpoints want the
     * page number as a parameter even when their own address has one already.
     */
    fun moreAddresses(more: String, number: Int): List<String> {
        val out = LinkedHashSet<String>()
        out.add(more)
        out.addAll(withPage(more, number))
        return out.toList()
    }

    private fun short(url: String): String {
        val path = try {
            URI(url).rawPath ?: url
        } catch (error: Throwable) {
            url
        }
        val query = try {
            URI(url).rawQuery
        } catch (error: Throwable) {
            null
        }
        return if (query.isNullOrBlank()) path else "$path?$query"
    }

    /** True when two addresses point at the same page, ignoring a trailing slash and hash. */
    fun samePage(a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        return normalize(a) == normalize(b)
    }

    private fun normalize(url: String): String =
        url.substringBefore('#').trimEnd('/').lowercase()

    /** The same site as [base]: same registrable name, `www` and scheme ignored. */
    fun sameSite(candidate: String?, base: String?): Boolean {
        val host = hostOf(candidate) ?: return false
        val anchor = hostOf(base) ?: return false
        return registrable(host) == registrable(anchor)
    }

    private fun hostOf(url: String?): String? {
        if (url.isNullOrBlank()) return null
        return try {
            val uri = URI(url)
            val scheme = uri.scheme?.lowercase()
            if (scheme != "http" && scheme != "https") return null
            uri.host?.lowercase()?.removePrefix("www.")
        } catch (error: Throwable) {
            null
        }
    }

    private fun registrable(host: String): String {
        val parts = host.split('.')
        return if (parts.size >= 2) parts.takeLast(2).joinToString(".") else host
    }
}
