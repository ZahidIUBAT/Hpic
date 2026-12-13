package cc.hotpic.browser

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView

/**
 * The site's sections, as a native list.
 *
 * HotPic's own navigation is a flat strip of links, which hides most sections on a
 * phone. This screen turns every link the engine has seen into a row with a subtitle,
 * plus the fixed sections the site always has, so browsing does not depend on a chip
 * row that scrolls off screen.
 */
class BrowseActivity : Activity() {

    private class Section(val label: String, val subtitle: String, val url: String)

    private val adapter = SectionAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_browse)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val list = findViewById<ListView>(R.id.sections)
        list.adapter = adapter
        list.setOnItemClickListener { _, _, position, _ ->
            val section = adapter.sections.getOrNull(position) ?: return@setOnItemClickListener
            if (section.url.isBlank()) {
                SettingsActivity.open(this)
                return@setOnItemClickListener
            }
            if (section.url == SIGNIN) {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
                return@setOnItemClickListener
            }
            setResult(RESULT_OK, Intent().putExtra(EXTRA_URL, section.url))
            finish()
        }
        adapter.sections = buildSections()
    }

    private fun buildSections(): List<Section> {
        val out = ArrayList<Section>()
        val seen = HashSet<String>()
        val known = mapOf(
            "videos" to "Video albums",
            "albums" to "Every album",
            "album" to "Every album",
            "gallery" to "Gallery",
            "images" to "Picture albums",
            "photos" to "Photo albums",
            "hotpic" to "HotPic picks",
            "random" to "Random album",
            "new" to "Just uploaded",
            "popular" to "Most played"
        )
        for ((key, url) in Repository.nav) {
            if (!Trust.isSiteUrl(url)) continue
            if (!seen.add(url)) continue
            val label = key.replaceFirstChar { it.uppercase() }
            val subtitle = known[key.lowercase()] ?: url.substringAfter("hotpic.cc").ifBlank { "/" }
            out.add(Section(label, subtitle, url))
        }
        val fixed = listOf(
            Section("Most played", "What everyone is watching", popularUrl()),
            Section("Videos", "All video albums", "https://hotpic.cc/videos/"),
            Section("Gallery", "Everything, newest first", "https://hotpic.cc/t/gallery"),
            Section("Images", "Picture albums", "https://hotpic.cc/t/images"),
            Section("Photos", "Photo albums", "https://hotpic.cc/t/photos"),
            Section("HotPic picks", "Hand-picked albums", "https://hotpic.cc/t/hotpic"),
            Section("Random", "A random album", "https://hotpic.cc/random"),
            Section("Storage & cache", "Sizes, limits, clear", "")
        )
        for (section in fixed) if (seen.add(section.url)) out.add(section)
        // Tags the site itself exposed: its real filters, not guesses.
        for (tag in Repository.tags()) {
            if (seen.add(tag.url)) out.add(Section(tag.label, "Tag", tag.url))
        }
        out.add(Section("Sign in to the site", "Needed for content behind an account", SIGNIN))
        return out
    }

    /** The site's own "popular" section if it has one, else the route it usually uses. */
    private fun popularUrl(): String {
        for ((key, url) in Repository.nav) {
            val lower = key.lowercase()
            if (lower == "popular" || lower == "trending" || lower == "top" || lower == "hot") return url
        }
        return "https://hotpic.cc/popular"
    }

    private inner class SectionAdapter : BaseAdapter() {
        var sections: List<Section> = emptyList()
            set(value) {
                field = value
                notifyDataSetChanged()
            }

        override fun getCount(): Int = sections.size

        override fun getItem(position: Int): Any = sections[position]

        override fun getItemId(position: Int): Long = sections[position].url.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.item_section, parent, false)
            val section = sections[position]
            view.findViewById<TextView>(R.id.sectionTitle).text = section.label
            view.findViewById<TextView>(R.id.sectionSubtitle).text = section.subtitle
            return view
        }
    }

    companion object {
        const val EXTRA_URL = "section_url"
        private const val SIGNIN = "about:signin"
    }
}
