package cc.hotpic.browser

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import coil.load
import coil.request.ImageRequest

/** Home feed: one card per album, cover first. */
class AlbumCardAdapter(
    private val referer: () -> String,
    private val onClick: (Int) -> Unit
) :
    RecyclerView.Adapter<AlbumCardAdapter.Holder>() {

    private val items = ArrayList<AlbumCard>()

    fun submit(cards: List<AlbumCard>) {
        items.clear()
        items.addAll(cards)
        notifyDataSetChanged()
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
            val request = ImageRequest.Builder(cover.context)
                .data(card.cover)
                .addHeader("Referer", referer())
                .crossfade(true)
                .placeholder(R.drawable.bg_photo_placeholder)
                .error(R.drawable.bg_photo_placeholder)
                .build()
            cover.load(request)
        }
    }
}
