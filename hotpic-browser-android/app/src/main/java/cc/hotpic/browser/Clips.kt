package cc.hotpic.browser

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import okhttp3.Request
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * Downloads a single clip into the app's cache so another app can play it.
 *
 * The reader's own player is the fast path, but when a phone's decoder refuses a
 * format there is still the gallery app, whose player ships its own decoders. A plain
 * link is not enough for that: the media host needs the HotPic referer, which an
 * external app cannot send. So the file is fetched here, with the correct headers, and
 * handed over through a [FileProvider] content URI.
 */
object Clips {

    private const val DIR = "clips"
    private const val BUFFER = 128 * 1024

    private val work = Executors.newFixedThreadPool(1)
    private val client by lazy {
        Http.client.newBuilder()
            .readTimeout(90, TimeUnit.SECONDS)
            .build()
    }

    fun dir(context: Context): File = File(context.cacheDir, DIR).apply { mkdirs() }

    fun sizeBytes(context: Context): Long = try {
        dir(context).listFiles()?.sumOf { it.length() } ?: 0L
    } catch (error: Throwable) {
        0L
    }

    fun clear(context: Context) {
        try {
            dir(context).listFiles()?.forEach { it.delete() }
        } catch (error: Throwable) {
            CrashGuard.note("clips-clear-failed")
        }
    }

    /** A content:// URI the system player can read. */
    fun uri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.clips", file)

    fun fetch(
        context: Context,
        item: MediaItem,
        referer: String,
        position: Int,
        progress: (written: Long, total: Long) -> Unit,
        done: (File) -> Unit,
        fail: (String) -> Unit
    ) {
        val app = context.applicationContext
        val name = item.suggestedName(position)
        work.execute {
            val folder = dir(app)
            val target = File(folder, name)
            val part = File(folder, "$name.part")
            var failure: String? = null
            try {
                val request = Request.Builder()
                    .url(item.url)
                    .header("Referer", referer)
                    .header("User-Agent", SiteEngine.USER_AGENT)
                    .header("Accept", "*/*")
                    .header("Accept-Language", "en-US,en;q=0.9")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        failure = "HTTP ${response.code}"
                        return@use
                    }
                    val body = response.body
                    if (body == null) {
                        failure = "empty answer"
                        return@use
                    }
                    val total = body.contentLength()
                    var written = 0L
                    body.byteStream().use { input ->
                        part.outputStream().use { output ->
                            val buffer = ByteArray(BUFFER)
                            var last = 0L
                            while (true) {
                                val read = input.read(buffer)
                                if (read <= 0) break
                                output.write(buffer, 0, read)
                                written += read
                                val now = System.currentTimeMillis()
                                if (now - last > 400) {
                                    last = now
                                    progress(written, total)
                                }
                            }
                        }
                    }
                    if (written <= 0L) {
                        failure = "empty file"
                        return@use
                    }
                    if (target.exists()) target.delete()
                    if (!part.renameTo(target)) {
                        // Some volumes refuse a rename across directories; copy instead.
                        part.copyTo(target, overwrite = true)
                        part.delete()
                    }
                }
            } catch (error: Throwable) {
                failure = error.message ?: error.javaClass.simpleName
            }
            val problem = failure
            if (problem != null) {
                part.delete()
                fail(problem)
            } else {
                done(target)
            }
        }
    }

    fun describe(bytes: Long): String = if (bytes <= 0) "empty" else Settings.formatBytes(bytes)

    fun caption(written: Long, total: Long): String {
        val have = String.format(Locale.US, "%.1f MB", written / (1024.0 * 1024.0))
        if (total <= 0L) return "Saving the clip… $have"
        val percent = (written * 100 / total).coerceIn(0, 100)
        return "Saving the clip for your gallery app… $percent%  ($have of ${describe(total)})"
    }
}
