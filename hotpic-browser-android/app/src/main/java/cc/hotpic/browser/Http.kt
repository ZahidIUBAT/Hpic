package cc.hotpic.browser

import android.webkit.CookieManager
import okhttp3.Cookie
import okhttp3.CookieJar
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Plain HTTP access to HotPic, sharing the hidden WebView's cookie jar.
 *
 * The site sets session cookies while the engine loads pages; without them a direct
 * request can come back as a challenge or a redirect loop. Sharing [CookieManager]
 * means the requests the app makes on its own look like the session that is already
 * signed in.
 */
object Http {

    class Result(
        val code: Int,
        val contentType: String,
        val bytes: Int,
        val body: String,
        /** The address actually served, after any redirects. */
        val finalUrl: String = ""
    ) {
        val isHtml: Boolean get() = contentType.contains("html", ignoreCase = true) || body.contains("<html", true)
    }

    private val cookies = object : CookieJar {
        override fun loadForRequest(url: HttpUrl): List<Cookie> {
            val raw = try {
                CookieManager.getInstance().getCookie(url.toString())
            } catch (error: Throwable) {
                null
            } ?: return emptyList()
            if (raw.isBlank()) return emptyList()
            return raw.split(";").mapNotNull { part ->
                val trimmed = part.trim()
                if (trimmed.isEmpty() || !trimmed.contains('=')) null else Cookie.parse(url, trimmed)
            }
        }

        override fun saveFromResponse(url: HttpUrl, cookies: List<Cookie>) {
            try {
                val manager = CookieManager.getInstance()
                for (cookie in cookies) manager.setCookie(url.toString(), cookie.toString())
            } catch (error: Throwable) {
                // Losing a cookie only costs a retry.
            }
        }
    }

    /**
     * One dispatcher for the whole app.
     *
     * The default ceiling is 5 requests per host, which is why a grid of thumbnails
     * arrived in queues of five. Phones open many connections to the same CDN quite
     * happily, and the site's own pages use several sub-domains, so both numbers are
     * raised here; the connection pool is what keeps them cheap to reuse.
     */
    private fun tuned(): OkHttpClient.Builder = OkHttpClient.Builder()
        .cookieJar(cookies)
        // The ISP on the phone this was reported from cannot resolve the media CDN at
        // all, while the site itself resolves fine. Every client here therefore falls
        // back to DNS-over-HTTPS when the system resolver has no answer.
        .dns(HostResolver)
        .dispatcher(
            okhttp3.Dispatcher(Executors.newCachedThreadPool()).apply {
                maxRequests = 48
                maxRequestsPerHost = 16
            }
        )
        .connectionPool(okhttp3.ConnectionPool(24, 5, TimeUnit.MINUTES))
        .followRedirects(true)
        .followSslRedirects(true)

    val client: OkHttpClient by lazy {
        tuned()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    /**
     * Thumbnails: short timeouts. A host the device cannot reach must fail in
     * seconds, not hold a slot for half a minute.
     */
    val imageClient: OkHttpClient by lazy {
        client.newBuilder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    fun imageRequest(url: String, referer: String?): Request {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", "image/avif,image/webp,image/*,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
        // Some CDNs refuse a foreign Referer; leaving it out is a second, different
        // request rather than a repeat of the same one.
        if (!referer.isNullOrBlank()) builder.header("Referer", referer)
        return builder.build()
    }

    val downloadClient: OkHttpClient by lazy {
        tuned()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .build()
    }

    /** GET a page as text. Returns null on a transport or HTTP failure. */
    fun get(url: String, referer: String, accept: String = HTML): Result? {
        if (!Trust.isSiteUrl(url) && !Trust.isMediaUrl(url)) return null
        val request = Request.Builder()
            .url(url)
            .header("Referer", referer)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Accept", accept)
            .header("Accept-Language", "en-US,en;q=0.9")
            .build()
        // One page, one retry: a dropped connection or a stall on a mobile network is
        // common enough that giving up on the first miss is what makes pages "sometimes
        // not load". A real 4xx is not retried — that answer will not change.
        for (attempt in 0..1) {
            try {
                client.newCall(request).execute().use { response ->
                    val body = response.body ?: return null
                    val bytes = body.bytes()
                    if (response.code >= 500 && attempt == 0) {
                        // Server hiccup: worth one more try.
                    } else {
                        return Result(
                            code = response.code,
                            contentType = response.header("Content-Type").orEmpty(),
                            bytes = bytes.size,
                            body = String(bytes, Charsets.UTF_8),
                            finalUrl = response.request.url.toString()
                        )
                    }
                }
            } catch (error: Throwable) {
                if (attempt == 1) return null
            }
            try {
                Thread.sleep(240)
            } catch (ignored: InterruptedException) {
                Thread.currentThread().interrupt()
                return null
            }
        }
        return null
    }

    fun cookiesFor(url: String): String {
        return try {
            CookieManager.getInstance().getCookie(url).orEmpty()
        } catch (error: Throwable) {
            ""
        }
    }

    const val HTML = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8"
}
