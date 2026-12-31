package cc.hotpic.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.ImageView
import android.widget.ProgressBar

/**
 * A small, safe site view for the rare page that has no native screen: the
 * site's own "random" or account pages. Ads, pop-ups and off-site navigation
 * are all stopped here, and the shield counters are shared with the engine.
 */
class BrowserActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var address: EditText
    private lateinit var progress: ProgressBar

    /**
     * The ad guard, read from the APK once.
     *
     * It used to be read on the main thread in onPageStarted, i.e. on every page load.
     */
    private val guardScript: String by lazy { readAsset("hotpic-guard.js") }

    /** The site's one search script, shared with the hidden engine. */
    private val searchScript: String by lazy { readAsset("hotpic-search.js") }

    private fun readAsset(name: String): String = try {
        assets.open(name).bufferedReader().use { it.readText() }
    } catch (error: Exception) {
        ""
    }

    /** Set when this view was opened to run a search on the site itself. */
    private var searchQuery: String? = null
    private var searchSubmitted = false
    private var searchStartUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browser)
        web = findViewById(R.id.web)
        address = findViewById(R.id.address)
        progress = findViewById(R.id.progress)

        configure()
        // The two scripts live in the APK: read them once, off the main thread, instead of
        // opening an asset on the UI thread at every page start.
        Thread {
            runCatching {
                guardScript.length
                searchScript.length
            }
        }.start()

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { goBack() }
        findViewById<ImageView>(R.id.btnReload).setOnClickListener { web.reload() }
        findViewById<ImageView>(R.id.btnShield).setOnClickListener { showShield() }

        address.setOnKeyListener { _, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN) {
                val typed = address.text.toString().trim()
                val target = if (typed.startsWith("http")) typed else "https://$typed"
                if (Trust.isSiteUrl(target)) web.loadUrl(target) else toast("Only HotPic pages open here")
                true
            } else {
                false
            }
        }

        searchQuery = intent?.getStringExtra(EXTRA_SEARCH)?.trim()?.takeIf { it.isNotEmpty() }
        val target = intent?.getStringExtra(EXTRA_URL) ?: Trust.HOME_URL
        searchStartUrl = if (Trust.isSiteUrl(target)) target else Trust.HOME_URL
        web.loadUrl(searchStartUrl ?: Trust.HOME_URL)
        if (searchQuery != null) toast("Searching the site for \"$searchQuery\"…")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun configure() {
        val settings = web.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.userAgentString = SiteEngine.USER_AGENT
        settings.loadsImagesAutomatically = true
        settings.blockNetworkImage = false

        web.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress in 1..99) View.VISIBLE else View.GONE
            }

            override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                result?.confirm()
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
        }

        web.webViewClient = object : WebViewClient() {

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val url = request?.url?.toString() ?: return true
                if (!request.isForMainFrame) {
                    // Cancelling every sub-frame also cancelled the site's own player and
                    // embeds. A frame that stays on HotPic is kept; anything off-site is an
                    // ad frame and never loads.
                    if (Trust.isSiteUrl(url)) return false
                    AdBlocker.recordBlock(Trust.parse(url)?.host)
                    return true
                }
                if (!Trust.isSiteUrl(url)) {
                    // Never leave HotPic inside this view: those are the tab-grabbing ads.
                    AdBlocker.recordPopup()
                    return true
                }
                return false
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url ?: return null
                if (AdBlocker.isBlocked(url)) {
                    AdBlocker.recordBlock(url.host)
                    return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
                }
                return null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)
                if (url != null) address.setText(url)
                injectGuard(view)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                if (url != null) address.setText(url)
                injectGuard(view)
                onSearchPageLoaded(view, url)
            }
        }
        web.setDownloadListener { url, _, _, _, _ ->
            val kind = detectMediaKind(url)
            if (kind != null && Trust.isMediaUrl(url)) {
                DownloadFlow.start(this, "HotPic file", web.url ?: Trust.HOME_URL, listOf(MediaItem(url, kind)))
            } else {
                toast("That file isn't a picture or video")
            }
        }
    }

    /**
     * Runs the site's own search, then learns the address it lands on.
     *
     * The first page load types the query into whatever search box the site has. Once a
     * different page arrives, its address is the answer to "where does this site search":
     * it is stored, so the next search runs natively over HTTP instead of opening a view.
     */
    private fun onSearchPageLoaded(view: WebView?, url: String?) {
        val query = searchQuery ?: return
        if (view == null) return
        if (!searchSubmitted) {
            val start = searchStartUrl
            if (start == null || url == null || samePage(url, start)) {
                submitSearch(view, query)
            }
            return
        }
        val landed = url ?: return
        if (!Trust.isSiteUrl(landed) || samePage(landed, searchStartUrl ?: "")) return
        val encoded = try {
            java.net.URLEncoder.encode(query, "UTF-8")
        } catch (error: Throwable) {
            query
        }
        val slug = query.lowercase().replace(Regex("\\s+"), "-")
        val template = when {
            landed.contains(encoded) -> landed.replace(encoded, "%s")
            landed.contains(slug) -> landed.replace(slug, "%s")
            landed.contains(query.replace(" ", "+")) -> landed.replace(query.replace(" ", "+"), "%s")
            else -> null
        }
        if (template != null) {
            Settings.searchTemplate = template
            Repository.learnSearchAddress(template)
            toast("Search address saved — next time it runs natively")
        } else {
            toast("Results are in the site's page — copy the address to keep it")
        }
        searchQuery = null
    }

    /** Types the query into the site's search box and presses enter. */
    private fun submitSearch(view: WebView, query: String) {
        val literal = try {
            org.json.JSONObject.quote(query)
        } catch (error: Throwable) {
            "\"" + query.replace("\"", "") + "\""
        }
        try {
            val script = searchScript + "\n;window.__hotpicSearch(" + literal + ");"
            view.evaluateJavascript(script) { result ->
                val outcome = result?.trim()?.trim('"').orEmpty()
                if (outcome == "submit" || outcome == "navigate") {
                    searchSubmitted = true
                } else if (outcome == "skip") {
                    // An upload/edit form is not a search page: nothing was typed.
                    toast("This page has no search box — open the home page first")
                } else {
                    toast("No search box found on this page")
                }
            }
        } catch (error: Throwable) {
            toast("Could not run the site's search here")
        }
    }

    private fun samePage(a: String, b: String): Boolean =
        a.trimEnd('/').equals(b.trimEnd('/'), ignoreCase = true)

    private fun injectGuard(view: WebView?) {
        if (view == null) return
        try {
            val script = guardScript
            if (script.isEmpty()) return
            view.evaluateJavascript(script, null)
        } catch (error: Exception) {
            // Guard is a nicety; the WebViewClient already blocks most of it.
        }
    }

    private fun goBack() {
        if (web.canGoBack()) {
            web.goBack()
        } else {
            finish()
        }
    }

    private fun showShield() {
        val snapshot = AdBlocker.snapshot()
        val top = AdBlocker.topHosts(8)
        val text = StringBuilder()
        text.append("Pop-ups stopped: ${AdBlocker.popupCount.get()}\n")
        text.append("Requests blocked: ${AdBlocker.blockCount.get()}\n")
        text.append("Hosts on the list: ${snapshot.size}\n")
        if (top.isNotEmpty()) {
            text.append("\nBusiest hosts:\n")
            for ((host, count) in top) text.append("• $host — $count\n")
        }
        text.append("\nThis view only ever shows hotpic.cc.")
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.shield_title)
            .setMessage(text.toString().trim())
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Copy link") { _, _ ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", web.url ?: Trust.HOME_URL))
            }
            .show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        DownloadFlow.handleResult(this, requestCode, grantResults)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            goBack()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        // A view that was never found (the screen died before inflation finished) must not
        // turn a tidy-up into an UninitializedPropertyAccessException on the way out.
        if (::web.isInitialized) {
            try {
                web.stopLoading()
                web.destroy()
            } catch (error: Throwable) {
                CrashGuard.note("browser-destroy-failed")
            }
        }
        super.onDestroy()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_URL = "browser_url"
        const val EXTRA_SEARCH = "browser_search"

    }
}
