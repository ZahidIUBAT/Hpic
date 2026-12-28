package cc.hotpic.browser

import okhttp3.Dns
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.UnknownHostException
import java.util.Collections
import java.util.Random
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory

/**
 * Resolves hostnames through four different answers, in increasing order of effort.
 *
 * The phone report is specific: `hotpic.cc` resolves (172.67.164.31) and pages load, while
 * `cdn2.kiwi99.space` and `cdn3.kiwi99.space` answer nothing — and DNS-over-HTTPS answered
 * nothing either, thirty times over. Two explanations remain, and they need different
 * fixes: the resolver on that connection is lying (an ISP-side block, common for this kind
 * of host), or the names no longer exist anywhere.
 *
 * So one answer is not enough evidence. Each method is tried on its own and recorded:
 *
 *  1. the system resolver (fast, and the only one a healthy network ever needs);
 *  2. plain DNS to Google, Cloudflare and Quad9 by address — a blocked *resolver* usually
 *     still leaves port 53 to the outside open, and this is what an ISP-level NXDOMAIN
 *     forgery fails against;
 *  3. DNS-over-TLS to the same addresses (port 853), for networks that filter port 53;
 *  4. DNS-over-HTTPS (Cloudflare, then Google, then both by address).
 *
 * [diagnose] runs all four for one host and prints exactly what each said, so a report from
 * a phone can settle which of the two explanations is true instead of assuming one.
 */
object HostResolver : Dns {

    private const val TTL_MS = 10L * 60L * 1000L
    private const val NEGATIVE_TTL_MS = 60L * 1000L
    private const val UDP_TIMEOUT_MS = 1200
    private const val TLS_TIMEOUT_MS = 2000

    private class Entry(val addresses: List<InetAddress>, val expires: Long, val source: String)

    private val cache = Collections.synchronizedMap(HashMap<String, Entry>())

    /** Recent lookups, so Diagnostics can show what the network did. */
    private val recent = Collections.synchronizedList(ArrayList<String>())

    private val publicResolvers = listOf("8.8.8.8", "1.1.1.1", "9.9.9.9")

    private val random = Random()

    var fallbacks: Int = 0
        private set
    var answered: Int = 0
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
        "https://cloudflare-dns.com/dns-query?type=A&name=",
        "https://dns.google/resolve?type=A&name=",
        "https://1.1.1.1/dns-query?type=A&name=",
        "https://8.8.8.8/resolve?type=A&name="
    )

    override fun toString(): String = "HotPic resolver"

    override fun lookup(hostname: String): List<InetAddress> {
        val now = System.currentTimeMillis()
        cache[hostname]?.let { entry ->
            if (entry.expires > now) return entry.addresses
            cache.remove(hostname)
        }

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

        fallbacks++
        for (server in publicResolvers) {
            val found = try {
                udpQuery(hostname, server)
            } catch (error: Throwable) {
                emptyList()
            }
            if (found.isNotEmpty()) {
                answered++
                remember(hostname, found, now + TTL_MS, "udp:$server")
                return found
            }
        }

        for (server in publicResolvers) {
            val found = try {
                tlsQuery(hostname, server)
            } catch (error: Throwable) {
                emptyList()
            }
            if (found.isNotEmpty()) {
                answered++
                remember(hostname, found, now + TTL_MS, "dot:$server")
                return found
            }
        }

        val overHttps = resolveOverHttps(hostname)
        if (overHttps.isNotEmpty()) {
            answered++
            remember(hostname, overHttps, now + TTL_MS, "doh")
            return overHttps
        }

        remember(hostname, emptyList(), now + NEGATIVE_TTL_MS, "failed")
        throw UnknownHostException(
            "No answer for \"$hostname\" from the system resolver, 8.8.8.8, 1.1.1.1, 9.9.9.9 " +
                "or DNS-over-HTTPS"
        )
    }

    /**
     * What the last lookup of this host found: "system", "udp:8.8.8.8", "doh", "failed",
     * or null when it was never asked. Used to explain a failure in words a person can act
     * on instead of an exception name.
     */
    fun state(host: String?): String? {
        if (host.isNullOrBlank()) return null
        val entry = cache[host.lowercase()] ?: cache[host] ?: return null
        return entry.source
    }

    /**
     * System resolver only, for callers that must not wait on the fallbacks.
     *
     * Cached, including the failures: this is what [Trust.refreshCdnHost] walks when it
     * looks for a live CDN name, and six uncached lookups per call on a network whose DNS
     * is being tampered with is how a "quick check" turned into a stall.
     */
    fun systemOnly(hostname: String): List<InetAddress> {
        val now = System.currentTimeMillis()
        cache[hostname]?.let { entry -> if (entry.expires > now) return entry.addresses }
        val addresses = try {
            Dns.SYSTEM.lookup(hostname)
        } catch (error: Throwable) {
            emptyList()
        }
        if (addresses.isEmpty()) {
            remember(hostname, emptyList(), now + NEGATIVE_TTL_MS, "failed")
        } else {
            remember(hostname, addresses, now + TTL_MS, "system")
        }
        return addresses
    }

    /** Every method, one host, printed. Used by the media probe. */
    fun diagnose(hostname: String): String {
        val text = StringBuilder()
        text.append("dns ").append(hostname).append('\n')
        text.append("  system: ").append(describe {
            Dns.SYSTEM.lookup(hostname).joinToString(", ") { it.hostAddress.orEmpty() }
        }).append('\n')
        for (server in publicResolvers) {
            text.append("  udp ").append(server).append(": ").append(describe {
                udpQuery(hostname, server).joinToString(", ") { it.hostAddress.orEmpty() }
            }).append('\n')
        }
        for (server in publicResolvers) {
            text.append("  tls ").append(server).append(": ").append(describe {
                tlsQuery(hostname, server).joinToString(", ") { it.hostAddress.orEmpty() }
            }).append('\n')
        }
        for (endpoint in endpoints) {
            val label = endpoint.substringAfter("//").substringBefore('/')
            text.append("  https ").append(label).append(": ").append(describe {
                val found = httpsQuery(hostname, endpoint)
                if (found.isEmpty()) "no answer" else found.joinToString(", ") { it.hostAddress.orEmpty() }
            }).append('\n')
        }
        return text.toString()
    }

    /**
     * Tries the obvious neighbours of a host that resolves nowhere.
     *
     * When `cdn3.kiwi99.space` has no A record anywhere, the useful next question is
     * whether the zone itself still exists and the CDN simply moved — so the apex and the
     * usual names are asked, cheaply (system resolver, then one UDP query to 8.8.8.8).
     */
    fun siblings(hostname: String): String {
        val labels = hostname.lowercase().trim('.').split('.')
        if (labels.size < 2) return "no zone to walk\n"
        val zone = labels.takeLast(2).joinToString(".")
        val candidates = LinkedHashSet<String>()
        candidates.add(zone)
        for (name in listOf("cdn1", "cdn2", "cdn3", "cdn4", "cdn5", "cdn6", "img", "static", "files", "media", "dl")) {
            candidates.add("$name.$zone")
        }
        val text = StringBuilder()
        for (candidate in candidates) {
            if (candidate == hostname.lowercase()) continue
            val answer = try {
                val quick = Dns.SYSTEM.lookup(candidate)
                if (quick.isNotEmpty()) quick.joinToString(", ") { it.hostAddress.orEmpty() }
                else {
                    val slow = udpQuery(candidate, "8.8.8.8")
                    if (slow.isEmpty()) null else slow.joinToString(", ") { it.hostAddress.orEmpty() }
                }
            } catch (error: Throwable) {
                null
            }
            text.append("  ").append(candidate).append(": ")
                .append(if (answer == null) "no answer" else answer).append('\n')
        }
        return text.toString()
    }

    private fun describe(block: () -> String): String {
        return try {
            val value = block()
            if (value.isBlank()) "no answer" else value
        } catch (error: Throwable) {
            "FAILED (${error.javaClass.simpleName})"
        }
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

    // ------------------------------------------------------------------ wire format

    /** A question, with the transaction id it was sent under. */
    private class Question(val bytes: ByteArray, val id: Int)

    private fun query(hostname: String): Question {
        val out = ByteArrayOutputStream(64)
        val id = random.nextInt(65536)
        out.write(id shr 8)
        out.write(id and 0xff)
        out.write(0x01) // recursion desired
        out.write(0x00)
        out.write(0x00); out.write(0x01) // one question
        out.write(0x00); out.write(0x00)
        out.write(0x00); out.write(0x00)
        out.write(0x00); out.write(0x00)
        for (label in hostname.trim('.').split('.')) {
            val bytes = label.toByteArray(Charsets.US_ASCII)
            if (bytes.isEmpty() || bytes.size > 63) continue
            out.write(bytes.size)
            out.write(bytes)
        }
        out.write(0x00)
        out.write(0x00); out.write(0x01) // A
        out.write(0x00); out.write(0x01) // IN
        return Question(out.toByteArray(), id)
    }

    /**
     * Reads the A records out of a DNS answer.
     *
     * Only what is needed: questions skipped, answers walked, compression pointers allowed,
     * IPv4 addresses collected. CNAME chains are left alone because a recursive resolver
     * normally returns the addresses alongside the alias.
     */
    private fun parseAnswers(packet: ByteArray): List<InetAddress> {
        if (packet.size < 12) return emptyList()
        val questions = ((packet[4].toInt() and 0xff) shl 8) or (packet[5].toInt() and 0xff)
        val answers = ((packet[6].toInt() and 0xff) shl 8) or (packet[7].toInt() and 0xff)
        var pos = 12
        repeat(questions) {
            pos = skipName(packet, pos) + 4
            if (pos < 0 || pos > packet.size) return emptyList()
        }
        val found = ArrayList<InetAddress>(2)
        repeat(answers) {
            if (pos + 2 > packet.size) return found
            pos = if ((packet[pos].toInt() and 0xC0) == 0xC0) pos + 2 else skipName(packet, pos)
            if (pos + 10 > packet.size) return found
            val type = ((packet[pos].toInt() and 0xff) shl 8) or (packet[pos + 1].toInt() and 0xff)
            val length = ((packet[pos + 8].toInt() and 0xff) shl 8) or (packet[pos + 9].toInt() and 0xff)
            val start = pos + 10
            if (start + length > packet.size) return found
            if (type == 1 && length == 4) {
                val address = byteArrayOf(packet[start], packet[start + 1], packet[start + 2], packet[start + 3])
                try {
                    found.add(InetAddress.getByAddress(address))
                } catch (error: Throwable) {
                    // A bad answer is not an answer.
                }
            }
            pos = start + length
        }
        return found
    }

    private fun skipName(packet: ByteArray, start: Int): Int {
        var pos = start
        while (pos < packet.size) {
            val length = packet[pos].toInt() and 0xff
            if (length == 0) return pos + 1
            if ((length and 0xC0) == 0xC0) return pos + 2
            pos += length + 1
        }
        return packet.size
    }

    // ------------------------------------------------------------------ transports

    /**
     * A UDP answer is only accepted when it is an answer to the question that was asked.
     *
     * Off-path spoofing of a UDP DNS reply is old and cheap: anyone who can guess the
     * source port can send a forged answer first. The transaction id, the response bit,
     * the return code and the question's own name are all checked here before a single
     * address is believed, and the packet has to come from the resolver that was asked.
     * DNS-over-TLS and DNS-over-HTTPS are still preferred; this is the last fallback.
     */
    private fun udpQuery(hostname: String, server: String): List<InetAddress> {
        DatagramSocket().use { socket ->
            socket.soTimeout = UDP_TIMEOUT_MS
            val question = query(hostname)
            val payload = question.bytes
            val resolver = InetAddress.getByName(server)
            socket.send(DatagramPacket(payload, payload.size, resolver, 53))
            val buffer = ByteArray(2048)
            val packet = DatagramPacket(buffer, buffer.size)
            socket.receive(packet)
            if (packet.address != resolver) {
                CrashGuard.note("dns-udp-foreign-source")
                return emptyList()
            }
            val answer = buffer.copyOf(packet.length)
            if (!validAnswer(answer, question.id, hostname)) {
                CrashGuard.note("dns-udp-unrelated-answer")
                return emptyList()
            }
            return parseAnswers(answer)
        }
    }

    /** True when [packet] answers the question asked under [id] for [hostname]. */
    private fun validAnswer(packet: ByteArray, id: Int, hostname: String): Boolean {
        if (packet.size < 12) return false
        val answeredId = ((packet[0].toInt() and 0xff) shl 8) or (packet[1].toInt() and 0xff)
        if (answeredId != id) return false
        val flags = packet[2].toInt() and 0xff
        if ((flags and 0x80) == 0) return false          // not a response
        if ((flags and 0x02) != 0) return false          // truncated
        if ((packet[3].toInt() and 0x0f) != 0) return false // rcode other than NOERROR
        val questions = ((packet[4].toInt() and 0xff) shl 8) or (packet[5].toInt() and 0xff)
        if (questions != 1) return false
        val asked = hostname.trim('.').lowercase()
        val echoed = readQuestionName(packet, 12) ?: return false
        return echoed.lowercase() == asked
    }

    /** The dotted name of the question at [start], or null when it does not fit the packet. */
    private fun readQuestionName(packet: ByteArray, start: Int): String? {
        val out = StringBuilder()
        var pos = start
        while (pos < packet.size) {
            val length = packet[pos].toInt() and 0xff
            if (length == 0) return out.toString()
            if ((length and 0xC0) != 0) return null // compression in a question: not expected
            if (pos + 1 + length > packet.size) return null
            if (out.isNotEmpty()) out.append('.')
            out.append(String(packet, pos + 1, length, Charsets.US_ASCII))
            pos += length + 1
        }
        return null
    }

    private fun tlsQuery(hostname: String, server: String): List<InetAddress> {
        val factory = SSLSocketFactory.getDefault() as SSLSocketFactory
        val socket = factory.createSocket() as SSLSocket
        try {
            socket.connect(InetSocketAddress(server, 853), TLS_TIMEOUT_MS)
            socket.soTimeout = TLS_TIMEOUT_MS
            socket.startHandshake()
            val question = query(hostname)
            val payload = question.bytes
            val stream = socket.outputStream
            stream.write((payload.size shr 8) and 0xff)
            stream.write(payload.size and 0xff)
            stream.write(payload)
            stream.flush()
            val input = DataInputStream(socket.inputStream)
            val length = input.readUnsignedShort()
            val answer = ByteArray(length)
            input.readFully(answer)
            // The channel is authenticated, but an answer to a different question is
            // still not an answer to this one.
            if (!validAnswer(answer, question.id, hostname)) return emptyList()
            return parseAnswers(answer)
        } finally {
            try {
                socket.close()
            } catch (error: Throwable) {
                // Already closed.
            }
        }
    }

    private fun resolveOverHttps(hostname: String): List<InetAddress> {
        for (endpoint in endpoints) {
            try {
                val found = httpsQuery(hostname, endpoint)
                if (found.isNotEmpty()) return found
            } catch (error: Throwable) {
                // Try the next endpoint.
            }
        }
        return emptyList()
    }

    private fun httpsQuery(hostname: String, endpoint: String): List<InetAddress> {
        val request = Request.Builder()
            .url(endpoint + java.net.URLEncoder.encode(hostname, "UTF-8"))
            .header("Accept", "application/dns-json")
            .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
            .build()
        bootstrap.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return emptyList()
            val answers = JSONObject(body).optJSONArray("Answer") ?: return emptyList()
            val found = ArrayList<InetAddress>(2)
            for (index in 0 until answers.length()) {
                val answer = answers.optJSONObject(index) ?: continue
                if (answer.optInt("type") != 1) continue
                val text = answer.optString("data")
                if (text.isBlank()) continue
                try {
                    found.add(InetAddress.getByName(text))
                } catch (error: Throwable) {
                    // Skip a malformed record.
                }
            }
            return found
        }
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
        lines.append("fallbacks used: ").append(fallbacks)
            .append(", answered: ").append(answered).append('\n')
        val entries = synchronized(recent) { recent.toList() }
        if (entries.isEmpty()) {
            lines.append("no lookups recorded\n")
        } else {
            for (line in entries.takeLast(10)) lines.append("  ").append(line).append('\n')
        }
        return lines.toString()
    }
}
