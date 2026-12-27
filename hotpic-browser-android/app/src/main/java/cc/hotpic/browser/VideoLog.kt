package cc.hotpic.browser

import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

/**
 * What the player actually saw.
 *
 * A black video has several very different causes — no surface, a decoder that refused
 * the format, a stream the extractor could not parse — and they look identical on a
 * phone. This keeps the last few attempts (URL, track formats, whether a frame ever
 * rendered, which decoder path ran) so the diagnostics screen can show it without a
 * debugger.
 */
object VideoLog {

    /** One formatter per thread: the log is written on the player and network threads. */
    private val stampFormat = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue() = SimpleDateFormat("HH:mm:ss", Locale.US)
    }

    private const val MAX = 14
    private val entries = Collections.synchronizedList(ArrayList<String>())

    fun start(url: String) {
        val host = Trust.hostOf(url) ?: "?"
        record("play $host ${shorten(url)}")
    }

    fun track(detail: String) = record("track $detail")

    fun firstFrame() = record("picture ok")

    fun note(detail: String) = record(detail)

    fun failure(detail: String) = record("failed $detail")

    private fun record(text: String) {
        if (entries.size >= MAX) entries.removeAt(0)
        val stamp = stampFormat.get()?.format(Date()) ?: ""
        entries.add("$stamp $text")
    }

    fun summary(): String {
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isEmpty()) return "no video played yet\n"
        val out = StringBuilder()
        for (line in recent) out.append(line).append('\n')
        return out.toString()
    }

    private fun shorten(url: String): String {
        if (url.isBlank()) return ""
        val clean = url.substringAfter("://", url)
        return if (clean.length <= 80) clean else clean.take(56) + "…" + clean.takeLast(20)
    }
}
