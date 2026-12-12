package cc.hotpic.browser

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.media3.common.MediaItem as ExoItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.load
import java.util.Locale

/**
 * Full-screen photo viewer and streaming player. Pictures get pinch/double-tap
 * zoom; videos play through Media3 (MP4, WebM, HLS and DASH).
 */
class ViewerActivity : Activity() {

    private lateinit var photo: ZoomImageView
    private lateinit var playerView: PlayerView
    private lateinit var loading: ProgressBar
    private lateinit var titleView: TextView
    private lateinit var subtitleView: TextView
    private lateinit var counterView: TextView
    private lateinit var topBar: View
    private lateinit var bottomBar: View

    private val handler = Handler(Looper.getMainLooper())
    private var items: List<MediaItem> = emptyList()
    private var index: Int = 0
    private var player: ExoPlayer? = null
    private var chromeVisible = true
    private var speedStep = 0
    private var activePhotoUrl: String? = null

    private val speeds = floatArrayOf(1f, 1.25f, 1.5f, 2f, 0.75f)

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == Player.STATE_READY || playbackState == Player.STATE_ENDED) {
                loading.visibility = View.GONE
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            loading.visibility = View.GONE
            toast("This stream cannot be played \u00b7 ${error.message ?: "player error"}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_viewer)

        items = AlbumBus.viewerItems
        if (items.isEmpty()) {
            finish()
            return
        }
        index = AlbumBus.viewerIndex.coerceIn(0, items.size - 1)

        bindViews()
        wireActions()
        show(index)
    }

    private fun bindViews() {
        photo = findViewById(R.id.photo)
        playerView = findViewById(R.id.player)
        loading = findViewById(R.id.viewerLoading)
        titleView = findViewById(R.id.viewerTitle)
        subtitleView = findViewById(R.id.viewerSubtitle)
        counterView = findViewById(R.id.viewerCounter)
        topBar = findViewById(R.id.topBar)
        bottomBar = findViewById(R.id.bottomBar)
    }

    private fun wireActions() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnPrev).setOnClickListener { step(-1) }
        findViewById<ImageButton>(R.id.btnNext).setOnClickListener { step(1) }
        findViewById<ImageButton>(R.id.btnViewerMenu).setOnClickListener { showMenu() }

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            val item = items.getOrNull(index) ?: return@setOnClickListener
            if (item.isStreamManifest()) {
                toast("Streaming manifests are played, not saved")
            } else {
                DownloadFlow.startSingle(this, item)
            }
        }
        findViewById<Button>(R.id.btnFit).setOnClickListener {
            photo.fill = !photo.fill
            toast(if (photo.fill) "Fill screen" else "Fit to screen")
        }
        findViewById<Button>(R.id.btnPage).setOnClickListener {
            val page = items.getOrNull(index)?.page
            if (page.isNullOrBlank()) {
                toast("No item page for this file")
            } else {
                val intent = Intent(this, MainActivity::class.java).apply {
                    data = Uri.parse(page)
                    addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                }
                startActivity(intent)
            }
        }
    }

    private fun showMenu() {
        val item = items.getOrNull(index) ?: return
        val menu = PopupMenu(this, findViewById(R.id.btnViewerMenu))
        menu.menu.add(0, 1, 1, "Save file")
        menu.menu.add(0, 2, 2, "Copy link")
        menu.menu.add(0, 3, 3, "Playback speed \u00b7 ${speedLabel(speeds[speedStep])}")
        menu.menu.add(0, 4, 4, if (photo.fill) "Fit to screen" else "Fill screen")
        if (!item.page.isNullOrBlank()) {
            menu.menu.add(0, 5, 5, "Open item page")
        }
        menu.setOnMenuItemClickListener { entry ->
            when (entry.itemId) {
                1 -> {
                    if (item.isStreamManifest()) {
                        toast("Streaming manifests are played, not saved")
                    } else {
                        DownloadFlow.startSingle(this, item)
                    }
                }
                2 -> copyLink(item.url)
                3 -> cycleSpeed()
                4 -> {
                    photo.fill = !photo.fill
                    toast(if (photo.fill) "Fill screen" else "Fit to screen")
                }
                5 -> {
                    val page = item.page
                    if (!page.isNullOrBlank()) {
                        val intent = Intent(this, MainActivity::class.java).apply {
                            data = Uri.parse(page)
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(intent)
                    }
                }
            }
            true
        }
        menu.show()
    }

    private fun cycleSpeed() {
        speedStep = (speedStep + 1) % speeds.size
        val speed = speeds[speedStep]
        player?.setPlaybackSpeed(speed)
        toast("Speed " + speedLabel(speed))
    }

    private fun speedLabel(speed: Float): String {
        return if (speed == speed.toInt().toFloat()) {
            "${speed.toInt()}x"
        } else {
            String.format(Locale.US, "%.2fx", speed)
        }
    }

    private fun copyLink(url: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", url))
        toast("Link copied")
    }

    private fun step(delta: Int) {
        val next = index + delta
        if (next < 0) {
            toast("First item")
            return
        }
        if (next >= items.size) {
            toast("Last item")
            return
        }
        show(next)
    }

    private fun show(position: Int) {
        index = position
        val item = items[position]
        updateChrome(item)
        if (item.isVideo) {
            showVideo(item)
        } else {
            showPhoto(item)
        }
    }

    private fun updateChrome(item: MediaItem) {
        titleView.text = item.title?.takeIf { it.isNotBlank() }
            ?: if (item.isVideo) "Video" else "Photo"
        subtitleView.text = buildString {
            append(if (item.isVideo) "Video" else "Photo")
            append("  \u00b7  ")
            append(hostLabel(item.url))
            if (item.isStreamManifest()) append("  \u00b7  stream")
        }
        counterView.text = String.format(Locale.US, "%d / %d", index + 1, items.size)
        findViewById<Button>(R.id.btnPage).alpha =
            if (items[index].page.isNullOrBlank()) 0.45f else 1f
    }

    private fun showPhoto(item: MediaItem) {
        releasePlayer()
        playerView.visibility = View.GONE
        photo.visibility = View.VISIBLE
        bottomBar.visibility = View.VISIBLE
        loading.visibility = View.VISIBLE

        photo.onTap = { x ->
            val width = photo.width.toFloat()
            when {
                x < width * 0.30f -> if (index > 0) show(index - 1) else toast("First item")
                x > width * 0.70f -> if (index < items.size - 1) show(index + 1) else toast("Last item")
                else -> toggleChrome()
            }
        }

        val url = item.thumbUrl() ?: item.url
        if (url == activePhotoUrl) {
            loading.visibility = View.GONE
            return
        }
        activePhotoUrl = url
        photo.setImageDrawable(null)
        photo.load(url) {
            crossfade(true)
            listener(
                onSuccess = { _, _ ->
                    loading.visibility = View.GONE
                },
                onError = { _, _ ->
                    loading.visibility = View.GONE
                    toast("Could not load this picture")
                }
            )
        }
        handler.postDelayed({
            if (photo.visibility == View.VISIBLE) loading.visibility = View.GONE
        }, 9000)
    }

    private fun showVideo(item: MediaItem) {
        photo.visibility = View.GONE
        photo.setImageDrawable(null)
        activePhotoUrl = null
        playerView.visibility = View.VISIBLE
        bottomBar.visibility = View.GONE
        loading.visibility = View.VISIBLE

        val exo = ensurePlayer()
        val builder = ExoItem.Builder().setUri(item.url)
        if (item.isStreamManifest()) {
            builder.setMimeType(
                if (item.extension() == "mpd") MimeTypes.APPLICATION_MPD else MimeTypes.APPLICATION_M3U8
            )
        }
        exo.setMediaItem(builder.build())
        exo.setPlaybackSpeed(speeds[speedStep])
        exo.prepare()
        exo.playWhenReady = true
    }

    private fun ensurePlayer(): ExoPlayer {
        player?.let { return it }
        val exo = ExoPlayer.Builder(this).build()
        exo.addListener(playerListener)
        player = exo
        playerView.player = exo
        return exo
    }

    private fun releasePlayer() {
        player?.let {
            it.stop()
            it.clearMediaItems()
        }
    }

    private fun toggleChrome() {
        chromeVisible = !chromeVisible
        val target = if (chromeVisible) 1f else 0f
        topBar.animate().alpha(target).setDuration(180).start()
        bottomBar.animate().alpha(target).setDuration(180).start()
    }

    override fun onStop() {
        super.onStop()
        player?.pause()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        player?.removeListener(playerListener)
        player?.release()
        player = null
        super.onDestroy()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        DownloadFlow.handleResult(this, requestCode, resultCode, data)
    }

    @Deprecated("Deprecated in Java, kept for pre-33 back handling")
    override fun onBackPressed() {
        @Suppress("DEPRECATION")
        super.onBackPressed()
    }
}
