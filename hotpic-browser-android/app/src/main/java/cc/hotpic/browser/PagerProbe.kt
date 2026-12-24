package cc.hotpic.browser

import android.os.Handler
import android.os.Looper
import org.jsoup.Jsoup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Reports how a list page pages — from both sides.
 *
 * "Next page doesn't work" can mean three different things: the site has no pager at all
 * (infinite scroll), it has a link whose address the app never guessed, or it has a button
 * drawn by script. A static parse can only see the first two, and from a screenshot all
 * three look identical. This prints the plain HTTP view and then the *live* page's own
 * elements, so the answer can be copied off the phone instead of guessed at.
 */
object PagerProbe {

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun report(url: String, engine: SiteEngine?, callback: (String) -> Unit) {
        val target = url.ifBlank { Trust.HOME_URL }
        worker.execute {
            val head = describeHttp(target)
            main.post {
                if (engine == null) {
                    callback(head + "\n== live page ==\nengine is not ready\n")
                } else {
                    val started = System.currentTimeMillis()
                    engine.pagerReport(target) { live ->
                        val took = System.currentTimeMillis() - started
                        callback(head + "\n== live page (${took} ms) ==\n" + live + "\n")
                    }
                }
            }
        }
    }

    private fun describeHttp(url: String): String {
        val text = StringBuilder()
        text.append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) pager probe\n")
        text.append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append('\n')
        text.append("list: ").append(url).append('\n')
        text.append(Repository.pagerDebug).append('\n')
        text.append("\n== speed ==\n").append(Perf.summary()).append('\n')

        val started = System.currentTimeMillis()
        val result = Http.get(url, Trust.HOME_URL)
        val took = System.currentTimeMillis() - started
        text.append("== http ==\n")
        if (result == null) {
            text.append("no answer at all (timeout, DNS or TLS)\n")
            return text.toString()
        }
        text.append("code ").append(result.code).append(", ").append(result.bytes)
            .append(" bytes in ").append(took).append(" ms, type ")
            .append(result.contentType.ifBlank { "unknown" }).append('\n')
        text.append("served from: ").append(result.finalUrl).append('\n')

        val document = try {
            Jsoup.parse(result.body, url)
        } catch (error: Throwable) {
            null
        }
        if (document == null) {
            text.append("not parseable as HTML\n")
            return text.toString()
        }
        val anchors = document.select("a[href]")
        val nextNamed = anchors.filter { link ->
            val words = (link.text() + " " + link.attr("rel") + " " + link.attr("aria-label"))
                .lowercase()
            Regex("next|more|older|page|\\u203a|\\u00bb").containsMatchIn(words)
        }
        text.append("title: ").append(document.title().take(80)).append('\n')
        val albumLinks = anchors.count { it.absUrl("href").contains("/album/") }
        text.append("anchors: ").append(anchors.size)
            .append(", album links: ").append(albumLinks)
            .append(", pager-ish: ").append(nextNamed.size).append('\n')
        if (nextNamed.isNotEmpty()) {
            text.append("forward candidates in the HTML:\n")
            for (link in nextNamed.take(10)) {
                text.append("  ").append(link.tagName().lowercase())
                val classes = link.className().trim()
                if (classes.isNotEmpty()) text.append('.').append(classes.replace(" ", ".").take(40))
                text.append(" \"").append(link.text().take(28)).append("\"")
                val rel = link.attr("rel")
                if (rel.isNotEmpty()) text.append(" rel=").append(rel)
                text.append(" -> ").append(link.absUrl("href").takeLast(60)).append('\n')
            }
        } else {
            text.append("forward candidates in the HTML: none\n")
        }
        return text.toString()
    }
}
