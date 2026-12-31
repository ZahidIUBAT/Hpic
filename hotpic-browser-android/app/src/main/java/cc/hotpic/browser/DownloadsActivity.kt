package cc.hotpic.browser

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.DateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.Executors

/**
 * The downloads screen: what is being saved right now, above a browser of what is already
 * on the phone.
 *
 * The top half is a record of *work* — [DownloadStore] knows what this run of the app is
 * saving. The bottom half is the *shelf*: every file in `Download/HotPic/`, read back from
 * the phone itself, so it survives clearing the history, and so a file that arrived
 * through another app still appears. Tapping one plays it, tap-and-hold offers the ways
 * out of a file that a person actually wants (play it here, open it in another app, or
 * delete it).
 */
class DownloadsActivity : Activity() {

    private lateinit var list: RecyclerView
    private lateinit var empty: TextView
    private lateinit var summary: TextView
    private lateinit var adapter: RowAdapter
    private val handler = Handler(Looper.getMainLooper())
    private var receiver: BroadcastReceiver? = null

    /** Files on the phone, newest first. Replaced wholesale, never edited in place. */
    private var files: List<SavedFile> = emptyList()
    private val shelfReader = Executors.newSingleThreadExecutor()
    private var readingShelf = false
    private var shelfReadAt = 0L

    /** The file the system's delete confirmation is currently asking about. */
    private var pendingDelete: SavedFile? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_downloads)
        DownloadStore.attach(this)

        list = findViewById(R.id.list)
        empty = findViewById(R.id.empty)
        summary = findViewById(R.id.summary)
        adapter = RowAdapter()
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        list.itemAnimator = null

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnFolder).setOnClickListener { openDownloadsFolder() }

        registerReceiver()
        readShelf(force = true)
        refresh()
    }

    override fun onResume() {
        super.onResume()
        readShelf(force = false)
        refresh()
        handler.post(ticker)
    }

    override fun onPause() {
        handler.removeCallbacks(ticker)
        super.onPause()
    }

    override fun onDestroy() {
        receiver?.let {
            try {
                unregisterReceiver(it)
            } catch (error: Exception) {
                // Already detached.
            }
        }
        handler.removeCallbacksAndMessages(null)
        shelfReader.shutdownNow()
        super.onDestroy()
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (DownloadStore.activeCount() > 0) refresh()
            handler.postDelayed(this, 700)
        }
    }

    // ---------------------------------------------------------------- the shelf

    /**
     * Reads `Download/HotPic/` off the phone.
     *
     * A MediaStore query is disk work, so it runs off the main thread and the answer is
     * posted back. Repeated asks are throttled: the list is re-read when the screen opens,
     * when a download finishes, and otherwise at most every few seconds.
     */
    private fun readShelf(force: Boolean) {
        if (readingShelf) return
        val now = System.currentTimeMillis()
        if (!force && now - shelfReadAt < 4000L) return
        readingShelf = true
        try {
            shelfReader.execute {
                val found = SavedFiles.all()
                handler.post {
                    readingShelf = false
                    shelfReadAt = System.currentTimeMillis()
                    if (isFinishing || isDestroyed) return@post
                    if (found.size != files.size || found.map { it.uri } != files.map { it.uri }) {
                        files = found
                        refresh()
                    }
                }
            }
        } catch (error: Throwable) {
            readingShelf = false
            CrashGuard.note("shelf-read-refused")
        }
    }

    private fun playFile(file: SavedFile) {
        val playable = files.filter { it.isPlayable }
        if (playable.isEmpty()) return
        val at = playable.indexOfFirst { it.uri == file.uri }.coerceAtLeast(0)
        AlbumBus.readerItems = playable.map { it.toMedia() }
        AlbumBus.readerIndex = at
        AlbumBus.readerTitle = "Downloads"
        AlbumBus.readerPageUrl = Trust.HOME_URL
        startActivity(Intent(this, ReaderActivity::class.java))
    }

    private fun fileMenu(file: SavedFile) {
        val options = arrayOf("Play here", "Open in another app", "Delete from the phone")
        android.app.AlertDialog.Builder(this)
            .setTitle(file.name)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> playFile(file)
                    1 -> openExternally(file)
                    2 -> confirmDelete(file)
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun openExternally(file: SavedFile) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(file.uri, file.mime)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            startActivity(intent)
        } catch (error: Exception) {
            toast("No app on this phone opens ${file.mime}")
        }
    }

    private fun confirmDelete(file: SavedFile) {
        android.app.AlertDialog.Builder(this)
            .setTitle("Delete this file?")
            .setMessage("${file.name}\n\nIt will be removed from Download/HotPic. This cannot be undone.")
            .setPositiveButton("Delete") { _, _ -> delete(file) }
            .setNegativeButton("Keep", null)
            .show()
    }

    /**
     * Deletes one file, directly where the app is allowed to.
     *
     * A file this install wrote is the app's own to remove — no dialog. A file left over
     * from an earlier install, or put there by another app, is not: on Android 11+ the
     * system's own confirmation is the only way to delete it, and pretending otherwise
     * (the previous behaviour) ended in "the phone refused to delete it" for a file that
     * the user had just confirmed.
     */
    private fun delete(file: SavedFile) {
        try {
            shelfReader.execute {
                val gone = SavedFiles.delete(file)
                handler.post {
                    if (isFinishing || isDestroyed) return@post
                    if (gone) {
                        afterDelete(file)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                        askSystemToDelete(file)
                    } else {
                        toast("The phone refused to delete it")
                        readShelf(force = true)
                    }
                }
            }
        } catch (error: Throwable) {
            toast("Could not reach the file")
        }
    }

    private fun askSystemToDelete(file: SavedFile) {
        try {
            val request = MediaStore.createDeleteRequest(contentResolver, listOf(file.uri))
            pendingDelete = file
            @Suppress("DEPRECATION")
            startIntentSenderForResult(request.intentSender, REQUEST_DELETE, null, 0, 0, 0)
        } catch (error: Throwable) {
            CrashGuard.note("saved-file-delete-request-failed")
            toast("The phone refused to delete it")
            readShelf(force = true)
        }
    }

    private fun afterDelete(file: SavedFile) {
        Resume.forget(file.uri.toString())
        files = files.filter { it.uri != file.uri }
        shelfReadAt = System.currentTimeMillis()
        refresh()
        toast("Deleted")
    }

    @Suppress("DEPRECATION")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode != REQUEST_DELETE) return
        val file = pendingDelete
        pendingDelete = null
        if (resultCode == RESULT_OK) {
            if (file != null) afterDelete(file) else readShelf(force = true)
        } else {
            toast("Kept")
            readShelf(force = true)
        }
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    // ---------------------------------------------------------------- the list

    private fun refresh() {
        val entries = DownloadStore.snapshot()
        val rows = ArrayList<Row>(entries.size + files.size + 2)
        if (entries.isNotEmpty()) {
            rows.add(Row.Header(if (DownloadStore.activeCount() > 0) "Saving now" else "Last batch", null))
            for (entry in entries) rows.add(Row.EntryRow(entry))
        }
        if (files.isNotEmpty()) {
            val bytes = files.sumOf { it.size }
            val videos = files.count { it.isVideo }
            rows.add(
                Row.Header(
                    "On the phone · ${files.size} files · ${formatBytes(bytes)}" +
                        if (videos > 0) " · $videos video" + (if (videos == 1) "" else "s") else "",
                    { files.firstOrNull()?.let { playFile(it) } }
                )
            )
            for (file in files) rows.add(Row.FileRow(file))
        }
        adapter.submitRows(rows)
        empty.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (rows.isEmpty()) View.GONE else View.VISIBLE
        val album = DownloadStore.albumInProgress
        summary.text = when {
            album != null -> {
                val active = entries.count {
                    it.state == DownloadStore.STATE_ACTIVE || it.state == DownloadStore.STATE_WAITING
                }
                "Saving $album · $active left · Download/HotPic"
            }
            entries.isEmpty() && files.isEmpty() -> "Files land in Download/HotPic/"
            files.isNotEmpty() -> {
                val newest = files.firstOrNull()?.name ?: ""
                "Newest: $newest"
            }
            else -> {
                val done = entries.count { it.state == DownloadStore.STATE_DONE }
                val failed = entries.count { it.state == DownloadStore.STATE_FAILED }
                String.format(Locale.US, "Last album: %d saved · %d failed", done, failed)
            }
        }
    }

    private fun registerReceiver() {
        val listener = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    DownloadStore.ACTION_CHANGED -> refresh()
                    DownloadStore.ACTION_FINISHED -> {
                        refresh()
                        val saved = intent.getIntExtra(DownloadStore.EXTRA_SAVED, 0)
                        val failed = intent.getIntExtra(DownloadStore.EXTRA_FAILED, 0)
                        android.widget.Toast.makeText(
                            this@DownloadsActivity,
                            getString(R.string.files_saved, saved, failed),
                            android.widget.Toast.LENGTH_LONG
                        ).show()
                        // The just-saved files are only in MediaStore once the media
                        // provider has indexed them; a moment later they are there.
                        handler.postDelayed({ readShelf(force = true) }, 1200)
                    }
                }
            }
        }
        receiver = listener
        val filter = IntentFilter().apply {
            addAction(DownloadStore.ACTION_CHANGED)
            addAction(DownloadStore.ACTION_FINISHED)
        }
        ContextCompat.registerReceiver(this, listener, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
    }

    private fun openDownloadsFolder() {
        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS)
        try {
            startActivity(intent)
        } catch (error: Exception) {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.externalstorage.documents/root/primary")))
        }
    }

    // ---------------------------------------------------------------- rows

    private sealed class Row {
        class Header(val title: String, val action: (() -> Unit)?) : Row()
        class EntryRow(val entry: DownloadStore.Entry) : Row()
        class FileRow(val file: SavedFile) : Row()
    }

    private inner class RowAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

        private var rows: List<Row> = emptyList()

        fun submitRows(next: List<Row>) {
            // Progress arrives several times a second. Rebinding every row made the whole
            // list redraw (and its progress bars restart) while one file was downloading;
            // only rows that actually changed are touched. A change in shape — a file
            // finished, the shelf was re-read — repaints the lot.
            val sameShape = rows.size == next.size && rows.indices.all { sameKind(rows[it], next[it]) }
            if (sameShape) {
                val changed = rows.indices.filter { !sameRow(rows[it], next[it]) }
                if (changed.isEmpty()) return
                rows = next
                for (position in changed) notifyItemChanged(position)
                return
            }
            rows = next
            notifyDataSetChanged()
        }

        /**
         * Whether two rows say the same thing.
         *
         * Headers are compared by their text rather than by identity: a header is rebuilt
         * on every tick with a fresh lambda, so identity would repaint the label twice a
         * second while a download runs.
         */
        private fun sameRow(a: Row, b: Row): Boolean = when {
            a is Row.Header && b is Row.Header -> a.title == b.title
            a is Row.EntryRow && b is Row.EntryRow -> a.entry == b.entry
            a is Row.FileRow && b is Row.FileRow -> a.file == b.file
            else -> false
        }

        private fun sameKind(a: Row, b: Row): Boolean = when {
            a is Row.Header && b is Row.Header -> true
            a is Row.EntryRow && b is Row.EntryRow -> a.entry.id == b.entry.id
            a is Row.FileRow && b is Row.FileRow -> a.file.uri == b.file.uri
            else -> false
        }

        override fun getItemCount(): Int = rows.size

        override fun getItemViewType(position: Int): Int = when (rows[position]) {
            is Row.Header -> TYPE_HEADER
            is Row.EntryRow -> TYPE_ENTRY
            else -> TYPE_FILE
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
            val inflater = LayoutInflater.from(parent.context)
            return when (viewType) {
                TYPE_HEADER -> HeaderHolder(inflater.inflate(R.layout.item_download_header, parent, false))
                TYPE_ENTRY -> EntryHolder(inflater.inflate(R.layout.item_download, parent, false))
                else -> FileHolder(inflater.inflate(R.layout.item_saved_file, parent, false))
            }
        }

        override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
            when (val row = rows[position]) {
                is Row.Header -> (holder as HeaderHolder).bind(row)
                is Row.EntryRow -> (holder as EntryHolder).bind(row.entry)
                is Row.FileRow -> (holder as FileHolder).bind(row.file)
            }
        }
    }

    private inner class HeaderHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val label: TextView = view.findViewById(R.id.header)

        fun bind(row: Row.Header) {
            label.text = row.title
            val action = row.action
            if (action != null) {
                label.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_play, 0)
                label.compoundDrawablePadding = 8
                label.setOnClickListener { action() }
                label.isClickable = true
            } else {
                label.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0)
                label.setOnClickListener(null)
                label.isClickable = false
            }
        }
    }

    private inner class EntryHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val name: TextView = view.findViewById(R.id.name)
        private val bar: ProgressBar = view.findViewById(R.id.bar)
        private val state: TextView = view.findViewById(R.id.state)

        fun bind(entry: DownloadStore.Entry) {
            name.text = entry.name
            val whenDone = when (entry.state) {
                DownloadStore.STATE_DONE -> "Saved"
                DownloadStore.STATE_FAILED -> entry.message ?: "Failed"
                DownloadStore.STATE_ACTIVE -> progressLabel(entry)
                else -> "Waiting"
            }
            state.text = "${entry.album} · $whenDone"
            if (entry.state == DownloadStore.STATE_WAITING) {
                bar.isIndeterminate = true
            } else {
                bar.isIndeterminate = false
                bar.progress = entry.progress
            }
            state.setTextColor(
                getColor(
                    when (entry.state) {
                        DownloadStore.STATE_DONE -> R.color.hp_teal
                        DownloadStore.STATE_FAILED -> R.color.hp_accent
                        else -> R.color.hp_text_faint
                    }
                )
            )
        }

        private fun progressLabel(entry: DownloadStore.Entry): String {
            if (entry.total > 0) {
                return "${formatBytes(entry.bytes)} / ${formatBytes(entry.total)}"
            }
            return formatBytes(entry.bytes)
        }
    }

    private inner class FileHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val kind: ImageView = view.findViewById(R.id.kind)
        private val name: TextView = view.findViewById(R.id.name)
        private val meta: TextView = view.findViewById(R.id.meta)
        private val more: ImageView = view.findViewById(R.id.more)

        fun bind(file: SavedFile) {
            name.text = file.name
            kind.setImageResource(if (file.isVideo) R.drawable.ic_play else R.drawable.ic_download)
            val whenAdded = try {
                DateFormat.getDateInstance(DateFormat.MEDIUM).format(Date(file.addedAt))
            } catch (error: Throwable) {
                ""
            }
            meta.text = listOf(file.shape, formatBytes(file.size), whenAdded)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            // A picture or a clip plays here; anything else (an album saved as one
            // archive, say) has no reader of its own, so a tap offers it to another app
            // instead of doing nothing at all.
            itemView.setOnClickListener {
                if (file.isPlayable) playFile(file) else openExternally(file)
            }
            itemView.setOnLongClickListener {
                fileMenu(file)
                true
            }
            more.setOnClickListener { fileMenu(file) }
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ENTRY = 1
        const val TYPE_FILE = 2
        const val REQUEST_DELETE = 0x4D31
    }
}
