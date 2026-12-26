package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/**
 * One album per page, swipe sideways for the next album.
 *
 * Album data comes from [Repository], which keeps the neighbours warm, so the
 * next page usually paints its grid before the swipe ends.
 */
class AlbumPagerActivity : Activity() {

    private lateinit var pager: RecyclerView
    private lateinit var headerTitle: TextView
    private lateinit var headerCounter: TextView
    private lateinit var btnSave: ImageView
    private lateinit var adapter: PageAdapter
    private lateinit var snap: PagerSnapHelper

    private var current = 0

    /** Guards the append-at-the-end behaviour so a fast swipe cannot ask twice. */
    private var loadingAlbums = false
    private var albumsEnded = false
    /** When a failed "load more" may be tried again. */
    private var albumsRetryAt = 0L

    /** Download progress is drawn on the tiles themselves. */
    private val downloadWatcher = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val states = DownloadStore.snapshot().associateBy { it.id }
            adapter.onDownloadsChanged(states)
        }
    }
    private val albumUpdated: (String) -> Unit = { url -> adapter.onAlbumUpdated(url) }

    private val feed: List<AlbumCard>
        get() = AlbumBus.feed

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("album-screen")
        setContentView(R.layout.activity_album_pager)
        Repository.init(this)
        DownloadStore.attach(this)
        Repository.host(findViewById(R.id.engineHost))
        if (feed.isEmpty()) {
            finish()
            return
        }
        current = AlbumBus.feedIndex.coerceIn(0, feed.size - 1)

        pager = findViewById(R.id.pager)
        headerTitle = findViewById(R.id.headerTitle)
        headerCounter = findViewById(R.id.headerCounter)
        btnSave = findViewById(R.id.btnSave)
        btnSave.setOnClickListener { toggleBookmark() }

        val manager = LinearLayoutManager(this, RecyclerView.HORIZONTAL, false)
        pager.layoutManager = manager
        pager.setHasFixedSize(true)
        pager.itemAnimator = null
        pager.setItemViewCacheSize(3)
        snap = PagerSnapHelper()
        snap.attachToRecyclerView(pager)

        adapter = PageAdapter()
        pager.adapter = adapter
        pager.scrollToPosition(current)
        updateHeader(current)

        pager.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(view: RecyclerView, newState: Int) {
                if (newState != RecyclerView.SCROLL_STATE_IDLE) return
                val snapped = snap.findSnapView(manager) ?: return
                val position = manager.getPosition(snapped)
                if (position == RecyclerView.NO_POSITION) return
                current = position
                updateHeader(position)
                Repository.prefetchAround(position)
                // Swiping is browsing too: near the end of the opened list, ask for the
                // next page of albums so the swipe does not stop at a wall.
                if (position >= feed.size - 4) loadMoreAlbums()
            }
        })

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnMenu).setOnClickListener { showMenu() }

        Repository.prefetchAround(current)
        // Have the page after this list ready before the last swipe.
        Repository.warmNextPage()
        Repository.addAlbumListener(albumUpdated)
    }

    override fun onResume() {
        super.onResume()
        // Rebinding every page here made the whole pager flash after any dialog or
        // download. The visible page only needs its header and download state refreshed.
        if (::adapter.isInitialized) {
            updateHeader(current)
            adapter.onDownloadsChanged(DownloadStore.snapshot().associateBy { it.id })
        }
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(DownloadStore.ACTION_CHANGED)
            addAction(DownloadStore.ACTION_FINISHED)
        }
        // Android 14 requires an explicit export flag on runtime receivers.
        androidx.core.content.ContextCompat.registerReceiver(
            this,
            downloadWatcher,
            filter,
            androidx.core.content.ContextCompat.RECEIVER_NOT_EXPORTED
        )
        downloadWatcher.onReceive(this, null)
    }

    override fun onStop() {
        try {
            unregisterReceiver(downloadWatcher)
        } catch (error: Throwable) {
            // Already unregistered.
        }
        super.onStop()
    }

    override fun onDestroy() {
        Repository.removeAlbumListener(albumUpdated)
        Repository.detach(findViewById(R.id.engineHost))
        super.onDestroy()
    }

    /**
     * Appends the next page of albums to the list the user is swiping through.
     *
     * The screen keeps its own copy of the cards ([AlbumBus.feed]); the repository's
     * feed is the one that grows, so it is copied back and only the new range is
     * announced — the pages already on screen are not rebound.
     */
    private fun loadMoreAlbums() {
        if (loadingAlbums) return
        if (albumsEnded && System.currentTimeMillis() < albumsRetryAt) return
        loadingAlbums = true
        albumsEnded = false
        // Swiping into a wait with no word on screen reads as "stuck"; say what is happening.
        headerCounter.text = String.format(Locale.US, "%d / %d · loading…", current + 1, feed.size)
        val before = feed.size
        Repository.loadMoreFeed { ok, message ->
            loadingAlbums = false
            AlbumBus.feed = Repository.feed.toList()
            val after = AlbumBus.feed.size
            if (after > before) {
                adapter.notifyItemRangeInserted(before, after - before)
                // Keep the albums either side of this one warm, including the new page.
                Repository.prefetchAround(current)
                Repository.warmNextPage()
            } else if (!ok) {
                if (message != null && message.startsWith("No more")) {
                    albumsEnded = true
                    albumsRetryAt = System.currentTimeMillis() + 10 * 60 * 1000L
                } else {
                    // A failure is worth another try in a moment, not for the rest of the day.
                    albumsRetryAt = System.currentTimeMillis() + 30_000L
                    if (message != null) toast(message)
                }
            }
            updateHeader(current)
        }
    }

    private fun updateHeader(position: Int) {
        val card = feed.getOrNull(position) ?: return
        headerTitle.text = card.title
        val counter = String.format(Locale.US, "%d / %d", position + 1, feed.size)
        val offline = Offline.describe(card.url)
        headerCounter.text = if (offline != null) "$counter · $offline" else counter
        paintBookmark(card)
    }

    private fun paintBookmark(card: AlbumCard) {
        val saved = Bookmarks.has(card.url)
        btnSave.setImageResource(if (saved) R.drawable.ic_star_on else R.drawable.ic_star)
    }

    private fun toggleBookmark() {
        val card = feed.getOrNull(current) ?: return
        val saved = Bookmarks.toggle(card)
        paintBookmark(card)
        if (saved) {
            // A favourite that is not with you offline is only half a favourite.
            Offline.enqueue(this, card.url, card.title)
            toast(
                if (Settings.offlineFavourites) "Saved · keeping this album on the phone"
                else "Saved to bookmarks"
            )
        } else {
            if (Offline.isSaved(card.url)) Offline.remove(card.url)
            toast("Removed from bookmarks")
        }
        updateHeader(current)
    }

    /**
     * Reads the album the same way the album screen does and shows what came back.
     * The report is copyable, so a broken album can be reported with facts attached.
     */
    private fun diagnose(url: String) {
        val cached = Repository.cached(url)
        val progress = Repository.loadProgress(url)
        toast("Reading album…")
        Thread {
            val report = try {
                AlbumProbe.report(url, Repository.feedUrl)
            } catch (error: Throwable) {
                "probe failed: ${error.javaClass.simpleName}: ${error.message}"
            }
            val appFacts = buildString {
                append("\n== app side ==\n")
                append("engine ready: ${Repository.isReady}\n")
                append("engine error: ${Repository.initError ?: "none"}\n")
                append("album cached: ${cached?.items?.size ?: 0} items\n")
                append("resolved: ${progress?.let { "${it.first}/${it.second}" } ?: "n/a"}\n")
                append(Repository.describe(url))
                append("last stage: ${CrashGuard.previousStage ?: "n/a"}\n")
            }
            runOnUiThread { showProbe(report + appFacts) }
        }.start()
    }

    private fun showProbe(text: String) {
        if (isFinishing) return
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.album_probe)
            .setMessage(text.trim())
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Copy") { _, _ ->
                val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE)
                    as android.content.ClipboardManager
                clipboard.setPrimaryClip(android.content.ClipData.newPlainText("HotPic", text))
                toast("Copied")
            }
            .show()
    }

    private fun showDetails(card: AlbumCard) {
        val payload = Repository.cached(card.url)
        val items = payload?.items.orEmpty()
        val photos = items.count { !it.isVideo }
        val videos = items.count { it.isVideo }
        val text = buildString {
            append(card.title).append("\n\n")
            append("$photos photo").append(if (photos == 1) "" else "s")
            append(" · $videos video").append(if (videos == 1) "" else "s")
            append(" · ${items.size} file").append(if (items.size == 1) "" else "s").append('\n')
            val details = payload?.details.orEmpty()
            if (details.isNotBlank()) append('\n').append(details).append('\n')
            append('\n').append(card.url)
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.album_details)
            .setMessage(text)
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Copy") { _, _ -> copy(text) }
            .setNegativeButton("Open page") { _, _ -> openBrowser(card.url) }
            .show()
    }

    private fun showMenu() {
        val card = feed.getOrNull(current) ?: return
        val options = arrayOf(
            if (Bookmarks.has(card.url)) "Remove bookmark" else "Bookmark this album",
            "Download this album…",
            "Copy album link",
            "Open album page in browser",
            "Save the cover",
            "Reload album",
            "Album details",
            "Diagnose this album",
            "Why did media fail? (probe)",
            "Tags",
            if (Offline.isSaved(card.url)) "Remove the offline copy" else "Save for offline",
            "Remove offline copy and un-favourite"
        )
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(card.title)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> toggleBookmark()
                    1 -> adapter.holderAt(current)?.startDownload(FILTER_ALL)
                    2 -> copy(card.url)
                    3 -> openBrowser(card.url)
                    4 -> saveCover(card)
                    5 -> {
                        val holder = adapter.holderAt(current)
                        holder?.reload()
                    }
                    6 -> showDetails(card)
                    7 -> diagnose(card.url)
                    8 -> probeMedia()
                    9 -> showTags()
                    10 -> {
                        if (Offline.isSaved(card.url)) {
                            Offline.remove(card.url)
                            toast("Offline copy removed")
                            updateHeader(current)
                        } else {
                            Offline.enqueue(this, card.url, card.title)
                            toast("Saving this album for offline use…")
                        }
                    }
                    11 -> {
                        Offline.remove(card.url)
                        Bookmarks.remove(card.url)
                        paintBookmark(card)
                        updateHeader(current)
                        toast("Offline copy removed and bookmark dropped")
                    }
                }
            }
            .show()
    }

    /** Every tag the app has seen, as a list that opens in the album grid. */
    private fun showTags() {
        val tags = Repository.tags()
        if (tags.isEmpty()) {
            toast("No tags seen yet")
            return
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Tags")
            .setItems(tags.map { it.label }.toTypedArray()) { _, which ->
                val tag = tags.getOrNull(which) ?: return@setItems
                startActivity(
                    Intent(this, HomeActivity::class.java)
                        .putExtra(HomeActivity.EXTRA_SECTION, tag.url)
                        .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                )
            }
            .setNegativeButton("Close", null)
            .show()
    }

    /** Tests the pictures and clips on screen against the network, and prints the answers. */
    private fun probeMedia() {
        val card = feed.getOrNull(current) ?: return
        val holder = adapter.holderAt(current)
        toast("Probing media…")
        MediaProbe.report(card.url, holder?.itemsForProbe().orEmpty()) { report ->
            runOnUiThread {
                AlertDialog.Builder(this, R.style.HotPicDialog)
                    .setTitle("Media probe")
                    .setMessage(report.trim())
                    .setPositiveButton("Close", null)
                    .setNeutralButton("Copy") { _, _ -> copy(report) }
                    .show()
            }
        }
    }

    private fun saveCover(card: AlbumCard) {
        val cover = card.cover ?: run {
            toast("This album has no cover")
            return
        }
        DownloadFlow.start(this, "${card.title} cover", card.url, listOf(MediaItem(url = cover, kind = KIND_IMAGE)))
    }

    private fun copy(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", text))
        toast("Copied")
    }

    private fun openBrowser(url: String) {
        startActivity(Intent(this, BrowserActivity::class.java).putExtra(BrowserActivity.EXTRA_URL, url))
    }

    internal fun openReader(items: List<MediaItem>, index: Int, title: String, pageUrl: String) {
        if (items.isEmpty()) return
        AlbumBus.readerItems = items
        AlbumBus.readerIndex = index.coerceIn(0, items.size - 1)
        AlbumBus.readerTitle = title
        AlbumBus.readerPageUrl = pageUrl
        startActivity(Intent(this, ReaderActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Saves the given files as separate files.
     *
     * The two-style choice belongs to the album download buttons (see
     * [startDownload]); this is the plain path used for a single item, a cover, or a
     * file picked in the reader.
     */
    internal fun download(title: String, pageUrl: String, items: List<MediaItem>) {
        if (items.isEmpty()) {
            toast("Nothing to download here")
            return
        }
        DownloadFlow.start(this, title, pageUrl, items)
    }

    internal fun openItemPage(item: MediaItem, onDone: () -> Unit) {
        val page = item.page
        if (page.isNullOrBlank()) {
            toast("This item has no page link")
            onDone()
            return
        }
        openBrowser(page)
        onDone()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        DownloadFlow.handleResult(this, requestCode, grantResults)
    }

    // ------------------------------------------------------------------ adapter

    private fun createPage(parent: ViewGroup): PageHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album_page, parent, false)
        return PageHolder(view)
    }

    private inner class PageAdapter : RecyclerView.Adapter<PageHolder>() {

        private val holders = HashMap<Int, PageHolder>()

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageHolder = createPage(parent)

        override fun getItemCount(): Int = feed.size

        override fun onBindViewHolder(holder: PageHolder, position: Int) {
            holders[position] = holder
            holder.bind(feed[position], position)
        }

        override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
            super.onAttachedToRecyclerView(recyclerView)
        }

        override fun onViewRecycled(holder: PageHolder) {
            super.onViewRecycled(holder)
            val position = holder.bindingAdapterPosition
            if (position != RecyclerView.NO_POSITION) holders.remove(position)
        }

        fun holderAt(position: Int): PageHolder? = holders[position]

        fun onDownloadsChanged(states: Map<String, DownloadStore.Entry>) {
            for (holder in holders.values) {
                holder.setDownloads(states)
            }
        }

        fun onAlbumUpdated(url: String) {
            for (holder in holders.values) {
                holder.onAlbumUpdated(url)
            }
        }
    }

    private inner class PageHolder(view: View) : RecyclerView.ViewHolder(view) {

        private val title: TextView = view.findViewById(R.id.albumTitle)
        private val subtitle: TextView = view.findViewById(R.id.albumSubtitle)
        private val chips: LinearLayout = view.findViewById(R.id.chips)
        private val grid: GridView = view.findViewById(R.id.grid)
        private val statePanel: LinearLayout = view.findViewById(R.id.pageState)
        private val pageProgress: ProgressBar = view.findViewById(R.id.pageProgress)
        private val message: TextView = view.findViewById(R.id.pageMessage)
        private val btnRetry: Button = view.findViewById(R.id.btnRetryAlbum)
        private val btnFull: Button = view.findViewById(R.id.btnFull)
        private val btnPhotos: Button = view.findViewById(R.id.btnPhotos)
        private val btnVideos: Button = view.findViewById(R.id.btnVideos)

        private var card: AlbumCard? = null
        private var payload: AlbumPayload? = null
        private var filter = FILTER_ALL
        private var requested = false
        private var token = 0

        /** Guards the "nothing arrived" retry so it never fires on a page that is gone. */
        private val clock = android.os.Handler(android.os.Looper.getMainLooper())
        private var watchdog: Runnable? = null

        private val gridAdapter = MediaGridAdapter(
            grid,
            referer = { albumUrl() },
            onClick = { index ->
                val items = visibleItems()
                if (index in items.indices) {
                    openReader(items, index, albumTitle(), albumUrl())
                }
            },
            onLongClick = { index -> showItemMenu(index) }
        )

        init {
            grid.adapter = gridAdapter
            grid.setOnScrollListener(object : android.widget.AbsListView.OnScrollListener {
                override fun onScrollStateChanged(view: android.widget.AbsListView?, scrollState: Int) = Unit
                override fun onScroll(view: android.widget.AbsListView?, firstVisibleItem: Int, visibleItemCount: Int, totalItemCount: Int) = Unit
            })
            btnRetry.setOnClickListener { reload() }
            btnFull.setOnClickListener { startDownload(FILTER_ALL) }
            btnPhotos.setOnClickListener { startDownload(FILTER_PHOTOS) }
            btnVideos.setOnClickListener { startDownload(FILTER_VIDEOS) }
        }

        fun bind(entry: AlbumCard, position: Int) {
            disarmWatchdog()
            val sameAlbum = card?.url == entry.url
            card = entry
            requested = false
            token++
            filter = prefs().getInt(KEY_FILTER, FILTER_ALL)
            if (!sameAlbum) gridAdapter.data = emptyList()
            if (gridAdapter.count > 0) hideState()
            title.text = entry.title
            title.visibility = View.GONE
            subtitle.text = if (entry.count > 0) getString(R.string.count_items, entry.count) else "Album ${position + 1}"
            val cached = Repository.cached(entry.url)
            payload = cached
            buildChips(entry.count)
            if (cached != null && cached.items.isNotEmpty()) {
                apply(cached)
            } else {
                payload = null
                showLoading(entry)
                load(entry)
            }
        }

        fun reload() {
            val entry = card ?: return
            payload = null
            requested = false
            token++
            showLoading(entry)
            load(entry)
        }

        /** The background item-page reader changed something for this album. */
        fun onAlbumUpdated(url: String) {
            val entry = card ?: return
            if (entry.url != url && payload?.pageUrl != url) return
            val fresh = Repository.cached(entry.url) ?: return
            val changed = fresh.items != payload?.items
            payload = fresh
            if (changed && fresh.items.isNotEmpty()) {
                hideState()
                applyFilter()
            }
            updateSubtitle()
        }

        fun setDownloads(states: Map<String, DownloadStore.Entry>) {
            gridAdapter.downloads = states
        }

        private fun showLoading(entry: AlbumCard) {
            if (payload != null) {
                // Thumbnails are already on screen; an overlay would just cover them.
                newChipsEnabled(true)
                return
            }
            gridAdapter.data = emptyList()
            pageProgress.visibility = View.VISIBLE
            statePanel.visibility = View.VISIBLE
            btnRetry.visibility = View.GONE
            message.text = getString(R.string.loading_album)
            newChipsEnabled(false)
        }

        private fun hideState() {
            statePanel.visibility = View.GONE
            pageProgress.visibility = View.GONE
            btnRetry.visibility = View.GONE
        }

        private fun load(entry: AlbumCard) {
            if (requested) return
            requested = true
            val minted = ++token
            armWatchdog(entry, minted)
            Repository.loadAlbum(entry.url) { loaded ->
                // Apply whenever this holder still shows that album. It used to also
                // require the bind token to be unchanged, and the pager rebinds pages
                // whenever the album list grows — so the answer was thrown away and the
                // page sat on "loading" until the user forced a reload.
                if (card?.url != entry.url) return@loadAlbum
                requested = false
                disarmWatchdog()
                if (loaded == null || loaded.items.isEmpty()) {
                    statePanel.visibility = View.VISIBLE
                    pageProgress.visibility = View.GONE
                    btnRetry.visibility = View.VISIBLE
                    message.text = getString(R.string.album_failed) + "\nTap the text for details."
                    message.setOnClickListener { diagnose(entry.url) }
                    newChipsEnabled(true)
                } else {
                    apply(loaded)
                }
            }
        }

        /**
         * Nothing on screen after twelve seconds means the request was lost, not slow.
         * Asking once more is free — the repository de-duplicates it — and it is the
         * difference between "open the album" and "open it, then reload it".
         */
        private fun armWatchdog(entry: AlbumCard, minted: Int) {
            disarmWatchdog()
            val runnable = Runnable {
                if (card?.url != entry.url) return@Runnable
                if (payload != null && payload?.items?.isNotEmpty() == true) return@Runnable
                if (minted != token) return@Runnable
                requested = false
                CrashGuard.note("album-load-retry")
                load(entry)
            }
            watchdog = runnable
            clock.postDelayed(runnable, 12_000L)
        }

        private fun disarmWatchdog() {
            watchdog?.let { clock.removeCallbacks(it) }
            watchdog = null
        }

        private fun apply(loaded: AlbumPayload) {
            payload = loaded
            hideState()
            updateSubtitle()
            applyFilter()
            newChipsEnabled(true)
        }

        private fun updateSubtitle() {
            val entry = card ?: return
            val total = payload?.items?.size ?: 0
            val progress = Repository.loadProgress(entry.url)
            subtitle.text = when {
                progress != null && progress.second > 0 ->
                    getString(R.string.resolving_files, progress.first, progress.second)
                total > 0 -> getString(R.string.count_items, total)
                else -> "Album ${bindingAdapterPosition + 1}"
            }
        }

        private fun applyFilter() {
            val items = visibleItems()
            // Resolution only fills in the file behind each tile; the pictures are the
            // same, so the grid must not rebind (that was the flash while scrolling).
            if (gridAdapter.samePictures(items)) gridAdapter.setDataQuietly(items) else gridAdapter.data = items
            if (items.isEmpty()) {
                statePanel.visibility = View.VISIBLE
                pageProgress.visibility = View.GONE
                message.text = getString(R.string.empty_filter)
            } else {
                hideState()
            }
            btnFull.visibility = View.VISIBLE
            btnPhotos.isEnabled = payload?.items?.any { !it.isVideo } == true
            btnVideos.isEnabled = payload?.items?.any { it.isVideo } == true
        }

        private fun buildChips(declaredCount: Int) {
            chips.removeAllViews()
            val options = listOf(
                FILTER_ALL to getString(R.string.all),
                FILTER_PHOTOS to getString(R.string.photos),
                FILTER_VIDEOS to getString(R.string.videos)
            )
            for ((value, label) in options) {
                val chip = TextView(this@AlbumPagerActivity)
                chip.text = label
                chip.setTextSize(12f)
                chip.gravity = android.view.Gravity.CENTER
                chip.setPadding(dp(14), 0, dp(14), 0)
                chip.setBackgroundResource(R.drawable.bg_chip)
                chip.setTextColor(getColor(R.color.hp_text))
                chip.isSelected = value == filter
                val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, dp(34))
                params.marginEnd = dp(8)
                chip.layoutParams = params
                chip.setOnClickListener {
                    if (filter == value) return@setOnClickListener
                    filter = value
                    prefs().edit().putInt(KEY_FILTER, value).apply()
                    for (index in 0 until chips.childCount) {
                        chips.getChildAt(index).isSelected = index == value
                    }
                    applyFilter()
                }
                chip.isEnabled = when (value) {
                    FILTER_PHOTOS -> declaredCount <= 0 || payload == null || payload?.items?.any { !it.isVideo } == true
                    FILTER_VIDEOS -> payload == null || payload?.items?.any { it.isVideo } == true
                    else -> true
                }
                chips.addView(chip)
            }
        }

        private fun newChipsEnabled(enabled: Boolean) {
            for (index in 0 until chips.childCount) {
                chips.getChildAt(index).isEnabled = enabled
            }
        }

        /** What this page would show now; the media probe needs the same list. */
        fun itemsForProbe(): List<MediaItem> = visibleItems()

        private fun visibleItems(): List<MediaItem> {
            val fresh = Repository.cached(card?.url) ?: payload
            val items = fresh?.items ?: return emptyList()
            return when (filter) {
                FILTER_PHOTOS -> items.filter { !it.isVideo }
                FILTER_VIDEOS -> items.filter { it.isVideo }
                else -> items
            }
        }

        private fun albumTitle(): String =
            Repository.cached(card?.url)?.title ?: payload?.title ?: card?.title ?: "HotPic album"

        private fun albumUrl(): String =
            Repository.cached(card?.url)?.pageUrl ?: payload?.pageUrl ?: card?.url ?: Trust.HOME_URL

        fun startDownload(mode: Int) {
            val items = Repository.cached(card?.url)?.items ?: payload?.items ?: emptyList()
            val selected = when (mode) {
                FILTER_PHOTOS -> items.filter { !it.isVideo }
                FILTER_VIDEOS -> items.filter { it.isVideo }
                else -> items
            }
            if (selected.isEmpty()) {
                toast(if (mode == FILTER_VIDEOS) getString(R.string.empty_filter) else "This album is empty")
                return
            }
            val ready = selected.count { !it.provisional && Trust.isMediaUrl(it.url) }
            if (ready == 0) {
                toast("This album is still being read — try again in a moment")
                return
            }
            if (ready < selected.size) {
                toast("$ready of ${selected.size} files are ready; the rest are still being read")
            }
            val label = when (mode) {
                FILTER_PHOTOS -> "photos"
                FILTER_VIDEOS -> "videos"
                else -> "files"
            }
            val title = albumTitle()
            val pageUrl = albumUrl()
            // One question, two honest answers. The old build asked "start?" here and
            // then asked again, which looked like the ZIP option did not exist.
            AlertDialog.Builder(this@AlbumPagerActivity, R.style.HotPicDialog)
                .setTitle("Download ${selected.size} $label")
                .setItems(
                    arrayOf(
                        "Separate files — one per ${if (mode == FILTER_VIDEOS) "video" else "$label"}",
                        "One ZIP — ${title.take(40)}.zip"
                    )
                ) { _, which ->
                    if (which == 1) {
                        DownloadFlow.start(this@AlbumPagerActivity, title, pageUrl, selected, zip = true)
                    } else {
                        DownloadFlow.start(this@AlbumPagerActivity, title, pageUrl, selected)
                    }
                }
                .setNegativeButton(R.string.close, null)
                .show()
        }

        private fun showItemMenu(index: Int) {
            val items = visibleItems()
            val item = items.getOrNull(index) ?: return
            val options = arrayOf(
                if (item.isVideo) "Play video" else "View photo",
                "Save this file",
                "Copy link",
                "Open item page"
            )
            AlertDialog.Builder(this@AlbumPagerActivity, R.style.HotPicDialog)
                .setTitle(item.title ?: if (item.isVideo) "Video" else "Photo")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> openReader(items, index, albumTitle(), albumUrl())
                        1 -> download("${albumTitle()} – file", albumUrl(), listOf(item))
                        2 -> copy(item.url)
                        3 -> openItemPage(item) { }
                    }
                }
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        private fun toast(message: String) {
            android.widget.Toast.makeText(this@AlbumPagerActivity, message, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun prefs() = getSharedPreferences("hotpic", MODE_PRIVATE)

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_PHOTOS = 1
        private const val FILTER_VIDEOS = 2
        private const val KEY_FILTER = "album_filter"
    }
}
