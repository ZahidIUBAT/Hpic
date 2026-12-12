package cc.hotpic.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.view.View
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.JavascriptInterface
import android.webkit.JsPromptResult
import android.webkit.JsResult
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.Switch
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.util.Collections
import java.util.Locale

/**
 * The browser shell: a locked-down WebView that can only stay inside HotPic,
 * plus the native hand-off into the gallery, player and downloader.
 */
class MainActivity : Activity() {

    private lateinit var webView: WebView
    private lateinit var addressText: TextView
    private lateinit var progressBar: ProgressBar
    private lateinit var blockedChip: TextView
    private lateinit var navAlbumLabel: TextView
    private lateinit var navShieldLabel: TextView
    private lateinit var emptyCard: View
    private lateinit var emptyTitle: TextView
    private lateinit var emptyBody: TextView
    private lateinit var addressWrap: View
    private lateinit var btnMenu: ImageButton

    private val handler = Handler(Looper.getMainLooper())
    private val captured: MutableMap<String, MediaItem> =
        Collections.synchronizedMap(LinkedHashMap<String, MediaItem>())

    private val extractorScript: String by lazy { readAsset("hotpic-extract.js") }
    private val guardScript: String by lazy { readAsset("hotpic-guard.js") }

    private var documentStartSupport = false
    private var currentUrl: String = Trust.HOME_URL
    private var pageTitle: String = ""
    private var pendingAction: Int = ACTION_NONE
    private var desktopMode: Boolean = false
    @Volatile private var lastShieldRefresh: Long = 0L
    private var downloadReceiver: BroadcastReceiver? = null

    private val fallbackRunnable = Runnable {
        if (pendingAction == ACTION_NONE) return@Runnable
        val action = pendingAction
        pendingAction = ACTION_NONE
        val snapshot = captureSnapshot()
        if (snapshot.isEmpty()) {
            toast("No album media captured yet - scroll the page, then retry")
            return@Runnable
        }
        deliver(AlbumPayload(pageTitle.ifBlank { "HotPic album" }, currentUrl, snapshot), action)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        bindViews()
        configureWebView()
        wireUi()
        registerDownloadReceiver()
        askForNotifications()
        val start = savedInstanceState?.getString(STATE_PAGE)
            ?: intent?.data?.toString()?.takeIf { Trust.isSiteUrl(it) }
            ?: Trust.HOME_URL
        webView.loadUrl(start)
    }

    private fun bindViews() {
        webView = findViewById(R.id.webView)
        addressText = findViewById(R.id.addressText)
        progressBar = findViewById(R.id.progressBar)
        blockedChip = findViewById(R.id.blockedChip)
        navAlbumLabel = findViewById(R.id.navAlbumLabel)
        navShieldLabel = findViewById(R.id.navShieldLabel)
        emptyCard = findViewById(R.id.emptyCard)
        emptyTitle = findViewById(R.id.emptyTitle)
        emptyBody = findViewById(R.id.emptyBody)
        addressWrap = findViewById(R.id.addressWrap)
        btnMenu = findViewById(R.id.btnMenu)
    }

    private fun wireUi() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            if (webView.canGoBack()) webView.goBack() else finish()
        }
        findViewById<ImageButton>(R.id.btnRefresh).setOnClickListener { webView.reload() }
        btnMenu.setOnClickListener { showOverflowMenu() }
        addressWrap.setOnClickListener { showAddressDialog() }
        blockedChip.setOnClickListener { showShieldDialog() }
        findViewById<View>(R.id.navHome).setOnClickListener { webView.loadUrl(Trust.HOME_URL) }
        findViewById<View>(R.id.navAlbum).setOnClickListener { requestExtraction(ACTION_GALLERY) }
        findViewById<View>(R.id.navDownload).setOnClickListener { requestExtraction(ACTION_DOWNLOAD) }
        findViewById<View>(R.id.navShield).setOnClickListener { showShieldDialog() }
        findViewById<View>(R.id.emptyRetry).setOnClickListener {
            emptyCard.visibility = View.GONE
            webView.reload()
        }
        refreshShieldUi()
        updateAddress()
    }

    private fun showOverflowMenu() {
        val menu = PopupMenu(this, btnMenu)
        menu.menu.add(0, MENU_ADDRESS, 1, "Open address\u2026")
        menu.menu.add(0, MENU_HOME, 2, "HotPic home")
        menu.menu.add(0, MENU_GALLERY, 3, "Album gallery")
        menu.menu.add(0, MENU_DOWNLOAD, 4, "Download this page")
        menu.menu.add(0, MENU_SHIELD, 5, "Shield & filters")
        menu.menu.add(0, MENU_DESKTOP, 6, if (desktopMode) "Mobile site" else "Desktop site")
        menu.menu.add(0, MENU_ABOUT, 7, "About")
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                MENU_ADDRESS -> showAddressDialog()
                MENU_HOME -> webView.loadUrl(Trust.HOME_URL)
                MENU_GALLERY -> requestExtraction(ACTION_GALLERY)
                MENU_DOWNLOAD -> requestExtraction(ACTION_DOWNLOAD)
                MENU_SHIELD -> showShieldDialog()
                MENU_DESKTOP -> toggleDesktopMode()
                MENU_ABOUT -> showAboutDialog()
            }
            true
        }
        menu.show()
    }

    private fun toggleDesktopMode() {
        desktopMode = !desktopMode
        applyUserAgent()
        webView.reload()
        toast(if (desktopMode) "Desktop user agent" else "Mobile user agent")
    }

    private fun showAboutDialog() {
        val body = """
            HotPic Browser ${BuildConfig.VERSION_NAME}

            A focused reader for HotPic albums:
            • native gallery with photo and video filters
            • full album, photos-only and videos-only ZIP downloads
            • native streaming player (MP4, WebM, HLS)
            • document-start pop-up, ad and tracker blocking
            • browsing is locked to HotPic domains

            Media is downloaded exactly as the site serves it. Nothing is decrypted,
            bypassed or re-hosted, and no credentials are stored.
        """.trimIndent()
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.about_title))
            .setMessage(body)
            .setPositiveButton(getString(R.string.close), null)
            .show()
    }

    private fun showAddressDialog() {
        val input = EditText(this).apply {
            setText(currentUrl)
            setSelection(text.length)
            hint = getString(R.string.address_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
            setTextColor(Color.WHITE)
            setHintTextColor(Color.parseColor("#9A9AA8"))
            setSingleLine(true)
        }
        val wrapper = FrameLayout(this).apply {
            setPadding(dp(20), dp(4), dp(20), 0)
            addView(input, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.open_url))
            .setView(wrapper)
            .setPositiveButton("Open") { _, _ -> navigate(input.text.toString()) }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun navigate(raw: String) {
        var value = raw.trim()
        if (value.isEmpty()) return
        if (!value.contains("://")) value = "https://$value"
        val uri = Trust.parse(value)
        if (uri == null || !Trust.isSiteUrl(value)) {
            toast("This app only opens HotPic pages")
            return
        }
        webView.loadUrl(value)
    }

    private fun showShieldDialog() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(4), dp(20), dp(0))
        }
        val summary = TextView(this).apply {
            text = shieldSummary()
            setTextColor(Color.parseColor("#9A9AA8"))
            textSize = 13f
            setLineSpacing(0f, 1.15f)
        }
        val toggle = Switch(this).apply {
            text = "Pop-up and ad blocking"
            isChecked = AdBlocker.enabled
            setTextColor(Color.WHITE)
            setPadding(0, dp(14), 0, 0)
            setOnCheckedChangeListener { _, checked ->
                AdBlocker.enabled = checked
                refreshShieldUi()
                summary.text = shieldSummary()
            }
        }
        root.addView(summary)
        root.addView(toggle)
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.shield_title))
            .setView(root)
            .setPositiveButton("Reset counters") { _, _ ->
                AdBlocker.resetStats()
                refreshShieldUi()
            }
            .setNegativeButton(getString(R.string.close), null)
            .show()
    }

    private fun shieldSummary(): String {
        val builder = StringBuilder()
        builder.append("Blocked requests: ").append(AdBlocker.blockCount.get()).append('\n')
        builder.append("Pop-ups stopped: ").append(AdBlocker.popupCount.get()).append('\n')
        builder.append("Page: ").append(hostLabel(currentUrl).ifBlank { "hotpic.cc" }).append('\n')
        val hosts = AdBlocker.topHosts(5)
        if (hosts.isEmpty()) {
            builder.append("\nNo blocked hosts yet on this session.")
        } else {
            builder.append("\nTop blocked hosts:\n")
            for (row in hosts) {
                builder.append("  ").append(row.first).append("  \u00b7  ").append(row.second).append('\n')
            }
        }
        builder.append("\nOff-site navigations, third-party frames and JS dialogs are cancelled;")
        builder.append(" media requests stay on HotPic hosts only.")
        return builder.toString()
    }

    private fun scheduleShieldRefresh() {
        val now = System.currentTimeMillis()
        if (now - lastShieldRefresh < 250L) return
        lastShieldRefresh = now
        runOnUiThread { refreshShieldUi() }
    }

    private fun refreshShieldUi() {
        val blocked = AdBlocker.blockCount.get()
        val popups = AdBlocker.popupCount.get()
        val total = blocked + popups
        if (total > 0 && AdBlocker.enabled) {
            blockedChip.visibility = View.VISIBLE
            val text = if (popups > 0) {
                String.format(Locale.US, "%d blocked \u00b7 %d pop-ups", blocked, popups)
            } else {
                String.format(Locale.US, "%d blocked", blocked)
            }
            blockedChip.text = text
        } else {
            blockedChip.visibility = View.GONE
        }
        navShieldLabel.text = if (total > 0) "Shield $total" else getString(R.string.shield)
    }

    // ---------------------------------------------------------------- WebView

    @SuppressLint("SetJavaScriptEnabled")
    private fun configureWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.setGeolocationEnabled(false)
        settings.mediaPlaybackRequiresUserGesture = true
        settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        settings.cacheMode = WebSettings.LOAD_DEFAULT
        settings.useWideViewPort = true
        settings.loadWithOverviewMode = true
        settings.builtInZoomControls = false
        settings.displayZoomControls = false
        settings.textZoom = 100
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            settings.safeBrowsingEnabled = true
        }
        applyUserAgent()

        webView.setBackgroundColor(Color.parseColor("#0A0A0E"))
        webView.isScrollbarFadingEnabled = true
        if (BuildConfig.DEBUG) {
            WebView.setWebContentsDebuggingEnabled(true)
        }

        val cookies = CookieManager.getInstance()
        cookies.setAcceptCookie(true)
        cookies.setAcceptThirdPartyCookies(webView, false)

        webView.addJavascriptInterface(PayloadBridge(), "HotPicNative")

        documentStartSupport = try {
            WebViewFeature.isFeatureSupported(WebViewFeature.DOCUMENT_START_SCRIPT)
        } catch (error: Throwable) {
            false
        }
        if (documentStartSupport) {
            try {
                WebViewCompat.addDocumentStartJavaScript(webView, guardScript, setOf("*"))
                WebViewCompat.addDocumentStartJavaScript(webView, extractorScript, setOf("*"))
            } catch (error: Throwable) {
                documentStartSupport = false
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onCreateWindow(
                view: WebView?,
                isDialog: Boolean,
                isUserGesture: Boolean,
                resultMsg: android.os.Message?
            ): Boolean {
                AdBlocker.recordPopup()
                refreshShieldUi()
                return false
            }

            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                pageTitle = title.orEmpty()
            }

            override fun onJsAlert(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                AdBlocker.recordPopup()
                refreshShieldUi()
                result?.cancel()
                return true
            }

            override fun onJsConfirm(view: WebView?, url: String?, message: String?, result: JsResult?): Boolean {
                AdBlocker.recordPopup()
                refreshShieldUi()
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
                AdBlocker.recordPopup()
                refreshShieldUi()
                result?.cancel()
                return true
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                callback?.invoke(origin, false, false)
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                request?.deny()
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val uri = request?.url ?: return false
                val scheme = uri.scheme?.lowercase(Locale.US)
                if (scheme == "https" || scheme == "http") {
                    if (Trust.isSiteHost(uri.host)) return false
                    AdBlocker.recordBlock(uri.host)
                    AdBlocker.recordPopup()
                    refreshShieldUi()
                    toast("Blocked external page \u00b7 ${uri.host ?: "unknown"}")
                    return true
                }
                // intent://, market://, tg://, tel: etc. are classic redirect vectors.
                AdBlocker.recordPopup()
                refreshShieldUi()
                toast("Blocked ${scheme ?: "unknown"} link")
                return true
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                if (AdBlocker.isBlocked(uri)) {
                    AdBlocker.recordBlock(uri.host)
                    scheduleShieldRefresh()
                    return blockedResponse()
                }
                val accept = request.requestHeaders?.get("Accept").orEmpty()
                if (accept.contains("text/html", true) && !Trust.isSiteHost(uri.host)) {
                    // Third-party frame: an ad surface, never needed for our viewer.
                    AdBlocker.recordBlock(uri.host)
                    AdBlocker.recordPopup()
                    scheduleShieldRefresh()
                    return blockedResponse()
                }
                val url = uri.toString()
                val kind = detectMediaKind(url)
                if (kind != null) {
                    Trust.registerMediaHost(uri.host)
                    remember(url, kind)
                }
                return null
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                super.onPageStarted(view, url, favicon)
                currentUrl = url ?: currentUrl
                updateAddress()
                emptyCard.visibility = View.GONE
                pendingAction = ACTION_NONE
                captured.clear()
                navAlbumLabel.text = getString(R.string.album)
                progressBar.progress = 0
                progressBar.visibility = View.VISIBLE
                if (!documentStartSupport) injectFallbackScripts()
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                currentUrl = url ?: currentUrl
                updateAddress()
                progressBar.visibility = View.GONE
                view?.evaluateJavascript("window.__hotpicCount ? window.__hotpicCount() : '0'") { value ->
                    val count = value?.trim()?.trim('"')?.toIntOrNull() ?: 0
                    if (count > 0) {
                        navAlbumLabel.text = "Album \u00b7 $count"
                    } else {
                        navAlbumLabel.text = getString(R.string.album)
                    }
                }
            }

            override fun onReceivedError(
                view: WebView?,
                request: WebResourceRequest?,
                error: WebResourceError?
            ) {
                super.onReceivedError(view, request, error)
                if (request?.isForMainFrame != true) return
                progressBar.visibility = View.GONE
                emptyTitle.text = "Page did not load"
                emptyBody.text = error?.description?.toString().orEmpty().ifBlank { "Check the connection and retry." }
                emptyCard.visibility = View.VISIBLE
            }
        }

        webView.setDownloadListener { url, _, _, _, _ ->
            val kind = detectMediaKind(url)
            if (kind != null) {
                DownloadFlow.startSingle(this, MediaItem(url = url, kind = kind))
            } else {
                AdBlocker.recordPopup()
                refreshShieldUi()
                toast("Blocked download \u00b7 ${hostLabel(url).ifBlank { "unknown host" }}")
            }
        }
    }

    private fun applyUserAgent() {
        webView.settings.userAgentString = if (desktopMode) {
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) " +
                "Chrome/124.0.0.0 Safari/537.36 HotPicBrowser/${BuildConfig.VERSION_NAME}"
        } else {
            HotPicApp.userAgentOf(this)
        }
    }

    private fun injectFallbackScripts() {
        try {
            webView.evaluateJavascript(guardScript, null)
            webView.evaluateJavascript(extractorScript, null)
        } catch (error: Exception) {
            // Nothing else to do: native blocking still works.
        }
    }

    private fun blockedResponse(): WebResourceResponse {
        return WebResourceResponse(
            "text/plain",
            "utf-8",
            204,
            "Blocked",
            emptyMap<String, String>(),
            ByteArrayInputStream(ByteArray(0))
        )
    }

    private fun remember(url: String, kind: String) {
        if (captured.size > 900) return
        val key = kind + "|" + (Trust.parse(url)?.path ?: url)
        if (!captured.containsKey(key)) {
            captured[key] = MediaItem(url = url, kind = kind)
        }
    }

    private fun captureSnapshot(): List<MediaItem> {
        synchronized(captured) {
            return ArrayList(captured.values)
        }
    }

    private fun updateAddress() {
        val host = hostLabel(currentUrl)
        addressText.text = host.ifBlank { getString(R.string.address_hint) }
    }

    // ------------------------------------------------------------- extraction

    private fun requestExtraction(action: Int) {
        if (!Trust.isSiteUrl(webView.url)) {
            toast("Open a HotPic album first")
            return
        }
        pendingAction = action
        handler.removeCallbacks(fallbackRunnable)
        handler.postDelayed(fallbackRunnable, 2600)
        webView.evaluateJavascript("window.__hotpicExtract ? window.__hotpicExtract() : 'no-extractor'", null)
    }

    private fun handleBridgePayload(json: String) {
        val payload = try {
            JSONObject(json)
        } catch (error: Exception) {
            return
        }
        if (payload.optString("type") != "album") return
        if (!Trust.isSiteUrl(webView.url)) return

        val domItems = ArrayList<MediaItem>()
        val array = payload.optJSONArray("media")
        if (array != null) {
            var index = 0
            while (index < array.length() && domItems.size < 1500) {
                val row = array.optJSONObject(index)
                index++
                val item = MediaItem.fromJson(row) ?: continue
                if (!Trust.isMediaUrl(item.url)) continue
                if (item.poster != null && !Trust.isMediaUrl(item.poster)) {
                    domItems.add(item.copy(poster = null))
                } else {
                    domItems.add(item)
                }
            }
        }

        val merged = MediaMerge.merge(domItems, captureSnapshot())
        val albumUrl = payload.optString("albumUrl").takeIf { Trust.isSiteUrl(it) }
            ?: webView.url
            ?: Trust.HOME_URL
        val title = payload.optString("albumTitle")
            .ifBlank { pageTitle }
            .ifBlank { "HotPic album" }
        val result = AlbumPayload(title = title, pageUrl = albumUrl, items = merged)
        AlbumBus.last = result

        val action = pendingAction
        pendingAction = ACTION_NONE
        handler.removeCallbacks(fallbackRunnable)
        deliver(result, action)
    }

    private fun deliver(payload: AlbumPayload, action: Int) {
        when (action) {
            ACTION_GALLERY -> {
                AlbumBus.pending = payload
                startActivity(Intent(this, AlbumActivity::class.java))
            }
            ACTION_DOWNLOAD -> showDownloadSheet(payload)
            else -> {
                if (payload.items.isEmpty()) {
                    toast("No album media found on this page")
                } else {
                    toast(plural(payload.items.size, "file", "files") + " ready \u00b7 tap Album")
                }
            }
        }
        if (action != ACTION_NONE) {
            navAlbumLabel.text = "Album \u00b7 ${payload.items.size}"
        }
    }

    private fun showDownloadSheet(payload: AlbumPayload) {
        val photos = payload.items.count { !it.isVideo }
        val videos = payload.items.count { it.isVideo }
        if (payload.items.isEmpty()) {
            toast("No album media found on this page")
            return
        }
        val labels = arrayOf(
            "Full album \u00b7 ${payload.items.size} files",
            "Photos only \u00b7 $photos files",
            "Videos only \u00b7 $videos files"
        )
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.album_zip))
            .setItems(labels) { _, which ->
                val selection = when (which) {
                    1 -> payload.items.filter { !it.isVideo }
                    2 -> payload.items.filter { it.isVideo }
                    else -> payload.items
                }
                if (selection.isEmpty()) {
                    toast("This album has no files of that type")
                } else {
                    DownloadFlow.startZip(this, payload, selection)
                }
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    /** Called from page JavaScript on the WebView thread. */
    private inner class PayloadBridge {
        @JavascriptInterface
        fun post(json: String?) {
            if (json.isNullOrBlank()) return
            runOnUiThread { handleBridgePayload(json) }
        }
    }

    // --------------------------------------------------------------- lifecycle

    private fun registerDownloadReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                val message = intent?.getStringExtra(DownloadService.EXTRA_MESSAGE) ?: return
                if (message.startsWith("ZIP ready") ||
                    message.startsWith("Download failed") ||
                    message.startsWith("Saved")
                ) {
                    toast(message)
                }
            }
        }
        downloadReceiver = receiver
        val filter = IntentFilter(DownloadService.ACTION_PROGRESS)
        ContextCompat.registerReceiver(this, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun askForNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
            if (!granted) {
                requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), REQUEST_NOTIFICATIONS)
            }
        }
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        val url = intent?.data?.toString()
        if (url != null && Trust.isSiteUrl(url)) {
            webView.loadUrl(url)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_PAGE, webView.url ?: currentUrl)
        super.onSaveInstanceState(outState)
    }

    override fun onResume() {
        super.onResume()
        webView.onResume()
        refreshShieldUi()
    }

    override fun onPause() {
        webView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        downloadReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (error: Exception) {
                // already gone
            }
        }
        if (::webView.isInitialized) {
            webView.destroy()
        }
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java, kept for pre-33 back handling")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        DownloadFlow.handleResult(this, requestCode, resultCode, data)
    }

    private fun readAsset(name: String): String {
        return try {
            assets.open(name).bufferedReader().use { it.readText() }
        } catch (error: Exception) {
            ""
        }
    }

    companion object {
        private const val STATE_PAGE = "page"
        private const val REQUEST_NOTIFICATIONS = 5802
        private const val ACTION_NONE = 0
        private const val ACTION_GALLERY = 1
        private const val ACTION_DOWNLOAD = 2
        private const val MENU_ADDRESS = 1
        private const val MENU_HOME = 2
        private const val MENU_GALLERY = 3
        private const val MENU_DOWNLOAD = 4
        private const val MENU_SHIELD = 5
        private const val MENU_DESKTOP = 6
        private const val MENU_ABOUT = 7
    }
}
