package cc.hotpic.browser

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.BaseAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.ListView
import android.widget.TextView

/**
 * The search screen.
 *
 * Opening it puts the cursor in the field and raises the keyboard, with the saved
 * searches underneath. Typing filters tags and albums already on the phone, so a search
 * can finish without a network round trip — and "Search the site for …" is always the
 * first row for anything else.
 */
class SearchActivity : Activity() {

    /** Posting to a view survives the window: the callback is removed by us, not by luck. */
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private val raiseKeyboard = Runnable {
        try {
            val manager = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            manager.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT)
        } catch (error: Throwable) {
            CrashGuard.note("keyboard-failed")
        }
    }

    private class Row(
        val label: String,
        val subtitle: String,
        val query: String,
        val url: String?,
        /** True when this row should run the site's own search in the site view. */
        val onSite: Boolean = false
    )

    private lateinit var input: EditText
    private lateinit var list: ListView
    private lateinit var label: TextView
    private lateinit var empty: TextView
    private val adapter = RowAdapter()
    private var rows: List<Row> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("search-screen")
        setContentView(R.layout.activity_search)
        input = findViewById(R.id.searchInput)
        list = findViewById(R.id.searchList)
        label = findViewById(R.id.listLabel)
        empty = findViewById(R.id.searchEmpty)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.btnClear).setOnClickListener {
            input.setText("")
            refresh()
        }
        list.adapter = adapter
        list.setOnItemClickListener { _, _, position, _ ->
            rows.getOrNull(position)?.let { row ->
                when {
                    row.onSite -> setResult(
                        RESULT_OK,
                        Intent().putExtra(EXTRA_QUERY, row.query).putExtra(EXTRA_SITE, true)
                    )
                    row.url != null -> setResult(RESULT_OK, Intent().putExtra(EXTRA_URL, row.url))
                    else -> setResult(RESULT_OK, Intent().putExtra(EXTRA_QUERY, row.query))
                }
                finish()
            }
        }
        input.setOnEditorActionListener { _, actionId, event ->
            val pressed = event?.keyCode == KeyEvent.KEYCODE_ENTER && event.action == KeyEvent.ACTION_DOWN
            if (actionId == EditorInfo.IME_ACTION_SEARCH || pressed) {
                submit()
                true
            } else {
                false
            }
        }
        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(text: Editable?) {
                refresh()
            }
        })

        refresh()
        input.requestFocus()
        // The keyboard only follows focus once the window is laid out.
        handler.postDelayed(raiseKeyboard, 220L)
    }

    override fun onDestroy() {
        handler.removeCallbacks(raiseKeyboard)
        super.onDestroy()
    }

    private fun submit() {
        val text = input.text.toString().trim()
        if (text.isEmpty()) return
        setResult(RESULT_OK, Intent().putExtra(EXTRA_QUERY, text))
        finish()
    }

    private fun refresh() {
        val text = input.text.toString().trim()
        val out = ArrayList<Row>()
        if (text.isNotEmpty()) {
            out.add(Row("Search the site for \u201c$text\u201d", "Fetches results from HotPic", text, null))
            // The escape hatch: the site's own page always searches, because it is the
            // site doing it. Its address is learned and used natively from then on.
            out.add(Row("Open the site's search", "Always works — runs in the site view", text, null, onSite = true))
            for (suggestion in Repository.suggestions(text)) {
                out.add(Row(suggestion.label, suggestion.subtitle, suggestion.query, suggestion.url))
            }
            label.text = "Suggestions"
        } else {
            for (recent in recents()) {
                out.add(Row(recent, "Recent search", recent, null))
            }
            // The site's tags are the other half of its catalogue: list the ones this
            // phone has seen, so a tag can be opened without typing its name.
            for (tag in Repository.tags().take(12)) {
                out.add(Row(tag.label, "Tag", tag.label, tag.url))
            }
            label.text = "Recent searches and tags"
        }
        rows = out
        adapter.notifyDataSetChanged()
        empty.visibility = if (out.isEmpty()) View.VISIBLE else View.GONE
        list.visibility = if (out.isEmpty()) View.GONE else View.VISIBLE
    }

    private fun recents(): List<String> {
        val prefs = Settings.prefs(this)
        val raw = prefs.getString("recent_searches", null) ?: return emptyList()
        return raw.split("\n").map { it.trim() }.filter { it.isNotEmpty() }.take(8)
    }

    private inner class RowAdapter : BaseAdapter() {
        override fun getCount(): Int = rows.size
        override fun getItem(position: Int): Any = rows[position]
        override fun getItemId(position: Int): Long = rows[position].label.hashCode().toLong()

        override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
            val view = convertView ?: layoutInflater.inflate(R.layout.item_section, parent, false)
            val row = rows[position]
            view.findViewById<TextView>(R.id.sectionTitle).text = row.label
            view.findViewById<TextView>(R.id.sectionSubtitle).text = row.subtitle
            return view
        }
    }

    companion object {
        const val EXTRA_QUERY = "search_query"
        const val EXTRA_SITE = "search_on_site"
        const val EXTRA_URL = "search_url"
    }
}
