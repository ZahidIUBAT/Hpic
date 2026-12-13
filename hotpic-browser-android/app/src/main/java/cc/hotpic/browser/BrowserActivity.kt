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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browser)
        web = findViewById(R.id.web)
        address = findViewById(R.id.address)
        progress = findViewById(R.id.progress)

        configure()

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

        val target = intent?.getStringExtra(EXTRA_URL) ?: Trust.HOME_URL
        web.loadUrl(if (Trust.isSiteUrl(target)) target else Trust.HOME_URL)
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
                if (!request.isForMainFrame) return true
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

    private fun injectGuard(view: WebView?) {
        if (view == null) return
        try {
            val script = assets.open("hotpic-guard.js").bufferedReader().use { it.readText() }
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
        web.stopLoading()
        web.destroy()
        super.onDestroy()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val EXTRA_URL = "browser_url"
    }
}
