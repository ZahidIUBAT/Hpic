package cc.hotpic.browser

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.FragmentActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

/**
 * The app's front door: a native grid of album covers.
 *
 * Nothing here is a web page — the hidden [SiteEngine] does the reading and
 * this screen only draws what it returns.
 */
class HomeActivity : FragmentActivity() {

    private lateinit var feedView: RecyclerView
    private lateinit var adapter: AlbumCardAdapter
    private lateinit var refresh: SwipeRefreshLayout
    private lateinit var status: LinearLayout
    private lateinit var statusText: TextView
    private lateinit var statusSpinner: ProgressBar
    private lateinit var btnRetry: Button
    private lateinit var blockChip: TextView
    private lateinit var navRow: LinearLayout
    private lateinit var navScroll: View
    private lateinit var pagingStatus: TextView

    /** The nav generation last drawn, so a redraw only happens when it would differ. */
    private var navVersion = -1
    /** Whether the row was last drawn with the bookmarks-only chips on it. */
    private var bookmarksDrawn: Boolean? = null

    /** True while a section switch is waiting for its answer; the dim runs only then. */
    private var sectionLoading = false

    /**
     * The dim that used to be unconditional.
     *
     * Fading the grid to 45% the instant a chip is tapped cost 120 ms of fade in and 160 ms
     * out on *every* switch — including the ones answered from memory in the same frame.
     * That is the "switching tabs is laggy" the user reported: nothing was slow except the
     * animation. It now runs only if the answer has not arrived in [DIM_DELAY_MS].
     */
    private val dimSection = Runnable {
        if (sectionLoading && adapter.itemCount > 0 && ::feedView.isInitialized) {
            feedView.animate().cancel()
            feedView.animate().alpha(0.6f).setDuration(110L).start()
        }
    }

    private var loadingMore = false
    private var loadingFeed = false
    /** An update waiting for the "install from this app" permission. */
    private var pendingRelease: Updater.Release? = null
    private var updateDialog: AlertDialog? = null
    /** Which section the feed is showing, so its chip can stay lit. */
    private var activeSection: String? = null
    private var lockAsking = false
    /** True once the current grid has no further pages; reset whenever it changes. */
    private var listEnded = false
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())

    /** How long a switch may take before the grid is dimmed to say so. */
    private val DIM_DELAY_MS = 90L

    /**
     * Clears a "loading" flag that never came back.
     *
     * Every one of these flags is the lock on the next page: when a callback is lost (a
     * dropped engine job, a resolver thread that died, an activity that lost the answer to
     * a rotation) the grid stops growing and nothing on screen says why. The site's forward
     * control costs about eight seconds a click (the phone's report), and a pager that has
     * to click twice to be sure needs more than one click's worth of time — so the limit is
     * long enough for two rounds, and still short enough that the next scroll works.
     */
    private val pagingWatchdog = Runnable {
        if (loadingMore || loadingFeed) {
            loadingMore = false
            loadingFeed = false
            CrashGuard.note("paging-watchdog")
            toast("That page didn't arrive — scroll again to retry")
        }
    }

    private fun armPagingWatchdog() {
        handler.removeCallbacks(pagingWatchdog)
        handler.postDelayed(pagingWatchdog, 45000L)
    }

    private fun disarmPagingWatchdog() {
        handler.removeCallbacks(pagingWatchdog)
    }
    private lateinit var feedTitleView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("home-create")
        // The report lives in its own activity: the home view may have failed to
        // inflate, and this activity must never call setContentView twice.
        if (CrashGuard.takeUnseenReport(this) != null) {
            openCrashScreen()
            return
        }
        try {
            startUi()
        } catch (error: Throwable) {
            CrashGuard.report(this, error)
            openCrashScreen()
        }
    }

    private fun openCrashScreen() {
        try {
            startActivity(Intent(this, CrashActivity::class.java))
        } catch (ignored: Throwable) {
            // Nothing else to try; at least the report is on disk.
        }
        finish()
    }

    private fun startUi() {
        CrashGuard.note("home-layout")
        setContentView(R.layout.activity_home)
        CrashGuard.note("engine-init")
        Repository.init(this)
        DownloadStore.attach(this)

        feedView = findViewById(R.id.feed)
        refresh = findViewById(R.id.refresh)
        status = findViewById(R.id.status)
        statusText = findViewById(R.id.statusText)
        statusSpinner = findViewById(R.id.statusSpinner)
        btnRetry = findViewById(R.id.btnRetry)
        blockChip = findViewById(R.id.blockChip)
        // The chip is the shield: tapping it says what was blocked.
        blockChip.setOnClickListener { showShield() }
        navRow = findViewById(R.id.navRow)
        navScroll = findViewById(R.id.navScroll)
        feedTitleView = findViewById(R.id.feedTitle)
        pagingStatus = findViewById(R.id.pagingStatus)

        adapter = AlbumCardAdapter(referer = { Repository.feedUrl }) { index -> openAlbum(index) }
        feedView.layoutManager = GridLayoutManager(this, 2)
        feedView.adapter = adapter
        feedView.setHasFixedSize(false)

        refresh.setColorSchemeColors(getColor(R.color.hp_accent))
        refresh.setProgressBackgroundColorSchemeColor(getColor(R.color.hp_surface))
        refresh.setOnRefreshListener { loadFeed(refresh = true) }

        feedView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(view: RecyclerView, dx: Int, dy: Int) {
                if (dy <= 0) return
                val manager = view.layoutManager as? GridLayoutManager ?: return
                if (manager.findLastVisibleItemPosition() >= adapter.itemCount - 5) loadMore()
            }
        })

        btnRetry.setOnClickListener { loadFeed(refresh = true) }
        findViewById<ImageView>(R.id.btnSearch).setOnClickListener { openSearch() }
        findViewById<ImageView>(R.id.btnBookmarks).apply {
            setOnClickListener { showBookmarks() }
            setOnLongClickListener {
                showBookmarks()
                true
            }
        }
        findViewById<ImageView>(R.id.btnDownloads).setOnClickListener {
            startActivity(Intent(this, DownloadsActivity::class.java))
        }
        findViewById<ImageView>(R.id.btnMenu).setOnClickListener { showMenu() }

        // With the lock on, the window starts covered: the prompt is drawn over a black
        // screen, not over the albums the user has not unlocked the app to see.
        if (Settings.appLock) showLockCover()

        Repository.host(findViewById(R.id.engineHost))

        if (!Repository.isReady) {
            showStatus(
                "The web engine couldn't start on this device.\n${Repository.initError ?: ""}".trim(),
                retry = true
            )
            btnRetry.text = "Open site view"
            btnRetry.setOnClickListener {
                startActivity(Intent(this, BrowserActivity::class.java))
            }
            return
        }
        handleIntent(intent)
        if (Repository.feed.isNotEmpty()) {
            // Painted from the feed on disk; refresh quietly underneath it.
            adapter.submit(Repository.feed)
            hideStatus()
            buildNav()
            loadFeed(refresh = true)
        } else {
            showStatus(getString(R.string.loading_feed), retry = false)
            loadFeed(refresh = true)
        }
        CrashGuard.note("ready")
        // Favourites that were still being saved when the app was last killed are picked up
        // here, where the app is unambiguously in the foreground.
        Offline.resume(this)
        openRequestedSection(intent)
        autoCheckUpdates()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (!::feedView.isInitialized) return
        openRequestedSection(intent)
        handleIntent(intent)
    }

    /**
     * Opens a list another screen asked for — a tag picked in the album screen, say.
     *
     * Handled on create *and* on a new intent, because the home grid is usually already
     * underneath the screen that asked for the tag.
     */
    private fun openRequestedSection(asked: Intent?) {
        val from = asked ?: return
        val url = from.getStringExtra(EXTRA_SECTION)?.takeIf { Trust.isSiteUrl(it) } ?: return
        if (!::navRow.isInitialized) return
        from.removeExtra(EXTRA_SECTION)
        // Never act on a link while the app is still locked: the screen behind the prompt
        // would be a list the user has not unlocked the app to see.
        if (AppLock.needsUnlock()) {
            pendingSection = url
            return
        }
        val label = url.substringAfter("hotpic.cc").trim('/').ifBlank { "Results" }
        openNav(label, url)
    }

    /** Links held back until the lock is answered. */
    private var pendingLink: String? = null
    private var pendingSection: String? = null

    private fun consumePendingTargets() {
        if (AppLock.needsUnlock()) return
        val section = pendingSection
        val link = pendingLink
        pendingSection = null
        pendingLink = null
        if (section != null) {
            openNav(section.substringAfter("hotpic.cc").trim('/').ifBlank { "Results" }, section)
        }
        if (link != null) openAlbum(link)
    }

    /** A hotpic.cc/album/... link opens that album straight away — unless it is locked. */
    private fun handleIntent(intent: Intent?) {
        val link = intent?.data?.toString() ?: return
        if (!Trust.isSiteUrl(link)) return
        if (AppLock.needsUnlock()) {
            pendingLink = link
            return
        }
        openAlbum(link)
    }

    private fun openAlbum(link: String) {
        val card = AlbumCard(url = link, title = "HotPic album", cover = null, count = 0)
        AlbumBus.feed = listOf(card)
        AlbumBus.feedIndex = 0
        startActivity(Intent(this, AlbumPagerActivity::class.java))
    }

    override fun onResume() {
        super.onResume()
        askForUnlock()
        // No prompt owed (lock off, or already unlocked): the cover comes off.
        if (!AppLock.needsUnlock()) hideLockCover()
        // The lock may have been switched off while a link was held back.
        consumePendingTargets()
        val pending = pendingRelease
        if (pending != null && Updater.canInstall(this)) {
            pendingRelease = null
            startUpdate(pending)
        }
        if (!::feedView.isInitialized) return
        Repository.host(findViewById(R.id.engineHost))
        updateBlockChip()
        if (Repository.feed.isNotEmpty() && adapter.itemCount == 0) {
            adapter.submit(Repository.feed)
            hideStatus()
        }
        // Favourites saved in the background are picked up here too, not only on the first
        // create: a star pressed on another screen, or a run the phone interrupted, must
        // not wait for the next cold start. Offline.resume throttles itself.
        if (Repository.isReady) Offline.resume(this)
    }

    override fun onDestroy() {
        // A watchdog that fires after the window is gone posts a toast from a destroyed
        // activity: the flag it clears is read by a grid that no longer exists, and the
        // toast can land on whatever is in front.
        disarmPagingWatchdog()
        // A delayed dim that fires after the window is gone fades a grid that belongs to
        // nothing, and (worse) leaves the flag set for the next instance.
        handler.removeCallbacks(dimSection)
        sectionLoading = false
        super.onDestroy()
        try {
            updateDialog?.dismiss()
        } catch (ignored: Throwable) {
            // Already gone.
        }
        updateDialog = null
        if (::refresh.isInitialized) refresh.isRefreshing = false
        Repository.detach(findViewById(R.id.engineHost))
    }

    // ------------------------------------------------------------------ feed

    private fun loadFeed(refresh: Boolean) {
        if (loadingFeed) return
        loadingFeed = true
        if (refresh) pagingNote("")
        armPagingWatchdog()
        if (refresh) {
            if (adapter.itemCount == 0) showStatus(getString(R.string.loading_feed), retry = false)
        } else {
            loadingMore = true
        }
        Repository.loadFeed(refresh) { ok, message ->
            disarmPagingWatchdog()
            loadingFeed = false
            loadingMore = false
            this.refresh.isRefreshing = false
            val wasEmpty = adapter.itemCount == 0
            adapter.submit(Repository.feed)
            listEnded = false
            if (wasEmpty && Repository.feed.isNotEmpty()) fadeFeedIn()
            maybeLoadMore()
            if (ok && Repository.feed.isNotEmpty()) {
                activeSection = null
                hideStatus()
                buildNav()
                updateBlockChip()
                pagingNoteForPage()
            } else if (Repository.feed.isEmpty()) {
                showStatus(message ?: "Couldn't load albums.", retry = true)
            } else if (message != null) {
                toast(message)
            }
        }
    }

    private fun loadMore() {
        if (loadingMore || loadingFeed || listEnded) return
        loadingMore = true
        armPagingWatchdog()
        if (!showingBookmarks) {
            pagingNote(getString(R.string.paging_loading_more, Repository.pageOf(activeSection)))
        }
        val done: (Boolean, String?) -> Unit = { ok, message ->
            disarmPagingWatchdog()
            loadingMore = false
            if (ok) {
                adapter.submit(Repository.feed)
                pagingNoteForPage()
                maybeLoadMore()
            } else if (message != null && message.startsWith("No more")) {
                // Once a list has nothing more, stop asking on every scroll. The footer
                // says so once and stays: the toast repeated on every attempt and was the
                // thing users read as "pagination is broken".
                listEnded = true
                CrashGuard.note("list-ended")
                if (!showingBookmarks) pagingNote(getString(R.string.paging_end, Repository.feed.size))
            } else if (message != null) {
                // A page that failed for a reason other than the end of the list keeps
                // the list open: the next scroll tries again.
                toast(message)
                pagingNoteForPage()
            }
        }
        // The grid on screen decides what "more" means: a section pages itself, the
        // home list pages the site's front pages.
        val section = activeSection
        if (section != null) {
            Repository.loadMoreSection(section, done)
        } else {
            Repository.loadMoreFeed(done)
        }
    }

    /**
     * Pages a list that cannot be scrolled.
     *
     * A category with eight albums on a tall screen has no scroll gesture and therefore no
     * way to reach page two: the "bottom of the list" is already on screen. Asking for the
     * next page right away is what makes paging work *everywhere*, not only on lists long
     * enough to reach their own end.
     */
    private fun maybeLoadMore() {
        if (loadingMore || loadingFeed || listEnded || showingBookmarks) return
        if (Repository.source != Repository.Source.HOME && Repository.source != Repository.Source.SECTION) return
        if (adapter.itemCount == 0) return
        if (!::feedView.isInitialized) return
        feedView.post {
            if (adapter.itemCount == 0 || listEnded || loadingMore || loadingFeed) return@post
            if (!feedView.canScrollVertically(1) && !feedView.canScrollVertically(-1)) loadMore()
        }
    }

    private fun buildNav() {
        val links = Repository.nav.filterKeys { key ->
            val lower = key.lowercase()
            lower != "home" && lower != "hotpic"
        }
        // Rebuilt only when the row would look different. A refresh that changed nothing
        // still removed and re-added every chip, which reset the row's scroll position and
        // cost a layout pass per load — small, but it happens on every tab tap.
        if (navVersion == Repository.navVersion && bookmarksDrawn == showingBookmarks) {
            updateFeedTitle()
            return
        }
        navVersion = Repository.navVersion
        bookmarksDrawn = showingBookmarks
        navRow.removeAllViews()
        navScroll.visibility = View.VISIBLE
        val browseChip = TextView(this)
        browseChip.text = "Browse"
        browseChip.setBackgroundResource(R.drawable.bg_chip)
        val browseParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(34)
        )
        browseParams.marginEnd = dp(8)
        browseChip.layoutParams = browseParams
        browseChip.setTextColor(getColor(R.color.hp_text))
        browseChip.setTextSize(12f)
        browseChip.gravity = android.view.Gravity.CENTER
        browseChip.setPadding(dp(14), 0, dp(14), 0)
        browseChip.setOnClickListener { showCategories() }
        navRow.addView(browseChip)

        // The favourites view gets its own one-tap update: re-read every bookmarked album
        // and bring the offline copies in step with it.
        if (showingBookmarks) {
            val syncChip = TextView(this)
            syncChip.text = "Sync all"
            syncChip.setBackgroundResource(R.drawable.bg_chip)
            syncChip.layoutParams = browseParams
            syncChip.setTextColor(getColor(R.color.hp_accent))
            syncChip.setTextSize(12f)
            syncChip.gravity = android.view.Gravity.CENTER
            syncChip.setPadding(dp(14), 0, dp(14), 0)
            syncChip.setOnClickListener { syncFavourites() }
            navRow.addView(syncChip)

            val exportChip = TextView(this)
            exportChip.text = "Export"
            exportChip.setBackgroundResource(R.drawable.bg_chip)
            exportChip.layoutParams = browseParams
            exportChip.setTextColor(getColor(R.color.hp_text))
            exportChip.setTextSize(12f)
            exportChip.gravity = android.view.Gravity.CENTER
            exportChip.setPadding(dp(14), 0, dp(14), 0)
            exportChip.setOnClickListener { exportFavourites() }
            navRow.addView(exportChip)
        }

        // Tags are half of how this site is organised, and the home page only prints a few
        // of them: this opens every tag the app has seen, including the ones learned from
        // album pages.
        val tagsChip = TextView(this)
        tagsChip.text = "Tags"
        tagsChip.setBackgroundResource(R.drawable.bg_chip)
        tagsChip.layoutParams = browseParams
        tagsChip.setTextColor(getColor(R.color.hp_text))
        tagsChip.setTextSize(12f)
        tagsChip.gravity = android.view.Gravity.CENTER
        tagsChip.setPadding(dp(14), 0, dp(14), 0)
        tagsChip.setOnClickListener { showTags() }
        navRow.addView(tagsChip)

        val shown = HashSet(links.values)
        for ((label, url) in CATEGORIES) {
            if (!shown.add(url)) continue
            if (Repository.isDeadSection(url)) continue
            navRow.addView(chip(label, url))
        }
        for ((label, url) in links) {
            if (Repository.isDeadSection(url)) continue
            val text = label.replaceFirstChar { it.uppercase() }
            navRow.addView(chip(text, url))
        }
        // A section the site exposed as a tag gets its own chip too.
        for (tag in Repository.tags().take(3)) {
            val known = navRow.childCount
            var duplicate = false
            for (index in 0 until known) {
                val existing = navRow.getChildAt(index) as? TextView
                if (existing != null && existing.tag == tag.url) duplicate = true
            }
            if (duplicate) continue
            val view = chip(tag.label, tag.url)
            view.tag = tag.url
            navRow.addView(view)
        }
        updateFeedTitle()
    }

    /** The category shortcuts that are always worth having, whatever the site ships. */
    private val CATEGORIES = listOf(
        "Videos" to "https://hotpic.cc/videos/",
        "Gallery" to "https://hotpic.cc/t/gallery",
        "Pictures" to "https://hotpic.cc/t/images",
        "Photos" to "https://hotpic.cc/t/photos",
        "Picks" to "https://hotpic.cc/t/hotpic"
    )

    private fun chip(label: String, url: String): TextView {
        val view = TextView(this)
        view.text = label
        view.setBackgroundResource(if (url == activeSection) R.drawable.bg_pill_primary else R.drawable.bg_chip)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            dp(34)
        )
        params.marginEnd = dp(8)
        view.layoutParams = params
        view.setTextColor(getColor(if (url == activeSection) R.color.hp_white else R.color.hp_text))
        view.setTextSize(12f)
        view.gravity = android.view.Gravity.CENTER
        view.setPadding(dp(14), 0, dp(14), 0)
        view.tag = url
        view.setOnClickListener { openNav(label, url) }
        return view
    }

    /**
     * One tap: re-read every favourite and update what is kept offline for it.
     *
     * The work is done off the main thread ([FavouriteSync]); this only shows where it has
     * got to and what it changed. The dialog can be dismissed while the sync continues.
     */
    private fun syncFavourites() {
        val cards = Bookmarks.all()
        if (cards.isEmpty()) {
            toast("No bookmarks yet — tap the star on an album first")
            return
        }
        if (FavouriteSync.isRunning()) {
            toast("A sync is already running")
            return
        }
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val status = TextView(this).apply {
            text = "Reading bookmarks…"
            setTextColor(getColor(R.color.hp_text))
            setTextSize(14f)
            setPadding(dp(20), dp(10), dp(20), dp(4))
        }
        val counts = TextView(this).apply {
            text = "0 of ${cards.size} albums"
            setTextColor(getColor(R.color.hp_text_dim))
            setTextSize(12f)
            setPadding(dp(20), 0, dp(20), dp(4))
        }
        val filesLine = TextView(this).apply {
            text = "0 files checked"
            setTextColor(getColor(R.color.hp_text_dim))
            setTextSize(12f)
            setPadding(dp(20), 0, dp(20), dp(14))
        }
        // A determinate bar: the albums are known up front, so the run has a real length.
        val bar = ProgressBar(
            this,
            null,
            android.R.attr.progressBarStyleHorizontal
        ).apply {
            max = 100
            progress = 0
            isIndeterminate = false
            progressTintList = android.content.res.ColorStateList.valueOf(getColor(R.color.hp_accent))
            progressBackgroundTintList =
                android.content.res.ColorStateList.valueOf(getColor(R.color.hp_surface_high))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(6)
            )
            setPadding(dp(20), dp(6), dp(20), 0)
        }
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            addView(bar)
            addView(status)
            addView(counts)
            addView(filesLine)
        }
        val dialog = AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Syncing favourites")
            .setView(box)
            .setNegativeButton("Hide", null)
            .setCancelable(true)
            .create()
        dialog.show()

        val started = FavouriteSync.start(
            this,
            onProgress = { step ->
                if (isFinishing || isDestroyed) return@start
                val percent = if (step.albums > 0) (step.album * 100 / step.albums) else 0
                bar.progress = percent.coerceIn(0, 100)
                counts.text = "${step.album} of ${step.albums} albums"
                filesLine.text = buildString {
                    append(step.filesChecked).append(" files checked")
                    if (step.badFiles > 0) {
                        append(" · ").append(step.badFiles).append(" missing or damaged")
                    }
                }
                status.text = when {
                    step.album >= step.albums -> "Finishing…"
                    step.checking -> "Checking files: ${step.title}"
                    else -> "Reading: ${step.title}"
                }
            },
            onDone = { result ->
                try {
                    dialog.dismiss()
                } catch (ignored: Throwable) {
                    // Already gone.
                }
                if (isFinishing || isDestroyed) return@start
                val summary = StringBuilder()
                summary.append(result.albums).append(" favourite")
                    .append(if (result.albums == 1) "" else "s").append(" checked")
                if (result.changed > 0) summary.append("\n").append(result.changed)
                    .append(" changed")
                if (result.files > 0) {
                    summary.append("\n").append(result.files).append(" file")
                        .append(if (result.files == 1) "" else "s").append(" checked")
                }
                if (result.badFiles > 0) {
                    summary.append("\n").append(result.badFiles).append(" file")
                        .append(if (result.badFiles == 1) "" else "s").append(" to fetch again")
                    val parts = ArrayList<String>(2)
                    if (result.missingFiles > 0) parts.add("${result.missingFiles} not on the phone")
                    if (result.damagedFiles > 0) parts.add("${result.damagedFiles} unusable")
                    if (parts.isNotEmpty()) summary.append(" (").append(parts.joinToString(", ")).append(")")
                }
                if (result.queued > 0) summary.append("\n").append(result.queued)
                    .append(" offline cop").append(if (result.queued == 1) "y" else "ies")
                    .append(" updating")
                if (result.badFiles > 0 && result.queued == 0) {
                    summary.append("\n\nOffline favourites are off, so nothing is being ")
                        .append("downloaded. Turn them on in Settings to keep these albums.")
                }
                if (result.failed.isNotEmpty()) {
                    summary.append("\n").append(result.failed.size).append(" could not be read:")
                    for (name in result.failed.take(4)) summary.append("\n· ").append(name)
                }
                AlertDialog.Builder(this, R.style.HotPicDialog)
                    .setTitle("Favourites synced")
                    .setMessage(summary.toString())
                    .setPositiveButton(R.string.close, null)
                    .show()
                // The grid on screen may be the bookmarks themselves: redraw them.
                if (showingBookmarks) showBookmarks()
            }
        )
        if (!started) {
            try {
                dialog.dismiss()
            } catch (ignored: Throwable) {
                // Already gone.
            }
        }
    }

    /** Sync, export and import, behind one row instead of three. */
    private fun showFavouriteActions() {
        val count = Bookmarks.all().size
        val options = arrayOf(
            "Sync all${if (count > 0) " ($count album${if (count == 1) "" else "s"})" else ""}",
            "Export…",
            "Import from a file…"
        )
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Favourites")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> syncFavourites()
                    1 -> exportFavourites()
                    2 -> importFavourites()
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /**
     * Everything a list of favourites is good for, in one dialog.
     *
     * Copying and sharing need no permission at all; the file is written into the app's
     * cache and handed over through the FileProvider the clips already use, so this works
     * the same on Android 8 and Android 15.
     */
    private fun exportFavourites() {
        val cards = Bookmarks.all()
        if (cards.isEmpty()) {
            toast("No bookmarks yet — tap the star on an album first")
            return
        }
        val options = arrayOf(
            "Copy the ${cards.size} links",
            "Share as text",
            "Save as a .json file",
            "Save as a .txt list",
            "Import from a file…"
        )
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Favourites")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val clipboard = getSystemService(android.content.ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(
                            android.content.ClipData.newPlainText("HotPic favourites", Favourites.links(cards))
                        )
                        toast("${cards.size} links copied")
                    }
                    1 -> shareFavourites(Favourites.text(cards), "text/plain", "favourites.txt")
                    2 -> {
                        val file = Favourites.writeJson(this, cards)
                        if (file == null) toast("Could not write the file") else {
                            shareFavouritesFile(file, "application/json")
                        }
                    }
                    3 -> {
                        val file = Favourites.writeLinks(this, cards)
                        if (file == null) toast("Could not write the file") else {
                            shareFavouritesFile(file, "text/plain")
                        }
                    }
                    4 -> importFavourites()
                }
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun shareFavourites(body: String, type: String, name: String) {
        try {
            val send = Intent(Intent.ACTION_SEND)
                .setType(type)
                .putExtra(Intent.EXTRA_SUBJECT, "HotPic Browser favourites")
                .putExtra(Intent.EXTRA_TEXT, body)
            startActivity(Intent.createChooser(send, "Share favourites ($name)"))
        } catch (error: Throwable) {
            toast("No app could take the list")
        }
    }

    private fun shareFavouritesFile(file: java.io.File, type: String) {
        try {
            val uri = Provided.uri(this, file)
            val send = Intent(Intent.ACTION_SEND)
                .setType(type)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            startActivity(Intent.createChooser(send, "Save or send ${file.name}"))
        } catch (error: Throwable) {
            toast("Could not hand the file over")
        }
    }

    private fun importFavourites() {
        try {
            val pick = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "*/*"
            }
            startActivityForResult(pick, REQUEST_IMPORT)
        } catch (error: Throwable) {
            toast("No file picker on this phone")
        }
    }

    private fun readImportedFavourites(uri: android.net.Uri) {
        val worker = java.util.concurrent.Executors.newSingleThreadExecutor()
        worker.execute {
            val text = try {
                contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            } catch (error: Throwable) {
                null
            }
            val cards = try {
                Favourites.parse(text.orEmpty())
            } catch (error: Throwable) {
                emptyList()
            }
            runOnUiThread {
                worker.shutdown()
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (cards.isEmpty()) {
                    toast("No album links found in that file")
                    return@runOnUiThread
                }
                val added = Bookmarks.addAll(cards)
                showBookmarks()
                toast(
                    if (added > 0) "Added $added favourite${if (added == 1) "" else "s"}"
                    else "Those albums are already saved"
                )
            }
        }
    }

    /** Every tag the app knows, newest pages included, as one list. */
    private fun showTags() {
        val tags = Repository.tags()
        if (tags.isEmpty()) {
            toast("No tags seen yet — open an album first")
            return
        }
        val labels = tags.map { it.label }.toTypedArray()
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Tags")
            .setItems(labels) { _, which ->
                val tag = tags.getOrNull(which) ?: return@setItems
                openNav(tag.label, tag.url)
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    /** A short fade the first time a grid has something to show. */
    private fun fadeFeedIn() {
        if (!::feedView.isInitialized) return
        feedView.animate().cancel()
        feedView.alpha = 0.2f
        feedView.animate().alpha(1f).setDuration(220L).start()
    }

    /** Names the section above the grid instead of leaving the feed anonymous. */
    private fun updateFeedTitle() {
        val title = Repository.feedTitle
        feedTitleView.text = title
        feedTitleView.visibility = if (title.isBlank()) View.GONE else View.VISIBLE
    }

    private fun openNav(label: String, url: String) {
        showingBookmarks = false
        // Measured so the next report says whether the tap was slow, instead of leaving it
        // to a feeling: the number is printed under "== speed ==" in Diagnostics.
        val tappedAt = System.currentTimeMillis()
        // A section this app has already read is painted before anything is asked for:
        // the tap changes the grid in the same frame. `loadSection` still runs, because
        // the copy may be old, but it now has nothing left to make the user wait for.
        val known = Repository.cachedSection(url)
        if (known != null) {
            adapter.submit(known)
            listEnded = false
            activeSection = url
            hideStatus()
            feedView.scrollToPosition(0)
            Perf.record("tab-switch", System.currentTimeMillis() - tappedAt)
        } else if (adapter.itemCount > 0) {
            // The old grid stays where it is while the new one is read — but only once the
            // wait is long enough to be worth showing. See [dimSection].
            sectionLoading = true
            handler.removeCallbacks(dimSection)
            handler.postDelayed(dimSection, DIM_DELAY_MS)
        } else {
            showStatus("Loading $label…", retry = false)
        }
        pagingNote(if (known != null) "" else "Loading $label…")
        Repository.loadSection(url) { ok, message, used ->
            sectionLoading = false
            handler.removeCallbacks(dimSection)
            feedView.animate().cancel()
            feedView.alpha = 1f
            adapter.submit(Repository.feed)
            listEnded = false
            if (ok) {
                activeSection = used ?: url
                hideStatus()
                updateBlockChip()
                buildNav()
                if (known == null) feedView.scrollToPosition(0)
                if (known == null) {
                    Perf.record("tab-switch", System.currentTimeMillis() - tappedAt)
                }
                Perf.record("tab-switch-net", System.currentTimeMillis() - tappedAt)
                pagingNoteForPage()
                maybeLoadMore()
            } else {
                buildNav()
                showStatus(
                    message ?: "Nothing there.",
                    retry = true
                )
                pagingNote("")
            }
        }
    }

    /**
     * The one-line footer under the grid: which page of the list is on screen, and whether
     * the app is still reading.
     *
     * Pagination has been reported as broken four times, and every report had the same
     * problem underneath it: the grid grew, or did not, with nothing on screen saying which
     * page it believed it was on. A visible line is not a fix for a site that ignores
     * `?page=2`, but it makes the difference between "nothing happened" and "page three was
     * empty" readable from the phone.
     */
    private fun pagingNote(text: String) {
        if (!::pagingStatus.isInitialized) return
        pagingStatus.text = text
        pagingStatus.visibility = if (text.isBlank()) View.GONE else View.VISIBLE
    }

    /** The footer for a list that has just loaded a page. */
    private fun pagingNoteForPage() {
        if (showingBookmarks) {
            pagingNote("")
            return
        }
        if (Repository.source != Repository.Source.HOME &&
            Repository.source != Repository.Source.SECTION
        ) {
            pagingNote("")
            return
        }
        pagingNote(
            getString(
                R.string.paging_page,
                Repository.pageOf(activeSection),
                Repository.feed.size
            )
        )
    }

    private fun openAlbum(index: Int) {
        val card = Repository.feed.getOrNull(index)
        // A search can answer with one picture instead of an album: open the file.
        if (card != null && Trust.isItemUrl(card.url)) {
            openSingleItem(card)
            return
        }
        AlbumBus.feed = Repository.feed.toList()
        AlbumBus.feedIndex = index.coerceIn(0, (AlbumBus.feed.size - 1).coerceAtLeast(0))
        Repository.prefetchAround(AlbumBus.feedIndex)
        startActivity(Intent(this, AlbumPagerActivity::class.java))
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }

    /**
     * Opens a card that points at one picture or video rather than an album.
     *
     * The item page holds the real file, so it is read once and the file is shown in the
     * app's own viewer; if that fails, the site's own page opens instead of a dead end.
     */
    private fun openSingleItem(card: AlbumCard) {
        showStatus("Opening ${card.title}…", retry = false)
        Thread {
            val resolved = try {
                ItemResolver.resolve(card.url, card.url)
            } catch (error: Throwable) {
                null
            }
            runOnUiThread {
                hideStatus()
                if (resolved == null) {
                    startActivity(
                        Intent(this, BrowserActivity::class.java)
                            .putExtra(BrowserActivity.EXTRA_URL, card.url)
                    )
                    return@runOnUiThread
                }
                AlbumBus.readerItems = listOf(
                    MediaItem(
                        url = resolved.url,
                        kind = resolved.kind,
                        poster = resolved.poster,
                        page = card.url,
                        title = card.title
                    )
                )
                AlbumBus.readerIndex = 0
                AlbumBus.readerTitle = card.title
                AlbumBus.readerPageUrl = card.url
                startActivity(Intent(this, ReaderActivity::class.java))
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            }
        }.start()
    }

    // ------------------------------------------------------------------ chrome

    private fun updateBlockChip() {
        val blocked = Repository.blockedCount
        if (blocked <= 0) {
            blockChip.visibility = View.GONE
        } else {
            blockChip.visibility = View.VISIBLE
            blockChip.text = getString(R.string.blocked_count, blocked)
        }
    }

    private fun showStatus(message: String, retry: Boolean) {
        statusSpinner.visibility = if (retry) View.GONE else View.VISIBLE
        statusText.text = message
        btnRetry.visibility = if (retry) View.VISIBLE else View.GONE
        if (status.visibility != View.VISIBLE) {
            status.animate().cancel()
            status.visibility = View.VISIBLE
            status.alpha = 0f
            status.animate().alpha(1f).setDuration(150L).start()
        }
    }

    private fun hideStatus() {
        if (status.visibility != View.VISIBLE) return
        status.animate().cancel()
        status.animate().alpha(0f).setDuration(130L).withEndAction {
            if (status.alpha < 0.05f) status.visibility = View.GONE
        }.start()
    }

    private class MenuRow(
        val icon: Int,
        val label: String,
        val note: String,
        val action: () -> Unit
    )

    /**
     * The menu is deliberately short: anything that already has a button of its own
     * (search, bookmarks, downloads, refresh) is not repeated here.
     */
    /**
     * Plays the files the user marked, in one list.
     *
     * This is the "liked" queue: the reader already advances to the next clip when one
     * ends, so opening this list means tapping play once.
     */
    private fun openLiked() {
        val media = Liked.media()
        if (media.isEmpty()) {
            toast("Nothing liked yet — open a clip, then ⋯ → Like this file")
            return
        }
        AlbumBus.readerItems = media
        AlbumBus.readerIndex = 0
        AlbumBus.readerTitle = "Liked files"
        // The reader sends one Referer for the list; the first file's own page is the
        // honest one, and the player already retries without it when a CDN refuses.
        AlbumBus.readerPageUrl = media.first().page ?: Trust.HOME_URL
        startActivity(Intent(this, ReaderActivity::class.java))
    }

    private fun showMenu() {
        val density = resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val rows = arrayListOf(
            MenuRow(R.drawable.ic_folder, "Categories", "Every category the site publishes") { showCategories() },
            MenuRow(R.drawable.ic_globe, "Site", "Read a page without the ads") {
                startActivity(Intent(this, BrowserActivity::class.java))
            },
            MenuRow(R.drawable.ic_account, "Sign in to the site", "Opens the site's own login") { signIn() },
            MenuRow(
                R.drawable.ic_lock,
                "App lock",
                if (Settings.appLock) "On — asks when you come back" else "Off"
            ) { toggleAppLock() },
            MenuRow(
                R.drawable.ic_star,
                "Favourites",
                "${Bookmarks.all().size} saved — sync, export or import"
            ) { showFavouriteActions() },
            MenuRow(
                R.drawable.ic_play,
                "Liked files",
                if (Liked.count() == 0) "Mark a clip in the reader — they play one after another"
                else "${Liked.count()} liked — plays one after another"
            ) { openLiked() },
            MenuRow(R.drawable.ic_gear, "Settings", "Storage, cache, updates") {
                SettingsActivity.open(this)
            },
            MenuRow(R.drawable.ic_info, "About HotPic Browser", "Version ${Updater.currentVersion()}") { showAbout() }
        )

        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val dialog = AlertDialog.Builder(this, R.style.HotPicDialog).setView(list).create()

        for (row in rows) {
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(dp(20), dp(12), dp(20), dp(12))
                isClickable = true
                isFocusable = true
            }
            val attrs = intArrayOf(android.R.attr.selectableItemBackground)
            val typed = obtainStyledAttributes(attrs)
            line.setBackgroundResource(typed.getResourceId(0, 0))
            typed.recycle()

            line.addView(ImageView(this).apply {
                setImageResource(row.icon)
                setColorFilter(getColor(R.color.hp_text_dim))
                layoutParams = LinearLayout.LayoutParams(dp(22), dp(22)).apply {
                    marginEnd = dp(18)
                }
            })
            line.addView(LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                addView(TextView(this@HomeActivity).apply {
                    text = row.label
                    setTextColor(getColor(R.color.hp_text))
                    textSize = 15f
                })
                addView(TextView(this@HomeActivity).apply {
                    text = row.note
                    setTextColor(getColor(R.color.hp_text_faint))
                    textSize = 11f
                })
            })
            line.setOnClickListener {
                dialog.dismiss()
                row.action()
            }
            list.addView(line)
        }
        dialog.show()
    }

    /**
     * An opaque layer over the whole screen while the app is locked.
     *
     * `FLAG_SECURE` keeps the content out of the task switcher; this keeps it out of the
     * user's sight while the system prompt is asking, which is what "the background should
     * be hidden" means on a phone that is being handed around.
     */
    private var lockCover: View? = null

    private fun showLockCover() {
        if (lockCover != null) return
        val cover = View(this)
        cover.setBackgroundColor(0xFF000000.toInt())
        cover.isClickable = true
        cover.setOnClickListener { }
        try {
            addContentView(
                cover,
                ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )
            lockCover = cover
        } catch (error: Throwable) {
            CrashGuard.note("lock-cover-failed")
        }
    }

    private fun hideLockCover() {
        val cover = lockCover ?: return
        lockCover = null
        try {
            (cover.parent as? ViewGroup)?.removeView(cover)
        } catch (error: Throwable) {
            CrashGuard.note("lock-cover-failed")
        }
    }

    /** The app lock, asked once per return to the app. */
    private fun askForUnlock() {
        if (lockAsking) return
        if (!AppLock.shouldPrompt()) return
        lockAsking = true
        showLockCover()
        if (!AppLock.canUse(this)) {
            // The sensor is gone (or was never enrolled). The phone's own PIN still works,
            // so the app asks for that rather than locking its owner out for good.
            val keyguard = getSystemService(android.app.KeyguardManager::class.java)
            val confirm = try {
                keyguard?.createConfirmDeviceCredentialIntent(
                    "HotPic Browser is locked",
                    "Enter your phone's PIN, pattern or password"
                )
            } catch (error: Throwable) {
                null
            }
            if (confirm == null) {
                toast("No screen lock is set on this phone — the app lock cannot be used")
                Settings.appLock = false
                lockAsking = false
                hideLockCover()
                return
            }
            startActivityForResult(confirm, REQUEST_UNLOCK)
            return
        }
        AppLock.request(
            this,
            onUnlocked = {
                lockAsking = false
                hideLockCover()
                consumePendingTargets()
            },
            onDismissed = {
                lockAsking = false
                // No unlock, no app: going back must not leave the grid on screen.
                showLockCover()
                finishAffinity()
            }
        )
    }

    /** Turns the fingerprint / face lock on or off, and says why it cannot work. */
    private fun toggleAppLock() {
        if (!Settings.appLock && !AppLock.canUse(this)) {
            toast(AppLock.echo(this))
            return
        }
        val on = !Settings.appLock
        Settings.appLock = on
        if (on) {
            AppLock.markUnlocked()
            toast("App lock on — it will ask when you come back")
        } else {
            toast("App lock off")
        }
    }

    /** The albums saved with the star, drawn in the same grid as everything else. */
    /** True while the grid is showing the bookmarks rather than the site's feed. */
    private var showingBookmarks = false

    private fun showBookmarks() {
        val cards = Bookmarks.all()
        if (cards.isEmpty()) {
            toast("No bookmarks yet. Open an album and tap the star.")
            return
        }
        Repository.showCards(cards, "Bookmarks")
        adapter.submit(Repository.feed)
        activeSection = null
        showingBookmarks = true
        buildNav()
        hideStatus()
        toast("${cards.size} bookmarked album${if (cards.size == 1) "" else "s"}")
    }

    private fun showShield() {
        val snapshot = AdBlocker.snapshot()
        val top = AdBlocker.topHosts(8)
        val text = StringBuilder()
        text.append("Pop-ups stopped: ${AdBlocker.popupCount.get()}\n")
        text.append("Requests blocked: ${AdBlocker.blockCount.get()}\n")
        text.append("Hosts on the list: ${snapshot.size}\n")
        if (top.isNotEmpty()) {
            text.append("\nBusiest hosts:\n")
            for ((host, count) in top) text.append("• $host — $count\n")
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.shield_title)
            .setMessage(text.toString().trim())
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Reset") { _, _ ->
                AdBlocker.resetStats()
                updateBlockChip()
            }
            .show()
    }

    private fun prefs() = getSharedPreferences("hotpic", MODE_PRIVATE)

    private fun recentSearches(): List<String> {
        val raw = prefs().getString(KEY_SEARCHES, null) ?: return emptyList()
        return raw.split("\n").filter { it.isNotBlank() }.take(6)
    }

    private fun rememberSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val all = ArrayList(recentSearches())
        all.remove(trimmed)
        all.add(0, trimmed)
        prefs().edit().putString(KEY_SEARCHES, all.take(6).joinToString("\n")).apply()
    }

    /** Opens the site's own search, learned from what it does with the query. */
    private fun searchOnSite(query: String) {
        startActivity(
            Intent(this, BrowserActivity::class.java)
                .putExtra(BrowserActivity.EXTRA_SEARCH, query)
        )
    }

    /** The search screen: focused field, keyboard up, history underneath. */
    private fun openSearch() {
        startActivityForResult(Intent(this, SearchActivity::class.java), REQUEST_SEARCH)
    }

    /** Recents first, then a fresh query. */
    private fun showSearch() {
        val recents = recentSearches()
        if (recents.isEmpty()) {
            askForQuery()
            return
        }
        val options = (recents + "New search…").toTypedArray()
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Search")
            .setItems(options) { _, which ->
                if (which < recents.size) runSearch(recents[which]) else askForQuery()
            }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun askForQuery() {
        val input = android.widget.EditText(this)
        input.hint = "Search albums"
        input.setSingleLine(true)
        val pad = (16 * resources.displayMetrics.density).toInt()
        input.setPadding(pad, pad, pad, pad)
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Search")
            .setView(input)
            .setPositiveButton("Go") { _, _ -> runSearch(input.text.toString()) }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun runSearch(query: String) {
        showingBookmarks = false
        rememberSearch(query)
        showStatus("Searching for \"$query\"…", retry = false)
        Repository.search(query) { ok, message ->
            adapter.submit(Repository.feed)
            listEnded = false
            activeSection = null
            buildNav()
            if (ok) {
                hideStatus()
                btnRetry.text = getString(R.string.retry)
                btnRetry.setOnClickListener { loadFeed(refresh = true) }
            } else {
                showStatus(message ?: "Nothing found.", retry = true)
                if ((message ?: "").startsWith("Nothing found")) {
                    // The last word goes to the site itself: its own search page is
                    // opened, and the address it lands on is remembered for next time.
                    btnRetry.text = "Search on the site"
                    btnRetry.setOnClickListener { searchOnSite(query) }
                } else if ((message ?: "").contains("sign in", ignoreCase = true)) {
                    // Searching often needs an account; offer the way in right here.
                    btnRetry.text = "Sign in"
                    btnRetry.setOnClickListener { signIn() }
                } else {
                    btnRetry.text = getString(R.string.retry)
                    btnRetry.setOnClickListener { runSearch(query) }
                }
            }
        }
    }

    /** Opens the native Browse screen: every section the site exposes. */
    private fun showCategories() {
        startActivityForResult(Intent(this, BrowseActivity::class.java), REQUEST_BROWSE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_IMPORT) {
            val uri = data?.data
            if (resultCode == RESULT_OK && uri != null) readImportedFavourites(uri)
            return
        }
        if (requestCode == REQUEST_UNLOCK) {
            if (resultCode == RESULT_OK) {
                AppLock.markUnlocked()
                lockAsking = false
                hideLockCover()
                consumePendingTargets()
            } else {
                lockAsking = false
                showLockCover()
                finishAffinity()
            }
            return
        }
        if (requestCode == REQUEST_SEARCH) {
            if (resultCode != RESULT_OK) return
            val query = data?.getStringExtra(SearchActivity.EXTRA_QUERY)
            if (!query.isNullOrBlank()) {
                if (data?.getBooleanExtra(SearchActivity.EXTRA_SITE, false) == true) {
                    searchOnSite(query)
                } else {
                    runSearch(query)
                }
                return
            }
            val url = data?.getStringExtra(SearchActivity.EXTRA_URL)
            if (!url.isNullOrBlank()) {
                openNav(url.substringAfter("hotpic.cc").trim('/').ifBlank { "Results" }, url)
            }
            return
        }
        if (requestCode == REQUEST_LOGIN) {
            // A session usually changes what the site shows, so start from the top.
            activeSection = null
            adapter.submit(emptyList())
            loadFeed(refresh = true)
            toast("Session stored — reloading")
            return
        }
        if (requestCode != REQUEST_BROWSE) return
        if (resultCode != RESULT_OK) return
        val url = data?.getStringExtra(BrowseActivity.EXTRA_URL) ?: return
        openNav(url.substringAfter("hotpic.cc").trim('/').ifBlank { "Browse" }, url)
    }

    /**
     * The site's own login page, opened inside the app.
     *
     * Android keeps every browser's cookie store to itself, so a login made in Chrome
     * can never be read here. Signing in through the app's own WebView gives the engine
     * exactly the same session, and the cookies persist for the app.
     */
    private fun signIn() {
        val login = Repository.nav.entries.firstOrNull { (key, _) ->
            val lower = key.lowercase().replace(" ", "")
            lower == "login" || lower == "signin" || lower == "account" || lower == "profile"
        }?.value
        startActivityForResult(
            Intent(this, LoginActivity::class.java).putExtra(LoginActivity.EXTRA_URL, login),
            REQUEST_LOGIN
        )
    }

    // ------------------------------------------------------------------ updates

    private fun autoCheckUpdates() {
        if (!Updater.shouldAutoCheck(this)) return
        Updater.check(this) { release, _ ->
            runOnUiThread {
                if (release == null || isFinishing || isDestroyed) return@runOnUiThread
                if (Updater.skipped(this) == release.tag) return@runOnUiThread
                showUpdateDialog(release)
            }
        }
    }

    private fun checkUpdates() {
        toast("Checking for updates…")
        Updater.check(this) { release, problem ->
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (release != null) {
                    showUpdateDialog(release)
                } else if (problem != null) {
                    AlertDialog.Builder(this, R.style.HotPicDialog)
                        .setTitle("Can't check for updates")
                        .setMessage(problem)
                        .setPositiveButton("Update settings") { _, _ -> SettingsActivity.open(this) }
                        .setNegativeButton(R.string.close, null)
                        .show()
                } else {
                    toast("You're on the newest build (${Updater.currentVersion()})")
                }
            }
        }
    }

    private fun showUpdateDialog(release: Updater.Release) {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Update ${release.version} available")
            .setMessage(
                "This build: ${Updater.currentVersion()}\n\n" +
                    release.notes.ifBlank { "A newer build is published on GitHub." }
            )
            .setPositiveButton("Download & install") { _, _ -> startUpdate(release) }
            .setNeutralButton("Later", null)
            .setNegativeButton("Skip this version") { _, _ -> Updater.skip(this, release.tag) }
            .show()
    }

    private fun startUpdate(release: Updater.Release) {
        if (!Updater.canInstall(this)) {
            pendingRelease = release
            toast("Allow installs from HotPic, then come back")
            Updater.askForInstallPermission(this)
            return
        }
        val label = TextView(this)
        label.setTextColor(getColor(R.color.hp_text))
        label.textSize = 13f
        label.text = "Downloading…"
        val pad = dp(20)
        label.setPadding(pad, dp(10), pad, 0)
        val bar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal)
        bar.max = 100
        val box = LinearLayout(this)
        box.orientation = LinearLayout.VERTICAL
        box.addView(
            bar,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(6))
        )
        box.addView(label)
        val dialog = AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Updating to ${release.version}")
            .setView(box)
            .setCancelable(false)
            .setNegativeButton(R.string.cancel, null)
            .create()
        dialog.show()
        updateDialog = dialog

        Updater.download(
            context = this,
            release = release,
            progress = { written, total ->
                runOnUiThread {
                    if (isFinishing) return@runOnUiThread
                    label.text = Updater.sizeLabel(written, total)
                    if (total > 0) bar.progress = (written * 100 / total).toInt().coerceIn(0, 100)
                }
            },
            done = { file ->
                runOnUiThread {
                    if (!isFinishing) {
                        try {
                            dialog.dismiss()
                        } catch (ignored: Throwable) {
                            // Already gone.
                        }
                        Updater.install(this, file)
                    }
                }
            },
            fail = { message ->
                runOnUiThread {
                    if (isFinishing) return@runOnUiThread
                    try {
                        dialog.dismiss()
                    } catch (ignored: Throwable) {
                        // Already gone.
                    }
                    toast("Update failed: $message")
                }
            }
        )
    }

    private fun showDiagnostics() {
        val webView = try {
            val info = androidx.webkit.WebViewCompat.getCurrentWebViewPackage(this)
            if (info == null) "not installed" else "${info.packageName} ${info.versionName}"
        } catch (error: Throwable) {
            "unknown"
        }
        val text = buildString {
            append("HotPic ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})\n")
            append("Android ${android.os.Build.VERSION.RELEASE} (API ${android.os.Build.VERSION.SDK_INT})\n")
            append("Device: ${android.os.Build.MANUFACTURER} ${android.os.Build.MODEL}\n")
            append("WebView: $webView\n")
            append("Engine ready: ${Repository.isReady}\n")
            append("Engine error: ${Repository.initError ?: "none"}\n")
            append("Previous run stopped at: ${CrashGuard.previousStage ?: "finished cleanly"}\n")
            append("Last crash: ${if (CrashGuard.lastReport(this@HomeActivity) != null) "saved" else "none"} (Copy copies the report)\n")
            append("Feed albums: ${Repository.feed.size}\n")
            append("Blocked requests: ${AdBlocker.blockCount.get()}\n")
            append("Blocked pop-ups: ${AdBlocker.popupCount.get()}\n")
            append("Downloads running: ${DownloadStore.activeCount()}\n")
            append("Picture cache: ${Settings.formatBytes(DiskCache.sizeBytes())} of ${Settings.imageCacheMb} MB\n")
            append("Video cache: ${Settings.formatBytes(MediaCache.sizeBytes())} of ${Settings.videoCacheMb} MB\n")
            append("Software video decoding: ${Settings.softwareVideo}\n")
            append("\n== cdn ==\n")
            Trust.refreshCdnHost()
            val liveCdn = Trust.liveCdnHost() ?: "not resolved yet (probing)"
            append("live cdn host: $liveCdn\n")
            append("\n== dns ==\n")
            append(HostResolver.summary())
            append("\n== images ==\n")
            append(ImageLog.summary())
            append("\n== search ==\n")
            append(Repository.lastSearchReport)
            append("\n== paging ==\n")
            append(Repository.pagerDebug).append('\n')
            append(Repository.lastPageReport)
            append("\n== resume ==\n")
            append("saved positions: ${Resume.count()}\n")
            append("Liked files: ${Liked.all().size}\n")
            append("Offline albums: ${Offline.all().size}\n")
            append("\n")
            append("\n== speed ==\n")
            append(Perf.summary())
            append("\n== video ==\n")
            append(VideoLog.summary())
        }
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.diagnostics)
            .setMessage(text.trim())
            .setPositiveButton(R.string.close, null)
            .setNegativeButton("Pager probe") { _, _ -> runPagerProbe() }
            .setNeutralButton("Copy") { _, _ -> copyToClipboard(text) }
            .show()
    }

    /**
     * Asks the live page how it pages.
     *
     * Prints the HTTP view of the feed and then the page's own forward controls, so a
     * report can settle "next page" without another guess.
     */
    private fun runPagerProbe() {
        val url = Repository.feedUrl.ifBlank { Trust.HOME_URL }
        toast("Probing paging…")
        PagerProbe.report(url, Repository.engineHandle) { report ->
            runOnUiThread {
                AlertDialog.Builder(this, R.style.HotPicDialog)
                    .setTitle("Pager probe")
                    .setMessage(report.trim())
                    .setPositiveButton(R.string.close, null)
                    .setNeutralButton("Copy") { _, _ -> copyToClipboard(report) }
                    .show()
            }
        }
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(android.content.Context.CLIPBOARD_SERVICE)
            as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("HotPic", text))
        toast("Copied")
    }

    private fun showAbout() {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(R.string.about_title)
            .setMessage(
                "HotPic ${BuildConfig.VERSION_NAME}\n\n" +
                    "Native browser for hotpic.cc. Albums, pictures and videos are read by a " +
                    "hidden engine and shown in the app's own screens — there is no web view " +
                    "to poke at.\n\nDownloads run three files at a time into " +
                    "Download/HotPic/<album>/."
            )
            .setPositiveButton(R.string.close, null)
            .setNeutralButton("Diagnostics") { _, _ -> showDiagnostics() }
            .show()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onBackPressed() {
        finish()
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        /** A list address another screen wants this grid to open (a tag, usually). */
        const val EXTRA_SECTION = "section_url"
    }
}

private const val REQUEST_BROWSE = 41
private const val REQUEST_LOGIN = 42
private const val REQUEST_SEARCH = 43
private const val REQUEST_UNLOCK = 44
private const val REQUEST_IMPORT = 45
private const val KEY_SEARCHES = "recent_searches"
