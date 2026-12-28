package cc.hotpic.browser

import android.net.Uri
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.TransferListener

/**
 * Sends local files straight to the plain data source, and everything else through the cache.
 *
 * A saved album plays from `file://`. Wrapping that in the video cache — which is what the
 * player used to do for every address — copied every already-saved clip into the cache as
 * well, so playing an album offline stored a second copy of it and made playback depend on
 * the cache being healthy for data that was already on the phone.
 *
 * HTTP(S) still goes through the cache: that is the whole point of it, and a rewatch of a
 * remote clip stays instant.
 */
class LocalAwareDataSource(
    private val plain: DataSource,
    private val cached: DataSource
) : DataSource {

    private var active: DataSource = plain

    override fun addTransferListener(transferListener: TransferListener) {
        plain.addTransferListener(transferListener)
        cached.addTransferListener(transferListener)
    }

    override fun open(dataSpec: DataSpec): Long {
        val scheme = dataSpec.uri.scheme?.lowercase()
        active = if (scheme == "http" || scheme == "https") cached else plain
        return active.open(dataSpec)
    }

    override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
        active.read(buffer, offset, length)

    override fun getUri(): Uri? = active.uri

    override fun getResponseHeaders(): Map<String, List<String>> = active.responseHeaders

    override fun close() {
        active.close()
    }

    class Factory(
        private val plain: DataSource.Factory,
        private val cached: DataSource.Factory
    ) : DataSource.Factory {
        override fun createDataSource(): DataSource =
            LocalAwareDataSource(plain.createDataSource(), cached.createDataSource())
    }
}
