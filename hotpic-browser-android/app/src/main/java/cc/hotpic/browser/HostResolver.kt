package cc.hotpic.browser

import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.InetAddress
import java.net.UnknownHostException
import java.util.Collections
import java.util.concurrent.TimeUnit

/**
 * Resolves hostnames with a fallback to DNS-over-HTTPS.
 *
 * The phone report was unambiguous: pages on `hotpic.cc` load, but every media address
 * failed with `UnknownHostException` for `cdn3.kiwi99.space` — and `cdn2.kiwi99.space`,
 * the host `hotpic.cc/uploads/...` redirects to. The names simply do not resolve on that
 * network, which is what an ISP-side block of a CDN domain looks like. Nothing in the app
 * can fix a poisoned resolver with the system one, but a resolver reached over HTTPS can:
 * the answer comes from Cloudflare or Google, not from the ISP.
 *
 * The system resolver is always tried first, so a normal network never pays for this; DoH
 * is used only when the system has no answer, and the result is cached like a normal one.
 */
object HostResolver : Dns {

    private const val TTL_MS = 10L * 60L * 1000L
    private const val NEGATIVE_TTL_MS = 60L * 1000L

    private class Entry(val addresses: List<InetAddress>, val expires: Long, val source: String)

    private val cache = Collections.synchronizedMap(HashMap<String, Entry>())

    /** Recent lookups, so Diagnostics can show what the network did. */
    private val recent = Collections.synchronizedList(ArrayList<String>())

    var dohUsed: Int = 0
        private set
    var dohAnswered: Int = 0
        private set

    /** Deliberately a plain client: resolving the resolver through itself would loop. */
    private val bootstrap: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(3, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .callTimeout(6, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    private val endpoints = listOf(
        // Hostname endpoints first: they are what an ISP blocks least often.
        "https://cloudflare-dns.com/dns-query?type=A&name=",
        "https://dns.google/resolve?type=A&name=",
        // Then the same services by address, for networks that also break their names.
        "https://1.1.1.1/dns-query?type=A&name=",
        "https://8.8.8.8/resolve?type=A&name="
    )

    override fun lookup(hostname: String): List<InetAddress> {
        val now = System.currentTimeMillis()
        cache[hostname]?.let { entry ->
            if (entry.expires > now) return entry.addresses
            cache.remove(hostname)
        }

        // A literal address needs no resolver at all.
        literal(hostname)?.let { return listOf(it) }

        val system = try {
            Dns.SYSTEM.lookup(hostname)
        } catch (error: Throwable) {
            emptyList()
        }
        if (system.isNotEmpty()) {
            remember(hostname, system, now + TTL_MS, "system")
            return system
        }

        dohUsed++
        val answer = resolveOverHttps(hostname)
        if (answer.isNotEmpty()) {
            dohAnswered++
            remember(hostname, answer, now + TTL_MS, "doh")
            return answer
        }
        // Remember the failure briefly: a grid of 40 tiles must not make 40 lookups.
        remember(hostname, emptyList(), now + NEGATIVE_TTL_MS, "failed")
        throw UnknownHostException("Unable to resolve host \"$hostname\": no answer from the system or DoH")
    }

    private fun literal(hostname: String): InetAddress? {
        val looksLikeIp = hostname.contains(':') ||
            hostname.matches(Regex("^\\d{1,3}(\\.\\d{1,3}){3}$"))
        if (!looksLikeIp) return null
        return try {
            InetAddress.getByName(hostname)
        } catch (error: Throwable) {
            null
        }
    }

    private fun resolveOverHttps(hostname: String): List<InetAddress> {
        for (endpoint in endpoints) {
            val request = try {
                Request.Builder()
                    .url(endpoint + java.net.URLEncoder.encode(hostname, "UTF-8"))
                    .header("Accept", "application/dns-json")
                    .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
                    .build()
            } catch (error: Throwable) {
                continue
            }
            try {
                bootstrap.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return@use
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) return@use
                    val json = JSONObject(body)
                    val answers = json.optJSONArray("Answer") ?: return@use
                    val found = ArrayList<InetAddress>(2)
                    for (index in 0 until answers.length()) {
                        val answer = answers.optJSONObject(index) ?: continue
                        if (answer.optInt("type") != 1) continue
                        val text = answer.optString("data")
                        if (text.isBlank()) continue
                        try {
                            found.add(InetAddress.getByName(text))
                        } catch (error: Throwable) {
                            // A malformed answer is not an answer.
                        }
                    }
                    if (found.isNotEmpty()) return found
                }
            } catch (error: Throwable) {
                // Try the next endpoint.
            }
        }
        return emptyList()
    }

    private fun remember(host: String, addresses: List<InetAddress>, expires: Long, source: String) {
        cache[host] = Entry(addresses, expires, source)
        if (recent.size >= 20) recent.removeAt(0)
        val shape = if (addresses.isEmpty()) "no answer" else addresses.first().hostAddress
        recent.add("$host -> $shape ($source)")
    }

    /** For Diagnostics: what resolution has been doing. */
    fun summary(): String {
        val lines = StringBuilder()
        lines.append("DoH fallbacks: ").append(dohUsed)
            .append(", answered: ").append(dohAnswered).append('\n')
        val entries = synchronized(recent) { recent.toList() }
        if (entries.isEmpty()) {
            lines.append("no lookups recorded\n")
        } else {
            for (line in entries.takeLast(10)) lines.append("  ").append(line).append('\n')
        }
        return lines.toString()
    }
}
