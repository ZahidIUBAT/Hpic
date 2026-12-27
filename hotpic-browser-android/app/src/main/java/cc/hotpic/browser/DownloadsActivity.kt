package cc.hotpic.browser

import android.app.Activity
import android.app.DownloadManager
import android.content.BroadcastReceiver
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
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Locale

/** Live list of the files the downloader is saving right now. */
class DownloadsActivity : Activity() {

    private lateinit var list: RecyclerView
    private lateinit var empty: TextView
    private lateinit var summary: TextView
    private lateinit var adapter: EntryAdapter
    private val handler = Handler(Looper.getMainLooper())
    private var receiver: BroadcastReceiver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_downloads)
        DownloadStore.attach(this)

        list = findViewById(R.id.list)
        empty = findViewById(R.id.empty)
        summary = findViewById(R.id.summary)
        adapter = EntryAdapter()
        list.layoutManager = LinearLayoutManager(this)
        list.adapter = adapter
        list.itemAnimator = null

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnFolder).setOnClickListener { openDownloadsFolder() }

        registerReceiver()
        refresh()
    }

    override fun onResume() {
        super.onResume()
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
        super.onDestroy()
    }

    private val ticker = object : Runnable {
        override fun run() {
            if (DownloadStore.activeCount() > 0) refresh()
            handler.postDelayed(this, 700)
        }
    }

    private fun refresh() {
        val entries = DownloadStore.snapshot()
        adapter.submit(entries)
        empty.visibility = if (entries.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (entries.isEmpty()) View.GONE else View.VISIBLE
        val album = DownloadStore.albumInProgress
        summary.text = when {
            album != null -> {
                val active = entries.count { it.state == DownloadStore.STATE_ACTIVE || it.state == DownloadStore.STATE_WAITING }
                "Saving $album · $active left · Download/HotPic"
            }
            entries.isEmpty() -> "Files land in Download/HotPic/<album>/"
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

    private inner class EntryAdapter : RecyclerView.Adapter<EntryHolder>() {

        private val items = ArrayList<DownloadStore.Entry>()

        fun submit(entries: List<DownloadStore.Entry>) {
            // Progress arrives several times a second. Rebinding every row made the whole
            // list redraw (and its progress bars restart) while one file was downloading;
            // only rows that actually changed are touched.
            if (entries.size == items.size && items.indices.all { items[it].id == entries[it].id }) {
                val changed = items.indices.filter { items[it] != entries[it] }
                if (changed.isEmpty()) return
                items.clear()
                items.addAll(entries)
                for (index in changed) notifyItemChanged(index)
                return
            }
            items.clear()
            items.addAll(entries)
            notifyDataSetChanged()
        }

        override fun getItemCount(): Int = items.size

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntryHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_download, parent, false)
            return EntryHolder(view)
        }

        override fun onBindViewHolder(holder: EntryHolder, position: Int) {
            holder.bind(items[position])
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
}
