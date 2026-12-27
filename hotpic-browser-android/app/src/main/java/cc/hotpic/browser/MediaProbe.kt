package cc.hotpic.browser

import android.os.Handler
import android.os.Looper
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Explains why a picture or a clip would not load.
 *
 * "Thumb doesn't work, player and photos too" has one of a few causes, and they are
 * indistinguishable on screen: the CDN moved to a host the app refuses, the CDN answers
 * 403 to a foreign Referer, the file is gone, or the network simply cannot reach the host.
 * Each of those is a different request. This makes them — with the referer, without it,
 * on the site host, on the CDN host — and prints the status, content type, the first bytes
 * and the exception name for each, so the answer is a copy rather than a guess.
 */
object MediaProbe {

    private val worker = Executors.newSingleThreadExecutor()
    private val main = Handler(Looper.getMainLooper())

    fun report(pageUrl: String, items: List<MediaItem>, callback: (String) -> Unit) {
        val sample = ArrayList<MediaItem>(3)
        items.firstOrNull { !it.isVideo }?.let { sample.add(it) }
        items.firstOrNull { it.isVideo }?.let { sample.add(it) }
        for (item in items) {
            if (sample.size >= 3) break
            if (sample.none { it.url == item.url }) sample.add(item)
        }
        val referer = pageUrl.ifBlank { Trust.HOME_URL }
        worker.execute {
            val text = StringBuilder()
            text.append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) media probe\n")
            text.append(SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())).append('\n')
            text.append("page: ").append(referer).append('\n')
            text.append("session cookies: ")
                .append(Http.cookiesFor(referer).let { if (it.isBlank()) "none" else "${it.length} chars" })
                .append('\n')
            text.append("\n== images the app tried ==\n").append(ImageLog.summary())
            text.append("\n== videos the app tried ==\n").append(VideoLog.summary())

            text.append("\n== cdn ==\n")
            Trust.refreshCdnHost()
            text.append("live cdn host: ").append(Trust.liveCdnHost() ?: "not resolved yet").append('\n')
            text.append("\n== dns ==\n").append(HostResolver.summary())

            if (sample.isEmpty()) {
                text.append("\n== urls ==\nnothing on this album to probe (no items loaded yet)\n")
                main.post { callback(text.toString()) }
                return@execute
            }
            text.append("\n== urls ==\n")
            for (item in sample) {
                text.append(if (item.isVideo) "video " else "picture ")
                    .append(item.url).append('\n')
                val thumb = item.thumbUrl()
                if (thumb != null && thumb != item.url) {
                    text.append("  thumb: ").append(thumb).append('\n')
                }
                val variants = LinkedHashSet<String>()
                variants.add(item.url)
                Trust.originalVariant(item.url)?.let { variants.add(it) }
                Trust.cdnVariant(item.url)?.let { variants.add(it) }
                for (url in variants) probe(url, referer, text)
            }

            // Last, and only for the hosts that could not be reached: every resolver
            // method on its own. This is the block that says whether a name is blocked
            // or gone.
            val broken = LinkedHashSet<String>()
            for (item in sample) {
                for (candidate in listOfNotNull(item.url, item.thumbUrl())) {
                    val host = Trust.hostOf(candidate) ?: continue
                    if (broken.size >= 1) break
                    if (broken.contains(host)) continue
                    val reachable = try {
                        HostResolver.systemOnly(host).isNotEmpty()
                    } catch (error: Throwable) {
                        false
                    }
                    if (!reachable) broken.add(host)
                }
            }
            for (host in broken) {
                text.append("\n== resolvers for ").append(host).append(" ==\n")
                text.append(HostResolver.diagnose(host))
                text.append("\n== other names in that zone ==\n")
                text.append(HostResolver.siblings(host))
            }

            // Which hosts the page itself mentions, and how it asks for its pictures.
            // If the site has moved its storage, the new name is in this HTML.
            text.append("\n== hosts on the page ==\n").append(pageHosts(referer))
            main.post { callback(text.toString()) }
        }
    }

    /** Distinct hosts in the page's HTML, with how often each appears and a sample path. */
    private fun pageHosts(pageUrl: String): String {
        val result = try {
            Http.get(pageUrl, pageUrl)
        } catch (error: Throwable) {
            null
        } ?: return "page not fetched\n"
        val html = result.body
        val counts = LinkedHashMap<String, Int>()
        val samples = HashMap<String, String>()
        val pattern = Regex("https?://([a-zA-Z0-9.\\-]+)(/[^\"'\\s<>]*)")
        for (match in pattern.findAll(html)) {
            val host = match.groupValues[1].lowercase()
            counts[host] = (counts[host] ?: 0) + 1
            samples.putIfAbsent(host, match.groupValues[2].take(60))
        }
        if (counts.isEmpty()) return "no absolute URLs in the page\n"
        val text = StringBuilder()
        for ((host, count) in counts.entries.sortedByDescending { it.value }.take(12)) {
            text.append("  ").append(host).append(" x").append(count)
                .append("  ").append(samples[host] ?: "").append('\n')
        }
        return text.toString()
    }

    private fun probe(url: String, referer: String, text: StringBuilder) {
        val host = Trust.hostOf(url)
        if (host != null) {
            val looked = try {
                // The system resolver only: the full fallback chain is printed once, at
                // the end, for the hosts that actually failed.
                val addresses = HostResolver.systemOnly(host)
                if (addresses.isEmpty()) "no addresses" else addresses.joinToString(", ") { it.hostAddress.orEmpty() }
            } catch (error: Throwable) {
                "FAILED (${error.javaClass.simpleName})"
            }
            text.append("   dns ").append(host).append(": ").append(looked).append('\n')
        }
        val allowed = Trust.isMediaUrl(url)
        text.append("\n-- ").append(url).append('\n')
        text.append("   allowed by the app: ").append(if (allowed) "yes" else "NO (host not known)")
            .append('\n')
        attempt(url, referer, "with referer", text)
        attempt(url, null, "no referer", text)
    }

    private fun attempt(url: String, referer: String?, label: String, text: StringBuilder) {
        val builder = Request.Builder()
            .url(url)
            .header("User-Agent", SiteEngine.USER_AGENT)
            .header("Range", "bytes=0-4095")
        if (referer != null) builder.header("Referer", referer)
        val started = System.currentTimeMillis()
        try {
            Http.downloadClient.newCall(builder.build()).execute().use { response ->
                val took = System.currentTimeMillis() - started
                text.append("   ").append(label).append(": HTTP ").append(response.code)
                    .append(" in ").append(took).append(" ms\n")
                text.append("     type: ")
                    .append(response.header("Content-Type") ?: "none")
                    .append(", length: ")
                    .append(response.header("Content-Length") ?: "unknown").append('\n')
                val server = response.header("Server")
                if (server != null) text.append("     server: ").append(server).append('\n')
                val mitigated = response.header("cf-mitigated")
                if (mitigated != null) text.append("     cf-mitigated: ").append(mitigated).append('\n')
                val location = response.header("Location")
                if (location != null) text.append("     location: ").append(location).append('\n')
                val body = response.body
                if (body == null) {
                    text.append("     body: none\n")
                } else {
                    val buffer = ByteArray(96)
                    val read = try {
                        body.byteStream().read(buffer)
                    } catch (error: Throwable) {
                        text.append("     read failed: ").append(error.javaClass.simpleName)
                            .append('\n')
                        -1
                    }
                    if (read > 0) {
                        val head = String(buffer, 0, minOf(read, 96), Charsets.ISO_8859_1)
                            .replace(Regex("[^\\x20-\\x7e]"), ".")
                        text.append("     first bytes: ").append(head.take(72)).append('\n')
                    }
                }
            }
        } catch (error: Throwable) {
            val took = System.currentTimeMillis() - started
            text.append("   ").append(label).append(": FAILED after ").append(took).append(" ms — ")
                .append(error.javaClass.name)
            val message = error.message
            if (!message.isNullOrBlank()) text.append(": ").append(message.take(120))
            text.append('\n')
        }
    }
}
