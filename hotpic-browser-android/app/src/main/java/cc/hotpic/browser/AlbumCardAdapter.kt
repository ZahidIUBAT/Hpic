package cc.hotpic.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

/** Home feed: one card per album, cover first. */
class AlbumCardAdapter(
    private val referer: () -> String,
    private val onClick: (Int) -> Unit
) :
    RecyclerView.Adapter<AlbumCardAdapter.Holder>() {

    private val items = ArrayList<AlbumCard>()

    init {
        // Stable ids keep RecyclerView from rebinding rows that did not change, which is
        // what "flicker" looks like: every cover re-requested on every update.
        setHasStableIds(true)
    }

    /**
     * Shows [cards]. When the new list is the old list plus more (a page arrived), only
     * the added rows are notified: the covers already on screen are left alone.
     */
    fun submit(cards: List<AlbumCard>) {
        if (cards.isEmpty()) {
            val had = items.size
            items.clear()
            if (had > 0) notifyItemRangeRemoved(0, had)
            return
        }
        if (items.isNotEmpty() && cards.size > items.size && cards.subList(0, items.size) == items) {
            val start = items.size
            items.addAll(cards.subList(start, cards.size))
            notifyItemRangeInserted(start, cards.size - start)
            return
        }
        // Same albums, same order: only the cards whose text actually changed are
        // rebound. A refresh used to call notifyDataSetChanged() and re-request every
        // cover on screen, which is the "grid blinks when it refreshes" report.
        if (cards.size == items.size && items.indices.all { items[it].url == cards[it].url }) {
            val changed = items.indices.filter { items[it] != cards[it] }
            items.clear()
            items.addAll(cards)
            if (changed.isEmpty()) return
            for (index in changed) notifyItemChanged(index)
            return
        }
        items.clear()
        items.addAll(cards)
        notifyDataSetChanged()
    }

    override fun getItemId(position: Int): Long {
        val url = items.getOrNull(position)?.url ?: return RecyclerView.NO_ID
        // 32-bit String.hashCode() collides, and setHasStableIds(true) promises unique ids:
        // a collision animates two different albums as the same row.
        var hash = 1125899906842597L
        for (character in url) hash = 31 * hash + character.code
        return hash
    }

    fun append(cards: List<AlbumCard>): Int {
        if (cards.isEmpty()) return 0
        val start = items.size
        items.addAll(cards)
        notifyItemRangeInserted(start, cards.size)
        return cards.size
    }

    override fun getItemCount(): Int = items.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_album_card, parent, false)
        return Holder(view)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position])
    }

    inner class Holder(view: View) : RecyclerView.ViewHolder(view) {
        private val cover: ImageView = view.findViewById(R.id.cover)
        private val title: TextView = view.findViewById(R.id.title)
        private val count: TextView = view.findViewById(R.id.count)

        init {
            view.setOnClickListener {
                val position = bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) onClick(position)
            }
        }

        fun bind(card: AlbumCard) {
            title.text = card.title
            if (card.count > 0) {
                count.visibility = View.VISIBLE
                count.text = card.count.toString()
            } else {
                count.visibility = View.GONE
            }
            val image = card.cover
            // One loader for the whole app. Coil was used here alone, which meant a second
            // bitmap cache, a second thread pool and a different cross-fade from every
            // other screen — the cover grid visibly settled at a different rhythm.
            Thumbs.load(cover, image, Trust.originalVariant(image), referer())
        }
    }
}
