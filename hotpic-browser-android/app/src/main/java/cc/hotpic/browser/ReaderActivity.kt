package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.app.PictureInPictureParams
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioManager
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Rational
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import androidx.media3.common.C
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import java.util.Locale
import androidx.media3.common.MediaItem as ExoItem

/**
 * The app's own player: photo pager and video player in one surface.
 *
 * Pictures zoom with a pinch, double-tap and swipe down to close. Videos use
 * Media3 with the HotPic referer, so the CDN serves them, and support tap to
 * reveal controls, double-tap to jump, sideways drag to seek and vertical drag
 * for brightness/volume.
 */
class ReaderActivity : Activity(), GestureOverlay.Listener {

    private lateinit var pager: ViewPager2
    private lateinit var adapter: ReaderAdapter
    private lateinit var chromeTop: View
    private lateinit var chromeBottom: LinearLayout
    private lateinit var hud: TextView
    private lateinit var loading: ProgressBar
    private lateinit var seekBar: SeekBar
    private lateinit var timeLabel: TextView
    private lateinit var btnPlay: ImageView
    private lateinit var btnSpeed: TextView
    private lateinit var btnLike: ImageView
    private lateinit var btnPip: ImageView
    private lateinit var titleView: TextView
    private lateinit var counterView: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val resolver = java.util.concurrent.Executors.newFixedThreadPool(2)
    private var items: List<MediaItem> = emptyList()

    /** One retry on the other host per page, so a broken clip cannot loop. */
    private var triedAlternate = false
    /** Whether the album's own gallery record has been tried for this clip. */
    private var triedGallery = false

    /** And one without a Referer, which some CDNs require to be absent. */
    private var triedNoReferer = false
    private var index = 0

    /**
     * Play the next clip when this one ends.
     *
     * An album of clips is a queue, not a set of pages: finishing one and being left on a
     * stopped frame means swiping to continue, which is exactly what a player is for. On
     * by default, switchable from the menu, remembered across launches.
     */
    private var autoAdvance = true

    /** Guards against a second end-of-clip callback while the pager is moving. */
    private var advancing = false

    /** The clip on screen's repeat badge, when that page is a video. */
    private var loopBadge: TextView? = null

    /** The video surface on screen, and how far it is zoomed (1 = as it landed). */
    private var videoView: PlayerView? = null
    private var videoZoom = 1f

    /** A–B repeat, in milliseconds from the start of the clip. -1 means "not set". */
    private var loopStart = -1L
    private var loopEnd = -1L

    /** When the last position was written to [Resume], so it is not written every tick. */
    private var resumeSavedAt = 0L
    private var player: ExoPlayer? = null
    private var videoAspect: Rational? = null
    private var controlsVisible = true
    private var gestureSeekBase = -1L
    private var gestureVolumeBase = -1
    private var gestureBrightnessBase = -1f
    private var speed = 1f
    private var dragging = false
    /** Picture state for the clip on screen: used to tell "buffering" from "black". */
    private var renderedFirstFrame = false
    private var sawVideoTrack = false
    private var softwareOnly = false
    private var softwareRetried = false
    /** A cache that failed once is left out, so playback still has a plain path. */
    private var cacheDisabled = false
    /** True while a clip is being fetched for another app. */
    private var savingClip = false
    /** True while the player is reading the copy on the phone rather than the site. */
    private var playingLocal = false
    /** A saved file that failed once is not tried again for this page. */
    private var localRefused = false
    /** Set once the item page has been re-read because its saved file was unusable. */
    private var resolvedAfterDrop = false
    /** Set once the server has been asked what the file actually is. */
    private var triedProbe = false
    /** Set once the clip has been handed to the phone's own player. */
    private var triedHandoff = false
    /** True while picture-in-picture has been asked for but the mode flag is not set yet. */
    private var pipRequested = false
    /** True when the user paused this clip themselves; coming back to the screen keeps it. */
    private var pausedByUser = false
    /** A mime the server stated, used for the next prepare. */
    private var probedMime: String? = null
    /** How many watchdog rounds a clip has spent buffering without a first frame. */
    private var bufferingWaits = 0
    /** How many rounds the picture check has waited for a clip to actually run. */
    private var frameWaits = 0
    /** The position at the previous picture check, to tell "running" from "stuck". */
    private var lastFramePosition = -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("reader-screen")
        setContentView(R.layout.activity_reader)
        items = AlbumBus.readerItems
        if (items.isEmpty()) {
            finish()
            return
        }
        index = AlbumBus.readerIndex.coerceIn(0, items.size - 1)

        pager = findViewById(R.id.pager)
        chromeTop = findViewById(R.id.chromeTop)
        chromeBottom = findViewById(R.id.chromeBottom)
        hud = findViewById(R.id.hud)
        loading = findViewById(R.id.loading)
        seekBar = findViewById(R.id.seek)
        timeLabel = findViewById(R.id.time)
        btnPlay = findViewById(R.id.btnPlay)
        btnSpeed = findViewById(R.id.btnSpeed)
        btnLike = findViewById(R.id.btnLike)
        btnPip = findViewById(R.id.btnPip)
        titleView = findViewById(R.id.readerTitle)
        counterView = findViewById(R.id.readerCounter)

        titleView.text = AlbumBus.readerTitle.ifBlank { "HotPic album" }
        // Touch the album name to see who uploaded it, and to reach their profile.
        titleView.setOnClickListener { showUploader() }
        MediaCache.beginUse()
        buildPlayer()

        adapter = ReaderAdapter()
        pager.adapter = adapter
        pager.offscreenPageLimit = 1
        pager.setCurrentItem(index, false)
        pager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                index = position
                onPageChanged(position)
                preloadNeighbours(position)
            }
        })

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnSave).setOnClickListener { saveCurrent() }
        findViewById<ImageView>(R.id.btnMore).setOnClickListener { showMenu() }
        btnPlay.setOnClickListener { togglePlay() }
        btnSpeed.setOnClickListener { cycleSpeed() }
        // The heart sits left of the speed, where a player keeps it: one tap marks the
        // clip on screen, and marking it files it too.
        btnLike.setOnClickListener {
            val item = items.getOrNull(index) ?: return@setOnClickListener
            toggleLike(item)
            refreshLikeButton()
        }
        btnPip.setOnClickListener { enterPip() }
        btnPip.visibility = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) View.VISIBLE else View.GONE

        seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(bar: SeekBar, progress: Int, fromUser: Boolean) {
                if (fromUser) player?.seekTo(progress.toLong())
            }

            override fun onStartTrackingTouch(bar: SeekBar) {
                dragging = true
            }

            override fun onStopTrackingTouch(bar: SeekBar) {
                dragging = false
            }
        })

        autoAdvance = getSharedPreferences("reader", Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_ADVANCE, true)
        onPageChanged(index)
        preloadNeighbours(index)
        handler.post(ticker)
        if (!isVideoAt(index)) scheduleHide()
    }

    override fun onResume() {
        super.onResume()
        // Coming back to the screen used to start the clip again even when it had been
        // paused on purpose. Only a clip that was playing when the app was left resumes.
        if (isVideoAt(index) && !pausedByUser && !isInPictureInPictureMode) {
            player?.playWhenReady = true
        }
        attachPlayer(index)
    }

    override fun onPause() {
        // Entering picture-in-picture is not leaving the video. The mode flag is still
        // false while onPause runs on several Android versions, so asking it alone paused
        // the clip on its way into the little window and the window opened on one frozen
        // frame with the sound stopped.
        rememberPosition(force = true)
        if (!pipRequested && !isInPictureInPictureMode) player?.pause()
        super.onPause()
    }

    /**
     * Home, from a clip, keeps it playing in the corner (Android 8+).
     *
     * Only for a clip that is actually playing: leaving the app from a photo, a paused clip
     * or a broken one must not open a picture-in-picture window on top of whatever the user
     * went to do.
     */
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        // Android 12+ opens the window by itself (setAutoEnterEnabled); asking again here
        // makes the transition stutter.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) return
        if (!isVideoAt(index) || isFinishing) return
        val built = player ?: return
        if (!built.isPlaying || isInPictureInPictureMode) return
        enterPip()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        resolver.shutdownNow()
        if (::pager.isInitialized) pager.adapter = null
        player?.release()
        player = null
        MediaCache.endUse()
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        DownloadFlow.handleResult(this, requestCode, grantResults)
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipRequested = isInPictureInPictureMode
        if (isInPictureInPictureMode) {
            chromeTop.visibility = View.GONE
            chromeBottom.visibility = View.GONE
            hud.visibility = View.GONE
            // The window is small and the surface is re-created: point it at the player
            // again, or the little window shows the frame it had when it opened.
            attachPlayer(index)
            pager.post { attachPlayer(index) }
        } else {
            chromeTop.visibility = View.VISIBLE
            applyChrome()
            attachPlayer(index)
        }
    }

    // ------------------------------------------------------------------ player

    private fun buildPlayer(software: Boolean = Settings.softwareVideo, noReferer: Boolean = false) {
        softwareOnly = software
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        val headers = HashMap<String, String>()
        // A CDN that refuses a foreign Referer answers 403, which the player reports as
        // HttpDataSourceException — indistinguishable from a dead link. The retry drops
        // this header entirely, which is a different request rather than the same one again.
        if (!noReferer) headers["Referer"] = referer
        headers["User-Agent"] = SiteEngine.USER_AGENT
        headers["Accept"] = "*/*"
        headers["Accept-Language"] = "en-US,en;q=0.9"

        // The player goes through the app's OkHttp client, so a network whose resolver
        // cannot see the media CDN still plays: same cookies, same headers, same
        // DNS-over-HTTPS fallback as the thumbnails and downloads.
        val http: androidx.media3.datasource.DataSource.Factory =
            OkHttpDataSource.Factory(headers, SiteEngine.USER_AGENT)

        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(15000, 60000, 1000, 2000)
            .build()

        // Software decoders as a fallback: some phone-shot clips only play when the
        // hardware path is refused, and a black video with running audio is exactly
        // what a failed decoder looks like.
        val renderers = DefaultRenderersFactory(this)
            .setEnableDecoderFallback(true)
        if (software) {
            // Only the platform's own (c2.android / OMX.google) decoders. Slower, but
            // it draws picture on phones whose hardware decoder advertises a format
            // it cannot actually render.
            renderers.setMediaCodecSelector { mimeType, requiresSecure, requiresTunneling ->
                val all = MediaCodecSelector.DEFAULT
                    .getDecoderInfos(mimeType, requiresSecure, requiresTunneling)
                val soft = all.filter { info: MediaCodecInfo -> info.softwareOnly }
                if (soft.isNotEmpty()) soft else all
            }
        }
        // A file on the phone (a saved album) is opened through DefaultDataSource, which
        // knows how to read `file://` and `content://` and only hands http(s) to the app's
        // OkHttp source. Without this wrapper the player pushed a `file://` URI through an
        // HTTP client, which threw IllegalArgumentException — reported to the user as the
        // very unhelpful "UnexpectedLoaderException".
        val defaults = androidx.media3.datasource.DefaultDataSource.Factory(this, http)
        val sources = if (cacheDisabled) {
            DefaultMediaSourceFactory(defaults)
        } else {
            // A file on the phone is already local: caching it again doubled the storage a
            // saved album took and put the cache between the player and a file that cannot
            // fail to arrive. Only http(s) goes through the cache now.
            DefaultMediaSourceFactory(
                LocalAwareDataSource.Factory(defaults, MediaCache.wrap(defaults))
            )
        }
        // A clip is media: it asks the phone for audio focus (so the music app stops) and
        // pauses when headphones are unplugged instead of playing out of the speaker. The
        // player had neither, which is how two audio streams ended up on top of each other.
        val audioAttributes = androidx.media3.common.AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
            .build()
        val built = ExoPlayer.Builder(this, renderers)
            .setMediaSourceFactory(sources)
            .setLoadControl(loadControl)
            .setAudioAttributes(audioAttributes, /* handleAudioFocus = */ true)
            .setHandleAudioBecomingNoisy(true)
            .build()
        built.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                updatePlayUi()
                updateLoading()
                if (playbackState == Player.STATE_ENDED && isVideoAt(index) && !isInPictureInPictureMode) {
                    advanceToNextVideo()
                }
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                updatePlayUi()
                // The automatic picture-in-picture window is only right while the clip is
                // running (and only for a clip at all).
                updatePipParams()
                if (isPlaying) scheduleHide() else handler.removeCallbacks(hideChrome)
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    videoAspect = Rational(videoSize.width, videoSize.height)
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                for (group in tracks.groups) {
                    if (group.type != C.TRACK_TYPE_VIDEO) continue
                    for (track in 0 until group.length) {
                        if (!group.isTrackSupported(track)) continue
                        sawVideoTrack = true
                        val format = group.getTrackFormat(track)
                        VideoLog.track(
                            "${format.sampleMimeType ?: "?"} ${format.codecs ?: "?"} " +
                                "${format.width}x${format.height}"
                        )
                    }
                }
            }

            /** The moment a picture exists; until this fires the surface is black. */
            override fun onRenderedFirstFrame() {
                renderedFirstFrame = true
                VideoLog.firstFrame()
                handler.removeCallbacks(frameWatchdog)
                handler.removeCallbacks(stallWatchdog)
                hideIssue()
            }

            override fun onPlayerError(error: PlaybackException) {
                updateLoading()
                handler.removeCallbacks(frameWatchdog)
                handler.removeCallbacks(stallWatchdog)
                if (playingLocal) {
                    // The file on the phone is the problem, not the network.
                    playingLocal = false
                    val current = items.getOrNull(index)
                    if (current != null && isLocalUri(current.url)) {
                        // A file the app filed itself has no second address to fall back
                        // to: asking the same content uri again is an error loop, so the
                        // one useful answer is to say what happened and offer another app.
                        VideoLog.failure("saved file on the phone failed to play")
                        localRefused = false
                        showIssue("This file on the phone didn't play.\nTry another app, or delete it from Downloads.")
                        return
                    }
                    localRefused = true
                    val item = items.getOrNull(index)
                    val bad = if (item == null) null else {
                        Offline.localFor(item.url) ?: Offline.localFor(item.page)
                    }
                    if (bad != null) Offline.markBroken(bad)
                    if (item != null) {
                        VideoLog.failure("saved file failed to play — reading it from the site")
                        startPlayback(item)
                        return
                    }
                }
                if (!cacheDisabled && error.cause?.javaClass?.name?.contains("Cache", true) == true) {
                    // Retrying over the network alone is better than no playback at all.
                    cacheDisabled = true
                    CrashGuard.note("video-cache-bypassed")
                }
                val reason = error.cause?.javaClass?.simpleName ?: error.javaClass.simpleName
                VideoLog.failure("$reason (code ${error.errorCode})")
                val itemNow = items.getOrNull(index)
                // "This video fails" is usually one of two things: the file is not what its
                // address promised, or the phone has no decoder for it. Both are answered
                // without asking the user to try again.
                if (MediaTypes.isDecoderProblem(error.errorCode) && itemNow != null) {
                    // 1. What did the server actually send?
                    if (!triedProbe) {
                        triedProbe = true
                        probeMimeThenRetry(itemNow)
                        return
                    }
                    // 2. Hand it to the phone's own player, which uses a different engine
                    //    (and honours formats the in-app decoder list does not list).
                    if (!triedHandoff) {
                        triedHandoff = true
                        CrashGuard.note("video-handoff")
                        VideoLog.failure("handing the clip to the phone's player")
                        handOff(itemNow)
                        return
                    }
                }
                // The site lists media on its own host but serves it from a CDN (and the
                // other way round). A refusal on one host is often a working file on the
                // other, so try that before telling the user the clip is broken.
                val current = items.getOrNull(index)
                if (!triedAlternate && current != null) {
                    val alternate = Trust.cdnVariant(current.url) ?: Trust.originalVariant(current.url)
                    if (alternate != null && alternate != current.url) {
                        triedAlternate = true
                        CrashGuard.note("video-alternate-host")
                        VideoLog.failure("retrying on the other host")
                        startPlayback(current.copy(url = alternate))
                        return
                    }
                }
                if (!triedNoReferer && current != null) {
                    triedNoReferer = true
                    CrashGuard.note("video-no-referer")
                    VideoLog.failure("retrying without a referer")
                    rebuildPlayerWithoutReferer()
                    startPlayback(current)
                    return
                }
                // Last resort that is not the user's problem: the file the album itself
                // listed for this position, even if this item's page disagreed.
                if (!triedGallery) {
                    val own = Repository.galleryFileAt(AlbumBus.readerPageUrl, index)
                    if (own != null && own != current?.url) {
                        triedGallery = true
                        CrashGuard.note("video-gallery-fallback")
                        VideoLog.failure("retrying with the album's own file")
                        startPlayback((current ?: itemForFallback(own)).copy(url = own))
                        return
                    }
                }
                val host = Trust.hostOf(current?.url)
                val detail = if (host != null && HostResolver.state(host) == "failed") {
                    "The site's media host ($host) has no address on this network — the system " +
                        "resolver, Google, Cloudflare and Quad9 all answered nothing. That is the " +
                        "site's storage being unreachable, not the clip being broken. Open it in " +
                        "the site view to confirm."
                } else {
                    "This clip won't play here ($reason).\nThe link may have expired, or the " +
                        "format isn't supported."
                }
                showIssue(detail)
            }
        })
        player = built
    }

    private fun isVideoAt(position: Int): Boolean = items.getOrNull(position)?.isVideo == true

    /** The player surface of the page on screen, when it is a clip. */
    private fun surfaceView(): PlayerView? {
        val recycler = pager.getChildAt(0) as? RecyclerView ?: return null
        val holder = recycler.findViewHolderForAdapterPosition(index) as? VideoHolder ?: return null
        return holder.surface()
    }

    /**
     * Fetches the pictures either side of this one at full size, because that is what a
     * swipe draws next. Without it the neighbour starts its request only after the swipe,
     * which is exactly the half-second of empty screen people call "slow".
     */
    private fun preloadNeighbours(position: Int) {
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        // Two ahead (a fast swipe usually goes one further than expected) and one back.
        for (offset in intArrayOf(1, 2, -1)) {
            val neighbour = items.getOrNull(position + offset) ?: continue
            if (neighbour.isVideo) continue
            val url = Trust.originalVariant(neighbour.url) ?: neighbour.url
            if (!Trust.isMediaUrl(url)) continue
            Thumbs.prefetch(url, referer)
        }
    }

    /** Only the page the user is looking at may own the player's surface. */
    private fun attachPlayer(position: Int, attempt: Int = 0) {
        val built = player ?: return
        if (position != index) return
        val recycler = pager.getChildAt(0) as? androidx.recyclerview.widget.RecyclerView
        val holder = recycler?.findViewHolderForAdapterPosition(position) as? VideoHolder
        if (holder == null) {
            // The page may still be laying out; without a surface the audio plays while the
            // picture has nowhere to go. Half a second was not enough after a rotation or a
            // slow first layout, and giving up left exactly that: sound and no picture.
            if (attempt < 12) handler.postDelayed({ attachPlayer(position, attempt + 1) }, 120L)
            return
        }
        holder.attach(built)
    }

    private fun onPageChanged(position: Int) {
        index = position
        advancing = false
        // The marks belong to the clip they were set on.
        loopStart = -1L
        loopEnd = -1L
        // So does the zoom, and so does the heart.
        videoZoom = 1f
        applyVideoZoom()
        refreshLikeButton()
        counterView.text = String.format(Locale.US, "%d / %d", position + 1, items.size)
        val item = items.getOrNull(position)
        if (item == null) {
            finish()
            return
        }
        if (item.isVideo) {
            attachPlayer(position)
            pager.post { attachPlayer(position) }
            pausedByUser = false
            // Android 12+ opens the little window by itself when the user goes home; the
            // flag is only right while a clip is on screen.
            updatePipParams()
            softwareRetried = false
            prepare(item)
            chromeBottom.visibility = if (controlsVisible) View.VISIBLE else View.GONE
            loading.visibility = View.VISIBLE
        } else {
            player?.pause()
            chromeBottom.visibility = View.GONE
            loading.visibility = View.GONE
            if (!controlsVisible) applyChrome()
        }
        prefetchNeighbours(position)
    }

    /**
     * Album grids only give thumbnails; the real file is on the item page. Resolve it
     * off the UI thread before showing or playing, and fall back to what we have.
     */
    private fun resolveItem(item: MediaItem, onReady: (MediaItem) -> Unit) {
        val page = item.page
        if (!item.provisional || page == null) {
            onReady(item)
            return
        }
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        try {
            resolver.execute {
                val hit = ItemResolver.resolve(page, referer)
                val ready = if (hit != null) {
                    item.copy(url = hit.url, kind = hit.kind, provisional = false)
                } else {
                    item
                }
                handler.post { onReady(ready) }
            }
        } catch (error: Throwable) {
            // Activity is going away; show what we already have.
            onReady(item)
        }
    }

    /**
     * Replaces the player with one that sends no Referer, keeping the page on screen.
     *
     * Header choice lives in the data source, so the only way to change it is a new
     * player; the visible holder is re-pointed at it before playback restarts.
     */
    private fun rebuildPlayerWithoutReferer() {
        val old = player
        player = null
        try {
            old?.release()
        } catch (error: Throwable) {
            CrashGuard.note("video-release-failed")
        }
        buildPlayer(softwareOnly, noReferer = true)
        attachPlayer(index)
    }

    private fun prepare(item: MediaItem) {
        localRefused = false
        resolvedAfterDrop = false
        triedProbe = false
        triedHandoff = false
        probedMime = null
        triedAlternate = false
        triedNoReferer = false
        triedGallery = false
        loading.visibility = View.VISIBLE
        val position = index
        // A file from the phone's own folder (the downloads browser) is complete already:
        // there is no page to read and no address to resolve.
        if (isLocalUri(item.url)) {
            startPlayback(item)
            return
        }
        // A saved album needs no page read: the file is on the phone, and the page that
        // would say so is exactly what an offline app cannot fetch.
        if (Offline.localFor(item.url) != null || Offline.localFor(item.page) != null) {
            startPlayback(item)
            return
        }
        resolveItem(item) { ready ->
            if (index != position) return@resolveItem
            startPlayback(ready)
        }
    }

    /**
     * Plays a file that is already on the phone, addressed by its content uri.
     *
     * No referer, no CDN, no cache: the phone's own resolver hands the bytes over. This is
     * the path the downloads browser uses, and it is also what makes a queue of saved
     * clips play one after another offline.
     */
    private fun startLocalPlayback(item: MediaItem, built: Player, startAt: Long) {
        playingLocal = true
        loading.visibility = View.VISIBLE
        renderedFirstFrame = false
        sawVideoTrack = false
        hideIssue()
        VideoLog.start("local:${item.title ?: item.url.substringAfterLast('/')}")
        built.setMediaItem(ExoItem.Builder().setUri(item.url).build())
        val resumeAt = if (startAt > 0) startAt else Resume.positionFor(item.url)
        if (resumeAt > 0) {
            built.seekTo(resumeAt)
            showHud("Resuming at ${format(resumeAt)}")
        }
        built.prepare()
        built.playWhenReady = true
        armWatchdog()
        armStallWatchdog()
    }

    /** Asks the server for the real content type, then plays again with it stated. */
    private fun probeMimeThenRetry(item: MediaItem) {
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        setIssueText("Checking what kind of file this is…")
        try {
            resolver.execute {
                val probed = try {
                    MediaTypes.probe(item.url, referer)
                } catch (error: Throwable) {
                    null
                }
                handler.post {
                    if (isFinishing || isDestroyed) return@post
                    val declared = probed
                    val promised = MediaTypes.of(item.url)
                    if (declared != null && declared != promised) {
                        VideoLog.note("server says $declared")
                        probedMime = declared
                        hideIssue()
                        startPlayback(item)
                        return@post
                    }
                    // Nothing new to learn: go straight to the second engine.
                    if (!triedHandoff) {
                        triedHandoff = true
                        CrashGuard.note("video-handoff")
                        handOff(item)
                    } else {
                        showIssue(
                            "This clip's format isn't supported here" +
                                (if (declared != null) " ($declared)" else "") +
                                ".\nThe phone's own player may open it — use \"Another app\"."
                        )
                    }
                }
            }
        } catch (error: Throwable) {
            handOff(item)
        }
    }

    /**
     * The second engine: save the clip with the right headers and open it in whatever
     * player the phone has.
     *
     * The in-app player has one decoder pipeline; the system one has another (and the
     * user may well have VLC). A clip that will not play here frequently plays there, and
     * that is a better answer than a black screen with a button.
     */
    private fun handOff(item: MediaItem) {
        if (savingClip) return
        if (item.isStreamManifest()) {
            showIssue("A streaming clip can only be played here, and this one won't start.")
            return
        }
        setIssueText("Opening this clip with your phone's player…")
        savingClip = true
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        Clips.fetch(
            context = this,
            item = item,
            referer = referer,
            position = index,
            progress = { written, total -> setIssueText(Clips.caption(written, total)) },
            done = { file ->
                savingClip = false
                VideoLog.note("handoff ready: ${file.name}")
                launchClip(file, item)
            },
            fail = { message ->
                savingClip = false
                VideoLog.failure("handoff: $message")
                showIssue(
                    "This clip can't be played on this phone ($message).\n" +
                        "The phone's own player could not open it either."
                )
            }
        )
    }

    private fun isLocalUri(url: String): Boolean =
        url.startsWith("content://") || url.startsWith("file://")

    private fun startPlayback(item: MediaItem, startAt: Long = 0L) {
        val built = player ?: return
        bufferingWaits = 0
        pausedByUser = false
        if (isLocalUri(item.url)) {
            startLocalPlayback(item, built, startAt)
            return
        }
        // An album kept offline plays from the phone; no CDN, no referer, no network.
        // The file is looked up by its address and by the item page it belongs to, so an
        // item that was never resolved still finds its own file.
        var kept = if (localRefused) null else Offline.localFor(item.url) ?: Offline.localFor(item.page)
        if (kept != null && item.isVideo && !MediaSniff.isPlayableVideo(kept)) {
            // The file on the phone is a poster, not a clip: some item pages answer with
            // the preview image, and that image was what got saved. Playing it shows the
            // picture with a 0:00 duration and no error at all. Throw it away, mark the
            // album for repair, and read the real file from the site instead.
            VideoLog.failure("saved file is not a video (${kept.name}) — dropped")
            Offline.markBroken(kept)
            kept = null
            // The tile may still be unresolved, in which case its address is the poster
            // too. Reading the item page again is the only way to reach the real clip.
            if (!resolvedAfterDrop && item.provisional && item.page != null) {
                resolvedAfterDrop = true
                loading.visibility = View.VISIBLE
                val at = index
                resolveItem(item) { ready ->
                    if (index != at) return@resolveItem
                    startPlayback(ready)
                }
                return
            }
        }
        if (kept != null) {
            playingLocal = true
            loading.visibility = View.VISIBLE
            renderedFirstFrame = false
            sawVideoTrack = false
            hideIssue()
            VideoLog.start("offline:${kept.name}")
            val uri = android.net.Uri.fromFile(kept)
            built.setMediaItem(ExoItem.Builder().setUri(uri).build())
            // A kept album is still a clip the user was watching: continuing where it
            // stopped belongs here as much as on the network path, and this branch used
            // to start every saved clip from zero.
            val resumeAt = if (startAt > 0) startAt else Resume.positionFor(item.url)
            if (resumeAt > 0) {
                built.seekTo(resumeAt)
                showHud("Resuming at ${format(resumeAt)}")
            }
            built.prepare()
            built.playWhenReady = true
            armWatchdog()
            armStallWatchdog()
            return
        }
        playingLocal = false
        // A "video" whose address ends in .jpg/.webp is a page's preview image, not a
        // clip: handing it to the player only produces a decoder error that reads like a
        // broken file. Say what actually happened instead.
        val playable = Trust.repairCdn(item.url) ?: item.url
        if (item.isVideo && PICTURE_EXTENSION.containsMatchIn(playable)) {
            // Some item pages answer with the clip's poster instead of the clip. The album
            // page itself still lists the real file, so play that rather than giving up.
            val fallback = Repository.galleryFileAt(AlbumBus.readerPageUrl, index)
            if (!triedGallery && fallback != null && !PICTURE_EXTENSION.containsMatchIn(fallback)) {
                triedGallery = true
                VideoLog.failure("resolved to a picture; playing the album's own file")
                startPlayback(item.copy(url = fallback))
                return
            }
            VideoLog.failure("resolved to a picture: ${item.url}")
            showIssue(
                "This clip's address came back as a picture, so there is nothing to play.\n" +
                    "Try again, or open the page in the site view."
            )
            return
        }
        val earlyMime = probedMime ?: MediaTypes.of(playable)
        if (earlyMime != null && !MediaTypes.playableInApp(playable, earlyMime) && !triedHandoff) {
            triedHandoff = true
            VideoLog.failure("container not handled in-app ($earlyMime)")
            CrashGuard.note("video-handoff-container")
            handOff(item)
            return
        }
        loading.visibility = View.VISIBLE
        renderedFirstFrame = false
        sawVideoTrack = false
        hideIssue()
        VideoLog.start(playable)
        val exo = ExoItem.Builder().setUri(playable)
        // Say what the file is instead of making the player guess. A `.mp4` behind
        // `?download=1`, a `.mov` that is really an MP4 and a segment served as
        // octet-stream are all things the sniffer gets wrong and an explicit mime fixes.
        val mime = earlyMime
        if (mime != null) {
            exo.setMimeType(mime)
        } else if (playable.contains(".m3u8", ignoreCase = true)) {
            exo.setMimeType(MimeTypes.APPLICATION_M3U8)
        }
        built.setMediaItem(exo.build())
        // Where this clip was left, unless the caller asked for a place. Seek before
        // prepare: the player applies it as soon as the media is ready, so the first
        // thing on screen is the frame being resumed from.
        val resumeAt = if (startAt > 0) startAt else Resume.positionFor(item.url)
        if (resumeAt > 0) {
            built.seekTo(resumeAt)
            showHud("Resuming at ${format(resumeAt)}")
        }
        built.prepare()
        built.playWhenReady = true
        armWatchdog()
        armStallWatchdog()
    }

    /**
     * Catches the clip that never starts at all.
     *
     * A picture handed to the player — a saved poster, or an item page that answered with
     * one — reaches READY with no duration and no position, so nothing here is buffering
     * and nothing is slow: it is already over. The frame watchdog cannot see this, because
     * it only judges a clip that is actually playing. Six seconds of that is long enough.
     */
    private fun armStallWatchdog() {
        handler.removeCallbacks(stallWatchdog)
        handler.postDelayed(stallWatchdog, 6000L)
    }

    private val stallWatchdog: Runnable = Runnable {
        val built = player ?: return@Runnable
        if (!isVideoAt(index)) return@Runnable
        if (renderedFirstFrame || sawVideoTrack) return@Runnable
        if (built.playbackState == Player.STATE_BUFFERING) {
            // Buffering is not a failure *yet* - but it used to be rescheduled forever, so
            // a clip whose bytes never arrive showed a spinner and nothing else, for as
            // long as the screen stayed open. Six rounds is eighteen seconds: past that,
            // something is wrong and the ladder runs.
            bufferingWaits++
            if (bufferingWaits <= BUFFERING_ROUNDS) {
                handler.postDelayed(stallWatchdog, 3000L)
                return@Runnable
            }
            bufferingWaits = 0
            val stuck = items.getOrNull(index) ?: return@Runnable
            VideoLog.failure("buffering for ${(BUFFERING_ROUNDS + 1) * 3}s, no frame")
            escalateStalled(stuck)
            return@Runnable
        }
        if (built.playbackState != Player.STATE_READY && built.playbackState != Player.STATE_IDLE) {
            return@Runnable
        }
        if (built.currentPosition > 400) return@Runnable
        handler.removeCallbacks(frameWatchdog)
        val item = items.getOrNull(index) ?: return@Runnable
        VideoLog.failure("stalled: state ${built.playbackState}, duration ${built.duration}")
        if (playingLocal) {
            // The copy on the phone is what failed; the site may still have the clip.
            playingLocal = false
            localRefused = true
            val bad = Offline.localFor(item.url) ?: Offline.localFor(item.page)
            if (bad != null) Offline.markBroken(bad)
            VideoLog.failure("local file stalled — reading it from the site")
            startPlayback(item)
            return@Runnable
        }
        if (!triedGallery) {
            val own = Repository.galleryFileAt(AlbumBus.readerPageUrl, index)
            if (own != null && own != item.url) {
                triedGallery = true
                VideoLog.failure("stalled — trying the album's own file")
                startPlayback(item.copy(url = own, provisional = false))
                return@Runnable
            }
        }
        showIssue(
            "This clip's address came back as a picture, so there is nothing to play.\n" +
                "Re-save the album, or open the page in the site view."
        )
    }

    /**
     * A clip that will never start: try the other host, then no Referer, then the phone's
     * own player - instead of waiting for a timeout that never fires.
     */
    private fun escalateStalled(item: MediaItem) {
        if (!triedAlternate) {
            val alternate = Trust.cdnVariant(item.url) ?: Trust.originalVariant(item.url)
            if (alternate != null && alternate != item.url) {
                triedAlternate = true
                CrashGuard.note("video-alternate-host")
                VideoLog.failure("stalled on ${Trust.hostOf(item.url)} - trying ${Trust.hostOf(alternate)}")
                startPlayback(item.copy(url = alternate))
                return
            }
        }
        if (!triedNoReferer) {
            triedNoReferer = true
            CrashGuard.note("video-no-referer")
            VideoLog.failure("stalled - retrying without a referer")
            rebuildPlayerWithoutReferer()
            startPlayback(item)
            return
        }
        if (!triedProbe) {
            triedProbe = true
            probeMimeThenRetry(item)
            return
        }
        if (!triedHandoff) {
            triedHandoff = true
            CrashGuard.note("video-handoff-stalled")
            VideoLog.failure("stalled - handing the clip to the phone's player")
            handOff(item)
            return
        }
        val host = Trust.hostOf(item.url)
        showIssue(
            "This clip never starts downloading" +
                (if (host != null) " from $host" else "") +
                ".\nThe file may be gone, or the media host unreachable on this network."
        )
    }

    // ---------------------------------------------------------- picture check

    /**
     * Audio without picture is the one failure that looks like a frozen app: the
     * player reports playing, the surface stays black and nothing ever complains.
     * This watchdog catches exactly that and does something about it.
     */
    private fun armWatchdog() {
        handler.removeCallbacks(frameWatchdog)
        frameWaits = 0
        lastFramePosition = -1L
        handler.postDelayed(frameWatchdog, 3200L)
    }

    private val frameWatchdog: Runnable = Runnable { checkPicture() }

    private fun checkPicture() {
        val built = player ?: return
        if (!isVideoAt(index) || renderedFirstFrame) return
        val position = built.currentPosition
        val advanced = position > lastFramePosition
        lastFramePosition = position
        val ready = built.playbackState == Player.STATE_READY
        val running = built.isPlaying || advanced
        if (!ready || !running || position < 900) {
            if (!built.playWhenReady) {
                // Paused by the user: no frame is expected. Stay armed, but do not count
                // this as a clip that refuses to draw.
                handler.postDelayed(frameWatchdog, 2000L)
                return
            }
            // Not a picture problem *yet*: buffering, preparing, a paused start, or the
            // first second of a clip. This used to `return` without re-arming, and a slow
            // start is far more common than a slow picture — so the one check that can see
            // "sound playing, frame black" disarmed itself at exactly the moment it was
            // needed. That is how a clip ended up stuck on a black frame with the audio
            // running on and nothing ever saying so.
            waitForFrame()
            return
        }
        // Ready, running and a second in with no frame: a decode problem, not a missing
        // surface. Retry once with the platform decoders, then say so instead of staying
        // black and silent.
        if (!softwareRetried) {
            softwareRetried = true
            switchToSoftware()
            return
        }
        VideoLog.failure("playing with no picture (software=$softwareOnly, waits=$frameWaits)")
        if (!sawVideoTrack) {
            showIssue("This file has no picture track — the site served it without video.")
        } else {
            showIssue(
                "This clip's picture can't be decoded on this phone.\n" +
                    "Sound plays, the frame stays black. Try another app from here."
            )
        }
    }

    /**
     * One more round of waiting, bounded.
     *
     * The bound is what keeps a clip that never really starts from being checked forever;
     * the stall watchdog has already reported that case by the time this runs out.
     */
    private fun waitForFrame() {
        frameWaits++
        if (frameWaits > FRAME_WAIT_ROUNDS) {
            VideoLog.failure("no picture and no progress after $FRAME_WAIT_ROUNDS waits")
            return
        }
        handler.postDelayed(frameWatchdog, 1400L)
    }

    private fun switchToSoftware() {
        VideoLog.note("no frame yet — retrying with software decoders")
        val position = player?.currentPosition ?: 0L
        toast("No picture — trying software decoding")
        rebuildPlayer(software = true, startAt = position)
    }

    /** Replaces the player without touching the pager, keeping the play position. */
    private fun rebuildPlayer(software: Boolean = softwareOnly, startAt: Long = 0L) {
        val old = player
        player = null
        try {
            old?.release()
        } catch (error: Throwable) {
            CrashGuard.note("player-release-failed")
        }
        buildPlayer(software)
        attachPlayer(index)
        pager.post { attachPlayer(index) }
        val item = items.getOrNull(index) ?: return
        if (item.isVideo) startPlayback(item, startAt)
    }

    private fun retryVideo() {
        hideIssue()
        softwareRetried = false
        localRefused = false
        // "Try again" is a fresh start: the whole ladder runs again.
        triedAlternate = false
        triedNoReferer = false
        rebuildPlayer(software = softwareOnly, startAt = player?.currentPosition ?: 0L)
        toast("Retrying")
    }

    /** A bare item for the gallery fallback when nothing else is known. */
    private fun itemForFallback(url: String): MediaItem = MediaItem(url = url, kind = KIND_VIDEO)

    private fun showIssue(text: String) {
        val recycler = pager.getChildAt(0) as? RecyclerView
        val holder = recycler?.findViewHolderForAdapterPosition(index) as? VideoHolder
        if (holder != null) {
            holder.showIssue(text)
        } else {
            toast(text.lineSequence().firstOrNull().orEmpty())
        }
    }

    private fun hideIssue() {
        val recycler = pager.getChildAt(0) as? RecyclerView ?: return
        (recycler.findViewHolderForAdapterPosition(index) as? VideoHolder)?.hideIssue()
    }

    /**
     * Last resort: fetch the clip with the right headers and hand the file to whatever
     * player the phone has. A plain remote link is not enough — the media host needs
     * the HotPic referer, which no external app sends.
     */
    private fun openExternally() {
        val item = items.getOrNull(index) ?: return
        if (savingClip) return
        if (item.isStreamManifest()) {
            toast("A streaming clip can't be handed to another app")
            return
        }
        // A file on the phone is already a file: hand the address over untouched instead
        // of copying it somewhere first and handing over the copy.
        if (isLocalUri(item.url)) {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(android.net.Uri.parse(item.url), item.mimeType())
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            try {
                startActivity(intent)
            } catch (error: Exception) {
                toast("No app on this phone opens this kind of file")
            }
            return
        }
        savingClip = true
        setIssueText("Saving the clip for your gallery app…")
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        Clips.fetch(
            context = this,
            item = item,
            referer = referer,
            position = index,
            progress = { written, total -> setIssueText(Clips.caption(written, total)) },
            done = { file ->
                savingClip = false
                launchClip(file, item)
            },
            fail = { message ->
                savingClip = false
                VideoLog.failure("clip handoff: $message")
                setIssueText("Couldn't save the clip ($message).\nOpening the link instead.")
                openRemote(item)
            }
        )
    }

    private fun launchClip(file: java.io.File, item: MediaItem) {
        handler.post {
            try {
                // The saved file knows what it is (it was named from the address); the item
                // may only carry a page address, whose "mime" is no help to another app.
                val mime = MediaTypes.byExtension(file.name.substringAfterLast('.', ""))
                    ?: MediaTypes.of(item.url)
                    ?: item.mimeType()
                val intent = Intent(Intent.ACTION_VIEW)
                    .setDataAndType(Clips.uri(this, file), mime)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                startActivity(intent)
                hideIssue()
            } catch (error: Throwable) {
                toast("No video app answered")
                openRemote(item)
            }
        }
    }

    /** Plain remote link: works only when the host does not insist on a referer. */
    private fun openRemote(item: MediaItem) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(item.url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
        } catch (error: Throwable) {
            toast("No video app answered")
        }
    }

    /** Rewrites the text on the video's problem panel (any thread). */
    private fun setIssueText(text: String) {
        handler.post {
            val recycler = pager.getChildAt(0) as? RecyclerView
            val holder = recycler?.findViewHolderForAdapterPosition(index) as? VideoHolder
            holder?.showIssue(text)
        }
    }

    private fun prefetchNeighbours(position: Int) {
        val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
        for (offset in listOf(1, -1, 2)) {
            val neighbour = items.getOrNull(position + offset) ?: continue
            if (neighbour.isVideo) continue
            Thumbs.prefetch(neighbour.url, referer)
        }
    }

    private fun showUploader() {
        val author = Repository.cached(AlbumBus.readerPageUrl)?.author
        if (author == null) {
            toast("This album doesn't name its uploader")
            return
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(author.name)
            .setMessage("Uploaded this album.\n\n" + author.url)
            .setPositiveButton("View profile") { _, _ ->
                startActivity(
                    Intent(this, HomeActivity::class.java)
                        .putExtra(HomeActivity.EXTRA_SECTION, author.url)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
            }
            .setNeutralButton("Copy link") { _, _ ->
                val clipboard = getSystemService(ClipboardManager::class.java)
                clipboard?.setPrimaryClip(ClipData.newPlainText("HotPic", author.url))
                toast("Copied")
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun togglePlay() {
        val built = player ?: return
        if (built.isPlaying) {
            pausedByUser = true
            built.pause()
        } else {
            pausedByUser = false
            if (built.playbackState == Player.STATE_IDLE || built.playbackState == Player.STATE_ENDED) {
                val item = items.getOrNull(index)
                if (item != null) prepare(item)
            } else {
                built.play()
            }
        }
        updatePlayUi()
    }

    private fun cycleSpeed() {
        speed = when (speed) {
            1f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 2f
            2f -> 0.5f
            else -> 1f
        }
        player?.setPlaybackSpeed(speed)
        btnSpeed.text = if (speed == speed.toInt().toFloat()) "${speed.toInt()}x" else "${speed}x"
    }

    private fun enterPip() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        // A zoomed surface would be cropped in the little window, which is a bug rather
        // than a feature: the zoom is for the full screen.
        videoZoom = 1f
        applyVideoZoom()
        pipRequested = true
        try {
            // The return value is the only honest answer when a device refuses: leaving the
            // flag set after a refusal silently disabled the pause on leaving the app.
            if (!enterPictureInPictureMode(pipParams(autoEnter = true))) pipRequested = false
        } catch (error: Exception) {
            pipRequested = false
            toast("Picture in picture isn't available")
        }
    }

    /** The window's own shape, and (on 12+) "go home and it opens by itself". */
    private fun pipParams(autoEnter: Boolean): PictureInPictureParams {
        val builder = PictureInPictureParams.Builder()
            .setAspectRatio(videoAspect ?: Rational(16, 9))
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            builder.setAutoEnterEnabled(autoEnter)
            builder.setSeamlessResizeEnabled(true)
        }
        return builder.build()
    }

    /**
     * Keeps the automatic window in step with what is on screen.
     *
     * Without this the auto-enter flag set for a clip would still be set on the next photo,
     * and going home from a photo would open a picture-in-picture window nobody asked for.
     */
    private fun updatePipParams() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        try {
            val auto = isVideoAt(index) && player?.isPlaying == true
            setPictureInPictureParams(pipParams(auto))
        } catch (error: Throwable) {
            // Not every device accepts it while the activity is not resumed.
        }
    }

    private fun updatePlayUi() {
        val built = player
        val playing = built?.isPlaying == true
        // A clip is not a photo: the screen must not time out in the middle of one.
        surfaceView()?.keepScreenOn = playing
        btnPlay.setImageResource(if (playing) R.drawable.ic_pause else R.drawable.ic_play)
        val holder = (pager.getChildAt(0) as? RecyclerView)?.findViewHolderForAdapterPosition(index)
        if (holder is VideoHolder) holder.setPlaying(playing)
    }

    private fun updateLoading() {
        val built = player ?: return
        val busy = built.playbackState == Player.STATE_BUFFERING || built.playbackState == Player.STATE_IDLE
        loading.visibility = if (busy && isVideoAt(index)) View.VISIBLE else View.GONE
    }

    private fun updateProgress() {
        val built = player ?: return
        if (!isVideoAt(index)) return
        val duration = built.duration.coerceAtLeast(0)
        if (duration > 0 && !dragging && seekBar.max != duration.toInt()) {
            seekBar.max = duration.toInt()
        }
        if (!dragging) {
            seekBar.progress = built.currentPosition.coerceIn(0, seekBar.max.toLong()).toInt()
        }
        timeLabel.text = "${format(built.currentPosition)} / ${format(duration)}"
        updateLoading()
    }

    private val ticker = object : Runnable {
        override fun run() {
            updateProgress()
            enforceLoop()
            rememberPosition()
            handler.postDelayed(this, 500)
        }
    }

    /**
     * Keeps an A–B repeat inside its own two marks.
     *
     * Done here rather than by asking the player to repeat, because the player's repeat
     * modes repeat a whole file; a section is a position pair, and 500 ms of a clip is a
     * fraction of a frame's worth of overshoot nobody can see.
     */
    private fun enforceLoop() {
        val built = player ?: return
        if (loopStart < 0 || loopEnd <= loopStart) return
        if (!isVideoAt(index)) return
        if (built.currentPosition >= loopEnd) {
            built.seekTo(loopStart)
            if (!built.isPlaying) built.playWhenReady = true
        }
    }

    /**
     * Writes where this clip was left.
     *
     * Once every two seconds while it plays, and unconditionally when the screen is
     * leaving ([force]): pausing has to keep the last second of position too, and that is
     * exactly the write the throttle would have skipped. A clip inside an A–B repeat does
     * not save a position at all — the marks say where it belongs, and a saved 0:03 from
     * the middle of a loop is not where the user stopped.
     */
    private fun rememberPosition(force: Boolean = false) {
        val built = player ?: return
        if (!isVideoAt(index)) return
        if (!force && !built.isPlaying) return
        if (loopStart >= 0) return
        val now = System.currentTimeMillis()
        if (!force && now - resumeSavedAt < 2_000L) return
        resumeSavedAt = now
        val item = items.getOrNull(index) ?: return
        val at = built.currentPosition
        if (at <= 0) return
        Resume.remember(item.url, at, built.duration.coerceAtLeast(0))
    }

    // ------------------------------------------------------------------ chrome

    private fun toggleChrome() {
        controlsVisible = !controlsVisible
        applyChrome()
    }

    private fun applyChrome() {
        val video = isVideoAt(index)
        fade(chromeTop, controlsVisible)
        fade(chromeBottom, controlsVisible && video)
        if (controlsVisible) scheduleHide() else handler.removeCallbacks(hideChrome)
    }

    /**
     * Shows or hides a bar by fading it.
     *
     * `visibility = GONE` on a tap produced the hard cut between "controls" and "picture"
     * that reads as flicker. 150 ms of alpha is the same information without the blink.
     */
    private fun fade(view: View, show: Boolean) {
        view.animate().cancel()
        if (show) {
            if (view.visibility != View.VISIBLE || view.alpha < 1f) {
                view.visibility = View.VISIBLE
                view.alpha = 0f
                view.animate().alpha(1f).setDuration(150L).start()
            }
        } else if (view.visibility == View.VISIBLE) {
            view.animate().alpha(0f).setDuration(130L).start()
            handler.postDelayed({ if (!controlsVisible) view.visibility = View.GONE }, 140L)
        }
    }

    private fun scheduleHide() {
        handler.removeCallbacks(hideChrome)
        if (isVideoAt(index)) handler.postDelayed(hideChrome, 3500)
    }

    private val hideChrome = Runnable {
        if (player?.isPlaying == true) {
            controlsVisible = false
            fade(chromeTop, false)
            fade(chromeBottom, false)
        }
    }

    private fun showHud(text: String) {
        hud.text = text
        hud.visibility = View.VISIBLE
        handler.removeCallbacks(hideHud)
        handler.postDelayed(hideHud, 900)
    }

    private val hideHud = Runnable { hud.visibility = View.GONE }

    private fun saveCurrent() {
        val item = items.getOrNull(index) ?: return
        if (isLocalUri(item.url)) {
            toast("This file is already on the phone")
            return
        }
        if (item.isStreamManifest()) {
            toast("Streaming videos can't be saved as a file")
            return
        }
        DownloadFlow.start(
            this,
            AlbumBus.readerTitle.ifBlank { "HotPic" } + " – file",
            AlbumBus.readerPageUrl,
            listOf(item)
        )
    }

    private fun showMenu() {
        val item = items.getOrNull(index) ?: return
        val labels = ArrayList<String>(6)
        val actions = ArrayList<() -> Unit>(6)

        if (!item.url.isBlank() && !item.provisional) {
            val liked = Liked.has(item.url)
            labels.add(if (liked) "Remove from liked" else "Like this file")
            actions.add {
                toggleLike(item)
                // The heart in the chrome is the same fact: a mark made from the menu has
                // to show up there, or the two controls disagree about the same file.
                refreshLikeButton()
            }
        }
        labels.add(if (autoAdvance) "Autoplay next clip: on" else "Autoplay next clip: off")
        actions.add { toggleAutoAdvance() }
        if (item.isVideo) {
            labels.add(if (loopStart >= 0) "Move marker A here" else "Set marker A here")
            actions.add { setLoopStart() }
            labels.add(if (loopEnd >= 0) "Move marker B here" else "Set marker B here")
            actions.add { setLoopEnd() }
            if (loopStart >= 0 || loopEnd >= 0) {
                labels.add("Clear A–B repeat")
                actions.add { clearLoop() }
            }
        }
        labels.add("Copy link")
        actions.add {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", item.url))
            toast("Copied")
        }
        labels.add("Open item page")
        actions.add { item.page?.let { openBrowser(it) } ?: toast("No page link for this item") }
        labels.add("Open album page")
        actions.add { openBrowser(AlbumBus.readerPageUrl) }

        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setItems(labels.toTypedArray()) { _, which -> actions.getOrNull(which)?.invoke() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /**
     * Marks this one file, and — because a marked clip is one worth keeping — files it
     * into Downloads as well.
     *
     * The download is the same path the save button uses, so a file already on the phone
     * is not fetched twice, and a failure is reported where every other download is.
     */
    private fun toggleLike(item: MediaItem) {
        val saved = Liked.toggle(item, AlbumBus.readerPageUrl, AlbumBus.readerTitle)
        when (saved) {
            null -> toast("This file has no address worth keeping yet")
            true -> {
                if (isLocalUri(item.url)) {
                    toast("Liked — it is already on the phone")
                } else if (item.isStreamManifest()) {
                    toast("Liked — a streaming clip can't be saved as a file")
                } else {
                    toast("Liked — saving it to Downloads")
                    // One folder for everything marked: "Liked" is a name the folder
                    // browser can show, where the album's title is a sentence.
                    DownloadFlow.start(
                        this,
                        "Liked",
                        AlbumBus.readerPageUrl,
                        listOf(item)
                    )
                }
            }
            false -> toast("Removed from liked")
        }
    }

    private fun toggleAutoAdvance() {
        autoAdvance = !autoAdvance
        getSharedPreferences("reader", Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_AUTO_ADVANCE, autoAdvance)
            .apply()
        toast(if (autoAdvance) "Clips play one after another" else "Autoplay off")
    }

    /** The heart shows whether the file on screen is marked. */
    private fun refreshLikeButton() {
        val item = items.getOrNull(index)
        val liked = item != null && Liked.has(item.url)
        btnLike.setImageResource(if (liked) R.drawable.ic_heart_on else R.drawable.ic_heart)
        btnLike.contentDescription = if (liked) "Remove from liked" else getString(R.string.like)
        btnLike.alpha = if (item == null) 0.4f else 1f
    }

    /**
     * Zooms the video surface under the fingers.
     *
     * [factor] is the whole pinch, so the value is absolute rather than accumulated: a
     * gesture back to where it started lands back at 1x instead of drifting. Scaling the
     * PlayerView is what a player calls "zoom"; the decoder keeps decoding at its own
     * size, so a clip that was shot too wide can be pulled in without a re-encode.
     */
    private fun setVideoZoom(factor: Float) {
        val next = factor.coerceIn(1f, 4f)
        if (kotlin.math.abs(next - videoZoom) < 0.02f) return
        videoZoom = next
        applyVideoZoom()
        showHud(if (next <= 1.02f) "Zoom off" else String.format(Locale.US, "Zoom %.1fx", next))
    }

    private fun applyVideoZoom() {
        val view = videoView ?: return
        if (view.width > 0) {
            view.pivotX = view.width / 2f
            view.pivotY = view.height / 2f
        }
        view.scaleX = videoZoom
        view.scaleY = videoZoom
    }

    /**
     * Marks the start of the section to repeat.
     *
     * A and B are two places in one clip, so setting A after B is a way of saying "the
     * section ends where I am now, and starts here" — the pair is kept in order rather
     * than refused.
     */
    private fun setLoopStart() {
        val built = player ?: return
        loopStart = built.currentPosition
        if (loopEnd >= 0 && loopEnd <= loopStart) loopEnd = -1L
        announceLoop("A")
    }

    private fun setLoopEnd() {
        val built = player ?: return
        loopEnd = built.currentPosition
        if (loopStart >= 0 && loopEnd <= loopStart) loopStart = -1L
        announceLoop("B")
    }

    private fun clearLoop() {
        loopStart = -1L
        loopEnd = -1L
        updateLoopBadge()
        showHud("A–B repeat off")
    }

    private fun announceLoop(which: String) {
        updateLoopBadge()
        showHud(
            when {
                loopStart >= 0 && loopEnd >= 0 ->
                    "A–B ${format(loopStart)} → ${format(loopEnd)}"
                which == "A" -> "A at ${format(loopStart)} — set B where it should end"
                loopEnd >= 0 -> "B at ${format(loopEnd)} — set A where it should start"
                else -> "A–B repeat off"
            }
        )
    }

    /** Keeps a visible sign of an active repeat on the clip, not just a passing message. */
    private fun updateLoopBadge() {
        val badge = loopBadge ?: return
        badge.text = when {
            loopStart >= 0 && loopEnd >= 0 -> "A–B ${format(loopStart)} → ${format(loopEnd)}"
            loopStart >= 0 -> "A ${format(loopStart)} · B?"
            loopEnd >= 0 -> "A? · B ${format(loopEnd)}"
            else -> ""
        }
        badge.visibility = if (loopStart >= 0 || loopEnd >= 0) View.VISIBLE else View.GONE
    }

    /** The next clip in this list, skipping pictures. -1 when this was the last one. */
    private fun nextVideoIndex(from: Int): Int {
        for (position in from + 1 until items.size) {
            if (items[position].isVideo) return position
        }
        return -1
    }

    /**
     * Moves to the next clip when one ends.
     *
     * The pager does the rest: a page change attaches the player and prepares the clip, so
     * there is nothing to start by hand here.
     */
    private fun advanceToNextVideo() {
        if (!autoAdvance || advancing) return
        // A section repeat holds the clip at B; advancing past it would be the opposite
        // of what the marks asked for.
        if (loopStart >= 0 && loopEnd > loopStart) return
        val next = nextVideoIndex(index)
        if (next < 0) {
            showHud("End of the clips")
            return
        }
        advancing = true
        showHud(if (items[next].isVideo) "Next clip" else "")
        pager.setCurrentItem(next, true)
    }

    private fun openBrowser(url: String) {
        if (!Trust.isSiteUrl(url)) {
            toast("That link isn't on HotPic")
            return
        }
        startActivity(Intent(this, BrowserActivity::class.java).putExtra(BrowserActivity.EXTRA_URL, url))
    }

    // ------------------------------------------------------------------ gestures

    override fun onTap() {
        val built = player
        if (built != null && isVideoAt(index) && !built.isPlaying) {
            // Tapping a stopped clip means "play it" — the chrome is a second thought.
            togglePlay()
            return
        }
        toggleChrome()
    }

    override fun onDoubleTap(x: Float) {
        val built = player ?: return
        if (!isVideoAt(index)) return
        val delta = if (x < pager.width / 2f) -10000 else 10000
        val target = (built.currentPosition + delta).coerceIn(0, built.duration.coerceAtLeast(0))
        built.seekTo(target)
        showHud(if (delta < 0) "« 10s" else "10s »")
    }

    override fun onSeek(totalMs: Long, finished: Boolean) {
        val built = player ?: return
        if (gestureSeekBase < 0) gestureSeekBase = built.currentPosition
        val target = (gestureSeekBase + totalMs).coerceIn(0, built.duration.coerceAtLeast(0))
        if (!finished) {
            showHud("${format(target)}  (${if (totalMs >= 0) "+" else "−"}${Math.abs(totalMs / 1000)}s)")
        } else {
            built.seekTo(target)
            gestureSeekBase = -1
            hideHud.run()
        }
    }

    override fun onVolume(deltaPercent: Float, finished: Boolean) {
        val audio = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val max = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        if (gestureVolumeBase < 0) gestureVolumeBase = audio.getStreamVolume(AudioManager.STREAM_MUSIC)
        val target = (gestureVolumeBase + (deltaPercent * max)).toInt().coerceIn(0, max)
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        showHud("Volume ${(target * 100 / max.coerceAtLeast(1))}%")
        if (finished) gestureVolumeBase = -1
    }

    override fun onBrightness(deltaPercent: Float, finished: Boolean) {
        val attributes = window.attributes
        val current = if (attributes.screenBrightness < 0f) 0.5f else attributes.screenBrightness
        if (gestureBrightnessBase < 0) gestureBrightnessBase = current
        val target = (gestureBrightnessBase + deltaPercent).coerceIn(0.05f, 1f)
        attributes.screenBrightness = target
        window.attributes = attributes
        showHud("Brightness ${(target * 100).toInt()}%")
        if (finished) gestureBrightnessBase = -1f
    }

    // ------------------------------------------------------------------ adapter

    private inner class ReaderAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        override fun getItemCount(): Int = items.size

        override fun getItemViewType(position: Int): Int {
            return if (items[position].isVideo) TYPE_VIDEO else TYPE_PHOTO
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return if (viewType == TYPE_VIDEO) {
                VideoHolder(inflater.inflate(R.layout.item_reader_video, parent, false))
            } else {
                PhotoHolder(inflater.inflate(R.layout.item_reader_photo, parent, false))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            val item = items[position]
            when (holder) {
                is PhotoHolder -> holder.bind(item)
                is VideoHolder -> holder.bind(item)
            }
        }

        /**
         * The surface only exists once the page is attached to the window. Attaching
         * the player during bind alone left pages that were bound while offscreen
         * with a running audio track and no video surface at all.
         */
        override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
            super.onViewAttachedToWindow(holder)
            if (holder is VideoHolder && holder.bindingAdapterPosition == index) {
                holder.attach(player)
            }
        }

        override fun onViewRecycled(holder: RecyclerView.ViewHolder) {
            if (holder is VideoHolder) holder.release()
            if (holder is PhotoHolder) holder.clear()
        }
    }

    private inner class PhotoHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val photo: ZoomImageView = view.findViewById(R.id.photo)
        private var boundUrl: String? = null

        fun bind(item: MediaItem) {
            // Brightness (left half) and volume (right half) by swiping over a picture
            // as well as a clip. It is the picture itself that watches the drag: a layer
            // on top of it would take the touch stream, and pinch-zoom and double-tap
            // zoom live in that stream.
            photo.onVerticalSwipe = { delta, x, finished ->
                if (x < photo.width / 2f) {
                    onBrightness(delta, finished)
                } else {
                    onVolume(delta, finished)
                }
            }
            photo.onTap = { toggleChrome() }
            photo.onDismiss = { finish() }
            boundUrl = item.url
            if (item.provisional) loading.visibility = View.VISIBLE
            resolveItem(item) { ready ->
                if (boundUrl != item.url) return@resolveItem
                val referer = AlbumBus.readerPageUrl.ifBlank { Trust.HOME_URL }
                Thumbs.load(photo, ready.url, Trust.originalVariant(ready.url), referer, 0) { bitmap ->
                    if (boundUrl != item.url) return@load
                    // The spinner used to be cleared only when a picture arrived, so a
                    // failed load left it turning over a black page for as long as the
                    // page stayed open - a picture that "fails" and never says so.
                    loading.visibility = View.GONE
                    if (bitmap != null) {
                        photo.setImageBitmap(bitmap)
                    } else {
                        VideoLog.failure("picture not loaded: ${ready.url}")
                        showHud("This picture didn't load")
                    }
                }
            }
        }

        fun clear() {
            photo.onTap = null
            photo.onDismiss = null
            photo.onVerticalSwipe = null
            boundUrl = null
            // A recycled page must not keep the previous photo behind whatever arrives
            // next: the zoom view would show the old picture under the new one.
            photo.setImageDrawable(null)
        }
    }

    private inner class VideoHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val loopTag: TextView? = view.findViewById(R.id.loopBadge)
        private val playerView: PlayerView = view.findViewById(R.id.player)
        private val gestures: GestureOverlay = view.findViewById(R.id.gestures)
        private val badge: ImageView = view.findViewById(R.id.videoBadge)
        private val issue: LinearLayout = view.findViewById(R.id.videoIssue)
        private val issueText: TextView = view.findViewById(R.id.videoIssueText)
        private val issueRetry: Button = view.findViewById(R.id.videoRetry)
        private val issueExternal: Button = view.findViewById(R.id.videoExternal)

        fun bind(item: MediaItem) {
            playerView.useController = false
            playerView.resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            gestures.listener = this@ReaderActivity
            gestures.onPinch = { factor -> setVideoZoom(factor) }
            hideIssue()
            issueRetry.setOnClickListener { retryVideo() }
            issueExternal.setOnClickListener { openExternally() }
            // The big centre button is the obvious way to start a clip.
            badge.setOnClickListener {
                val built = player
                if (built == null) return@setOnClickListener
                if (!built.isPlaying) togglePlay()
            }
            // Bind happens for preloaded neighbours too; only the visible page takes
            // the surface, otherwise the picture lands on an offscreen view.
            if (bindingAdapterPosition == index) {
                attach(player)
                // The repeat badge belongs to the clip on screen, not to the page that
                // happened to be built last.
                loopBadge = loopTag
                updateLoopBadge()
            }
            setPlaying(player?.isPlaying == true)
        }

        /** True once this holder has re-pointed the player at its surface after a miss. */
        private var reattached = false

        fun attach(p: androidx.media3.exoplayer.ExoPlayer?) {
            if (p == null) {
                playerView.player = null
                return
            }
            // The zoom belongs to the surface, so whoever takes the surface gets it again.
            videoView = playerView
            applyVideoZoom()
            if (playerView.player !== p) {
                playerView.player = p
                reattached = false
                return
            }
            // Same player, still no picture: the surface may have come into existence after
            // the first frame, and setting the same instance again is a no-op. Detaching
            // and re-attaching it is what makes the decoder draw into the new surface.
            // Once per page - repeated detaches would be the flicker it is meant to fix.
            if (!renderedFirstFrame && !reattached) {
                reattached = true
                playerView.player = null
                playerView.player = p
            }
        }

        /** The surface this page draws into, for the screen-on flag. */
        fun surface(): PlayerView = playerView

        fun showIssue(text: String) {
            issueText.text = text
            issue.visibility = View.VISIBLE
        }

        fun hideIssue() {
            issue.visibility = View.GONE
        }

        fun setPlaying(playing: Boolean) {
            badge.visibility = if (playing) View.GONE else View.VISIBLE
        }

        fun release() {
            playerView.player = null
            gestures.listener = null
            gestures.onPinch = null
            if (videoView === playerView) videoView = null
            if (loopBadge === loopTag) loopBadge = null
        }
    }

    private fun format(millis: Long): String {
        if (millis <= 0) return "0:00"
        val totalSeconds = millis / 1000
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%d:%02d", minutes, seconds)
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        /** Watchdog rounds (3 s each) a clip may spend buffering before it is a stall. */
        private const val BUFFERING_ROUNDS = 6
        /** Picture-check rounds (1.4 s each) a clip may spend not-really-playing yet. */
        private const val FRAME_WAIT_ROUNDS = 40

        private const val KEY_AUTO_ADVANCE = "auto_advance"

        private const val TYPE_PHOTO = 0
        private const val TYPE_VIDEO = 1
        private val PICTURE_EXTENSION =
            Regex("\\.(?:jpe?g|png|webp|gif|avif|bmp|jfif)$", RegexOption.IGNORE_CASE)
    }
}
