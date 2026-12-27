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

/**
 * Grid of pictures and videos inside one album.
 *
 * Two rules kept the grid from feeling broken:
 *
 * * a cell is only rebound when the picture it should draw has changed — a full
 *   `notifyDataSetChanged` on every merge (which happens every four resolved pages)
 *   cancelled the requests in flight and left the screen flashing;
 * * a cell never keeps the previous item's bitmap: every bind writes the address it is
 *   asking for into the view, so a recycled cell that is handed a different file shows
 *   the placeholder until that file arrives, not the album that was scrolled away from.
 */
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
            // A progress tick every 300 ms must not rebind the grid: that made a running
            // download look like the album was reloading itself. Only the cells whose
            // state changed are touched.
            refreshSaveStates()
        }

    private fun refreshSaveStates() {
        val first = grid.firstVisiblePosition
        for (index in 0 until grid.childCount) {
            val position = first + index
            val item = items.getOrNull(position) ?: continue
            val child = grid.getChildAt(index) ?: continue
            if (child.getTag(R.id.saveBar) != saveStamp(item)) populate(child, position)
        }
    }

    private fun saveStamp(item: MediaItem): String {
        val state = downloads[item.url] ?: return "none"
        return "${state.state}:${state.progress}:${state.total}"
    }

    private var items: List<MediaItem> = emptyList()

    var data: List<MediaItem>
        get() = items
        set(value) {
            items = value
            notifyDataSetChanged()
        }

    /**
     * Takes a new item list and rebinds **only** the cells whose picture changed.
     *
     * Resolution arrives in batches while the user is scrolling; a full rebind there
     * reloaded every visible thumbnail and made the grid look like it was repeating
     * itself. When the number of items changes the grid has to be re-laid out, so that
     * case falls back to a normal refresh.
     */
    fun update(value: List<MediaItem>) {
        if (value.size != items.size) {
            data = value
            return
        }
        items = value
        val first = grid.firstVisiblePosition
        for (index in 0 until grid.childCount) {
            val position = first + index
            if (position !in value.indices) continue
            val child = grid.getChildAt(index) ?: continue
            val drawn = child.getTag(R.id.thumb) as? String
            if (drawn != value[position].pictureKey()) populate(child, position)
        }
    }

    /** True when both lists would draw the same pictures in the same order. */
    fun samePictures(other: List<MediaItem>): Boolean {
        if (other === data) return true
        if (other.size != data.size) return false
        for (index in data.indices) {
            if (other[index].pictureKey() != data[index].pictureKey()) return false
        }
        return true
    }

    override fun getCount(): Int = data.size

    override fun getItem(position: Int): Any = data[position]

    override fun getItemId(position: Int): Long = data[position].url.hashCode().toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView
            ?: LayoutInflater.from(grid.context).inflate(R.layout.item_media, parent, false)
        if (position !in data.indices) return view
        populate(view, position)
        return view
    }

    /** The five views a cell draws into, looked up once per view instead of per bind. */
    private class Cell(
        val thumb: ImageView,
        val play: ImageView,
        val label: TextView,
        val saveBar: ProgressBar,
        val saveLabel: TextView
    )

    /**
     * Finds (or builds) the cell's views and installs the click handlers.
     *
     * This used to happen inside every bind: five `findViewById` calls and two new
     * lambdas per tile. While scrolling a 400-item album that is thousands of allocations
     * and a handful of traversals per frame, for a row whose layout never changes.
     */
    private fun cellOf(view: View): Cell {
        (view.tag as? Cell)?.let { return it }
        val cell = Cell(
            thumb = view.findViewById(R.id.thumb),
            play = view.findViewById(R.id.kindIcon),
            label = view.findViewById(R.id.kindLabel),
            saveBar = view.findViewById(R.id.saveBar),
            saveLabel = view.findViewById(R.id.saveLabel)
        )
        view.tag = cell
        view.setOnClickListener {
            val position = grid.getPositionForView(view)
            if (position != GridView.INVALID_POSITION) onClick(position)
        }
        view.setOnLongClickListener {
            val position = grid.getPositionForView(view)
            if (position != GridView.INVALID_POSITION) onLongClick(position)
            true
        }
        return cell
    }

    private fun populate(view: View, position: Int) {
        val item = data.getOrNull(position) ?: return
        val columns = if (grid.numColumns > 0) grid.numColumns else 3
        val available = grid.width - grid.paddingLeft - grid.paddingRight
        val cellSize = if (available > 0) available / columns else 110
        val params = view.layoutParams
        if (params == null || params.height != cellSize) {
            // Assigning this on every bind asks the grid to lay out again, which
            // re-binds every cell and cancels the image requests in flight.
            view.layoutParams = AbsListView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, cellSize)
        }

        val cell = cellOf(view)
        val thumb = cell.thumb
        val play = cell.play
        val label = cell.label
        view.setTag(R.id.thumb, item.pictureKey())

        play.visibility = if (item.isVideo) View.VISIBLE else View.GONE
        // The extension of every tile ("JPG", "WEBP") was noise on a grid of pictures —
        // it said nothing the picture itself did not. The corner label is now reserved
        // for the two things worth reading: a save in progress, and a tile that has no
        // address yet.
        label.visibility = View.GONE

        val saveBar = cell.saveBar
        val saveLabel = cell.saveLabel
        view.setTag(R.id.saveBar, saveStamp(item))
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

        val image = item.thumbUrl()
        val side = if (cellSize > 0) cellSize else 220
        // Pictures fall back to the full file when the thumbnail itself is missing; a
        // video cannot, so it keeps the CDN copy of its poster — and, failing that, a
        // frame grabbed from the clip itself.
        val alternate = if (item.isVideo) Trust.originalVariant(image) else item.url
        // A saved album has its files, its covers and its pages on the phone; ask for the
        // item page and let the loader answer from disk instead of waiting for a network
        // read that cannot happen.
        val savedPage = if (image == null) item.page?.takeIf { Offline.localFor(it) != null } else null
        if (savedPage != null) {
            Thumbs.load(thumb, savedPage, null, referer(), side)
        } else if (image == null) {
            // Nothing to draw: this tile is an item page whose file has not been read yet.
            // Ask for that page now instead of waiting behind the rest of the album, and
            // say so, rather than leaving a blank square that never explains itself.
            label.text = "…"
            label.visibility = View.VISIBLE
            if (item.isVideo) {
                Thumbs.load(thumb, null, item.page, referer(), side, frameFrom = item.page)
            } else {
                Thumbs.load(thumb, null, null, referer(), side)
            }
            Repository.prioritise(item.page, referer())
        } else {
            Thumbs.load(
                view = thumb,
                primary = image,
                alternate = alternate,
                referer = referer(),
                sizePx = side,
                frameFrom = if (item.isVideo) item.url else null
            )
        }

    }
}

/** What a cell draws: the address of the picture, which is what a rebind is decided on. */
private fun MediaItem.pictureKey(): String =
    (thumbUrl() ?: page ?: url) + "@" + if (isVideo) "v" else "p"
