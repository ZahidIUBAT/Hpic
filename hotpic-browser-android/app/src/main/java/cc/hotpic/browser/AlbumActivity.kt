package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.Button
import android.widget.GridView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import coil.load
import java.util.Locale

/**
 * Native album surface: thumbnail grid, photo/video filters, the three download
 * modes and a jump into the full-screen viewer.
 */
class AlbumActivity : Activity() {

    private lateinit var payload: AlbumPayload
    private val adapter = MediaAdapter()
    private val handler = Handler(Looper.getMainLooper())

    private var baseItems: List<MediaItem> = emptyList()
    private var filter: Int = FILTER_ALL

    private lateinit var grid: GridView
    private lateinit var albumEmpty: View
    private lateinit var albumEmptyText: TextView
    private lateinit var albumLoading: ProgressBar
    private lateinit var downloadPanel: View
    private lateinit var downloadProgress: ProgressBar
    private lateinit var downloadStatus: TextView
    private lateinit var btnFull: Button
    private lateinit var btnPhotos: Button
    private lateinit var btnVideos: Button
    private lateinit var chipAll: TextView
    private lateinit var chipPhotos: TextView
    private lateinit var chipVideos: TextView
    private lateinit var albumSubtitle: TextView
    private lateinit var albumTitle: TextView
    private var progressReceiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_album)

        val incoming = AlbumBus.pending ?: AlbumBus.last
        if (incoming == null) {
            finish()
            return
        }
        AlbumBus.pending = null
        AlbumBus.last = incoming
        payload = incoming
        baseItems = incoming.items

        bindViews()
        albumTitle.text = payload.title.ifBlank { "HotPic album" }
        configureGrid()
        wireActions()
        applyFilter()
        registerProgressReceiver()
    }

    private fun bindViews() {
        grid = findViewById(R.id.grid)
        albumEmpty = findViewById(R.id.albumEmpty)
        albumEmptyText = findViewById(R.id.albumEmptyText)
        albumLoading = findViewById(R.id.albumLoading)
        downloadPanel = findViewById(R.id.downloadPanel)
        downloadProgress = findViewById(R.id.downloadProgress)
        downloadStatus = findViewById(R.id.downloadStatus)
        btnFull = findViewById(R.id.btnFull)
        btnPhotos = findViewById(R.id.btnPhotos)
        btnVideos = findViewById(R.id.btnVideos)
        chipAll = findViewById(R.id.chipAll)
        chipPhotos = findViewById(R.id.chipPhotos)
        chipVideos = findViewById(R.id.chipVideos)
        albumTitle = findViewById(R.id.albumTitle)
        albumSubtitle = findViewById(R.id.albumSubtitle)
    }

    private fun configureGrid() {
        grid.numColumns = columnCount()
        grid.adapter = adapter
        grid.setOnItemClickListener { _, _, position, _ -> openViewer(position) }
        grid.setOnItemLongClickListener { _, _, position, _ ->
            showItemOptions(position)
            true
        }
    }

    private fun wireActions() {
        findViewById<ImageButton>(R.id.btnClose).setOnClickListener { finish() }
        findViewById<ImageButton>(R.id.btnAlbumMenu).setOnClickListener { showOverflowMenu() }
        findViewById<View>(R.id.albumEmptyRetry).setOnClickListener { resolveAll() }

        chipAll.setOnClickListener { setFilter(FILTER_ALL) }
        chipPhotos.setOnClickListener { setFilter(FILTER_PHOTOS) }
        chipVideos.setOnClickListener { setFilter(FILTER_VIDEOS) }

        btnFull.setOnClickListener { startZip(baseItems, "album") }
        btnPhotos.setOnClickListener { startZip(baseItems.filter { !it.isVideo }, "photos") }
        btnVideos.setOnClickListener { startZip(baseItems.filter { it.isVideo }, "videos") }
    }

    private fun columnCount(): Int {
        val metrics = resources.displayMetrics
        val widthDp = metrics.widthPixels / metrics.density
        return when {
            widthDp >= 900f -> 6
            widthDp >= 700f -> 5
            widthDp >= 520f -> 4
            else -> 3
        }
    }

    private fun setFilter(value: Int) {
        filter = value
        applyFilter()
    }

    private fun applyFilter() {
        val visible = when (filter) {
            FILTER_PHOTOS -> baseItems.filter { !it.isVideo }
            FILTER_VIDEOS -> baseItems.filter { it.isVideo }
            else -> baseItems
        }
        adapter.data = visible
        adapter.notifyDataSetChanged()

        val photos = baseItems.count { !it.isVideo }
        val videos = baseItems.count { it.isVideo }
        chipAll.text = "All \u00b7 ${baseItems.size}"
        chipPhotos.text = "Photos \u00b7 $photos"
        chipVideos.text = "Videos \u00b7 $videos"
        styleChip(chipAll, filter == FILTER_ALL)
        styleChip(chipPhotos, filter == FILTER_PHOTOS)
        styleChip(chipVideos, filter == FILTER_VIDEOS)

        btnFull.text = "Full \u00b7 ${baseItems.size}"
        btnPhotos.text = "Photos \u00b7 $photos"
        btnVideos.text = "Videos \u00b7 $videos"
        btnPhotos.isEnabled = photos > 0
        btnVideos.isEnabled = videos > 0
        btnPhotos.alpha = if (photos > 0) 1f else 0.45f
        btnVideos.alpha = if (videos > 0) 1f else 0.45f

        albumSubtitle.text = buildString {
            append(hostLabel(payload.pageUrl))
            if (isNotEmpty()) append("  \u00b7  ")
            append(plural(baseItems.size, "file", "files"))
        }

        albumLoading.visibility = View.GONE
        if (visible.isEmpty()) {
            albumEmpty.visibility = View.VISIBLE
            albumEmptyText.text = if (baseItems.isEmpty()) {
                getString(R.string.empty_album)
            } else {
                getString(R.string.empty_filter)
            }
        } else {
            albumEmpty.visibility = View.GONE
        }
    }

    private fun styleChip(chip: TextView, selected: Boolean) {
        chip.isSelected = selected
        chip.setTextColor(if (selected) 0xFFFFFFFF.toInt() else 0xFFF4F4F7.toInt())
    }

    private fun showOverflowMenu() {
        val menu = PopupMenu(this, findViewById(R.id.btnAlbumMenu))
        menu.menu.add(0, 1, 1, getString(R.string.resolve_hd))
        menu.menu.add(0, 2, 2, "Copy all links")
        menu.menu.add(0, 3, 3, "Download current filter")
        menu.menu.add(0, 4, 4, "Open album page")
        menu.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                1 -> resolveAll()
                2 -> copyAllLinks()
                3 -> startZip(currentVisible(), "selection")
                4 -> openInBrowser(payload.pageUrl)
            }
            true
        }
        menu.show()
    }

    private fun currentVisible(): List<MediaItem> {
        return when (filter) {
            FILTER_PHOTOS -> baseItems.filter { !it.isVideo }
            FILTER_VIDEOS -> baseItems.filter { it.isVideo }
            else -> baseItems
        }
    }

    private fun startZip(items: List<MediaItem>, label: String) {
        if (items.isEmpty()) {
            toast("Nothing to download in $label")
            return
        }
        showPanel("Preparing ${items.size} files\u2026", indeterminate = true)
        DownloadFlow.startZip(this, payload, items)
    }

    private fun openViewer(position: Int) {
        if (position < 0 || position >= adapter.data.size) return
        AlbumBus.viewerItems = adapter.data
        AlbumBus.viewerIndex = position
        startActivity(Intent(this, ViewerActivity::class.java))
    }

    private fun showItemOptions(position: Int) {
        if (position < 0 || position >= adapter.data.size) return
        val item = adapter.data[position]
        val page = item.page
        val options = ArrayList<Pair<String, () -> Unit>>()
        options.add(Pair(if (item.isVideo) getString(R.string.play) else getString(R.string.view)) {
            openViewer(position)
        })
        options.add(Pair(getString(R.string.save)) {
            DownloadFlow.startSingle(this, item)
        })
        options.add(Pair(getString(R.string.copy_link)) {
            copyToClipboard(item.url)
        })
        if (!page.isNullOrBlank()) {
            options.add(Pair(getString(R.string.open_page)) { openInBrowser(page) })
            options.add(Pair(getString(R.string.resolve_hd)) { resolveAll() })
        }
        val labels = Array(options.size) { index -> options[index].first }
        AlertDialog.Builder(this)
            .setTitle(if (item.isVideo) "Video" else "Photo")
            .setItems(labels) { _, which ->
                if (which in options.indices) options[which].second.invoke()
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    private fun resolveAll() {
        if (baseItems.isEmpty()) {
            toast("Nothing to resolve")
            return
        }
        if (baseItems.none { !it.page.isNullOrBlank() }) {
            toast("This page did not expose item links")
            return
        }
        showPanel("Resolving full resolution\u2026", indeterminate = true)
        SiteScan.resolve(
            this,
            baseItems,
            { done, total ->
                runOnUiThread {
                    downloadProgress.isIndeterminate = false
                    downloadProgress.max = total
                    downloadProgress.progress = done
                    downloadStatus.text = String.format(Locale.US, "Resolving item page %d/%d", done, total)
                }
            },
            { updated, improved ->
                runOnUiThread {
                    baseItems = updated
                    applyFilter()
                    val message = SiteScan.describeScan(improved, updated.size)
                    downloadStatus.text = message
                    toast(message)
                    handler.postDelayed({ downloadPanel.visibility = View.GONE }, 4000)
                }
            }
        )
    }

    private fun copyAllLinks() {
        val items = currentVisible()
        if (items.isEmpty()) {
            toast("No links to copy")
            return
        }
        val text = items.joinToString("\n") { it.url }
        copyToClipboard(text)
    }

    private fun copyToClipboard(text: String) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("HotPic", text))
        toast("Copied")
    }

    private fun openInBrowser(url: String?) {
        if (url.isNullOrBlank()) return
        val intent = Intent(this, MainActivity::class.java).apply {
            data = Uri.parse(url)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        try {
            startActivity(intent)
        } catch (error: Exception) {
            toast("Could not open the browser")
        }
    }

    private fun showPanel(message: String, indeterminate: Boolean) {
        downloadPanel.visibility = View.VISIBLE
        downloadProgress.isIndeterminate = indeterminate
        if (indeterminate) {
            downloadProgress.progress = 0
        }
        downloadStatus.text = message
    }

    private fun registerProgressReceiver() {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                if (intent?.action != DownloadService.ACTION_PROGRESS) return
                val message = intent.getStringExtra(DownloadService.EXTRA_MESSAGE) ?: return
                downloadPanel.visibility = View.VISIBLE
                downloadStatus.text = message
                val match = Regex("(\\d+)/(\\d+) processed").find(message)
                if (match != null) {
                    val done = match.groupValues[1].toIntOrNull() ?: 0
                    val total = match.groupValues[2].toIntOrNull() ?: 0
                    downloadProgress.isIndeterminate = false
                    downloadProgress.max = maxOf(total, 1)
                    downloadProgress.progress = done
                }
                if (message.startsWith("ZIP ready") || message.startsWith("Download failed") ||
                    message.startsWith("Saved")
                ) {
                    downloadProgress.isIndeterminate = false
                    if (message.startsWith("ZIP ready")) {
                        downloadProgress.max = 100
                        downloadProgress.progress = 100
                    }
                    handler.postDelayed({ downloadPanel.visibility = View.GONE }, 6000)
                }
            }
        }
        progressReceiver = receiver
        ContextCompat.registerReceiver(
            this,
            receiver,
            IntentFilter(DownloadService.ACTION_PROGRESS),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        DownloadFlow.handleResult(this, requestCode, resultCode, data)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        progressReceiver?.let {
            try {
                unregisterReceiver(it)
            } catch (error: Exception) {
                // already unregistered
            }
        }
        super.onDestroy()
    }

    private inner class MediaAdapter : BaseAdapter() {

        var data: List<MediaItem> = emptyList()

        override fun getCount(): Int = data.size

        override fun getItem(position: Int): Any = data[position]

        override fun getItemId(position: Int): Long = data[position].url.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView
                ?: LayoutInflater.from(this@AlbumActivity).inflate(R.layout.item_media, parent, false)
            val item = data[position]

            val columns = if (grid.numColumns > 0) grid.numColumns else 3
            val available = grid.width - grid.paddingLeft - grid.paddingRight
            val cell = if (available > 0) available / columns else dp(110)
            view.layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cell)

            val thumb = view.findViewById<ImageView>(R.id.thumb)
            val play = view.findViewById<ImageView>(R.id.kindIcon)
            val label = view.findViewById<TextView>(R.id.kindLabel)

            play.visibility = if (item.isVideo) View.VISIBLE else View.GONE
            label.text = if (item.isVideo) "VIDEO" else item.extension().uppercase(Locale.US)
            thumb.load(item.thumbUrl()) {
                crossfade(true)
            }
            return view
        }
    }

    companion object {
        private const val FILTER_ALL = 0
        private const val FILTER_PHOTOS = 1
        private const val FILTER_VIDEOS = 2
    }
}
