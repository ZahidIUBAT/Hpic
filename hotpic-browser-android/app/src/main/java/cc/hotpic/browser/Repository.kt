package cc.hotpic.browser

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import org.jsoup.Jsoup
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CountDownLatch
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

/**
 * The app's memory of HotPic.
 *
 * One headless [SiteEngine] serves every screen, the home feed is kept in
 * order, and recently opened albums stay in an LRU so paging back and forth is
 * instant. Everything here runs on the main thread.
 */
object Repository {

    private const val SECTION_TTL_MS = 5L * 60L * 1000L

    private const val FEED_SCROLL_LIMIT = 8
    /** How long one "load more" may spend guessing addresses before giving up. */
    /** How long the paging lock may be held before it is treated as lost. */
    private const val PAGING_LEASE_MS = 25_000L
    private const val PAGE_BUDGET_MS = 12_000L

    /** How long the tag-graph fallback may spend before the engine gets its turn. */
    private const val WALK_BUDGET_MS = 6_000L
    /** The whole site-search sweep gets this long before it reports what it tried. */
    private const val SEARCH_BUDGET_MS = 15_000L
    private const val ALBUM_CACHE_SIZE = 24
    private const val MAX_ITEMS_TO_RESOLVE = 400
    /** Automatic retries of item pages that answered with nothing. */
    private const val MAX_RESOLVE_RETRIES = 3

    /** Pages an on-screen tile asked for ahead of the album's own queue. */
    private val urgentTargets: MutableSet<String> = Collections.synchronizedSet(HashSet<String>())
    private const val ENGINE_FALLBACK_MS = 30000L
    private const val MAX_ENGINE_RESOLVE = 24

    private val handler = Handler(Looper.getMainLooper())

    @Volatile
    private var engine: SiteEngine? = null

    private var appContext: Context? = null

    /** Human readable reason the engine could not be created, if any. */
    @Volatile
    var initError: String? = null
        private set

    val feed = ArrayList<AlbumCard>()
    var feedTitle: String = "HotPic"
        private set
    var feedUrl: String = Trust.HOME_URL
        private set
    var nav: Map<String, String> = emptyMap()
        private set

    private var feedScrolls = 0

    /** Where the home list continues, and which page we are on. */
    private var nextPageUrl: String? = null

    /** A "load more" control's own address, when the last page published one. */
    private var feedMore: String? = null

    /** Tags already walked for albums, so the graph fallback keeps moving forward. */
    private val tagWalkSeen = LinkedHashSet<String>()
    private var pageNumber = 1

    /**
     * The next home page, fetched quietly in advance.
     *
     * The list pages are server-rendered and the reader is usually a whole page away from
     * the bottom, so the page after the last one can be ready before it is asked for.
     * Nothing is shown from it until "load more": it is a warm cache, not a change.
     */
    private val pendingPages = ArrayDeque<FeedFetcher.Page>(2)
    private var warmingPage = false

    /**
     * True while the grid shows a *view* — bookmarks, a page read in the site view —
     * rather than one of the site's own paged lists.
     */
    private var feedIsView = false

    /**
     * What the list on screen is, and therefore what "more" means.
     *
     * Every caller of [loadMoreFeed] (the home grid, the album pager) used to get the
     * home list's next page, whatever was actually on screen: after a search, scrolling
     * to the bottom appended the front page's albums under the results. The source is
     * recorded when the list is installed, and the paging follows it.
     */
    enum class Source { HOME, SECTION, SEARCH, VIEW }

    private var feedSource = Source.HOME

    /** What the list on screen is, for screens that need to know how it pages. */
    val source: Source get() = feedSource

    /**
     * Which page of *this* list is on screen.
     *
     * The home feed and a section keep their own counters — installing a section starts at
     * one, while the home list keeps counting — so the footer asks per list instead of
     * reading one shared number and lying about whichever list it is not.
     */
    fun pageOf(sectionUrl: String?): Int =
        if (sectionUrl != null && feedSource == Source.SECTION) {
            sectionPages[sectionUrl] ?: 1
        } else {
            pageNumber
        }

    /**
     * Bumped whenever the nav row would draw differently.
     *
     * The home screen rebuilds the chip row from this instead of re-inflating a dozen
     * TextViews per load: a refresh that changed nothing in the row still reset its scroll
     * position, which is the row jumping back to its first chip for no reason.
     */
    @Volatile
    private var navGeneration = 0
    val navVersion: Int get() = navGeneration
    private fun navChanged() {
        navGeneration += 1
    }

    /** The search address that answered, and where it continues. */
    private var searchBase: String? = null
    private var searchNext: String? = null
    private var searchPages = 0
    private var searchQuery: String = ""

    /** The same, per section: which page each open section is showing. */
    private val sectionPages = HashMap<String, Int>()
    private var feedLoading = false
    private var pagingSince = 0L

    /** The deferred, low-priority warm-up for the list on screen. See [schedulePrefetch]. */
    private var prefetchToken = 0
    private var prefetchSoon: Runnable = Runnable { }
    private const val PREFETCH_DELAY_MS = 250L

    /**
     * Takes the "a page is loading" lock, and breaks it when it has been held too long.
     *
     * Every paging call answers `false, null` while `feedLoading` is set, so a single
     * callback that never arrives - a thread that died, an engine job dropped during a
     * rotation - locked paging for the rest of the session: the grid simply stopped
     * growing and nothing on screen said why. A lease expires; a lock does not.
     */
    private fun beginPaging(): Boolean {
        val now = System.currentTimeMillis()
        if (feedLoading) {
            if (now - pagingSince < PAGING_LEASE_MS) return false
            CrashGuard.note("paging-lease-expired")
        }
        feedLoading = true
        pagingSince = now
        return true
    }
    private var feedError: String? = null

    private class Section(
        val title: String,
        val cards: List<AlbumCard>,
        val nav: Map<String, String>,
        val at: Long,
        /** The site's own next-page link for this list, when it has one. */
        val next: String? = null,
        /** A "load more" control's own address, when the page carries one. */
        val more: String? = null,
        /** What the last page of this list said about its own pager. */
        val pager: String = ""
    )

    /**
     * Addresses that answered with the albums already on screen.
     *
     * The site ignores page numbers on some lists — `/t/hotpic?page=2` answers with
     * `/t/hotpic` — and every scroll used to spend its whole budget re-learning that.
     */
    private val deadPageUrls = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()

    /**
     * Section pages already read, so tapping between categories is instant.
     *
     * Twenty-four, not twelve: with twelve, the chips a thumb can reach from either end of
     * the nav row evicted each other, and the "cache" missed on exactly the back-and-forth
     * a user does while comparing two categories.
     */
    private val sections = object : LinkedHashMap<String, Section>(24, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Section>?): Boolean =
            size > 24
    }

    /**
     * The cards this app already holds for a section, without reading the disk.
     *
     * The screen paints from this before asking for anything, so a tab that has been
     * visited once switches in the same frame as the tap.
     */
    fun cachedSection(url: String): List<AlbumCard>? =
        sections[url]?.cards?.takeIf { it.isNotEmpty() }

    /** Sections that answered nothing; their chip is hidden instead of failing again. */
    private val deadSections = HashMap<String, Long>()

    /** A section that failed twice is skipped for a while, not forever. */
    private const val DEAD_FOR_MS = 10 * 60 * 1000L
    private val sectionFailures = HashMap<String, Int>()

    private var tagsSeen: List<TagLink> = emptyList()

    /** Tags the site exposed on the last page it loaded. */
    /**
     * Adds tags seen on a page to the list the app offers.
     *
     * The home page only advertises a few; every album page carries its own, and those are
     * what make the tag list useful instead of decorative.
     */
    fun learnTags(found: List<TagLink>) {
        if (found.isEmpty()) return
        val known = LinkedHashMap<String, TagLink>()
        for (tag in tagsSeen) known[tag.url] = tag
        var changed = false
        for (tag in found) {
            if (tag.url.isBlank() || tag.label.isBlank()) continue
            if (known.containsKey(tag.url)) continue
            known[tag.url] = tag
            changed = true
        }
        if (!changed) return
        tagsSeen = known.values.take(60)
        navChanged()
        val snapshot = tagsSeen
        resolver.execute { FeedStore.saveTags(snapshot) }
    }

    fun tags(): List<TagLink> {
        if (tagsSeen.isNotEmpty()) return tagsSeen
        return engine?.tags.orEmpty()
    }

    /**
     * Paging state, printed by Diagnostics above the last report.
     *
     * Source-aware, because a tag section and the home feed keep different state and the
     * report used to print the home feed's numbers while the user was looking at a
     * section — which is how "page number: 1, next: not known" was shown for a list that
     * had in fact answered one address.
     */
    val pagerDebug: String
        get() {
            val builder = StringBuilder()
            builder.append("source: ").append(feedSource).append(", feed: ")
                .append(shortAddress(feedUrl.ifBlank { "-" })).append('\n')
            val section = sections[feedUrl]
            if (section != null) {
                builder.append("section page: ").append(sectionPages[feedUrl] ?: 1)
                    .append(", next: ").append(section.next?.let { shortAddress(it) } ?: "none")
                    .append(", control: ").append(section.more?.let { shortAddress(it) } ?: "none")
                    .append('\n')
                if (section.pager.isNotBlank()) {
                    builder.append("section pager: ").append(section.pager.replace("\n", " | ")).append('\n')
                }
            } else {
                builder.append("page number: ").append(pageNumber)
                    .append(", next page url: ").append(nextPageUrl?.let { shortAddress(it) } ?: "not known")
                    .append(", control: ").append(feedMore?.let { shortAddress(it) } ?: "none")
                    .append('\n')
            }
            builder.append("albums on screen: ").append(feed.size)
            if (deadPageUrls.isNotEmpty()) {
                builder.append(", ignored addresses: ").append(deadPageUrls.size)
            }
            builder.append('\n').append("last page: ").append(pagerNote.replace("\n", " | "))
            return builder.toString()
        }

    /** The hidden engine, for screens that need to ask the live page a question. */
    val engineHandle: SiteEngine? get() = engine

    fun isDeadSection(url: String): Boolean {
        val until = deadSections[url] ?: return false
        if (System.currentTimeMillis() < until) return true
        deadSections.remove(url)
        return false
    }

    data class Suggestion(
        val label: String,
        val subtitle: String,
        val query: String,
        val url: String?
    )

    /**
     * What the phone already knows about a query: its tags and the albums it has seen.
     * Suggestions are free — no request — which is what makes the search screen feel
     * instant even before anything is typed.
     */
    fun suggestions(text: String): List<Suggestion> {
        val needle = text.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val out = ArrayList<Suggestion>()
        for (tag in tags()) {
            if (!tag.label.lowercase().contains(needle)) continue
            out.add(Suggestion(tag.label, "Tag on HotPic", tag.label, tag.url))
            if (out.size >= 6) break
        }
        val seen = HashSet<String>()
        val pools = ArrayList<Collection<AlbumCard>>()
        for (card in Bookmarks.all()) {
            if (!card.title.lowercase().contains(needle)) continue
            if (!seen.add(card.url)) continue
            out.add(Suggestion(card.title, "Bookmark", card.title, card.url))
        }
        pools.add(feed)
        for (section in sections.values) pools.add(section.cards)
        for (pool in pools) {
            for (card in pool) {
                if (!card.title.lowercase().contains(needle)) continue
                if (!seen.add(card.url)) continue
                out.add(Suggestion(card.title, "Album", card.title, card.url))
                if (out.size >= 16) break
            }
        }
        return out
    }

    private val albums = object : LinkedHashMap<String, AlbumPayload>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, AlbumPayload>?): Boolean {
            if (size <= ALBUM_CACHE_SIZE) return false
            // The side tables are keyed by the same addresses; leaving them behind was a
            // slow leak of one URL per album per session, plus a list of file URLs each.
            eldest?.let { entry ->
                forget(entry.key)
                forget(entry.value.pageUrl)
            }
            return true
        }
    }

    private fun forget(url: String) {
        galleryFiles.remove(url)
        resolved.remove(url)
        progress.remove(url)
        if (resolved.size > 400) resolved.clear()
    }

    private val waiting = HashMap<String, MutableList<(AlbumPayload?) -> Unit>>()
    private val prefetching = HashSet<String>()

    /** Item pages are read off the main thread; six at a time is plenty. */
    private val resolver = Executors.newFixedThreadPool(8)

    /**
     * Two more threads for a page the user is looking at right now.
     *
     * Without them a tile the user is staring at waits behind the 399 other pages of the
     * same album, which is what a blank grid after scrolling actually is.
     */
    private val urgent = Executors.newFixedThreadPool(2)

    /**
     * Album pages get their own threads.
     *
     * Resolving an album's item pages can queue hundreds of reads; when those shared the
     * pool with the album read itself, opening an album waited behind the resolution of
     * the album before it — "swipe, then wait, then reload". Four threads, separate.
     */
    private val albumsPool = Executors.newFixedThreadPool(4)

    /**
     * One thread for album-cache writes.
     *
     * A resolved album is rewritten several times while it fills in, and a payload of a
     * few hundred items is a few hundred kilobytes of JSON. Doing that on the main thread
     * (where `merge` runs) was a stutter per merge.
     */
    private val disk = Executors.newSingleThreadExecutor()
    private val resolving = HashSet<String>()
    private val resolved = HashSet<String>()
    private val progress = HashMap<String, Pair<Int, Int>>()
    private val albumListeners = CopyOnWriteArrayList<(String) -> Unit>()
    private val galleryFiles = HashMap<String, List<String>>()
    /** Search route learned from the site's own form, filled lazily. */
    @Volatile
    private var searchTemplate: String? = Settings.searchTemplate

    fun init(context: Context) {
        if (engine != null) return
        CrashGuard.note("repository-init")
        appContext = context.applicationContext
        try {
            SiteEngine.warmHosts()
            engine = SiteEngine(WebView(context))
            initError = null
            hydrate()
            // Learn the site's search form now, off the main thread, so the first search
            // is one request instead of a sweep of twelve guessed addresses.
            resolver.execute { rememberSearchTemplate() }
            // Which numbered CDN answers today: asked in the background and remembered, so
            // no grid, tile or clip ever waits on a DNS lookup to find out.
            Trust.refreshCdnHost()
        } catch (error: Throwable) {
            engine = null
            initError = "${error.javaClass.simpleName}: ${error.message ?: "no details"}"
        }
    }

    /** Paints the last feed from disk before any network request is made. */
    private fun hydrate() {
        if (feed.isNotEmpty()) return
        if (tagsSeen.isEmpty()) tagsSeen = try { FeedStore.tags() } catch (error: Throwable) { emptyList() }
        if (nav.isEmpty()) nav = try { FeedStore.nav() } catch (error: Throwable) { emptyMap() }
        val snapshot = try {
            FeedStore.last()
        } catch (error: Throwable) {
            null
        } ?: return
        feed.clear()
        feed.addAll(snapshot.cards)
        feedTitle = snapshot.title
        feedUrl = snapshot.url
        nav = if (snapshot.nav.isNotEmpty()) snapshot.nav else FeedStore.nav()
        sections[snapshot.url] = Section(snapshot.title, snapshot.cards, snapshot.nav, snapshot.at)
        tagsSeen = if (snapshot.tags.isNotEmpty()) snapshot.tags else FeedStore.tags()
        CrashGuard.note("feed-hydrated")
    }

    /**
     * Moves the engine WebView into a screen's hidden host.
     *
     * The engine only needs to be attached to a window for layout-sensitive
     * page scripts (lazy loading, scroll handlers); it is always invisible.
     */
    fun host(container: ViewGroup) {
        var current = engine
        val owner = current?.webView?.context as? Activity
        if (owner != null && owner.isDestroyed) {
            // The screen that created the engine is gone; its WebView must go too.
            current?.destroy()
            engine = null
            try {
                current = SiteEngine(WebView(container.context))
                engine = current
                initError = null
            } catch (error: Throwable) {
                engine = null
                current = null
                initError = "${error.javaClass.simpleName}: ${error.message ?: "no details"}"
            }
        }
        val view = current?.webView ?: return
        (view.parent as? ViewGroup)?.removeView(view)
        container.removeAllViews()
        view.alpha = 0f
        container.addView(
            view,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
    }

    /**
     * Removes the shared engine from [container], and only from that container.
     *
     * The WebView is one instance moved between screens. The old version removed it from
     * whatever parent it had, so a screen being destroyed could pull the engine out of the
     * screen that was still visible (and still using it).
     */
    fun detach(container: View?) {
        val view = engine?.webView ?: return
        val parent = view.parent
        if (container != null) {
            if (parent !== container) return
        }
        (parent as? ViewGroup)?.removeView(view)
    }

    val isReady: Boolean get() = engine != null
    val blockedCount: Int get() = AdBlocker.blockCount.get()

    fun cached(url: String?): AlbumPayload? {
        if (url == null) return null
        return albums[url]
    }

    fun put(payload: AlbumPayload) {
        albums[payload.pageUrl] = payload
    }

    /** True while a first feed page has never arrived. */
    val feedEmpty: Boolean get() = feed.isEmpty()

    /**
     * Loads (or extends) the home feed. [refresh] starts over from the site's
     * home page; otherwise the current list page is scrolled further down.
     */
    fun loadFeed(refresh: Boolean, callback: (Boolean, String?) -> Unit) {
        val engine = engine ?: run {
            callback(false, "Engine not ready")
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        if (refresh || feed.isEmpty()) {
            feedScrolls = 0
            // A list page is server-rendered: read the HTML instead of paying for a
            // WebView navigation, a settle delay and a script injection.
            val startedAt = System.currentTimeMillis()
            resolver.execute {
                val fast = try {
                    FeedFetcher.fetch(Trust.HOME_URL, Trust.HOME_URL)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    if (fast != null && fast.cards.size >= 2) {
                        install(fast.cards, fast.title, fast.url, fast.nav, fast.tags)
                        nextPageUrl = fast.next
                        feedMore = fast.more
                        pagerNote = fast.pager
                        pageNumber = 1
                        feedLoading = false
                        feedError = null
                        Perf.record("feed-http", System.currentTimeMillis() - startedAt)
                        warmNextPage()
                        callback(true, null)
                    } else {
                        loadFeedFromEngine(engine, callback)
                    }
                }
            }
            return
        }

        feedScrolls = (feedScrolls + 1).coerceAtMost(FEED_SCROLL_LIMIT)
        // The engine path pages by scrolling; the HTTP next-page link does not apply.
        nextPageUrl = null
        val onPage: (SiteEngine.Page?) -> Unit = { page ->
            feedLoading = false
            if (page == null) {
                callback(false, "Can't load more right now.")
            } else {
                val added = merge(page.albums)
                if (added > 0) prefetchNewAlbums()
                callback(added > 0, if (added == 0) "No more albums." else null)
            }
        }
        val current = engine.currentUrl
        if (current != null && samePage(current, feedUrl)) {
            engine.more(1, onPage)
        } else {
            engine.request(feedUrl, feedScrolls, SiteEngine.PRIORITY_HIGH, onPage)
        }
    }

    /** The old path, kept for pages that are rendered by script after all. */
    /**
     * The next page of the home list.
     *
     * The site publishes a pager, so "load more" is a page request, not a scroll: the
     * link the page itself carries (`rel=next`, a pager link, or the next number in the
     * pager) is fetched over plain HTTP and merged into the feed. Only when the site
     * offers no pageable list at all does the engine's scrolling path get a turn, which
     * keeps lazily-loaded lists working. Each page read is written to the structure
     * cache, so a page visited once is never fetched twice.
     */
    /**
     * Fetches the next page of the home list in the background.
     *
     * Only the home list is warmed, and only from the addresses the site itself uses
     * (`rel=next`, then `?page=N`, `/page/N`), so a section or a search never receives
     * the front page's cards. Failure is silent: the button still works on its own.
     */
    fun warmNextPage() {
        if (warmingPage || pendingPages.size >= 2) return
        if (feed.isEmpty() || feedIsView) return
        // Only the home list is warmed: a section or a search has its own next page, and
        // warming the front pages there is exactly how the wrong albums got appended.
        if (feedSource != Source.HOME) return
        val listUrl = feedUrl.ifBlank { Trust.HOME_URL }
        if (!samePage(listUrl, Trust.HOME_URL)) return
        warmingPage = true
        val candidates = LinkedHashSet<String>()
        nextPageUrl?.let { candidates.add(it) }
        val from = pageNumber + 1
        val base = listUrl.trimEnd('/')
        for (number in from..(from + 2)) {
            candidates.addAll(pagedVariants(base, number))
            candidates.add("$base/page/$number")
            candidates.add("$base/page/$number/")
        }
        val referer = listUrl
        resolver.execute {
            var found: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (url in candidates) {
                if (System.currentTimeMillis() > deadline) break
                if (!Trust.isSiteUrl(url)) continue
                val page = try {
                    FeedFetcher.fetch(url, referer)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) continue
                // The first page and the home page are the same list: not "more".
                if (samePage(page.url, listUrl)) continue
                found = page
                break
            }
            val result = found
            handler.post {
                if (!samePage(feedUrl.ifBlank { Trust.HOME_URL }, listUrl)) {
                    // The list changed while this ran; the page belongs to another list.
                    pendingPages.clear()
                } else if (result != null && pendingPages.none { samePage(it.url, result.url) }) {
                    // Keep up to two pages ready: two presses of "more" without a wait.
                    if (pendingPages.size >= 2) pendingPages.removeFirst()
                    pendingPages.addLast(result)
                }
                warmingPage = false
            }
        }
    }

    /**
     * The addresses a list could continue at, for one page number.
     *
     * An address that already carries a query string needs `&page=`, not `?page=` — the
     * old builder produced `/search?q=x?page=2`, which is a search for the literal text
     * "x?page=2". Both spellings and both `/page/N` shapes are offered, because the site
     * has used each of them at some point.
     */
    /**
     * The addresses to try for page [number] of [url].
     *
     * Moved to [Pager] when paging became something the app proves rather than guesses:
     * "which addresses count as page two" and "what did the page itself say" are one
     * question, and they are answered in one tested place.
     */
    private fun pagedVariants(url: String, number: Int): List<String> = Pager.withPage(url, number)

    /** What "more" means depends on the list that is on screen. */
    fun loadMoreFeed(callback: (Boolean, String?) -> Unit) {
        when (feedSource) {
            Source.SEARCH -> loadMoreSearch(callback)
            Source.SECTION -> {
                val section = feedUrl.ifBlank { Trust.HOME_URL }
                if (sections.containsKey(section)) loadMoreSection(section, callback)
                else pageWithEngine(section, callback)
            }
            Source.VIEW -> pageWithEngine(feedUrl.ifBlank { Trust.HOME_URL }, callback)
            Source.HOME -> loadMoreHome(callback)
        }
    }

    /** The next page of the search results on screen. */
    private fun loadMoreSearch(callback: (Boolean, String?) -> Unit) {
        val base = searchBase
        if (base == null || !Trust.isSiteUrl(base)) {
            callback(false, "No more results.")
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        val number = searchPages + 1
        val candidates = LinkedHashSet<String>()
        searchNext?.let { candidates.add(it) }
        candidates.addAll(pagedVariants(base, number))
        // The albums already on screen, read on this thread: "the same page again" is the
        // failure a guessed page parameter produces, and it has to be told apart from
        // "there is no next page".
        val known = feed.mapTo(HashSet(feed.size * 2)) { it.url }
        CrashGuard.note("search-more")
        resolver.execute {
            var found: FeedFetcher.Page? = null
            var answered: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (url in candidates) {
                if (System.currentTimeMillis() > deadline) break
                if (!Trust.isSiteUrl(url)) continue
                val page = try {
                    FeedFetcher.fetch(url, Trust.HOME_URL)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) continue
                answered = page
                // A guessed `?page=N` that the site ignored answers with page one again.
                // Taking that as the next page is why a search looked like it had one page:
                // the merge added nothing and the grid said "no more results".
                if (page.cards.any { it.url !in known }) {
                    found = page
                    break
                }
            }
            val result = found
            val seen = answered
            handler.post {
                feedLoading = false
                if (result == null) {
                    // Keep whatever next link the site did publish: it may page in a way the
                    // guessed addresses do not cover.
                    searchNext = seen?.next ?: searchNext
                    callback(false, "No more results.")
                    return@post
                }
                searchPages = number
                searchNext = result.next
                if (result.url.isNotBlank()) searchBase = result.url
                val added = merge(result.cards)
                if (added > 0) {
                    prefetchNewAlbums()
                    prefetchCovers()
                }
                lastSearchReport += "\nmore: ${result.url.substringAfter("hotpic.cc")} -> ${result.cards.size}"
                callback(added > 0, if (added == 0) "No more results." else null)
            }
        }
    }

    private fun loadMoreHome(callback: (Boolean, String?) -> Unit) {
        if (feedIsView) {
            callback(false, "No more albums.")
            return
        }
        val trace = StringBuilder("more from ${feedUrl.substringAfter("hotpic.cc")}\n")
        trace.append(pagerNote.replace("\n", "\n  ")).append('\n')
        // The lock is taken before the warmed page is taken off the queue.
        //
        // The order was the other way round: the page was popped, then the call was refused
        // because another request held the lock, and the warmed page — a full network round
        // trip already paid for — was gone. The next "load more" then started from nothing.
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        val warmed = pendingPages.removeFirstOrNull()
        if (warmed != null) {
            applyFeedPage(warmed, callback)
            return
        }
        val candidates = LinkedHashSet<String>()
        nextPageUrl?.let { candidates.add(it) }
        val from = pageNumber + 1
        val base = feedUrl.ifBlank { Trust.HOME_URL }.trimEnd('/')
        // The control the last page named comes before any guessed page number.
        feedMore?.let { candidates.addAll(Pager.moreAddresses(it, from)) }
        for (number in from..(from + 2)) {
            candidates.addAll(pagedVariants(base, number))
        }
        val referer = feedUrl.ifBlank { Trust.HOME_URL }
        // Read on this thread, before the work moves off it: "the same page again" is what
        // a pager that ignores `?page=N` answers with, and it has to be told apart from
        // "there is no next page". Search has done this since 1.38.2; the home feed did
        // not, so its first stalled page ended the list.
        val known = feed.mapTo(HashSet(feed.size * 2)) { it.url }
        resolver.execute {
            var found: FeedFetcher.Page? = null
            var answered: FeedFetcher.Page? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS
            for (url in candidates) {
                if (System.currentTimeMillis() > deadline) break
                if (!Trust.isSiteUrl(url)) continue
                if (url in deadPageUrls) {
                    trace.append(shortAddress(url)).append(" -> skipped, it answered with this page before\n")
                    continue
                }
                val started = System.currentTimeMillis()
                val page = try {
                    FeedFetcher.fetch(url, referer)
                } catch (error: Throwable) {
                    null
                }
                trace.append(url.substringAfter("hotpic.cc").ifBlank { "/" })
                trace.append(" -> ").append(page?.cards?.size ?: 0)
                if (page != null && page.cards.isNotEmpty()) {
                    trace.append(" (").append(page.cards.count { it.url !in known }).append(" new)")
                }
                trace.append('\n')
                if (page == null || page.cards.isEmpty()) continue
                answered = page
                if (Pager.isProgress(page.cards.map { it.url }, known)) {
                    Perf.record("page-http", System.currentTimeMillis() - started)
                    found = page
                    break
                }
                // The same page again: this address is not a pager on this list.
                deadPageUrls.add(url)
                if (deadPageUrls.size > 400) deadPageUrls.clear()
            }
            val result = found
            val seen = answered
            handler.post {
                if (result != null) {
                    lastPageReport = trace.toString()
                    applyFeedPage(result, callback)
                    return@post
                }
                // Keep the site's own next link if it published one, so the next attempt
                // follows it instead of guessing another page number.
                seen?.next?.let { nextPageUrl = it }
                // Nothing usable at the addresses guessed from the current list. Before
                // asking the engine to scroll, try the list the site actually publishes:
                // a hero front page has no page two, and paging has to happen on the
                // album list the front page links to.
                // What the page itself said about its pager goes into the report either
                // way: "no pager at all" and "a pager that led nowhere" are different
                // faults, and this is the line that tells them apart.
                if (seen != null) trace.append(seen.pager.replace("\n", "\n  ")).append('\n')
                seen?.more?.let { feedMore = it }
                val listUrl = albumListLink(nav)
                if (listUrl != null && !samePage(listUrl, feedUrl)) {
                    trace.append("adopting ").append(listUrl.substringAfter("hotpic.cc")).append('\n')
                    resolver.execute {
                        val list = try {
                            FeedFetcher.fetch(listUrl, Trust.HOME_URL)
                        } catch (error: Throwable) {
                            null
                        }
                        handler.post {
                            if (list == null || list.cards.isEmpty()) {
                                // The site did not answer where its own navigation pointed.
                                continuePaging(trace, callback)
                                return@post
                            }
                            lastPageReport = trace.toString()
                            feedLoading = false
                            feedUrl = list.url.ifBlank { listUrl }
                            nextPageUrl = list.next
                            feedMore = list.more
                            pagerNote = list.pager
                            pageNumber = 1
                            val added = merge(list.cards)
                            if (added > 0) {
                                prefetchNewAlbums()
                                prefetchCovers()
                            }
                            val page = list
                            resolver.execute {
                                FeedStore.savePage(page.url, page.title, page.cards, page.nav, page.tags)
                            }
                            callback(true, null)
                        }
                    }
                    return@post
                }
                // Neither the page numbers nor the site's own control answered. Before
                // asking a WebView to scroll, try the address the page named, then grow the
                // list from the site's own graph.
                continuePaging(trace, callback)
            }
        }
    }

    /**
     * The last chance before a WebView, in the order of how much the site has told us.
     *
     * 1. **The address the page named** — a "load more" control's own `data-url`/`href`,
     *    asked for with and without the page number, because such endpoints differ.
     * 2. **The site's own graph** — a tag page is a list of albums like any other. When a
     *    list has no page two at all (a curated front page, a finished category), walking
     *    the tags the same page linked is the only way the grid can keep growing without
     *    inventing an address. Every tag is walked once per app run.
     * 3. **The engine** — click the pager or scroll the real page, for lists drawn by script.
     *
     * Everything tried is appended to the report the diagnostics screen prints, including
     * the answer each address gave, so a failure names itself instead of being one more
     * report of "pagination is broken".
     */
    private fun continuePaging(trace: StringBuilder, callback: (Boolean, String?) -> Unit) {
        val control = feedMore
        val nextNumber = pageNumber + 1
        val referer = feedUrl.ifBlank { Trust.HOME_URL }
        resolver.execute {
            if (control != null) {
                val known = feed.mapTo(HashSet(feed.size * 2)) { it.url }
                val until = System.currentTimeMillis() + WALK_BUDGET_MS
                for (address in Pager.moreAddresses(control, nextNumber)) {
                    if (System.currentTimeMillis() > until) break
                    if (!Trust.isSiteUrl(address)) continue
                    val page = try {
                        FeedFetcher.fetch(address, referer)
                    } catch (error: Throwable) {
                        null
                    }
                    trace.append("more ").append(shortAddress(address)).append(" -> ")
                        .append(page?.cards?.size ?: 0)
                    if (page != null && page.cards.isNotEmpty()) {
                        val fresh = page.cards.count { it.url !in known }
                        trace.append(" (").append(fresh).append(" new)")
                        if (fresh > 0) {
                            trace.append('\n')
                            handler.post {
                                lastPageReport = trace.toString()
                                applyFeedPage(page, callback)
                            }
                            return@execute
                        }
                    }
                    trace.append('\n')
                }
            }
            val walked = walkTags(trace)
            if (walked != null) {
                handler.post {
                    lastPageReport = trace.toString()
                    feedLoading = false
                    mergeAndSave(walked)
                    callback(true, null)
                }
                return@execute
            }
            handler.post {
                lastPageReport = trace.toString()
                feedLoading = false
                // A list that pages by script has only one honest reader: the page itself.
                pageWithEngine(feedUrl, callback)
            }
        }
    }

    /**
     * Reads one tag page nobody has read yet, and returns it when it carried a new album.
     *
     * This is not paging in the site's sense — it is the app refusing to end a list at its
     * first page when the site has more albums one link away. Blocking; called off the
     * main thread.
     */
    private fun walkTags(trace: StringBuilder): FeedFetcher.Page? {
        val pool = tags().filter { it.url.isNotBlank() && Trust.isSiteUrl(it.url) }
        if (pool.isEmpty()) {
            trace.append("tags -> none known\n")
            return null
        }
        // Every tag has been walked at least once: the graph is exhausted, not the list.
        if (pool.all { it.url in tagWalkSeen }) {
            trace.append("tags -> all ${pool.size} walked\n")
            return null
        }
        val referer = feedUrl.ifBlank { Trust.HOME_URL }
        val known = feed.mapTo(HashSet(feed.size * 2)) { it.url }
        // A walk is a fallback, not a crawl: two tag pages and a few seconds, or a slow
        // network turns one "load more" into a spinner the watchdog kills.
        val until = System.currentTimeMillis() + WALK_BUDGET_MS
        var tried = 0
        for (tag in pool) {
            if (tag.url in tagWalkSeen) continue
            if (tried >= 2 || System.currentTimeMillis() > until) break
            tried += 1
            tagWalkSeen.add(tag.url)
            val page = try {
                FeedFetcher.fetch(tag.url, referer)
            } catch (error: Throwable) {
                null
            }
            val fresh = page?.cards?.count { it.url !in known } ?: 0
            trace.append("tag ").append(tag.label.take(28)).append(" -> ")
                .append(page?.cards?.size ?: 0).append(" (").append(fresh).append(" new)\n")
            if (page != null && fresh > 0 && Pager.isProgress(page.cards.map { it.url }, known)) {
                if (tagWalkSeen.size > 300) tagWalkSeen.clear()
                return page
            }
        }
        return null
    }

    /** Merges a page that is not "page N of this list" — a tag page — and caches it. */
    private fun mergeAndSave(page: FeedFetcher.Page) {
        val added = merge(page.cards)
        if (added > 0) {
            prefetchNewAlbums()
            prefetchCovers()
        }
        if (page.tags.isNotEmpty()) learnTags(page.tags)
        val url = page.url
        val title = page.title
        val cards = page.cards
        val navLinks = page.nav
        val tagsFound = page.tags
        resolver.execute { FeedStore.savePage(url, title, cards, navLinks, tagsFound) }
    }

    private fun shortAddress(url: String): String {
        val path = url.substringAfter("hotpic.cc", "")
        return path.ifBlank { url }
    }

    /** Merges one already-fetched list page into the feed and caches it. */
    private fun applyFeedPage(page: FeedFetcher.Page, callback: (Boolean, String?) -> Unit) {
        feedLoading = false
        // The number in the address, when there is one.
        //
        // This used to be a blind `pageNumber += 1`, so a warmed page three applied while
        // the counter still said one left the pager asking for "page two" — four times in
        // a row — while the grid already held three pages. The counter is the app's memory
        // of where it is in the list, and the address is the only authority for it.
        pageNumber = Pager.advance(pageNumber, page.url)
        nextPageUrl = page.next
        feedMore = page.more
        pagerNote = page.pager
        val added = merge(page.cards)
        if (added > 0) {
            prefetchNewAlbums()
            prefetchCovers()
        }
        val url = page.url
        val title = page.title
        val cards = page.cards
        val navLinks = page.nav
        val tags = page.tags
        resolver.execute { FeedStore.savePage(url, title, cards, navLinks, tags) }
        // Warm the page after this one, so the next "load more" is ready too.
        warmNextPage()
        handler.post { callback(added > 0, if (added == 0) "No more albums." else null) }
    }

    /**
     * The fallback pager: let the engine find the way forward on the real page.
     *
     * It tries the site's pager link, then a "load more" button, then a scroll, and
     * reports which one worked. When it navigated to a link, the page it landed on is
     * read over HTTP in the background so the next "load more" can skip the engine.
     */
    private fun pageWithEngine(listUrl: String, callback: (Boolean, String?) -> Unit) {
        val engine = engine ?: run {
            callback(false, "No more albums.")
            return
        }
        CrashGuard.note("page-engine")
        val started = System.currentTimeMillis()
        // Two rounds, not one. The phone's report shows the site's forward control being a
        // button (`page-button` in the speed list) whose handler appends a batch: a single
        // click that has not painted yet is not the end of a list, and neither is a click
        // that appends fewer albums than the grid expects. A second attempt, after the
        // engine has settled and pushed the page again, is the difference between "no more"
        // and "not yet".
        fun finish(ok: Boolean, message: String?, method: String, added: Int) {
            val detail = engine.lastPagerDetail
            lastPageReport = lastPageReport.trimEnd('\n') +
                "\nengine: " + method + " -> " + (if (added >= 0) "$added new" else "nothing") +
                "\n  control: " + detail.take(220) + "\n"
            callback(ok, message)
        }

        fun attempt(round: Int) {
            engine.nextPage { page, method ->
                val cards = page?.albums.orEmpty()
                Perf.record("page-" + method + (if (round > 1) "-retry" else ""), System.currentTimeMillis() - started)
                if (cards.isEmpty()) {
                    // "busy"/"error" are transient: reporting them as the end of the list
                    // is what made one busy moment stop the grid from ever growing again.
                    val transient = method == "busy" || method == "error"
                    if (!transient && round < 2 && method == "button") {
                        handler.postDelayed({ attempt(round + 1) }, 1200L)
                        return@nextPage
                    }
                    finish(false, if (transient) "Couldn't load more right now." else "No more albums.", method, -1)
                    return@nextPage
                }
                val added = merge(cards)
                if (added > 0) {
                    prefetchNewAlbums()
                    prefetchCovers()
                }
                val landed = page?.url
                if (method == "link" && landed != null && Trust.isSiteUrl(landed)) {
                    val referer = feedUrl
                    resolver.execute {
                        val next = try {
                            FeedFetcher.fetch(landed, referer)?.next
                        } catch (error: Throwable) {
                            null
                        }
                        if (next != null) handler.post { nextPageUrl = next }
                    }
                }
                // Nothing new from a control that exists: the site may simply be slow to
                // paint the batch its own script asked for. Ask it again before saying no.
                if (added == 0 && round < 2 && (method == "button" || method == "none")) {
                    handler.postDelayed({ attempt(round + 1) }, 1200L)
                    return@nextPage
                }
                finish(added > 0, if (added == 0) "No more albums." else null, method, added)
            }
        }
        val run: () -> Unit = { attempt(1) }
        val current = engine.currentUrl
        if (current != null && samePage(current, listUrl)) {
            run()
        } else {
            // The engine is showing something else: point it at the list first, so the
            // pager it finds belongs to this list and not to another screen.
            engine.request(listUrl, 0, SiteEngine.PRIORITY_HIGH) { opened ->
                if (opened == null) {
                    callback(false, "Couldn't load more right now.")
                } else {
                    run()
                }
            }
        }
    }

    private fun loadFeedFromEngine(engine: SiteEngine, callback: (Boolean, String?) -> Unit) {
        val startedAt = System.currentTimeMillis()
        engine.request(Trust.HOME_URL, 0, SiteEngine.PRIORITY_HIGH) { home ->
            if (home == null) {
                feedLoading = false
                feedError = "Can't reach HotPic. Check the connection and retry."
                callback(false, feedError)
                return@request
            }
            // The home page may be a hero page with a single featured album; in that
            // case follow its own "albums" navigation entry.
            val direct = home.albums
            if (direct.size >= 2) {
                install(direct, home.title, home.url, home.nav, home.tags)
                feedLoading = false
                Perf.record("feed-engine", System.currentTimeMillis() - startedAt)
                callback(true, null)
                return@request
            }
            val next = albumListLink(home.nav)
            if (next == null) {
                feedLoading = false
                feedError = "No albums found on the home page."
                callback(false, feedError)
                return@request
            }
            engine.request(next, 0, SiteEngine.PRIORITY_HIGH) { list ->
                feedLoading = false
                if (list == null) {
                    feedError = "Can't load the album list."
                    callback(false, feedError)
                } else {
                    install(list.albums, list.title, list.url, list.nav, list.tags)
                    feedError = if (feed.isEmpty()) "No albums found." else null
                    Perf.record("feed-engine", System.currentTimeMillis() - startedAt)
                    callback(feed.isNotEmpty(), feedError)
                }
            }
        }
    }

    /** The site's own link to the full album list, under whatever name it uses. */
    private fun albumListLink(nav: Map<String, String>): String? {
        val preferred = listOf(
            "albums", "album", "all", "latest", "recent", "new", "gallery", "popular", "explore"
        )
        for (key in preferred) {
            nav[key]?.let { return it }
        }
        return nav.entries.firstOrNull { it.key.contains("album") }?.value
    }

    private fun install(
        cards: List<AlbumCard>,
        title: String,
        url: String,
        links: Map<String, String>,
        tags: List<TagLink> = emptyList(),
        /** Search results are a view, not a new home feed: never overwrite the snapshot. */
        persist: Boolean = true,
        source: Source = Source.HOME
    ) {
        // Warmed pages belong to the list they were fetched for.
        pendingPages.clear()
        // A list that has just been installed is on its first page.
        pageNumber = 1
        feedSource = source
        feedIsView = source == Source.VIEW || !persist
        feed.clear()
        merge(cards)
        // Prefetching starts after the first paint, not before it.
        //
        // Forty covers and eight album pages queued at install time is a burst the phone
        // pays for while the user is looking at the list that just appeared — and until
        // 1.41 the covers shared their thread pool with the grid, so the burst was visible
        // as tiles that stayed grey. A quarter of a second is enough for the visible
        // bindings to have asked for what they need; the smaller numbers are enough to
        // make the first scroll cheap.
        schedulePrefetch()
        if (searchTemplate == null) resolver.execute { rememberSearchTemplate() }
        if (title.isNotBlank()) feedTitle = title
        if (!persist) {
            nav = links
            navChanged()
            return
        }
        feedUrl = if (url.isNotBlank()) url else Trust.HOME_URL
        nav = links
        navChanged()
        if (tags.isNotEmpty()) tagsSeen = tags
        if (cards.isNotEmpty()) {
            val savedTitle = feedTitle
            val savedUrl = feedUrl
            val savedNav = links
            val savedTags = tagsSeen
            val snapshot = cards.toList()
            resolver.execute {
                FeedStore.save(savedUrl, savedTitle, snapshot, savedNav, savedTags)
            }
        }
    }

    /**
     * Draws a list the app already has — bookmarks, for instance — in the album grid.
     * Like search, this is a view: it never replaces the saved home feed.
     */
    fun showCards(cards: List<AlbumCard>, title: String) {
        if (cards.isEmpty()) return
        install(cards, title, "", nav, persist = false, source = Source.VIEW)
    }

    /**
     * Queues the work nobody is waiting for, after the frame that shows the list.
     *
     * Every install replaces the list, so every install cancels the previous schedule: a
     * burst for a list the user has already left is exactly the traffic that made switching
     * feel slow.
     */
    private fun schedulePrefetch() {
        if (!Settings.preload) return
        prefetchToken += 1
        val token = prefetchToken
        handler.removeCallbacks(prefetchSoon)
        prefetchSoon = Runnable {
            // A newer list has been installed: this burst belongs to a list nobody is
            // looking at any more.
            if (token != prefetchToken) return@Runnable
            prefetchCovers(limit = 12)
            prefetchAlbums(limit = 4)
        }
        handler.postDelayed(prefetchSoon, PREFETCH_DELAY_MS)
    }

    /** Fetches the first few albums in the background: opening them then costs nothing. */
    private fun prefetchAlbums(limit: Int = 8) {
        if (!Settings.preload) return
        val targets = feed.take(limit).map { it.url }.filter { !albums.containsKey(it) }
        val referer = feedUrl
        for (url in targets) {
            if (!prefetching.add(url)) continue
            resolver.execute {
                val fetched = try {
                    AlbumFetcher.fetch(url, referer)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    prefetching.remove(url)
                    if (fetched == null || albums.containsKey(url)) return@post
                    val payload = payloadFrom(url, fetched)
                    if (payload.items.isEmpty()) return@post
                    albums[url] = payload
                    cacheWrite(payload)
                    prefetchImages(payload.items, 18, url)
                }
            }
        }
    }

    /** Warms the first screenful of covers so the grid paints as it scrolls in. */
    fun prefetchCovers(limit: Int = 40) {
        if (!Settings.preload) return
        val items = feed.mapNotNull { card ->
            val cover = card.cover ?: return@mapNotNull null
            MediaItem(url = cover, kind = KIND_IMAGE, title = card.title)
        }
        if (items.isEmpty()) return
        prefetchImages(items, limit, feedUrl)
    }

    /**
     * Runs a search and installs the result as the feed.
     *
     * This used to be engine-first, which was the wrong order: the hidden WebView cannot
     * be asked a question cheaply and a wrong guess looked exactly like "no results".
     * Now the order is the one the site itself rewards:
     *
     *  1. **Tag pages over plain HTTP.** Categories are read this way and always work, so
     *     any tag whose name contains the query is a real result set — the site is tag
     *     driven, this is its native search.
     *  2. **Site search URLs over HTTP** (`/search?q=`, `?s=`, … and a template learned
     *     from an earlier success). The first one that answers with albums wins and its
     *     shape is remembered, so the next search is a single request.
     *  3. **Albums already on the phone** whose title matches.
     *  4. The hidden engine, only as the last resort.
     *
     * Every attempt is recorded in [lastSearchReport]; the status panel and Diagnostics
     * print it, so an empty search states what was tried instead of guessing.
     */
    fun search(query: String, callback: (Boolean, String?) -> Unit) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            callback(false, "Type something to search for.")
            return
        }
        CrashGuard.note("search")
        // A new query starts its own paging: the previous search's next page belongs to
        // the previous search.
        searchBase = null
        searchNext = null
        searchPages = 0
        resolver.execute {
            // One home-page read now saves a sweep of guessed URLs below. Cheap, cached by
            // the disk cache, and only until it succeeds.
            if (searchTemplate == null) rememberSearchTemplate()
            val trace = ArrayList<String>()
            val found = LinkedHashMap<String, AlbumCard>()
            val needle = trimmed.lowercase()
            val slug = slugOf(trimmed)

            // 1. Tag pages. A near-exact tag match is the site's own answer.
            val tagHits = tags().filter { tag ->
                val name = tag.label.lowercase()
                val tail = tag.url.trimEnd('/').substringAfterLast('/').lowercase()
                name.contains(needle) || (slug.isNotEmpty() && tail == slug) ||
                    (needle.length >= 3 && name.contains(needle, ignoreCase = true))
            }.sortedBy { if (it.label.equals(trimmed, true)) 0 else 1 }.take(3)
            for (tag in tagHits) {
                val page = FeedFetcher.fetch(tag.url, Trust.HOME_URL)
                val cards = page?.cards.orEmpty()
                trace.add("tag ${tag.label}: ${cards.size} albums")
                if (cards.isNotEmpty() && searchBase == null) {
                    // A tag page is a paged list like any other: remember it so "more"
                    // can continue the results instead of appending the front page. The
                    // *first* page that answered is the base; a later tag page would
                    // restart the results from a different list.
                    searchBase = page?.url?.takeIf { it.isNotBlank() } ?: tag.url
                    searchNext = page?.next
                    searchPages = 1
                }
                for (card in cards) found.putIfAbsent(card.url, card)
            }

            // 2. Site search URLs — only if the tags did not already answer. The whole
            //    sweep is budgeted: a search must answer or fail, never hang.
            if (found.isEmpty()) {
                val deadline = System.currentTimeMillis() + SEARCH_BUDGET_MS
                for (url in searchCandidates(trimmed).take(8)) {
                    if (System.currentTimeMillis() > deadline) {
                        trace.add("stopped after ${SEARCH_BUDGET_MS / 1000}s")
                        break
                    }
                    val page = FeedFetcher.fetch(url, Trust.HOME_URL)
                    val cards = page?.cards.orEmpty()
                    trace.add("${url.substringAfter("hotpic.cc").ifBlank { url }} -> ${cards.size}")
                    if (cards.isNotEmpty()) {
                        rememberSearchTemplate(url, trimmed)
                        searchBase = page?.url?.takeIf { it.isNotBlank() } ?: url
                        searchNext = page?.next
                        searchPages = 1
                        for (card in cards) found.putIfAbsent(card.url, card)
                        break
                    }
                }
            }

            // 3. Albums already on this phone.
            if (found.isEmpty()) {
                val local = localMatches(trimmed)
                if (local.isNotEmpty()) {
                    trace.add("on this phone: ${local.size} albums")
                    for (card in local) found.putIfAbsent(card.url, card)
                }
            }

            lastSearchReport = "\"$trimmed\"\n" + trace.joinToString("\n")

            if (found.isNotEmpty()) {
                val cards = found.values.toList()
                searchQuery = trimmed
                if (searchPages == 0) searchPages = 1
                handler.post {
                    install(
                        cards, "Search: $trimmed", "", nav,
                        persist = false, source = Source.SEARCH
                    )
                    callback(true, null)
                }
                return@execute
            }

            // 4. The hidden engine, last.
            val engine = engine
            if (engine == null) {
                handler.post {
                    callback(
                        false,
                        "Nothing found for \"$trimmed\".\nTried:\n" +
                            trace.joinToString("\n") + "\n\nThe reader was not ready."
                    )
                }
                return@execute
            }
            handler.post {
                engineSearch(engine, searchCandidates(trimmed), trimmed) { ok, message ->
                    if (ok) {
                        lastSearchReport = "\"$trimmed\" (engine)\n" + trace.joinToString("\n")
                        callback(true, null)
                    } else {
                        val list = trace.takeIf { it.isNotEmpty() }?.joinToString("\n") ?: "engine only"
                        callback(
                            false,
                            "Nothing found for \"$trimmed\".\nTried:\n$list\n\n" +
                                "If the site asks for an account, sign in from the menu."
                        )
                    }
                }
            }
        }
    }

    /** Remembers a search address that the site itself produced (from the site view). */
    fun learnSearchAddress(template: String) {
        if (!Trust.isSiteUrl(template.replace("%s", "x"))) return
        saveTemplate(template)
        lastSearchReport = "learned from the site: $template"
        CrashGuard.note("search-template-learned")
    }

    /** Last search: the query and what each attempt answered (Diagnostics). */
    var lastSearchReport: String = "no search yet"

    /**
     * What the last "load more" tried, in order, and what each attempt answered.
     *
     * Shown in Diagnostics so a report about paging carries facts: which addresses were
     * guessed, which answered, and how many of those albums were already on screen.
     */
    @Volatile
    var lastPageReport: String = "no paging yet"
        private set

    /** What the last list page said about its own pager: printed above every report. */
    @Volatile
    private var pagerNote: String = "pager: not read yet"

    private fun slugOf(query: String): String =
        query.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    /**
     * Keeps the shape of a search URL that worked, so the next search is one request.
     * Only the query part is replaced, and the result must still be a HotPic address.
     */
    private fun rememberSearchTemplate(working: String, query: String) {
        val encoded = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (error: Throwable) {
            query
        }
        val slug = slugOf(query)
        val template = when {
            encoded.isNotEmpty() && working.contains(encoded) -> working.replace(encoded, "%s")
            slug.isNotEmpty() && working.contains(slug) -> working.replace(slug, "%s")
            else -> return
        }
        if (template == working || template == searchTemplate) return
        if (!Trust.isSiteUrl(template.replace("%s", "x"))) return
        saveTemplate(template)
    }

    private fun engineSearch(
        engine: SiteEngine,
        candidates: List<String>,
        query: String,
        callback: (Boolean, String?) -> Unit
    ) {
        engine.search(query) { page ->
            val albums = page?.albums.orEmpty()
            if (albums.isNotEmpty()) {
                searchBase = page?.url?.takeIf { it.isNotBlank() } ?: searchBase
                searchPages = 1
                install(albums, "Search: $query", page?.url ?: "", page?.nav.orEmpty(),
                    persist = false, source = Source.SEARCH)
                callback(true, null)
                return@search
            }
            // Some searches answer with individual pictures instead of albums.
            val items = page?.items.orEmpty()
                .mapNotNull { link ->
                    if (!Trust.isSiteUrl(link.page)) return@mapNotNull null
                    AlbumCard(
                        url = link.page,
                        title = link.title ?: query,
                        cover = link.thumb,
                        count = 1
                    )
                }
            // One stray thumbnail is not a result; two links that share the query page
            // are worth showing.
            if (items.size >= 2) {
                searchPages = 1
                install(items, "Search: $query", page?.url ?: "", page?.nav.orEmpty(),
                    persist = false, source = Source.SEARCH)
                callback(true, null)
                return@search
            }
            // A script-rendered search can finish after the first settle: read the page
            // once more before declaring the engine empty-handed.
            handler.postDelayed({
                engine.more(0) { again ->
                    val late = again?.albums.orEmpty()
                    if (late.isNotEmpty()) {
                        install(late, "Search: $query", again?.url ?: "", again?.nav.orEmpty(), persist = false)
                        callback(true, null)
                    } else {
                        trySearch(engine, candidates, query, 0, ArrayList(), callback)
                    }
                }
            }, 1500L)
        }
    }

    private fun trySearch(
        engine: SiteEngine,
        candidates: List<String>,
        query: String,
        index: Int,
        tried: MutableList<String>,
        callback: (Boolean, String?) -> Unit
    ) {
        if (index >= candidates.size) {
            // Last resort: match what is already on the phone. Better than an empty
            // grid, and it costs no data.
            val local = localMatches(query)
            if (local.isNotEmpty()) {
                install(local, "Search: $query (from loaded albums)", feedUrl, nav,
                    source = Source.VIEW)
                callback(true, null)
                return
            }
            val list = tried.joinToString("\n") { it.substringAfter("hotpic.cc") }
            callback(
                false,
                "Nothing found for \"$query\".\nTried:\n$list\n\n" +
                    "If the site asks for an account, sign in from the menu."
            )
            return
        }
        val url = candidates[index]
        tried.add(url)
        engine.request(url, 0, SiteEngine.PRIORITY_HIGH) { page ->
            if (page != null && page.albums.isNotEmpty()) {
                searchBase = page.url
                searchPages = 1
                install(page.albums, "Search: $query", page.url, page.nav,
                    persist = false, source = Source.SEARCH)
                callback(true, null)
            } else {
                trySearch(engine, candidates, query, index + 1, tried, callback)
            }
        }
    }

    /** Album titles already in memory that contain the query. */
    private fun localMatches(query: String): List<AlbumCard> {
        val needle = query.trim().lowercase()
        if (needle.isEmpty()) return emptyList()
        val out = LinkedHashMap<String, AlbumCard>()
        val pools = ArrayList<Collection<AlbumCard>>()
        pools.add(feed)
        for (section in sections.values) pools.add(section.cards)
        for (payload in albums.values) {
            for (item in payload.items) {
                val title = item.title ?: continue
                if (!title.lowercase().contains(needle)) continue
                val page = item.page ?: continue
                out[page] = AlbumCard(url = page, title = title, cover = item.thumbUrl(), count = 1)
            }
        }
        for (pool in pools) {
            for (card in pool) {
                if (card.title.lowercase().contains(needle) && !out.containsKey(card.url)) {
                    out[card.url] = card
                }
            }
        }
        return out.values.take(60)
    }

    /** Every plausible way this site might answer a query, best first. */
    private fun searchCandidates(query: String): List<String> {
        val encoded = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (error: Throwable) {
            query
        }
        val slug = query.trim().lowercase().replace(Regex("\\s+"), "-")
        val out = LinkedHashSet<String>()
        searchTemplate?.let { template -> out.add(template.replace("%s", encoded)) }
        out.add("https://hotpic.cc/search?q=$encoded")
        out.add("https://hotpic.cc/search/?q=$encoded")
        out.add("https://hotpic.cc/search/$encoded")
        out.add("https://hotpic.cc/s?q=$encoded")
        out.add("https://hotpic.cc/t/$encoded")
        out.add("https://hotpic.cc/t/$slug")
        out.add("https://hotpic.cc/tags/$slug")
        out.add("https://hotpic.cc/tag/$slug")
        out.add("https://hotpic.cc/search?q=$encoded&type=album")
        // Common CMS shapes, in case this is not a bespoke route.
        out.add("https://hotpic.cc/?s=$encoded")
        out.add("https://hotpic.cc/index.php?s=$encoded")
        out.add("https://hotpic.cc/search?keyword=$encoded")
        return out.toList()
    }

    /**
     * The site's search form, read from the front page.
     *
     * It used to read `feedUrl`, which is empty on a fresh install - `Http.get("")` answers
     * null, the function gave up, and every search after that had to guess twelve URL
     * shapes because the one address the site actually uses was never learned. It also
     * took the first `input[name]` in the form, which on a form with a hidden token is not
     * the query field.
     *
     * Retried until it succeeds, and written to Settings so a restart keeps the answer.
     */
    private fun rememberSearchTemplate() {
        if (searchTemplate != null) return
        val home = try {
            Http.get(Trust.HOME_URL, Trust.HOME_URL)?.body
        } catch (error: Throwable) {
            null
        }
        if (!home.isNullOrBlank()) {
            try {
                val document = Jsoup.parse(home, Trust.HOME_URL)
                val form = document.selectFirst(
                    "form[role=search], form[action~=(?i)search], form[action~=(?i)find], form#search, .search form"
                )
                if (form != null) {
                    var action = form.absUrl("action")
                    if (action.isEmpty()) action = form.attr("action")
                    val field = searchFieldName(form)
                    if (action.startsWith("http")) {
                        val template = if (action.contains("?")) "$action&$field=%s" else "$action?$field=%s"
                        if (Trust.isSiteUrl(template.replace("%s", "x"))) {
                            saveTemplate(template)
                            return
                        }
                    }
                }
                // No form: the site's own navigation may still name its search page.
                val navSearch = document.selectFirst("a[href~=(?i)/search], a[href~=(?i)/find]")
                    ?.absUrl("href")
                if (!navSearch.isNullOrBlank() && Trust.isSiteUrl(navSearch)) {
                    saveTemplate(navSearch.trimEnd('/') + "?q=%s")
                    return
                }
            } catch (error: Throwable) {
                // Fall back to the fixed candidates; the next call tries again.
            }
        }
        val named = nav["search"]
        if (named != null && Trust.isSiteUrl(named)) {
            saveTemplate(named.trimEnd('/') + "?q=%s")
        }
    }

    /** The query field of a form: its search input, not its first hidden token. */
    private fun searchFieldName(form: org.jsoup.nodes.Element): String {
        val preferred = listOf(
            "input[type=search][name]", "input[name=q]", "input[name=s]",
            "input[name=query]", "input[name=keyword]", "input[name=term]", "input[name=search]"
        )
        for (selector in preferred) {
            val name = form.selectFirst(selector)?.attr("name")
            if (!name.isNullOrBlank()) return name
        }
        val text = form.select("input[type=text], input:not([type])").firstOrNull { input ->
            val name = input.attr("name")
            val lower = name.lowercase()
            name.isNotBlank() && !lower.startsWith("_") &&
                !lower.contains("token") && !lower.contains("csrf")
        }
        return text?.attr("name")?.ifBlank { null } ?: "q"
    }

    private fun saveTemplate(template: String) {
        if (template == searchTemplate) return
        searchTemplate = template
        Settings.searchTemplate = template
        CrashGuard.note("search-template")
    }

    /** Loads an arbitrary site page (a navigation chip, a random album list). */
    fun loadFeedFrom(url: String, callback: (Boolean, String?) -> Unit) {
        val engine = engine ?: run {
            callback(false, "Engine not ready")
            return
        }
        if (!Trust.isSiteUrl(url)) {
            callback(false, "That is not a HotPic link.")
            return
        }
        if (feedLoading) {
            callback(false, null)
            return
        }
        feedLoading = true
        feedScrolls = 0
        engine.request(url, 0, SiteEngine.PRIORITY_HIGH) { page ->
            feedLoading = false
            if (page == null) {
                callback(false, "Can't load that page.")
            } else {
                install(page.albums, page.title, page.url, page.nav, source = Source.VIEW)
                callback(feed.isNotEmpty(), if (feed.isEmpty()) "No albums on that page." else null)
            }
        }
    }

    /**
     * Opens one of the site's sections, trying the obvious variants of its address.
     *
     * The chips are built from the site's own navigation, but a guessed route such as
     * `/videos/` may really live at `/t/videos`. Trying both, then remembering which one
     * answered, is what makes a category work every time instead of most of the time.
     */
    fun loadSection(url: String, callback: (Boolean, String?, String?) -> Unit) {
        if (!Trust.isSiteUrl(url)) {
            callback(false, "That is not a HotPic link.", null)
            return
        }
        val cached = sections[url]
        if (cached != null) {
            val startedAt = System.currentTimeMillis()
            install(cached.cards, cached.title, url, cached.nav, source = Source.SECTION)
            Perf.record("section-cache", System.currentTimeMillis() - startedAt)
            callback(true, null, url)
            // A five-minute-old copy is good enough to show; refresh it quietly.
            if (System.currentTimeMillis() - cached.at > SECTION_TTL_MS) refreshSection(url)
            return
        }
        // The stored copy is read on the disk thread, not the caller's.
        //
        // This was `FeedStore.readPage(url)` inline: a file read, a JSON parse and a list
        // build for every section not yet in memory, on the main thread, between the tap
        // and the first frame. It is the other half of "switching tabs is laggy" — the
        // layout was fine, the thread was busy.
        val startedAt = System.currentTimeMillis()
        disk.execute {
            val stored = try {
                FeedStore.readPage(url)
            } catch (error: Throwable) {
                null
            }
            handler.post {
                if (stored != null && stored.cards.isNotEmpty()) {
                    sections[url] = Section(stored.title, stored.cards, stored.nav, stored.at)
                    install(stored.cards, stored.title, url, stored.nav, stored.tags,
                        source = Source.SECTION)
                    Perf.record("section-disk", System.currentTimeMillis() - startedAt)
                    callback(true, null, url)
                    // Older than half an hour: show it now, replace it quietly.
                    if (System.currentTimeMillis() - stored.at > FeedStore.FRESH_MS) refreshSection(url)
                    return@post
                }
                val engine = engine ?: run {
                    callback(false, "Engine not ready", null)
                    return@post
                }
                CrashGuard.note("section-open")
                trySection(engine, url, sectionAlternates(url), 0, callback)
            }
        }
    }

    /**
     * The next page of the section that is on screen.
     *
     * A section pages exactly like the home list — the site's own next link when it
     * publishes one, then the numbered guesses — but the result is merged into that
     * section's cache so the copy on disk keeps growing instead of being replaced.
     */
    fun loadMoreSection(url: String, callback: (Boolean, String?) -> Unit) {
        if (!Trust.isSiteUrl(url)) {
            callback(false, "That is not a HotPic link.")
            return
        }
        val section = sections[url] ?: run {
            callback(false, "Open the section again to page it.")
            return
        }
        if (!beginPaging()) {
            callback(false, null)
            return
        }
        CrashGuard.note("section-more")
        val number = (sectionPages[url] ?: 1) + 1
        val base = url.trimEnd('/')
        val candidates = LinkedHashSet<String>()
        section.next?.let { candidates.add(it) }
        section.more?.let { candidates.addAll(Pager.moreAddresses(it, number)) }
        candidates.addAll(pagedVariants(base, number))
        val referer = if (Trust.isSiteUrl(feedUrl)) feedUrl else Trust.HOME_URL
        val trace = StringBuilder("section ${section.title} (${shortAddress(url)}) page $number\n")
        // What is on screen, read before the work moves off the main thread. An answer
        // whose albums are all here already is not the next page, and saying so is the
        // difference between "the site ignores ?page=2" and "there is no page 2".
        val screen = feed.mapTo(HashSet(feed.size * 2)) { it.url }
        resolver.execute {
            var found: FeedFetcher.Page? = null
            var answered: FeedFetcher.Page? = null
            var note: String? = null
            var control: String? = null
            val deadline = System.currentTimeMillis() + PAGE_BUDGET_MS

            fun tryAddress(address: String, isControl: Boolean) {
                if (found != null) return
                if (System.currentTimeMillis() > deadline) {
                    trace.append("(out of time)\n")
                    return
                }
                if (address in deadPageUrls) {
                    trace.append(if (isControl) "more " else "")
                    trace.append(shortAddress(address)).append(" -> skipped, it answered with this page before\n")
                    return
                }
                val page = try {
                    FeedFetcher.fetch(address, referer)
                } catch (error: Throwable) {
                    null
                }
                if (page == null || page.cards.isEmpty()) {
                    trace.append(if (isControl) "more " else "").append(shortAddress(address))
                        .append(" -> ").append(page?.cards?.size ?: 0).append('\n')
                    return
                }
                val fresh = Pager.fresh(page.cards.map { it.url }, screen)
                val progress = Pager.isProgress(page.cards.map { it.url }, screen)
                trace.append(if (isControl) "more " else "").append(shortAddress(address))
                    .append(" -> ").append(page.cards.size).append(" (").append(fresh).append(" new)\n")
                if (note == null) note = page.pager
                if (control == null) control = page.more ?: page.next
                if (answered == null) answered = page
                // A page that answers with what is already on screen has told us the shape
                // of this list: no page number will work here. Remember it, so the next
                // "load more" spends its budget on addresses that might.
                if (!progress) {
                    // Either the same page again, or this page with a couple of new albums:
                    // both mean no page number will work here.
                    deadPageUrls.add(address)
                    if (deadPageUrls.size > 400) deadPageUrls.clear()
                } else {
                    found = page
                }
            }

            for (candidate in candidates) tryAddress(candidate, false)
            val controlNow = control
            if (found == null && controlNow != null) {
                for (address in Pager.moreAddresses(controlNow, number)) {
                    if (!Trust.isSiteUrl(address)) continue
                    tryAddress(address, true)
                }
            }
            val result = found
            val seen = answered
            // The page's own words about its pager, whatever happened: "pager: none" is
            // an answer, and it is the one that ends "pagination is broken" as a question.
            val pageNote = note ?: seen?.pager
            handler.post {
                feedLoading = false
                lastPageReport = if (pageNote == null) {
                    trace.toString()
                } else {
                    trace.toString() + pageNote.replace("\n", "\n  ") + "\n"
                }
                if (result == null) {
                    // Every address answered with what is already here — or answered
                    // nothing. The list's own pager, clicked in the real page, is the only
                    // reader left that can disagree with us — and when the page publishes
                    // no pager at all, the section continues on the site's own list rather
                    // than pretending the site has stopped publishing.
                    val noPager = pageNote == null || pageNote.trim().startsWith("pager: none")
                    if (noPager) {
                        continueWithSiteList(section, url, callback)
                    } else {
                        pageWithEngine(url) { ok, message ->
                            callback(ok, if (ok) null else (message ?: "No more albums in this section."))
                        }
                    }
                    return@post
                }
                sectionPages[url] = number
                if (pageNote != null) pagerNote = pageNote
                val current = sections[url] ?: section
                val merged = LinkedHashMap<String, AlbumCard>()
                for (card in current.cards) merged[card.url] = card
                for (card in result.cards) if (!merged.containsKey(card.url)) merged[card.url] = card
                sections[url] = Section(
                    current.title,
                    merged.values.toList(),
                    current.nav,
                    System.currentTimeMillis(),
                    result.next,
                    result.more,
                    result.pager
                )
                if (sectionPages.size > 60) sectionPages.clear()
                val added = merge(result.cards)
                if (added > 0) prefetchNewAlbums()
                val page = result
                resolver.execute { FeedStore.savePage(page.url, page.title, page.cards, page.nav, page.tags) }
                callback(added > 0, if (added == 0) "No more albums in this section." else null)
            }
        }
    }

    /**
     * The section's own list ended, and it publishes no pager.
     *
     * `/t/hotpic` is the case this exists for: its static HTML says `pager: none`, its
     * numbered addresses answer with the same albums, and its live control was clicked
     * seven times in the phone's report at eight seconds a click without a new album
     * arriving. The site itself is not standing still, though — albums dated this week keep
     * appearing in the feed — so a section that has run out of its own pages continues on
     * the site's newest list and keeps whatever that list has that the section does not.
     *
     * It says so in the report (`fallback: site list -> N new`), because "these came from
     * the site list, not from this tag's pages" is a fact the reader deserves.
     */
    private fun continueWithSiteList(
        section: Section,
        url: String,
        callback: (Boolean, String?) -> Unit
    ) {
        val before = feed.mapTo(HashSet(feed.size * 2)) { it.url }
        lastPageReport = lastPageReport.trimEnd('\n') +
            "\nsource: this list publishes no next page; continuing on the site list (" +
            shortAddress(Trust.HOME_URL) + ")\n"
        pageWithEngine(Trust.HOME_URL) { _, message ->
            val gained = feed.filter { it.url !in before }
            if (gained.isEmpty()) {
                lastPageReport += "fallback: site list -> nothing new\n"
                callback(false, message ?: "No more albums in this section.")
                return@pageWithEngine
            }
            val current = sections[url] ?: section
            val merged = LinkedHashMap<String, AlbumCard>()
            for (card in current.cards) merged[card.url] = card
            for (card in gained) if (!merged.containsKey(card.url)) merged[card.url] = card
            val grown = merged.values.toList()
            sections[url] = Section(
                current.title,
                grown,
                current.nav,
                System.currentTimeMillis(),
                current.next,
                current.more,
                current.pager
            )
            lastPageReport += "fallback: site list -> " + gained.size + " new\n"
            val title = current.title
            val nav = current.nav
            val cards = grown
            resolver.execute { FeedStore.savePage(url, title, cards, nav, emptyList()) }
            callback(true, null)
        }
    }

    private fun trySection(
        engine: SiteEngine,
        original: String,
        candidates: List<String>,
        index: Int,
        callback: (Boolean, String?, String?) -> Unit
    ) {
        if (index >= candidates.size) {
            val failures = (sectionFailures[original] ?: 0) + 1
            sectionFailures[original] = failures
            if (failures >= 2) {
                deadSections[original] = System.currentTimeMillis() + DEAD_FOR_MS
                navChanged()
            }
            callback(false, "Nothing at that section.", null)
            return
        }
        val url = candidates[index]
        val startedAt = System.currentTimeMillis()
        resolver.execute {
            val fast = try {
                FeedFetcher.fetch(url, feedUrl)
            } catch (error: Throwable) {
                null
            }
            handler.post {
                if (fast != null && fast.cards.size >= 2) {
                    val title = fast.title.ifBlank { url.substringAfterLast('/') }
                    install(fast.cards, title, url, fast.nav, fast.tags, source = Source.SECTION)
                    remember(original, url, fast.cards, fast.nav, fast.next, fast.more, fast.pager)
                    Perf.record("section-http", System.currentTimeMillis() - startedAt)
                    callback(true, null, url)
                } else {
                    engine.request(url, 0, SiteEngine.PRIORITY_HIGH) { page ->
                        if (page != null && page.albums.isNotEmpty()) {
                            val title = page.title.ifBlank { url.substringAfterLast('/') }
                            install(page.albums, title, page.url.ifBlank { url }, page.nav, page.tags,
                                source = Source.SECTION)
                            remember(original, url, page.albums, page.nav)
                            Perf.record("section-engine", System.currentTimeMillis() - startedAt)
                            callback(true, null, url)
                        } else {
                            trySection(engine, original, candidates, index + 1, callback)
                        }
                    }
                }
            }
        }
    }

    private fun remember(
        original: String,
        working: String,
        cards: List<AlbumCard>,
        nav: Map<String, String>,
        next: String? = null,
        more: String? = null,
        pager: String = ""
    ) {
        val title = feedTitle
        val section = Section(title, cards.toList(), nav, System.currentTimeMillis(), next, more, pager)
        sections[working] = section
        if (original != working) sections[original] = section
        sectionFailures.remove(original)
        deadSections.remove(original)
        deadSections.remove(original)
    }

    /** The address as given, plus the forms the site is known to use. */
    private fun sectionAlternates(url: String): List<String> {
        val out = LinkedHashSet<String>()
        val base = Trust.HOME_URL.trimEnd('/')
        out.add(url)
        val clean = url.trimEnd('/')
        out.add(clean)
        out.add("$clean/")
        val path = Trust.parse(clean)?.path.orEmpty()
        when {
            path.startsWith("/t/") && path.length > 3 -> out.add(base + path.removePrefix("/t"))
            path.length > 1 && path.trim('/').isNotEmpty() && !path.trim('/').contains('/') ->
                out.add("$base/t/" + path.trim('/'))
        }
        return out.filter { Trust.isSiteUrl(it) }
    }

    private fun refreshSection(url: String) {
        val engine = engine ?: return
        val cached = sections[url] ?: return
        engine.request(url, 0, SiteEngine.PRIORITY_LOW) { page ->
            if (page == null || page.albums.isEmpty()) return@request
            val title = page.title.ifBlank { cached.title }
            sections[url] = Section(title, page.albums.toList(), page.nav, System.currentTimeMillis())
            FeedStore.savePage(url, title, page.albums, page.nav, page.tags)
        }
    }

    private fun merge(cards: List<AlbumCard>): Int {
        val seen = feed.mapTo(HashSet(feed.size + cards.size)) { it.url }
        var added = 0
        for (card in cards) {
            if (seen.add(card.url)) {
                feed.add(card)
                added++
            }
        }
        return added
    }

    /** Reads the next few albums of a freshly extended feed in the background. */
    private fun prefetchNewAlbums() {
        if (!Settings.preload) return
        val pending = feed.filter { !albums.containsKey(it.url) }.take(2)
        if (pending.isEmpty()) return
        val referer = feedUrl
        for (card in pending) {
            if (!prefetching.add(card.url)) continue
            albumsPool.execute {
                val fetched = try {
                    AlbumFetcher.fetch(card.url, referer)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    prefetching.remove(card.url)
                    if (fetched == null || albums.containsKey(card.url)) return@post
                    val payload = payloadFrom(card.url, fetched)
                    if (payload.items.isEmpty()) return@post
                    albums[card.url] = payload
                    cacheWrite(payload)
                    prefetchImages(payload.items, 20, card.url)
                }
            }
        }
    }

    /**
     * Fetches one album.
     *
     * The album grid only carries thumbnails, so the first callback is deliberately
     * fast: every entry shows its picture straight away and the real file URLs are
     * filled in by reading the item pages in the background. [loadProgress] reports
     * that second phase so the album screen can show "resolving 12/60".
     */
    fun loadAlbum(url: String?, callback: (AlbumPayload?) -> Unit) {
        CrashGuard.note("album-load")
        if (url == null || !Trust.isSiteUrl(url)) {
            callback(null)
            return
        }
        val cached = albums[url]
        // An entry with no items is not an answer. It used to be served as one (an album
        // whose page read had failed earlier), so the screen sat on an empty grid and only
        // "reload" — which re-reads the page — brought the album back.
        if (cached != null && cached.items.isNotEmpty()) {
            prefetchNeighbours(url)
            callback(cached)
            startResolving(url, cached)
            return
        }
        if (cached != null) albums.remove(url)
        val queue = waiting[url]
        if (queue != null) {
            queue.add(callback)
            return
        }
        waiting[url] = mutableListOf(callback)
        // The stored copy is read off the main thread: an album of a few hundred items is
        // real JSON, and parsing it on the very tap that opens the album is a stutter the
        // user feels as "the app is slow to open things".
        albumsPool.execute {
            // Disk cache first, then the album the user actually saved. "Clear cache"
            // deletes the cached description, so without this a favourited album had its
            // files on the phone and no way to list them.
            val stored = AlbumCache.read(url) ?: Offline.albumPayload(url)
            handler.post {
                if (stored != null) {
                    deliverCached(url, stored)
                } else {
                    fetchAlbum(url)
                }
            }
        }
    }

    /** Serves an album that was on disk: paint it, then re-read the page underneath it. */
    private fun deliverCached(url: String, stored: AlbumPayload) {
        albums[url] = stored
        albums[stored.pageUrl] = stored
        prefetchNeighbours(url)
        val callbacks = waiting.remove(url).orEmpty()
        for (entry in callbacks) entry(stored)
        prefetchImages(stored.items, 120, stored.pageUrl)
        startResolving(url, stored)
        refreshInBackground(url)
    }

    private fun fetchAlbum(url: String) {
        val referer = feedUrl

        // Album pages are server-rendered, so read the HTML directly: no WebView
        // navigation slot to wait for, no 22 s engine timeout to sit through.
        val albumStarted = System.currentTimeMillis()
        albumsPool.execute {
            val fetched = try {
                AlbumFetcher.fetch(url, referer)
            } catch (error: Throwable) {
                CrashGuard.note("album-fetch-failed")
                null
            }
            handler.post {
                Perf.record("album-http", System.currentTimeMillis() - albumStarted)
                val payload = fetched?.let { payloadFrom(url, it) }
                if (payload != null && payload.items.isNotEmpty()) {
                    deliver(url, payload)
                    return@post
                }
                // Nothing usable in the HTML: fall back to the engine, in case the
                // page is rendered by script after all.
                val engine = engine
                if (engine == null) {
                    deliver(url, null)
                    return@post
                }
                CrashGuard.note("album-engine-fallback")
                var answered = false
                val watchdog = Runnable {
                    if (answered) return@Runnable
                    answered = true
                    CrashGuard.note("album-engine-timeout")
                    deliver(url, null)
                }
                handler.postDelayed(watchdog, ENGINE_FALLBACK_MS)
                engine.request(url, 1, SiteEngine.PRIORITY_HIGH) { page ->
                    if (answered) return@request
                    answered = true
                    handler.removeCallbacks(watchdog)
                    val built = page?.let { albumFrom(it) }
                    deliver(url, if (built != null && built.items.isNotEmpty()) built else null)
                }
            }
        }
    }

    private fun cacheWrite(payload: AlbumPayload) {
        disk.execute {
            try {
                AlbumCache.write(payload)
            } catch (error: Throwable) {
                CrashGuard.note("album-cache-write-failed")
            }
        }
    }

    /** Re-reads an album that came from disk cache, without blocking the screen. */
    private fun refreshInBackground(url: String) {
        if (!prefetching.add(url)) return
        val referer = feedUrl
        albumsPool.execute {
            val fetched = try {
                AlbumFetcher.fetch(url, referer)
            } catch (error: Throwable) {
                null
            }
            handler.post {
                prefetching.remove(url)
                if (fetched == null) return@post
                val payload = payloadFrom(url, fetched)
                if (payload.items.isEmpty()) return@post
                val previous = albums[url]
                albums[url] = payload
                albums[payload.pageUrl] = payload
                cacheWrite(payload)
                if (previous == null || previous.items.size != payload.items.size) notifyAlbum(url)
            }
        }
    }

    /**
     * True when [served] may be shown as [requested].
     *
     * Same address, or the same album id with a cosmetic difference. Anything else is a
     * different album and must never be delivered under this one's name.
     */
    private fun sameAlbum(requested: String, served: String): Boolean {
        if (served.isBlank()) return true
        if (served.trimEnd('/').equals(requested.trimEnd('/'), ignoreCase = true)) return true
        val a = albumIdOf(requested) ?: return true
        val b = albumIdOf(served) ?: return true
        return a == b
    }

    private fun albumIdOf(url: String): String? {
        val path = Trust.parse(url)?.path ?: return null
        return Regex("^/album/([A-Za-z0-9_-]+)/?$").find(path)?.groupValues?.getOrNull(1)
    }

    private fun deliver(url: String, payload: AlbumPayload?) {
        if (payload != null && !sameAlbum(url, payload.pageUrl)) {
            // Refuse rather than mislabel: a wrong album on screen is worse than an error.
            CrashGuard.note("album-mismatch")
            deliver(url, null)
            return
        }
        if (payload != null) {
            albums[url] = payload
            albums[payload.pageUrl] = payload
            cacheWrite(payload)
            prefetchImages(payload.items, 120, payload.pageUrl)
        }
        val callbacks = waiting.remove(url) ?: mutableListOf()
        for (entry in callbacks) entry(payload)
        if (payload != null) startResolving(url, payload)
    }

    private fun payloadFrom(url: String, fetched: AlbumFetcher.Fetched): AlbumPayload {
        learnTags(fetched.tags)
        val items = ArrayList<MediaItem>(fetched.links.size + fetched.media.size)
        val files = fetched.media
        // Keep the gallery record around: if an item page cannot be read, this is the
        // file that album itself declared, so downloads still get full-size media.
        galleryFiles[url] = files.map { it.url }
        for ((index, link) in fetched.links.withIndex()) {
            // The album's own gallery record already lists the files: use it when the
            // grid only carries a link, so downloads work even if a page is unreadable.
            val file = files.getOrNull(index)?.url
            val poster = link.thumb ?: if (link.kind == KIND_IMAGE) file else null
            items.add(
                MediaItem(
                    url = link.thumb ?: link.page,
                    kind = link.kind,
                    poster = poster,
                    page = link.page,
                    title = link.title,
                    provisional = true
                )
            )
        }
        if (items.isEmpty()) {
            items.addAll(fetched.media)
        }
        return AlbumPayload(
            author = fetched.author,
            title = fetched.title.ifBlank { "HotPic album" },
            pageUrl = url,
            items = items,
            details = fetched.details
        )
    }

    /**
     * The file the album's own gallery record lists at [index].
     *
     * Some item pages answer with the clip's *poster* instead of the clip, and the album
     * page itself still lists the real file. This is the fallback for exactly that case.
     */
    fun galleryFileAt(albumUrl: String?, index: Int): String? {
        if (albumUrl == null) return null
        val files = galleryFiles[albumUrl] ?: return null
        val file = files.getOrNull(index) ?: return null
        return file.takeIf { Trust.isMediaUrl(it) }
    }

    /**
     * Re-reads one album from the site, blocking the calling thread, and replaces what the
     * app knows about it.
     *
     * Used by the favourites sync: that runs on its own thread, and it needs the answer
     * before it can decide whether anything changed. The in-memory state is written on the
     * main thread, exactly as a normal album load does.
     *
     * @return the album as the site now describes it, or null when it could not be read.
     */
    fun refreshAlbumNow(url: String?, resolve: Boolean = true): AlbumPayload? {
        if (url == null || !Trust.isSiteUrl(url)) return null
        val referer = feedUrl
        val fetched = try {
            AlbumFetcher.fetch(url, referer)
        } catch (error: Throwable) {
            CrashGuard.note("favourite-refresh-failed")
            null
        } ?: return null
        val payload = try {
            payloadFrom(url, fetched)
        } catch (error: Throwable) {
            null
        }
        if (payload == null || payload.items.isEmpty()) return null
        val latch = CountDownLatch(1)
        handler.post {
            try {
                albums[url] = payload
                albums[payload.pageUrl] = payload
                // New pages have to be read again: this is a different list of items.
                resolved.remove(url)
                progress.remove(url)
                cacheWrite(payload)
                notifyAlbum(url)
                // A favourite sync re-reads fifty albums; resolving every item page of
                // every one of them is a thousand requests nobody is looking at. The
                // album resolves its own pages when it is opened.
                if (resolve) startResolving(url, payload)
            } catch (error: Throwable) {
                CrashGuard.note("favourite-refresh-apply-failed")
            } finally {
                latch.countDown()
            }
        }
        try {
            latch.await(4, TimeUnit.SECONDS)
        } catch (error: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        return payload
    }

    /** Count of resolved item pages, e.g. 12 to 60, while an album is being read. */
    fun loadProgress(url: String): Pair<Int, Int>? = progress[url]

    /** Plain-text description of one cached album, for the album probe. */
    fun describe(url: String): String {
        val payload = albums[url] ?: return "album not cached\n"
        val text = StringBuilder()
        text.append("items: ").append(payload.items.size)
        text.append(", with thumb: ").append(payload.items.count { it.poster != null })
        text.append(", provisional: ").append(payload.items.count { it.provisional }).append('\n')
        progress[url]?.let { text.append("resolving: ").append(it.first).append('/').append(it.second).append('\n') }
        for (item in payload.items.take(8)) {
            text.append("  ").append(item.kind).append(' ')
                .append(if (item.provisional) "page" else "file")
                .append(" poster=").append(item.poster != null)
                .append(' ').append(item.url.takeLast(46)).append('\n')
        }
        return text.toString()
    }

    fun addAlbumListener(listener: (String) -> Unit) {
        albumListeners.add(listener)
    }

    fun removeAlbumListener(listener: (String) -> Unit) {
        albumListeners.remove(listener)
    }

    private fun startResolving(url: String, payload: AlbumPayload) {
        if (resolved.contains(url) || resolving.contains(url)) return
        val targets = payload.items
            .filter { item ->
                item.page != null && (item.provisional || (item.kind == KIND_VIDEO && item.poster == null))
            }
            .take(MAX_ITEMS_TO_RESOLVE)
        if (targets.isEmpty()) {
            resolved.add(url)
            return
        }
        resolving.add(url)
        progress[url] = 0 to targets.size
        val total = targets.size
        val done = AtomicInteger(0)
        val found = ConcurrentHashMap<String, MediaItem>()
        for (target in targets) {
            val pageUrl = target.page ?: continue
            resolver.execute {
                // A parsing fault on one page must never take the app down.
                val item = try {
                    ItemResolver.resolve(pageUrl, url)
                } catch (error: Throwable) {
                    ResolveLog.note(pageUrl, "crash: ${error.javaClass.simpleName}")
                    null
                }
                if (item != null) found[pageUrl] = item
                val count = done.incrementAndGet()
                handler.post {
                    try {
                        progress[url] = count to total
                        if (count == total) {
                            finishResolving(url, found)
                        } else if (count % 4 == 0) {
                            // Show what has arrived so far instead of holding the whole
                            // album back until the last page lands.
                            merge(url, HashMap(found))
                        }
                    } catch (error: Throwable) {
                        CrashGuard.note("album-update-${error.javaClass.simpleName}")
                    }
                }
            }
        }
    }

    /**
     * Makes sure the item pages of an album already on screen are being read.
     *
     * [loadAlbum] starts this whenever it has to go and fetch an album, but a screen that
     * paints from the memory cache — or from the offline library — goes straight to its
     * grid and never asks. When that cached copy still held placeholders, the result was a
     * grid of grey squares with no play buttons until the user pressed reload: exactly the
     * "it loads after I tap reload" report.
     *
     * Safe to call on every bind: an album with nothing left to resolve returns here, and
     * one already being read is not read twice.
     */
    fun ensureResolving(url: String?) {
        if (url.isNullOrBlank()) return
        val payload = albums[url] ?: return
        val pending = payload.items.any { item ->
            item.page != null && (item.provisional || (item.kind == KIND_VIDEO && item.poster == null))
        }
        if (!pending) return
        if (resolving.contains(url)) return
        // A finished pass that left placeholders behind must be allowed to run again;
        // otherwise `resolved` latches the album as done and nothing retries it.
        if (resolved.remove(url)) CrashGuard.note("resolve-reopened")
        startResolving(url, payload)
    }

    /**
     * Resolves one item page now, because a tile is on screen without a picture.
     *
     * Called from the grid adapter; cheap to call repeatedly for the same page.
     */
    fun prioritise(pageUrl: String?, albumUrl: String?) {
        if (pageUrl.isNullOrBlank()) return
        // Nothing to resolve: the file for this page is already on the phone.
        if (Offline.localFor(pageUrl) != null) return
        if (albumUrl.isNullOrBlank() || !Trust.isSiteUrl(pageUrl)) return
        val payload = albums[albumUrl] ?: return
        val item = payload.items.firstOrNull { it.page == pageUrl } ?: return
        if (!item.provisional) return
        if (!urgentTargets.add(pageUrl)) return
        urgent.execute {
            val resolved = try {
                ItemResolver.resolve(pageUrl, albumUrl)
            } catch (error: Throwable) {
                null
            } finally {
                urgentTargets.remove(pageUrl)
            }
            if (resolved == null) return@execute
            handler.post {
                val still = albums[albumUrl]?.items?.any { it.page == pageUrl && it.provisional } == true
                if (!still) return@post
                merge(albumUrl, mapOf(pageUrl to resolved))
            }
        }
    }

    /** Resolve attempts per album, so a page that never answers is retried, not latched. */
    private val resolveRetries: MutableMap<String, Int> = Collections.synchronizedMap(HashMap())

    private fun finishResolving(url: String, found: Map<String, MediaItem>) {
        resolving.remove(url)
        progress.remove(url)
        merge(url, found)
        val payload = albums[url]
        val pending = payload?.items?.count { it.provisional } ?: 0
        val tries = resolveRetries[url] ?: 0
        if (pending > 0 && tries < MAX_RESOLVE_RETRIES) {
            // Nothing (or not everything) came back: the tiles are still blank, so retry
            // on our own. Marking the album resolved here is what left a grid of empty
            // squares until the user reloaded the album by hand.
            resolveRetries[url] = tries + 1
            CrashGuard.note("resolve-retry")
            handler.postDelayed({
                val again = albums[url] ?: return@postDelayed
                if (resolving.contains(url)) return@postDelayed
                startResolving(url, again)
            }, 2500L * (tries + 1))
        } else {
            resolved.add(url)
            resolveRetries.remove(url)
        }
        startEngineVideoPass(url)
    }

    private fun merge(url: String, found: Map<String, MediaItem>) {
        val current = albums[url] ?: return
        val files = galleryFiles[url].orEmpty()
        val updated = current.items.mapIndexed { index, item ->
            val hit = item.page?.let { found[it] }
            if (hit != null) {
                return@mapIndexed item.copy(
                    url = hit.url,
                    kind = hit.kind,
                    poster = item.poster ?: hit.poster,
                    provisional = false
                )
            }
            // Fall back to the file the album's own gallery record listed.
            val file = files.getOrNull(index)
            if (item.provisional && file != null && detectMediaKind(file) == item.kind) {
                item.copy(url = file, provisional = false)
            } else {
                item
            }
        }
        val payload = current.copy(items = updated)
        albums[url] = payload
        albums[payload.pageUrl] = payload
        cacheWrite(payload)
        notifyAlbum(url)
        prefetchImages(updated, 20, url)
    }

    /**
     * Video pages build the file URL in script, so no static scan can see it. The
     * hidden engine makes the same requests a browser would, and every media request
     * it performs is captured - that is the last reliable way to get a video file.
     */
    private fun startEngineVideoPass(url: String) {
        val engine = engine ?: return
        val current = albums[url] ?: return
        val pending = current.items
            .filter { it.provisional && it.page != null }
            .take(MAX_ENGINE_RESOLVE)
        if (pending.isEmpty()) return
        val found = ConcurrentHashMap<String, MediaItem>()
        val queue = ArrayDeque(pending)
        CrashGuard.note("video-pass-${pending.size}")

        fun step() {
            val item = queue.removeFirstOrNull()
            if (item == null) {
                if (found.isNotEmpty()) merge(url, found)
                return
            }
            val page = item.page
            if (page == null) {
                step()
                return
            }
            engine.request(page, 0, SiteEngine.PRIORITY_HIGH) { result ->
                val media = result?.media.orEmpty()
                val hit = media.firstOrNull { it.isVideo } ?: media.firstOrNull()
                if (hit != null) found[page] = hit
                handler.postDelayed({ step() }, 120)
            }
        }
        step()
    }

    private fun notifyAlbum(url: String) {
        for (listener in albumListeners) {
            try {
                listener(url)
            } catch (error: Throwable) {
                // A screen may be gone; ignore it.
            }
        }
    }

    private fun albumFrom(page: SiteEngine.Page): AlbumPayload {
        val items = ArrayList<MediaItem>(page.items.size + page.media.size)
        if (page.items.isNotEmpty()) {
            for (link in page.items) {
                val thumb = link.thumb
                items.add(
                    MediaItem(
                        url = thumb ?: link.page,
                        kind = link.kind,
                        poster = thumb,
                        page = link.page,
                        title = link.title,
                        provisional = true
                    )
                )
            }
        } else {
            items.addAll(page.media)
        }
        return AlbumPayload(
            title = page.title.ifBlank { "HotPic album" },
            pageUrl = page.url,
            items = items
        )
    }

    /** Quietly loads albums that the user is likely to swipe to next. */
    fun prefetch(urls: List<String>) {
        val engine = engine ?: return
        for (url in urls) {
            if (url.isBlank() || !Trust.isSiteUrl(url)) continue
            if (albums.containsKey(url)) continue
            if (!prefetching.add(url)) continue
            engine.request(url, 0, SiteEngine.PRIORITY_LOW) { page ->
                prefetching.remove(url)
                val payload = page?.let { albumFrom(it) } ?: return@request
                if (payload.items.isEmpty()) return@request
                albums[url] = payload
                albums[payload.pageUrl] = payload
                prefetchImages(payload.items, 6, payload.pageUrl)
            }
        }
    }

    /**
     * Reads the albums around the one on screen.
     *
     * Two in each direction, because a fast swipe can overshoot one: by the time the
     * pager settles, the neighbour is usually already in memory.
     */
    fun prefetchAround(index: Int) {
        if (feed.isEmpty()) return
        val urls = ArrayList<String>(6)
        for (step in 1..3) {
            if (index + step < feed.size) urls.add(feed[index + step].url)
        }
        for (step in 1..3) {
            if (index - step >= 0) urls.add(feed[index - step].url)
        }
        prefetch(urls)
    }

    private fun prefetchNeighbours(url: String) {
        val index = feed.indexOfFirst { it.url == url }
        if (index >= 0) prefetchAround(index)
    }

    /** Warms the picture cache so a grid appears without a spinner. */
    /** When each picture was last queued for preloading, so merges do not repeat it. */
    private val queuedAt = HashMap<String, Long>()

    fun prefetchImages(items: List<MediaItem>, limit: Int = 24, referer: String = Trust.HOME_URL) {
        if (!Settings.preload) return
        val count = limit.coerceAtMost(items.size)
        // Spaced out rather than fired at once: 120 simultaneous thumbnail requests is how
        // a CDN starts answering 429 to everything, including the tiles on screen.
        for (index in 0 until count) {
            val item = items[index]
            val data = item.thumbUrl()
            if (data == null || !Trust.isMediaUrl(data)) continue
            // An album is merged several times while it resolves, and each merge used to
            // queue the same 120 pictures again. One queue per picture per ten seconds.
            val now = System.currentTimeMillis()
            val queued = queuedAt[data]
            if (queued != null && now - queued < 10_000L) continue
            if (queuedAt.size > 4000) queuedAt.clear()
            queuedAt[data] = now
            val delay = (index * 25L).coerceAtMost(4000L)
            if (delay <= 0L) {
                Thumbs.prefetch(data, referer)
            } else {
                handler.postDelayed({
                    Thumbs.prefetch(data, referer)
                }, delay)
            }
        }
    }

    fun backToTop(): Boolean {
        if (feed.isEmpty()) {
            loadFeed(true) { _, _ -> }
            return true
        }
        val engine = engine ?: return false
        engine.request(feedUrl, 0, SiteEngine.PRIORITY_HIGH) { page ->
            if (page != null && page.albums.isNotEmpty()) {
                feed.clear()
                merge(page.albums)
            }
        }
        return true
    }

    private fun samePage(left: String, right: String): Boolean {
        val a = Trust.parse(left)
        val b = Trust.parse(right)
        if (a?.host != b?.host) return false
        return a?.path?.trimEnd('/') == b?.path?.trimEnd('/')
    }

    /** Releases engine resources when the app goes away. */
    fun shutdown() {
        handler.removeCallbacksAndMessages(null)
        engine?.destroy()
        engine = null
        waiting.clear()
        prefetching.clear()
        albums.clear()
        feed.clear()
    }
}
