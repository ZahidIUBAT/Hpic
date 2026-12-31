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
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    /**
     * Clears the pager's "loading more albums" state if its answer never arrives.
     *
     * Without this the header stayed on "N / M · loading…" and `loadingAlbums` stayed
     * true, so swiping never asked for another page again - the list simply ran out at
     * the last album already loaded.
     */
    private val moreWatchdog = Runnable {
        if (!loadingAlbums) return@Runnable
        loadingAlbums = false
        albumsRetryAt = System.currentTimeMillis() + 8000L
        CrashGuard.note("pager-more-watchdog")
        if (::adapter.isInitialized && ::headerCounter.isInitialized) updateHeader(current)
    }

    /** Guards the append-at-the-end behaviour so a fast swipe cannot ask twice. */
    private var loadingAlbums = false
    private var albumsEnded = false
    /** When a failed "load more" may be tried again. */
    private var albumsRetryAt = 0L

    /** Download progress is drawn on the tiles themselves. */
    private val downloadWatcher = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            // onCreate finishes this screen when the feed is empty, but finish() does not
            // stop the rest of the lifecycle: onStart still runs, and it calls this
            // receiver directly. Touching `adapter` before it exists crashed the app with
            // UninitializedPropertyAccessException on any cold start that had no feed.
            if (!::adapter.isInitialized) return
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
        // Nothing to show: onCreate already asked to finish. Registering the download
        // receiver would only touch an adapter that does not exist.
        if (isFinishing || !::adapter.isInitialized) return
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
        // The "loading more" watchdog ran 25 s after the screen was gone, holding the
        // activity and calling updateHeader on detached views.
        handler.removeCallbacksAndMessages(null)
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
        handler.removeCallbacks(moreWatchdog)
        handler.postDelayed(moreWatchdog, 25000L)
        // Swiping into a wait with no word on screen reads as "stuck"; say what is happening.
        headerCounter.text = String.format(Locale.US, "%d / %d · loading…", current + 1, feed.size)
        val before = feed.size
        Repository.loadMoreFeed { ok, message ->
            handler.removeCallbacks(moreWatchdog)
            loadingAlbums = false
            AlbumBus.feed = Repository.feed.toList()
            val after = AlbumBus.feed.size
            if (after > before) {
                adapter.notifyItemRangeInserted(before, after - before)
                // Keep the albums either side of this one warm, including the new page.
                Repository.prefetchAround(current)
                Repository.warmNextPage()
            } else if (!ok) {
                updateHeader(current)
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
        val counter = String.format(Locale.US, "%d / %d", position + 1, feed.size)
        val offline = Offline.describe(card.url)
        val subtitle = if (offline != null) "$counter · $offline" else counter
        // A swipe should read as one page replacing another, not as text being overwritten.
        if (headerTitle.text != card.title) {
            headerTitle.animate().cancel()
            headerTitle.alpha = 0.25f
            headerTitle.text = card.title
            headerTitle.animate().alpha(1f).setDuration(140L).start()
        }
        headerCounter.text = subtitle
        paintBookmark(card)
    }

    private fun paintBookmark(card: AlbumCard) {
        val saved = Bookmarks.has(card.url)
        btnSave.setImageResource(if (saved) R.drawable.ic_star_on else R.drawable.ic_star)
    }

    private fun toggleBookmark() {
        val card = feed.getOrNull(current) ?: return
        val saved = Bookmarks.toggle(card)
        if (saved == null) {
            // Not a HotPic album address: saying "removed" for this was a lie, and it also
            // deleted the offline copy of an album that was never bookmarked.
            toast("That is not a HotPic album address")
            return
        }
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
            .setNegativeButton("Diagnose") { _, _ -> diagnose(card.url) }
            .show()
    }

    /**
     * The album's own menu.
     *
     * Kept short on purpose: a menu of twelve rows is a menu nobody reads. The two
     * diagnostics ("diagnose" and the media probe) still exist, but they live in the
     * details dialog where a broken album is already being looked at.
     */
    private fun showMenu() {
        val card = feed.getOrNull(current) ?: return
        val holder = adapter.holderAt(current) ?: adapter.holderFor(card.url)
        val actions = ArrayList<Pair<String, () -> Unit>>(8)
        actions.add(
            (if (Bookmarks.has(card.url)) "Remove bookmark" else "Bookmark this album") to { toggleBookmark() }
        )
        actions.add("Download this album…" to { withHolder(holder) { it.startDownload(FILTER_ALL) } })
        actions.add(
            (if (Offline.isSaved(card.url)) "Remove the offline copy" else "Save for offline") to {
                if (Offline.isSaved(card.url)) {
                    Offline.remove(card.url)
                    toast("Offline copy removed")
                    updateHeader(current)
                } else {
                    Offline.enqueue(this, card.url, card.title)
                    toast("Saving this album for offline use…")
                }
            }
        )
        val author = holder?.author() ?: Repository.cached(card.url)?.author
        if (author != null) actions.add("Uploader: ${author.name}" to { showUploader() })
        actions.add("Tags" to { showTags() })
        actions.add("Album details" to { showDetails(card) })
        actions.add("Copy album link" to { copy(card.url) })
        actions.add("Reload album" to { withHolder(holder) { it.reload() } })
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(card.title)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which ->
                actions.getOrNull(which)?.second?.invoke()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /**
     * Runs an action that needs the page itself.
     *
     * These used to be `holder?.…` with no else branch: when the page was not bound (still
     * loading, or recycled during a fast swipe) the menu item was listed and did nothing at
     * all when tapped.
     */
    private fun withHolder(holder: PageHolder?, action: (PageHolder) -> Unit) {
        if (holder == null) {
            toast("This page is still loading")
            return
        }
        action(holder)
    }

    /**
     * Who uploaded this album, and the way to their other albums.
     *
     * The byline is read from the album page as it is fetched (see
     * [AlbumFetcher.authorOf]); a profile is a list page like any other, so it opens in the
     * home grid rather than in a WebView.
     */
    private fun showUploader() {
        val card = feed.getOrNull(current) ?: return
        val holder = adapter.holderAt(current) ?: adapter.holderFor(card.url)
        val author = holder?.author() ?: Repository.cached(card.url)?.author
        if (author == null) {
            toast("This album doesn't name its uploader")
            return
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(author.name)
            .setMessage("Uploaded this album.\n\n" + author.url)
            .setPositiveButton("View profile") { _, _ -> openProfile(author.url) }
            .setNeutralButton("Copy link") { _, _ -> copy(author.url) }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun openProfile(url: String) {
        startActivity(
            Intent(this, HomeActivity::class.java)
                .putExtra(HomeActivity.EXTRA_SECTION, url)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        )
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
            // A holder can be rebound at another position without being recycled first, and
            // the old position -> holder entry then outlived its bind. holderAt() answered
            // for a page that was showing a different album, so the menu's download/reload
            // acted on the wrong one.
            holders.entries.removeAll { it.value === holder && it.key != position }
            holders[position] = holder
            holder.bind(feed[position], position)
        }

        override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
            super.onAttachedToRecyclerView(recyclerView)
        }

        override fun onViewRecycled(holder: PageHolder) {
            super.onViewRecycled(holder)
            // `bindingAdapterPosition` is already NO_POSITION by the time this runs on most
            // RecyclerView versions, so removing by position left every recycled holder in
            // the map - a leaked page, its GridView and its bitmaps for every album swiped
            // past, which is what made a long browsing session heavy. Remove by identity.
            val stale = holders.entries.filter { it.value === holder }.map { it.key }
            for (key in stale) holders.remove(key)
            // A recycled page must stop retrying: its 12 s watchdog used to fire on a page
            // nobody was looking at and re-fetch the album.
            holder.onRecycled()
        }

        fun holderAt(position: Int): PageHolder? = holders[position]

        /** The page showing [url], if that page is still bound and on screen. */
        fun holderFor(url: String): PageHolder? =
            holders.values.firstOrNull { it.boundUrl() == url }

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
        /** Pictures taken from the offline library while the page itself is read. */
        private var seed: List<MediaItem> = emptyList()
        /** True once this page has faded its pictures in; a rebind must not fade again. */
        private var faded = false
        private var filter = FILTER_ALL
        private var requested = false
        private var token = 0
        /** How many times an empty answer has been retried without the user asking. */
        private var autoRetries = 0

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
            // The byline is on the subtitle; tapping it is the "touch to show uploader".
            subtitle.setOnClickListener { showUploader() }
            btnFull.setOnClickListener { startDownload(FILTER_ALL) }
            btnPhotos.setOnClickListener { startDownload(FILTER_PHOTOS) }
            btnVideos.setOnClickListener { startDownload(FILTER_VIDEOS) }
        }

        fun bind(entry: AlbumCard, position: Int) {
            disarmWatchdog()
            val sameAlbum = card?.url == entry.url
            // Read before anything is cleared. The order used to be "empty the grid, then
            // look for the album", so a page that already had its pictures (or had them on
            // the phone) went blank for a frame and then filled in: the blink while swiping
            // into the next album.
            val cached = Repository.cached(entry.url)
            val samePictures = cached != null && cached.items.isNotEmpty()
            card = entry
            requested = false
            autoRetries = 0
            token++
            filter = prefs().getInt(KEY_FILTER, FILTER_ALL)
            // A fade that was interrupted by a rebind would leave the page at half alpha.
            grid.animate().cancel()
            grid.alpha = 1f
            title.text = entry.title
            title.visibility = View.GONE
            subtitle.text = if (entry.count > 0) getString(R.string.count_items, entry.count) else "Album ${position + 1}"
            payload = cached
            if (!sameAlbum) {
                // A page being handed another album cannot keep the old pictures; a page
                // that is already saved for offline use draws its saved copies instead.
                seed = if (samePictures) emptyList() else seedFromOffline(entry.url)
            }
            buildChips(entry.count)
            if (samePictures && cached != null) {
                apply(cached)
                // The pictures were already known, so this page never went through
                // load() — and load() is what starts reading the item pages. An album
                // whose cached copy still held placeholders therefore stayed grey, with
                // no play buttons, until the user pressed reload.
                Repository.ensureResolving(entry.url)
            } else {
                payload = null
                if (seed.isNotEmpty()) {
                    applyFilter()
                    hideState()
                } else if (!sameAlbum) {
                    gridAdapter.data = emptyList()
                }
                showLoading(entry)
                load(entry)
            }
        }

        /**
         * The pictures this phone already has for an album.
         *
         * A bookmarked album keeps every file, and [Thumbs] answers those addresses from
         * disk. Drawing them immediately means the saved album appears in the same frame
         * it is swiped into, instead of spinner-then-fade every time - and the live page
         * then only corrects the list.
         */
        private fun seedFromOffline(url: String): List<MediaItem> {
            val album = Offline.get(url) ?: return emptyList()
            if (album.items.isEmpty()) return emptyList()
            return album.items.mapNotNull { file ->
                val media = file.url.takeIf { it.isNotBlank() } ?: file.page ?: return@mapNotNull null
                MediaItem(
                    url = media,
                    kind = file.kind.ifBlank { KIND_IMAGE },
                    poster = file.poster,
                    page = file.page,
                    title = file.title,
                    provisional = false
                )
            }
        }

        fun reload() {
            val entry = card ?: return
            payload = null
            requested = false
            autoRetries = 0
            grid.animate().cancel()
            grid.alpha = 1f
            token++
            showLoading(entry)
            load(entry)
        }

        /** The background item-page reader changed something for this album. */
        fun onAlbumUpdated(url: String) {
            val entry = card ?: return
            // The repository may name an album with a trailing slash or without it; the
            // raw comparison dropped exactly those updates, leaving the page empty.
            val asked = Offline.canonical(url)
            val mine = Offline.canonical(entry.url)
            val page = payload?.pageUrl?.let { Offline.canonical(it) }
            if (asked != mine && asked != page) return
            val fresh = Repository.cached(entry.url) ?: return
            payload = fresh
            // Repaint on every update. The grid only rebinds cells whose picture *or
            // kind* changed, so this is cheap — and gating it on "the list is not equal"
            // left a tile that had just been resolved from placeholder to video without
            // its play button until something else forced a refresh.
            if (fresh.items.isNotEmpty()) {
                hideState()
                applyFilter()
            }
            updateSubtitle()
        }

        fun setDownloads(states: Map<String, DownloadStore.Entry>) {
            gridAdapter.downloads = states
        }

        private fun showLoading(entry: AlbumCard) {
            if (payload != null || gridAdapter.count > 0) {
                // Pictures are already on screen (the album is known, or its saved copies
                // are): an overlay would only cover them, and clearing the grid here is
                // what made the incoming page flash empty.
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
                    // Ask again by ourselves. "Open the album, then reload it" was the
                    // report, and the reload was doing nothing the first open could not:
                    // a re-read of the page. Doing it here removes the second tap.
                    if (autoRetries < MAX_AUTO_RETRIES) {
                        retryQuietly(entry)
                    } else {
                        statePanel.visibility = View.VISIBLE
                        pageProgress.visibility = View.GONE
                        btnRetry.visibility = View.VISIBLE
                        message.text = getString(R.string.album_failed) + "\nTap the text for details."
                        message.setOnClickListener { diagnose(entry.url) }
                        newChipsEnabled(true)
                    }
                } else {
                    autoRetries = 0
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

        /**
         * Re-reads an album that came back empty, without waiting to be asked.
         *
         * Goes through [Repository.refreshAlbumNow], which ignores both the memory copy and
         * the disk copy — retrying through the same cache that just failed is what made the
         * manual reload look like the fix.
         */
        private fun retryQuietly(entry: AlbumCard) {
            autoRetries++
            // A retry belongs to the bind that scheduled it: if the page moved on, its
            // answer must not be applied over whatever the page shows now.
            val minted = token
            statePanel.visibility = View.VISIBLE
            pageProgress.visibility = View.VISIBLE
            btnRetry.visibility = View.GONE
            message.text = "Reading the album again (${autoRetries + 1})…"
            newChipsEnabled(false)
            CrashGuard.note("album-auto-retry")
            clock.postDelayed({
                if (card?.url != entry.url || minted != token) return@postDelayed
                Thread {
                    val fresh = try {
                        Repository.refreshAlbumNow(entry.url)
                    } catch (error: Throwable) {
                        null
                    }
                    clock.post {
                        if (card?.url != entry.url || minted != token) return@post
                        if (fresh != null && fresh.items.isNotEmpty()) {
                            autoRetries = 0
                            apply(fresh)
                        } else if (autoRetries < MAX_AUTO_RETRIES) {
                            retryQuietly(entry)
                        } else {
                            payload = null
                            requested = false
                            load(entry)
                        }
                    }
                }.start()
            }, 800L)
        }

        private fun disarmWatchdog() {
            watchdog?.let { clock.removeCallbacks(it) }
            watchdog = null
        }

        private fun apply(loaded: AlbumPayload) {
            val wasEmpty = gridAdapter.count == 0
            payload = loaded
            // Whatever brought these items here, the tiles are on screen now: make sure
            // the pages behind any of them that have no file yet are being read.
            Repository.ensureResolving(loaded.pageUrl)
            hideState()
            updateSubtitle()
            applyFilter()
            syncChips()
            if (wasEmpty && gridAdapter.count > 0 && !faded && bindingAdapterPosition == current) {
                // First pictures for the page the user is actually looking at: fade them in
                // from the spinner. Once per page - and never while the page is being
                // swiped in, which is where the fade read as a blink.
                faded = true
                grid.animate().cancel()
                grid.alpha = 0f
                grid.animate().alpha(1f).setDuration(160L).start()
            }
        }

        /** The album this page is bound to, for identity checks against the feed. */
        fun boundUrl(): String? = card?.url

        /** Stops the retry timers of a page that has been recycled. */
        fun onRecycled() {
            disarmWatchdog()
            requested = false
            card = null
            seed = emptyList()
        }

        /** The uploader this page's album names, when the page named one. */
        fun author(): Author? = payload?.author ?: Repository.cached(card?.url)?.author

        private fun updateSubtitle() {
            val entry = card ?: return
            // Saved copies count as files: an album drawn from the phone should not read
            // "Album 2" while its pictures are on screen.
            val total = payload?.items?.size ?: seed.size
            val progress = Repository.loadProgress(entry.url)
            val base = when {
                progress != null && progress.second > 0 ->
                    getString(R.string.resolving_files, progress.first, progress.second)
                total > 0 -> getString(R.string.count_items, total)
                else -> {
                    // NO_POSITION (-1) during a recycle made this read "Album 0".
                    val position = bindingAdapterPosition
                    if (position == RecyclerView.NO_POSITION) "Album" else "Album ${position + 1}"
                }
            }
            val by = author()?.name
            subtitle.text = if (by != null) "$base · by $by" else base
        }

        private fun visiblePayload(): AlbumPayload? = Repository.cached(card?.url) ?: payload

        private fun applyFilter() {
            val items = visibleItems()
            // Resolution only fills in the file behind each tile; the pictures are the
            // same, so the grid must not rebind (that was the flash while scrolling).
            // Rebind only what changed: a full refresh here cancelled every thumbnail
            // request in flight, which is what made scrolling feel unresponsive.
            gridAdapter.update(items)
            val loaded = visiblePayload()
            if (items.isEmpty() && loaded == null && seed.isEmpty()) {
                // Nothing has arrived yet: waiting is not the same as "this filter is empty",
                // and claiming otherwise hid the spinner and made the page look dead.
                statePanel.visibility = View.VISIBLE
                pageProgress.visibility = View.VISIBLE
                message.text = getString(R.string.loading_album)
            } else if (items.isEmpty() && filter != FILTER_ALL && loaded?.items?.isNotEmpty() == true) {
                // The remembered filter has nothing to show on this album (photos on a video
                // album). Show everything instead of a screen that looks broken.
                filter = FILTER_ALL
                prefs().edit().putInt(KEY_FILTER, FILTER_ALL).apply()
                for (index in 0 until chips.childCount) {
                    chips.getChildAt(index).isSelected = index == FILTER_ALL
                }
                applyFilter()
                return
            } else if (items.isEmpty()) {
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

        /**
         * Enables only the filters this album can answer.
         *
         * `newChipsEnabled(true)` after a load turned the Videos chip on for photo albums,
         * where tapping it can only ever produce "nothing matches".
         */
        private fun syncChips() {
            val items = payload?.items.orEmpty()
            for (index in 0 until chips.childCount) {
                chips.getChildAt(index).isEnabled = when (index) {
                    FILTER_PHOTOS -> items.any { !it.isVideo }
                    FILTER_VIDEOS -> items.any { it.isVideo }
                    else -> true
                }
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
            val items = fresh?.items ?: return filterOf(seed)
            return filterOf(items)
        }

        private fun filterOf(items: List<MediaItem>): List<MediaItem> = when (filter) {
            FILTER_PHOTOS -> items.filter { !it.isVideo }
            FILTER_VIDEOS -> items.filter { it.isVideo }
            else -> items
        }

        private fun albumTitle(): String =
            Repository.cached(card?.url)?.title ?: payload?.title ?: card?.title ?: "HotPic album"

        private fun albumUrl(): String =
            Repository.cached(card?.url)?.pageUrl ?: payload?.pageUrl ?: card?.url ?: Trust.HOME_URL

        fun startDownload(mode: Int) {
            // Saved copies count: an album can be saved again from the files already on the
            // phone, without waiting for the page.
            val items = Repository.cached(card?.url)?.items ?: payload?.items ?: seed
            val selected = when (mode) {
                FILTER_PHOTOS -> items.filter { !it.isVideo }
                FILTER_VIDEOS -> items.filter { it.isVideo }
                else -> items
            }
            if (selected.isEmpty()) {
                toast(if (mode == FILTER_VIDEOS) getString(R.string.empty_filter) else "This album is empty")
                return
            }
            // Whatever is not read yet is resolved by the downloader itself, so there is
            // no reason to refuse the tap and ask the user to come back later.
            val ready = selected.count { !it.provisional && Trust.isMediaUrl(it.url) }
            if (ready < selected.size) {
                toast("Saving ${selected.size} files — ${selected.size - ready} still being read")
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
                .setTitle((item.title?.takeIf { it.isNotBlank() }) ?: if (item.isVideo) "Video" else "Photo")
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
        /** Automatic re-reads of an album that answered with nothing. */
        private const val MAX_AUTO_RETRIES = 2
    }
}
