package cc.hotpic.browser

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONArray
import org.json.JSONObject

/**
 * Headless HotPic engine.
 *
 * A WebView that never shows up on screen does all the talking to the site:
 * it loads a page, lets the site's own scripts run, optionally scrolls to force
 * lazy content into the DOM, then hands back a plain JSON description of that
 * page through [hotpic-page.js]. Every native screen works from that data, so
 * the app itself never has to render a web page.
 *
 * Callbacks are always delivered on the main thread, one job at a time.
 */
/** One of the site's own tag/category links. */
data class TagLink(val label: String, val url: String)

class SiteEngine(val webView: WebView) {

    data class Page(
        val url: String,
        val title: String,
        val pageType: String,
        val media: List<MediaItem>,
        val albums: List<AlbumCard>,
        val nav: Map<String, String>,
        val pages: List<String>,
        val items: List<AlbumLink>,
        val tags: List<TagLink> = emptyList()
    ) {
        val isAlbum: Boolean get() = pageType == "album" || (media.isNotEmpty() && albums.isEmpty())
    }

    private class Job(
        val url: String,
        val scrolls: Int,
        val priority: Int,
        val callback: (Page?) -> Unit,
        /** When set, this job types the query into the site's own search box first. */
        val query: String? = null
    ) {
        var submitted = false
        var rechecks = 0
    }

    private val pageScript: String by lazy { asset("hotpic-page.js") }
    private val guardScript: String by lazy { asset("hotpic-guard.js") }

    /**
     * The site's own search box, as one shared script (`hotpic-search.js`).
     *
     * It used to be an inline copy here *and* another one in the site view, which is how
     * the upload form kept receiving search queries after one of them was fixed. There is
     * one file now, and `tools/extractor-test/search.js` runs it against an upload form, a
     * header search box and a page with no box at all.
     */
    private val searchScript: String by lazy { asset("hotpic-search.js") }

    private val handler = Handler(Looper.getMainLooper())
    private val high = ArrayDeque<Job>()
    private val low = ArrayDeque<Job>()
    private var active: Job? = null
    private var scrollsLeft = 0
    /**
     * Media the WebView itself pulled in. Written from the WebView's IO threads and
     * read on the main thread, so every access is guarded: an unguarded copy threw
     * ArrayIndexOutOfBounds inside LinkedHashMap while a page was still loading.
     */
    private val captured = LinkedHashMap<String, MediaItem>()
    private val capturedLock = Any()

    private fun captureMedia(url: String, kind: String) {
        synchronized(capturedLock) {
            if (captured.size >= MAX_CAPTURE) return
            captured[url] = MediaItem(url = url, kind = kind)
        }
    }

    private fun drainCaptured(): List<MediaItem> {
        return synchronized(capturedLock) {
            val copy = captured.values.toList()
            captured.clear()
            copy
        }
    }

    private fun resetCaptured() {
        synchronized(capturedLock) { captured.clear() }
    }
    private var settling = false
    private var loadedUrl: String? = null
    private var lastNav: Map<String, String> = emptyMap()
    private var lastTags: List<TagLink> = emptyList()

    /** Tags the site exposed on the last page it loaded. */
    val tags: List<TagLink> get() = lastTags

    /** The site's own search page, as advertised by its navigation. */
    private fun searchPage(): String {
        val nav = lastNav
        for (key in listOf("search", "searchresults", "find", "explore")) {
            for ((name, url) in nav) if (name.lowercase() == key) return url
        }
        return Trust.HOME_URL.trimEnd('/') + "/search"
    }

    private val timeout = Runnable { failActive("The site took too long to answer.") }

    val blocked: Int get() = AdBlocker.blockCount.get()

    /** URL of the page currently sitting in the engine, if any. */
    val currentUrl: String? get() = loadedUrl

    init {
        CrashGuard.note("engine-create")
        configure()
        CrashGuard.note("engine-configured")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configure() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = false
        settings.blockNetworkImage = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.setGeolocationEnabled(false)
        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.userAgentString = USER_AGENT
        webView.setBackgroundColor(0x00000000)
        webView.addJavascriptInterface(Bridge(), "HotPicNative")

        // A page that calls alert()/confirm() must never be able to pop a dialog:
        // this WebView is off-screen and must stay completely passive.
        webView.webChromeClient = object : WebChromeClient() {
            override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.cancel()
                return true
            }

            override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.cancel()
                return true
            }

            override fun onJsPrompt(
                view: WebView?,
                url: String?,
                message: String?,
                defaultValue: String?,
                result: JsPromptResult?
            ): Boolean {
                result?.cancel()
                return true
            }

            override fun onShowFileChooser(
                view: WebView?,
                filePathCallback: android.webkit.ValueCallback<Array<android.net.Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                filePathCallback?.onReceiveValue(null)
                return true
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                request?.deny()
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                callback?.invoke(origin, false, false)
            }
        }

        // The guard runs before any page script, the same way the browser does it.
        try {
            if (WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)) {
                WebViewCompat.addDocumentStartJavaScript(webView, guardScript, setOf("*"))
            }
        } catch (error: Throwable) {
            // Older or broken WebView: the native filter still does the blocking.
        }
        webView.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return true
                // A sub-frame that stays on HotPic is the site's own player, preview or
                // embedded gallery: cancelling every sub-frame (as this did) threw those
                // away with the ads. Anything off-site never loads, main frame or not.
                if (!request.isForMainFrame) {
                    if (Trust.isSiteUrl(url)) return false
                    AdBlocker.recordBlock(Trust.parse(url)?.host)
                    return true
                }
                // An http address for a HotPic page is reloaded over https rather than
                // allowed: the user followed a link, and the only thing wrong with it is
                // the scheme. This check comes first because [Trust.isSiteUrl] answers
                // "yes, ours" for http as well, and letting it through would leave the
                // WebView to fail on the cleartext block instead of loading the page.
                val upgraded = Trust.secure(url)
                if (upgraded != null && upgraded != url && Trust.isSiteUrl(upgraded)) {
                    view?.loadUrl(upgraded)
                    return true
                }
                return !Trust.isSiteUrl(url)
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                val url = uri.toString()
                if (AdBlocker.isBlocked(uri)) {
                    AdBlocker.recordBlock(uri.host)
                    return emptyResponse()
                }
                val kind = detectMediaKind(url)
                if (kind != null && Trust.isMediaUrl(url)) {
                    Trust.registerMediaHost(Trust.hostOf(url))
                    captureMedia(url, kind)
                }
                return null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                inject()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // The engine needs its introspection hooks on every page, and a
                // late injection covers reloads that clear the context.
                inject()
                val job = active ?: return
                if (job.query != null && !job.submitted) {
                    // This load was only the search page; type the query in now.
                    submitSearch(job)
                    return
                }
                if (settling) {
                    // A settle is already on its way; make sure one really runs even
                    // if the earlier callback was cancelled.
                    handler.postDelayed({ settle(job) }, SETTLE_MS)
                    return
                }
                settling = true
                handler.removeCallbacks(timeout)
                handler.postDelayed({ settle(job) }, SETTLE_MS)
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: android.webkit.WebResourceError?
            ) {
                if (request?.isForMainFrame == true) failActive("Can't reach HotPic right now.")
            }
        }
    }

    fun request(url: String, scrolls: Int = 0, priority: Int = PRIORITY_HIGH, callback: (Page?) -> Unit) {
        CrashGuard.note("engine-load")
        if (!Trust.isSiteUrl(url)) {
            callback(null)
            return
        }
        val job = Job(url, scrolls.coerceIn(0, MAX_SCROLLS), priority, callback)
        if (priority >= PRIORITY_HIGH) high.addLast(job) else low.addLast(job)
        pump()
    }

    /**
     * Search through the site's own box.
     *
     * Guessing URL shapes is what made search return nothing: the site decides where
     * its results live. This loads its search page, fills the form the way a person
     * would and reads whatever page comes back.
     */
    fun search(query: String, callback: (Page?) -> Unit) {
        CrashGuard.note("engine-search")
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            callback(null)
            return
        }
        // The search box lives in the site's header, so use the page that is already
        // loaded — but only if that page can be a search page at all. An upload form
        // was being reused here, and the query landed in its "Album title" field.
        val current = loadedUrl
        val live = webView.url
        val formPage = (current != null && EDIT_PAGE.containsMatchIn(current)) ||
            (live != null && EDIT_PAGE.containsMatchIn(live))
        if (current != null && active == null && !formPage) {
            val job = Job(current, 0, PRIORITY_HIGH, callback, trimmed)
            active = job
            scrollsLeft = 0
            resetCaptured()
            settling = false
            handler.removeCallbacks(timeout)
            handler.postDelayed(timeout, TIMEOUT_MS)
            submitSearch(job)
            return
        }
        val job = Job(Trust.HOME_URL, 0, PRIORITY_HIGH, callback, trimmed)
        high.addLast(job)
        pump()
    }

    private fun submitSearch(job: Job) {
        val query = job.query ?: return
        job.submitted = true
        val literal = try {
            JSONObject.quote(query)
        } catch (error: Throwable) {
            "\"" + query.replace("\"", "") + "\""
        }
        handler.removeCallbacks(timeout)
        handler.postDelayed(timeout, TIMEOUT_MS)
        try {
            val script = searchScript + "\n;window.__hotpicSearch(" + literal + ");"
            webView.evaluateJavascript(script) { result ->
                if (active !== job) return@evaluateJavascript
                val outcome = result?.trim()?.trim('"').orEmpty()
                if (outcome == "skip") {
                    CrashGuard.note("search-form-skipped")
                }
                if (outcome != "submit" && outcome != "navigate") {
                    // No search box on that page: read what is already there instead
                    // of waiting for a navigation that will never come.
                    handler.postDelayed({ if (active === job) settle(job) }, 900L)
                } else {
                    // Form submitted: give the site time to render results in place.
                    handler.postDelayed({ if (active === job) settle(job) }, 2600L)
                }
            }
        } catch (error: Throwable) {
            settle(job)
        }
    }

    /**
     * Moves the list on screen to its next page.
     *
     * Three ways, in the order a person would try them: the site's own pager link, then
     * a "load more" style button, then a scroll for lists that simply append. The method
     * actually used is reported back, so the app can cache what worked and show it in
     * Diagnostics instead of guessing.
     */
    fun nextPage(callback: (Page?, String) -> Unit) = nextPage(callback, 0)

    /**
     * What the last [nextPage] found and did, in words: the control's tag, class, text and
     * any `data-*`/`onclick` it carries, or the link it followed.
     *
     * The phone's reports kept saying "pager: none" about a list that clearly has more, so
     * the one fact still missing is what the live page actually puts at the bottom. This is
     * that fact, and it now travels into the Diagnostics report instead of staying inside
     * the WebView.
     */
    @Volatile
    var lastPagerDetail: String = "not asked yet"

    /**
     * The list's next page.
     *
     * A busy engine used to answer "busy" immediately, and the caller reported that as
     * "No more albums." - so one unlucky scroll while another page was being read ended
     * the list for good, which is exactly what a grid that stops growing looks like. Now
     * the request waits for the engine (up to [PAGER_WAITS] short rounds) before it gives
     * up, and "no more albums" is only ever said about a page that really has no pager.
     */
    private fun nextPage(callback: (Page?, String) -> Unit, waits: Int) {
        val current = loadedUrl ?: webView.url
        if (current == null || !Trust.isSiteUrl(current)) {
            callback(null, "none")
            return
        }
        if (active != null) {
            if (waits >= PAGER_WAITS) {
                callback(null, "busy")
                return
            }
            handler.postDelayed({ nextPage(callback, waits + 1) }, PAGER_WAIT_MS)
            return
        }
        try {
            webView.evaluateJavascript(PAGER_SCRIPT) { raw ->
                val outcome = decodeJson(raw ?: "")
                when {
                    outcome == "none" -> {
                        lastPagerDetail = "no control in the live page"
                        callback(null, "none")
                    }
                    outcome.startsWith("button") -> {
                        // The control, and what clicking it did to the live page's album
                        // count. A button that is clicked and leaves the count unchanged is
                        // not a pager, whatever its text says — and that distinction has
                        // never been visible from inside the app until now.
                        val control = outcome.substringAfter('|', "unnamed")
                        lastPagerDetail = "button " + control
                        measureAlbums { before ->
                            handler.postDelayed({
                                more(2) { page ->
                                    measureAlbums { after ->
                                        lastPagerDetail = "button " + control +
                                            " | albums in live page: " + before + " -> " + after
                                        callback(page, "button")
                                    }
                                }
                            }, 900L)
                        }
                    }
                    Trust.isSiteUrl(outcome) -> {
                        lastPagerDetail = "link " + outcome
                        request(outcome, 0, PRIORITY_HIGH) { page ->
                            callback(page, "link")
                        }
                    }
                    else -> {
                        lastPagerDetail = "unreadable answer: " + outcome.take(60)
                        callback(null, "none")
                    }
                }
            }
        } catch (error: Throwable) {
            callback(null, "error")
        }
    }

    /**
     * Describes the forward controls on a list page as the page's live DOM sees them.
     *
     * Paging is the one thing that cannot be settled from a static parse: the control can
     * be a link, a button drawn by script, or an infinite scroll. This returns plain text
     * — every element whose text, class or label looks like "next"/"more"/"page", with its
     * tag, class, text and href — so the markup can be copied off the phone.
     */
    fun pagerReport(url: String, callback: (String) -> Unit) {
        if (!Trust.isSiteUrl(url)) {
            callback("not a site address: $url\n")
            return
        }
        request(url, 0, PRIORITY_HIGH) { page ->
            if (page == null) {
                callback("engine could not load $url\n")
                return@request
            }
            try {
                webView.evaluateJavascript(REPORT_SCRIPT) { raw ->
                    callback(decodeJson(raw ?: ""))
                }
            } catch (error: Throwable) {
                callback("script failed: ${error.javaClass.simpleName}\n")
            }
        }
    }

    /** Re-scrolls the page that is already loaded and extracts it again. */
    fun more(scrolls: Int = 2, callback: (Page?) -> Unit) {
        val current = loadedUrl ?: webView.url
        if (current == null || !Trust.isSiteUrl(current)) {
            callback(null)
            return
        }
        if (active != null) {
            request(current, scrolls, PRIORITY_HIGH, callback)
            return
        }
        val job = Job(current, scrolls.coerceIn(0, MAX_SCROLLS), PRIORITY_HIGH, callback)
        active = job
        scrollsLeft = job.scrolls
        resetCaptured()
        handler.postDelayed(timeout, TIMEOUT_MS)
        scrollsLeft++          // settle() consumes one step before scrolling
        settle(job)
    }

    /** How many album links the live page currently carries; -1 when it cannot be read. */
    private fun measureAlbums(callback: (Int) -> Unit) {
        try {
            webView.evaluateJavascript(COUNT_ALBUMS_SCRIPT) { raw ->
                callback(decodeJson(raw ?: "").toIntOrNull() ?: -1)
            }
        } catch (error: Throwable) {
            callback(-1)
        }
    }

    fun stop() {
        handler.removeCallbacksAndMessages(null)
        webView.stopLoading()
        high.clear()
        low.clear()
        active = null
    }

    fun destroy() {
        stop()
        webView.destroy()
    }

    private fun pump() {
        if (active != null) return
        val job = high.removeFirstOrNull() ?: low.removeFirstOrNull() ?: return
        active = job
        scrollsLeft = job.scrolls
        resetCaptured()
        settling = false
        handler.postDelayed(timeout, TIMEOUT_MS)
        webView.loadUrl(job.url)
    }

    private fun settle(job: Job) {
        if (active !== job) return
        settling = false
        if (scrollsLeft > 0) {
            scrollsLeft--
            webView.evaluateJavascript("(function(){try{return window.__hotpicScroll(true)}catch(e){return 0}})()", null)
            handler.postDelayed({ settle(job) }, SCROLL_MS)
            return
        }
        handler.removeCallbacks(timeout)
        webView.evaluateJavascript(
            "(function(){try{if(window.__hotpicReset)window.__hotpicReset();" +
                "return window.__hotpicPage()}catch(e){return ''}})()"
        ) { raw ->
            if (active !== job) return@evaluateJavascript
            val page = parse(raw)
            val empty = page == null || (page.albums.isEmpty() && page.items.isEmpty() && page.media.isEmpty())
            if (empty && job.query != null && job.rechecks < 2) {
                // Results may still be arriving over XHR; read once more before giving up.
                job.rechecks++
                handler.postDelayed(timeout, TIMEOUT_MS)
                handler.postDelayed({ if (active === job) settle(job) }, 1400L)
                return@evaluateJavascript
            }
            finish(job, page)
        }
    }

    private fun parse(raw: String?): Page? {
        if (raw.isNullOrBlank()) return null
        val text = decodeJson(raw)
        if (text.isEmpty()) return null
        val json = try {
            JSONObject(text)
        } catch (error: Exception) {
            null
        } ?: return null

        val media = Linker.parseMedia(json.optJSONArray("media"))
        val albums = parseAlbums(json.optJSONArray("albums"))
        val nav = parseNav(json.optJSONObject("nav"))
        val pages = parseStrings(json.optJSONArray("pages")).filter { Trust.isSiteUrl(it) }
        val items = parseItems(json.optJSONArray("items"))
        val tags = parseTags(json.optJSONArray("tags"))
        val url = json.optString("url").ifBlank { webView.url ?: Trust.HOME_URL }
        val title = json.optString("title").ifBlank { "HotPic" }
        val type = json.optString("pageType").ifBlank { if (media.isEmpty()) "list" else "album" }

        val extra = drainCaptured()
        val merged = Linker.merge(media, extra)
        val resolved = when {
            type == "album" || type == "list" -> type
            merged.isNotEmpty() -> "album"
            albums.isNotEmpty() -> "list"
            else -> "other"
        }
        if (nav.isNotEmpty()) lastNav = nav
        if (tags.isNotEmpty()) lastTags = tags
        return Page(
            url = url,
            title = title,
            pageType = resolved,
            media = merged,
            albums = albums,
            nav = nav,
            pages = pages,
            items = if (items.isNotEmpty()) items else pages.map { AlbumLink(page = it) },
            tags = tags
        )
    }

    private fun parseAlbums(array: JSONArray?): List<AlbumCard> {
        if (array == null) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<AlbumCard>(array.length())
        for (index in 0 until array.length()) {
            val card = AlbumCard.fromJson(array.optJSONObject(index)) ?: continue
            if (!seen.add(card.url)) continue
            out.add(card)
            if (out.size >= MAX_ALBUMS) break
        }
        return out
    }

    private fun parseNav(json: JSONObject?): Map<String, String> {
        if (json == null) return emptyMap()
        val out = LinkedHashMap<String, String>()
        val keys = json.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val url = when (val value = json.opt(key)) {
                is JSONObject -> value.optString("url")
                is String -> value
                else -> ""
            }
            if (Trust.isSiteUrl(url)) out[key] = url
        }
        return out
    }

    private fun parseItems(array: JSONArray?): List<AlbumLink> {
        if (array == null) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<AlbumLink>(array.length())
        for (index in 0 until array.length()) {
            val link = AlbumLink.fromJson(array.optJSONObject(index)) ?: continue
            if (!Trust.isSiteUrl(link.page)) continue
            if (!seen.add(link.page)) continue
            out.add(link)
            if (out.size >= MAX_ITEMS) break
        }
        return out
    }

    private fun parseTags(array: JSONArray?): List<TagLink> {
        if (array == null) return emptyList()
        val seen = HashSet<String>()
        val out = ArrayList<TagLink>(array.length())
        for (index in 0 until array.length()) {
            val item = array.optJSONObject(index) ?: continue
            val url = item.optString("url")
            if (!Trust.isSiteUrl(url)) continue
            if (!seen.add(url)) continue
            val label = item.optString("label").ifBlank { url.substringAfterLast('/') }
            out.add(TagLink(label = label, url = url))
            if (out.size >= 120) break
        }
        return out
    }

    private fun parseStrings(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        val out = ArrayList<String>(array.length())
        for (index in 0 until array.length()) {
            val value = array.optString(index)
            if (value.isNotBlank()) out.add(value)
            if (out.size >= MAX_PAGES) break
        }
        return out
    }

    private fun finish(job: Job, page: Page?) {
        if (active !== job) return
        handler.removeCallbacks(timeout)
        settling = false
        active = null
        loadedUrl = if (page != null) job.url else loadedUrl
        try {
            job.callback(page)
        } catch (error: Throwable) {
            CrashGuard.note("callback-${error.javaClass.simpleName}")
        }
        pump()
    }

    private fun failActive(message: String) {
        val job = active ?: return
        handler.removeCallbacks(timeout)
        settling = false
        active = null
        try {
            job.callback(null)
        } catch (error: Throwable) {
            CrashGuard.note("callback-${error.javaClass.simpleName}")
        }
        pump()
    }

    /** Old browser-era hook: keeps any leftover in-page script from throwing. */
    private inner class Bridge {
        @JavascriptInterface
        fun post(payload: String?) {
            if (BuildConfig.DEBUG) android.util.Log.d("HotPicEngine", "bridge: ${payload?.take(120)}")
        }
    }

    private fun inject() {
        if (pageScript.isEmpty()) return
        try {
            webView.evaluateJavascript(pageScript, null)
        } catch (error: Throwable) {
            // A destroyed WebView or a hostile page; the job will time out anyway.
        }
    }

    private fun asset(name: String): String {
        return try {
            webView.context.assets.open(name).bufferedReader().use { it.readText() }
        } catch (error: Exception) {
            ""
        }
    }

    private fun emptyResponse(): WebResourceResponse {
        return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
    }

    companion object {
        private const val COUNT_ALBUMS_SCRIPT =
            "(function(){try{return String(document.querySelectorAll('a[href^=\"/album/\"]').length);}catch(e){return '-1';}})()"

        const val PRIORITY_HIGH = 1
        const val PRIORITY_LOW = 0
        /**
         * Pages that are forms, not lists: filling a "search" box there means typing into
         * somebody's album title. The page itself checks this too; this is the backstop.
         */
        private val EDIT_PAGE = Regex(
            "/(?:upload|create|edit|new|settings|account|profile|login|register|signup|submit)(?:/|$)",
            RegexOption.IGNORE_CASE
        )
        private const val SETTLE_MS = 420L
        /** How long [nextPage] waits for a busy engine: 12 rounds of 400 ms. */
        private const val PAGER_WAITS = 12
        private const val PAGER_WAIT_MS = 400L
        private const val SCROLL_MS = 300L
        private const val TIMEOUT_MS = 22000L
        private const val MAX_SCROLLS = 12
        private const val MAX_CAPTURE = 1200
        private const val MAX_ALBUMS = 200
        private const val MAX_PAGES = 400
        private const val MAX_ITEMS = 1500

        /** Plain-text description of the live page's forward controls and size. */
        private val REPORT_SCRIPT = """
            (function(){
              try {
                var out = [];
                out.push('page: ' + location.href);
                out.push('title: ' + ((document.title || '').slice(0, 80)));
                out.push('document height: ' + document.documentElement.scrollHeight +
                         ', screen height: ' + window.innerHeight);
                out.push('anchors: ' + document.querySelectorAll('a[href]').length +
                         ', buttons: ' + document.querySelectorAll('button').length +
                         ', album links: ' + document.querySelectorAll('a[href*="/album/"]').length);
                var all = document.querySelectorAll('a[href], button, [role=button]');
                var shown = 0;
                for (var i = 0; i < all.length && shown < 14; i++) {
                  var el = all[i];
                  var text = (el.textContent || '').replace(/\s+/g, ' ').trim();
                  var cls = (el.className && el.className.toString) ? el.className.toString() : '';
                  var rel = el.getAttribute('rel') || '';
                  var label = el.getAttribute('aria-label') || '';
                  var probe = (text + ' ' + cls + ' ' + rel + ' ' + label).toLowerCase();
                  if (!/next|more|load|page|pager|older|forward|show/.test(probe)) continue;
                  shown++;
                  var line = '  ' + (el.tagName || '?').toLowerCase();
                  if (cls) line += '.' + cls.split(/\s+/).slice(0, 2).join('.');
                  if (el.id) line += '#' + el.id;
                  line += ' "' + text.slice(0, 32) + '"';
                  if (rel) line += ' rel=' + rel;
                  if (el.href) line += ' -> ' + el.href;
                  out.push(line);
                }
                if (shown === 0) out.push('  (nothing named next/more/page on this page)');
                return out.join('\n');
              } catch (e) { return 'report failed: ' + e; }
            })()
        """.trimIndent()

        /**
         * Finds the way forward on a list page: the pager link (returned as a URL), or a
         * button that loads more (clicked, returns "button"), or nothing.
         */
        private val PAGER_SCRIPT = """
            (function(){
              try {
                var links = document.querySelectorAll('a[href]');
                var next = null;
                for (var i = 0; i < links.length; i++) {
                  var a = links[i];
                  var rel = (a.getAttribute('rel') || '').toLowerCase();
                  var text = (a.textContent || '').trim().toLowerCase();
                  var label = (a.getAttribute('aria-label') || '').toLowerCase();
                  if (rel.indexOf('next') >= 0 || text === 'next' || text === '\u203a' ||
                      text === '\u00bb' || text === '>' || label.indexOf('next') >= 0) {
                    next = a; break;
                  }
                }
                if (!next) {
                  var pager = document.querySelectorAll(
                    '.pagination a, .pager a, .hp-pager a, [class*=pagination] a, [class*=pager] a');
                  for (var j = 0; j < pager.length; j++) {
                    if (pager[j].classList.contains('next') || pager[j].getAttribute('rel') === 'next') {
                      next = pager[j]; break;
                    }
                  }
                }
                if (next && next.href) return next.href;
                function __hpdescribe(el){
                  var d = el.tagName.toLowerCase();
                  if (el.id) d += '#' + el.id;
                  if (el.className && typeof el.className === 'string' && el.className.trim()) {
                    d += '.' + el.className.trim().split(/\s+/).join('.');
                  }
                  d += ' "' + (el.textContent || '').trim().slice(0, 40) + '"';
                  for (var i = 0; i < el.attributes.length; i++) {
                    var a = el.attributes[i];
                    if (a.name.indexOf('data-') === 0 || a.name === 'onclick' || a.name === 'href') {
                      d += ' ' + a.name + '=' + String(a.value).slice(0, 90);
                    }
                  }
                  return d;
                }
                var buttons = document.querySelectorAll('button, a[role=button], [class*=more], [class*=load]');
                for (var k = 0; k < buttons.length; k++) {
                  var b = buttons[k];
                  var t = (b.textContent || '').trim().toLowerCase();
                  if (t.indexOf('more') >= 0 || t.indexOf('load') >= 0 || t.indexOf('next') >= 0 ||
                      t.indexOf('show') >= 0) {
                    try { b.click(); return 'button|' + __hpdescribe(b); } catch (e) {}
                  }
                }
                return 'none';
              } catch (e) { return 'none'; }
            })()
        """.trimIndent()

        const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/124.0.0.0 Mobile Safari/537.36"

        /** Media hosts the site may hand us later; registered as they show up. */
        fun warmHosts() {
            Trust.registerMediaHost("hotpic.cc")
            // The numbered CDNs, in the order the site has used them. cdn3 is dead as of
            // 1.20.0 but stays listed: registering it costs nothing, and a stale name in
            // this list must never be the reason a live one is missing.
            Trust.registerMediaHost("cdn5.kiwi99.space")
            Trust.registerMediaHost("cdn6.kiwi99.space")
            Trust.registerMediaHost("cdn3.kiwi99.space")
            Trust.registerMediaHost("kiwi99.space")
        }

        private fun decodeJson(raw: String): String {
            var text = raw.trim()
            if (text.length >= 2 && text.startsWith("\"") && text.endsWith("\"")) {
                text = try {
                    JSONObject("{\"v\":$text}").optString("v")
                } catch (error: Exception) {
                    text.substring(1, text.length - 1)
                }
            }
            return text.trim()
        }
    }
}

/** Turns the engine's JSON into the app's media model. */
internal object Linker {

    fun parseMedia(array: JSONArray?): List<MediaItem> {
        if (array == null) return emptyList()
        val out = ArrayList<MediaItem>(array.length())
        for (index in 0 until array.length()) {
            val item = MediaItem.fromJson(array.optJSONObject(index)) ?: continue
            out.add(item)
        }
        return out
    }

    fun merge(primary: List<MediaItem>, extra: List<MediaItem>): List<MediaItem> {
        if (extra.isEmpty()) return primary
        if (primary.isEmpty()) return extra
        val seen = HashSet<String>()
        val out = ArrayList<MediaItem>(primary.size + extra.size)
        for (item in primary) {
            if (seen.add(identity(item))) out.add(item)
        }
        for (item in extra) {
            if (seen.add(identity(item))) out.add(item)
        }
        return out
    }

    private fun identity(item: MediaItem): String {
        return Trust.parse(item.url)?.path ?: item.url
    }
}
