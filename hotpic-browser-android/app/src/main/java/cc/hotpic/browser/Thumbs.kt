package cc.hotpic.browser

import android.widget.ImageView
import coil.load
import coil.request.ImageRequest
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale

/**
 * Last few image results, so a screen that shows nothing can explain itself.
 * Coil failures are invisible otherwise: a 403 and a wrong URL look identical.
 */
object ImageLog {

    private const val MAX = 24
    private val entries = Collections.synchronizedList(ArrayList<String>())
    private val counts = Collections.synchronizedMap(HashMap<String, Int>())

    fun ok(url: String) {
        record("ok", url)
    }

    fun start(url: String) {
        record("start", url)
    }

    fun cancel(url: String) {
        record("cancel", url)
    }

    fun skip(reason: String) {
        record("skip: $reason", "")
    }

    fun fail(url: String, error: Throwable?) {
        val reason = error?.let { "${it.javaClass.simpleName}: ${it.message ?: ""}" } ?: "failed"
        record(reason.take(90), url)
    }

    private fun record(tag: String, url: String) {
        val host = if (url.isBlank()) "-" else Trust.hostOf(url) ?: "?"
        val key = "$host $tag"
        counts[key] = (counts[key] ?: 0) + 1
        if (entries.size >= MAX) entries.removeAt(0)
        val stamp = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
        entries.add("$stamp $tag ${shorten(url)}")
    }

    fun summary(): String {
        val lines = StringBuilder()
        val totals = synchronized(counts) { counts.entries.sortedByDescending { it.value } }
        if (totals.isEmpty()) {
            lines.append("no image requests recorded\n")
        } else {
            for (entry in totals.take(8)) lines.append(entry.key).append(": ").append(entry.value).append('\n')
        }
        val recent = synchronized(entries) { entries.toList() }
        if (recent.isNotEmpty()) {
            lines.append("recent:\n")
            for (line in recent.takeLast(8)) lines.append("  ").append(line).append('\n')
        }
        return lines.toString()
    }

    private fun shorten(url: String): String {
        val clean = url.substringAfter("://", url)
        return if (clean.length <= 90) clean else clean.take(60) + "…" + clean.takeLast(24)
    }
}

/**
 * Loads a thumbnail, trying the CDN mirror and the site's own copy in turn.
 *
 * HotPic lists media on its site host but serves it from a CDN (and vice versa for some
 * older albums), so one URL alone is a coin flip.
 */
object Thumbs {

    fun load(view: ImageView, primary: String?, alternate: String?, referer: String, size: Int = 0) {
        val candidates = ArrayList<String>(2)
        if (!primary.isNullOrBlank()) candidates.add(primary)
        if (!alternate.isNullOrBlank() && alternate != primary) candidates.add(alternate)
        if (candidates.isEmpty()) {
            ImageLog.skip(if (primary.isNullOrBlank()) "no url" else "duplicate")
            return
        }
        attempt(view, candidates, 0, referer, size)
    }

    private fun attempt(
        view: ImageView,
        candidates: List<String>,
        index: Int,
        referer: String,
        size: Int
    ) {
        val url = candidates[index]
        ImageLog.start(url)
        val builder = ImageRequest.Builder(view.context)
            .data(url)
            .addHeader("Referer", referer)
            .crossfade(true)
            .placeholder(R.drawable.bg_photo_placeholder)
            .error(R.drawable.bg_photo_placeholder)
            .listener(
                onCancel = { _ -> ImageLog.cancel(url) },
                onSuccess = { _, _ -> ImageLog.ok(url) },
                onError = { _, result ->
                    ImageLog.fail(url, result.throwable)
                    if (index + 1 < candidates.size) attempt(view, candidates, index + 1, referer, size)
                }
            )
        if (size > 0) builder.size(size)
        view.load(builder.build())
    }
}
