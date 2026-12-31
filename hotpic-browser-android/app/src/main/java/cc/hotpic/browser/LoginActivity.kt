package cc.hotpic.browser

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView

/**
 * The site's own sign-in page, shown in a real WebView.
 *
 * Why here and not in the phone's browser: Android gives every app its own cookie
 * store, so a session created in Chrome can never be read by this app. A login made in
 * this WebView lands in the same [CookieManager] the hidden engine uses, which means the
 * engine is signed in from that moment on — no tokens, no copying cookies by hand.
 *
 * Navigation is deliberately unrestricted (https only) because a site may hand login to
 * a third-party provider; the ad filter still runs, so a pop-up cannot open a window
 * over the form.
 */
class LoginActivity : Activity() {

    private lateinit var web: WebView
    private lateinit var progress: ProgressBar
    private lateinit var title: TextView
    private var startAt: String = ""
    private var recovered = false

    private fun looksMissing(pageTitle: String, url: String?): Boolean {
        val text = pageTitle.lowercase()
        val missing = text.contains("404") || text.contains("not found") || text.contains("oops")
        // Only recover once, and never loop back to a page we already fell back to.
        return missing && url != null && url != Trust.HOME_URL
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("login-screen")
        setContentView(R.layout.activity_login)
        web = findViewById(R.id.loginWeb)
        progress = findViewById(R.id.loginProgress)
        title = findViewById(R.id.loginTitle)

        findViewById<ImageView>(R.id.btnClose).setOnClickListener { finish() }
        findViewById<Button>(R.id.btnDone).setOnClickListener {
            flushCookies()
            setResult(RESULT_OK)
            finish()
        }
        title.text = "Sign in"

        val settings = web.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.loadsImagesAutomatically = true
        settings.userAgentString = SiteEngine.USER_AGENT
        settings.javaScriptCanOpenWindowsAutomatically = false
        settings.setSupportMultipleWindows(false)
        settings.mediaPlaybackRequiresUserGesture = true
        settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
        // A sign-in page reads forms. It has no business opening local files or content
        // providers, and third-party cookies here only served the ad frames the blocker
        // drops anyway.
        settings.allowFileAccess = false
        settings.allowContentAccess = false
        settings.setGeolocationEnabled(false)
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(web, false)

        web.webChromeClient = object : android.webkit.WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progress.progress = newProgress
                progress.visibility = if (newProgress >= 100) View.GONE else View.VISIBLE
            }
        }

        web.webViewClient = object : WebViewClient() {
            /**
             * Only the web is reachable from here.
             *
             * The sign-in view follows the site's own redirects and may hand over to an
             * authenticator on another host, so it is not restricted to one domain — but
             * `file://`, `content://`, `javascript:` and `intent://` are refused outright:
             * none of them is a login page, and each of them is a way out of the sandbox.
             * When it does leave the site, the bar says which host it is on, because this
             * view has no address field for the user to check.
             */
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val uri = request?.url ?: return true
                val scheme = uri.scheme?.lowercase()
                if (scheme != "http" && scheme != "https") {
                    CrashGuard.note("login-blocked-scheme")
                    return true
                }
                if (request.isForMainFrame && !Trust.isSiteUrl(uri.toString())) {
                    val host = uri.host?.take(28) ?: "Sign in"
                    web.post { title.text = host }
                }
                return false
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val uri = request?.url ?: return null
                if (AdBlocker.isBlocked(uri)) {
                    AdBlocker.recordBlock(uri.host)
                    return WebResourceResponse("text/plain", "utf-8", "".byteInputStream())
                }
                return null
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
                val pageTitle = view?.title.orEmpty()
                title.text = pageTitle.take(28).ifBlank { "Sign in" }
                progress.visibility = View.GONE
                // A guessed login route may not exist on this site; land on the home
                // page instead of leaving the user on a 404.
                if (!recovered && looksMissing(pageTitle, url)) {
                    recovered = true
                    view?.loadUrl(Trust.HOME_URL)
                }
            }
        }

        val requested = intent?.getStringExtra(EXTRA_URL).orEmpty()
        val wanted = Trust.secure(requested)
        startAt = if (wanted != null && Trust.isSiteUrl(wanted)) wanted else LOGIN_URL
        web.loadUrl(startAt)
    }

    private fun flushCookies() {
        try {
            CookieManager.getInstance().flush()
        } catch (error: Throwable) {
            CrashGuard.note("cookie-flush-failed")
        }
    }

    override fun onPause() {
        flushCookies()
        super.onPause()
    }

    override fun onDestroy() {
        flushCookies()
        if (::web.isInitialized) {
            try {
                web.destroy()
            } catch (error: Throwable) {
                // Nothing left to do.
            }
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_URL = "login_url"

        /** The site's login route, with its home page as the fallback landing spot. */
        private val LOGIN_URL = Trust.HOME_URL.trimEnd('/') + "/login"
    }
}
