package cc.hotpic.browser

import android.net.Uri
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.datasource.BaseDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.HttpDataSource
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import java.io.InputStream

/**
 * The player's byte source, on the app's own OkHttp client.
 *
 * ExoPlayer's own HTTP source resolves names with the system resolver, and the network this
 * was reported from cannot resolve the media CDN at all — which is why every clip stopped
 * with `HttpDataSourceException` while the pages kept working. Going through [Http] means
 * the player shares the app's cookies, headers and the DNS-over-HTTPS fallback in
 * [HostResolver], and a `Range` request for seeking is written the same way everywhere.
 */
class OkHttpDataSource(
    private val headers: Map<String, String>,
    private val userAgent: String
) : BaseDataSource(true) {

    class Factory(
        private val headers: Map<String, String>,
        private val userAgent: String
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource = OkHttpDataSource(headers, userAgent)
    }

    private var call: okhttp3.Call? = null
    private var response: Response? = null
    private var stream: InputStream? = null
    private var spec: DataSpec? = null
    private var currentUri: Uri? = null
    private var headersSeen: Map<String, List<String>> = emptyMap()
    private var bytesRemaining = C.LENGTH_UNSET.toLong()
    private var opened = false

    override fun open(dataSpec: DataSpec): Long {
        spec = dataSpec
        currentUri = dataSpec.uri
        transferInitializing(dataSpec)

        val scheme = dataSpec.uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") {
            // Never let this source see anything but http(s): OkHttp answers a `file://` or
            // `content://` address with an IllegalArgumentException, which the player
            // reports as an unhelpful "UnexpectedLoaderException" instead of a clear error.
            throw HttpDataSource.HttpDataSourceException(
                "not an http address: ${dataSpec.uri}".take(200),
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        val builder = try {
            Request.Builder()
                .url(dataSpec.uri.toString())
                .header("User-Agent", userAgent)
        } catch (error: IllegalArgumentException) {
            throw HttpDataSource.HttpDataSourceException(
                "malformed address: ${dataSpec.uri}".take(200),
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        builder
            // Ranges over a gzip body make no sense; ask for the bytes as they are.
            .header("Accept-Encoding", "identity")
        for ((name, value) in headers) builder.header(name, value)
        val position = dataSpec.position
        val length = dataSpec.length
        if (position > 0L || length != C.LENGTH_UNSET.toLong()) {
            val last = if (length == C.LENGTH_UNSET.toLong()) "" else (position + length - 1).toString()
            builder.header("Range", "bytes=$position-$last")
        }

        val request = try {
            builder.build()
        } catch (error: IllegalArgumentException) {
            throw HttpDataSource.HttpDataSourceException(
                "unusable request: ${error.message}".take(200),
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        val made = Http.client.newCall(request)
        call = made
        val answer = try {
            made.execute()
        } catch (error: IOException) {
            throw HttpDataSource.HttpDataSourceException.createForIOException(
                error, dataSpec, HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        response = answer
        headersSeen = answer.headers.toMultimap()
        if (!answer.isSuccessful) {
            val code = answer.code
            val message = answer.message
            answer.close()
            response = null
            throw HttpDataSource.InvalidResponseCodeException(
                code, message, null, headersSeen, dataSpec, ByteArray(0)
            )
        }
        val body = answer.body
        if (body == null) {
            answer.close()
            response = null
            throw HttpDataSource.HttpDataSourceException(
                "empty body",
                dataSpec,
                PlaybackException.ERROR_CODE_IO_UNSPECIFIED,
                HttpDataSource.HttpDataSourceException.TYPE_OPEN
            )
        }
        stream = body.byteStream()
        val contentLength = body.contentLength()
        bytesRemaining = when {
            length != C.LENGTH_UNSET.toLong() -> length
            answer.code == 206 && contentLength >= 0 -> contentLength
            contentLength >= 0 -> contentLength - position
            else -> C.LENGTH_UNSET.toLong()
        }
        opened = true
        transferStarted(dataSpec)
        return bytesRemaining
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
        if (length == 0) return 0
        if (bytesRemaining == 0L) return C.RESULT_END_OF_INPUT
        val want = if (bytesRemaining == C.LENGTH_UNSET.toLong()) {
            length
        } else {
            minOf(bytesRemaining, length.toLong()).toInt()
        }
        val current = stream
        val read = try {
            current?.read(buffer, offset, want) ?: C.RESULT_END_OF_INPUT
        } catch (error: IOException) {
            val dataSpec = spec ?: DataSpec(Uri.EMPTY)
            throw HttpDataSource.HttpDataSourceException.createForIOException(
                error, dataSpec, HttpDataSource.HttpDataSourceException.TYPE_READ
            )
        }
        if (read == C.RESULT_END_OF_INPUT) return C.RESULT_END_OF_INPUT
        if (bytesRemaining != C.LENGTH_UNSET.toLong()) bytesRemaining -= read
        bytesTransferred(read)
        return read
    }

    override fun getUri(): Uri? = currentUri

    override fun getResponseHeaders(): Map<String, List<String>> = headersSeen

    override fun close() {
        try {
            stream?.close()
        } catch (error: IOException) {
            // Nothing useful to do with it.
        }
        stream = null
        try {
            response?.close()
        } catch (error: Throwable) {
            // Already closed.
        }
        response = null
        call?.cancel()
        call = null
        if (opened) {
            opened = false
            transferEnded()
        }
        currentUri = null
        spec = null
    }
}
