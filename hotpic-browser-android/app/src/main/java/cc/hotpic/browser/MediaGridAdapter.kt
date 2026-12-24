package cc.hotpic.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import java.util.Locale

/** Grid of pictures and videos inside one album. */
class MediaGridAdapter(
    private val grid: GridView,
    private val referer: () -> String,
    private val onClick: (Int) -> Unit,
    private val onLongClick: (Int) -> Unit
) : BaseAdapter() {

    /** Per-file download state, keyed by media URL. */
    var downloads: Map<String, DownloadStore.Entry> = emptyMap()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    var data: List<MediaItem> = emptyList()
        set(value) {
            field = value
            notifyDataSetChanged()
        }

    override fun getCount(): Int = data.size

    override fun getItem(position: Int): Any = data[position]

    override fun getItemId(position: Int): Long = data[position].url.hashCode().toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView
            ?: LayoutInflater.from(grid.context).inflate(R.layout.item_media, parent, false)
        if (position !in data.indices) return view
        val item = data[position]

        val columns = if (grid.numColumns > 0) grid.numColumns else 3
        val available = grid.width - grid.paddingLeft - grid.paddingRight
        val cell = if (available > 0) available / columns else 110
        val params = view.layoutParams
        if (params == null || params.height != cell) {
            // Assigning this on every bind asks the grid to lay out again, which
            // re-binds every cell and cancels the image requests in flight.
            view.layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cell)
        }

        val thumb = view.findViewById<ImageView>(R.id.thumb)
        val play = view.findViewById<ImageView>(R.id.kindIcon)
        val label = view.findViewById<TextView>(R.id.kindLabel)

        play.visibility = if (item.isVideo) View.VISIBLE else View.GONE
        label.text = if (item.isVideo) "PLAY" else item.extension().uppercase(Locale.US)
        label.visibility = View.VISIBLE

        val saveBar = view.findViewById<ProgressBar>(R.id.saveBar)
        val saveLabel = view.findViewById<TextView>(R.id.saveLabel)
        val state = downloads[item.url]
        when {
            state == null -> {
                saveBar.visibility = View.GONE
                saveLabel.visibility = View.GONE
            }
            state.state == DownloadStore.STATE_DONE -> {
                saveBar.visibility = View.GONE
                saveLabel.visibility = View.VISIBLE
                saveLabel.text = "SAVED"
            }
            state.state == DownloadStore.STATE_FAILED -> {
                saveBar.visibility = View.GONE
                saveLabel.visibility = View.VISIBLE
                saveLabel.text = "FAILED"
            }
            else -> {
                saveBar.visibility = View.VISIBLE
                saveBar.progress = state.progress
                saveLabel.visibility = View.VISIBLE
                saveLabel.text = if (state.total > 0) "${state.progress}%" else "…"
            }
        }

        val image = item.thumbUrl() ?: if (item.isVideo) null else item.url
        val side = if (cell > 0) cell else 220
        // Pictures fall back to the full file when the thumbnail itself is missing; a
        // video cannot, so it keeps the CDN copy of its poster.
        val alternate = if (item.isVideo) Trust.originalVariant(image) else item.url
        Thumbs.load(thumb, image, alternate, referer(), side)

        view.setOnClickListener { onClick(position) }
        view.setOnLongClickListener {
            onLongClick(position)
            true
        }
        return view
    }
}
