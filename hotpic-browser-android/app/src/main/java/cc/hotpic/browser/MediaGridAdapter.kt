package cc.hotpic.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AbsListView
import android.widget.BaseAdapter
import android.widget.GridView
import android.widget.ImageView
import android.widget.TextView
import coil.load
import coil.request.ImageRequest
import java.util.Locale

/** Grid of pictures and videos inside one album. */
class MediaGridAdapter(
    private val grid: GridView,
    private val referer: () -> String,
    private val onClick: (Int) -> Unit,
    private val onLongClick: (Int) -> Unit
) : BaseAdapter() {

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
        view.layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cell)

        val thumb = view.findViewById<ImageView>(R.id.thumb)
        val play = view.findViewById<ImageView>(R.id.kindIcon)
        val label = view.findViewById<TextView>(R.id.kindLabel)

        play.visibility = if (item.isVideo) View.VISIBLE else View.GONE
        label.text = if (item.isVideo) "PLAY" else item.extension().uppercase(Locale.US)
        label.visibility = View.VISIBLE

        val request = ImageRequest.Builder(thumb.context)
            .data(item.thumbUrl() ?: item.url)
            .addHeader("Referer", referer())
            .crossfade(true)
            .placeholder(R.drawable.bg_photo_placeholder)
            .error(R.drawable.bg_photo_placeholder)
            .build()
        thumb.load(request)

        view.setOnClickListener { onClick(position) }
        view.setOnLongClickListener {
            onLongClick(position)
            true
        }
        return view
    }
}
