package cc.hotpic.browser

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Favourites in a form that can leave the phone.
 *
 * Three shapes, because three different things get done with a list of albums:
 *
 * * **links** — one address per line, for pasting into a chat or another browser;
 * * **text** — address plus title, tab separated, still readable;
 * * **json** — the app's own format, the only one that round-trips (title, cover, count),
 *   and the one [import] reads back.
 *
 * Files are written into the app's cache and handed to other apps through the same
 * [Provided] FileProvider the clips use, so no storage permission is involved at any size.
 */
object Favourites {

    private const val DIR = "exports"

    private fun dir(context: Context): File = File(context.cacheDir, DIR).apply { mkdirs() }

    private fun stamp(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    /** One address per line — the format a person can paste anywhere. */
    fun links(cards: List<AlbumCard>): String =
        cards.joinToString("\n") { it.url } + if (cards.isEmpty()) "" else "\n"

    /** Address and title, tab separated, with a header that says what the file is. */
    fun text(cards: List<AlbumCard>): String {
        val out = StringBuilder()
        out.append("# HotPic Browser favourites — ").append(stamp()).append('\n')
        out.append("# ").append(cards.size).append(" albums — title, then address\n")
        for (card in cards) {
            out.append(card.title.replace('\t', ' ').replace('\n', ' '))
                .append('\t')
                .append(card.url)
                .append('\n')
        }
        return out.toString()
    }

    /** The full record, the only shape that survives a round trip. */
    fun json(cards: List<AlbumCard>): String {
        val albums = JSONArray()
        for (card in cards) albums.put(card.toJson())
        return JSONObject()
            .put("what", "hotpic-browser-favourites")
            .put("version", 1)
            .put("exported", stamp())
            .put("albums", albums)
            .toString(2)
    }

    fun writeLinks(context: Context, cards: List<AlbumCard>): File? =
        write(context, "favourites-${stamp()}.txt", links(cards))

    fun writeJson(context: Context, cards: List<AlbumCard>): File? =
        write(context, "favourites-${stamp()}.json", json(cards))

    private fun write(context: Context, name: String, body: String): File? {
        return try {
            val file = File(dir(context), name)
            file.writeText(body)
            // Old exports are of no use once a new one exists.
            dir(context).listFiles()?.forEach { other ->
                if (other != file) other.delete()
            }
            file
        } catch (error: Throwable) {
            CrashGuard.note("favourites-export-failed")
            null
        }
    }

    /**
     * Reads a file back into cards.
     *
     * Accepts the JSON this app writes, a bare JSON array, and plain text (one address per
     * line, or `title<TAB>address`). Anything that is not a site address is skipped, so a
     * half-edited file still imports what it can.
     *
     * @return the cards found, in file order, de-duplicated by address.
     */
    fun parse(raw: String): List<AlbumCard> {
        if (raw.isBlank()) return emptyList()
        val out = LinkedHashMap<String, AlbumCard>()
        val trimmed = raw.trim()
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            try {
                val albums = if (trimmed.startsWith("[")) {
                    JSONArray(trimmed)
                } else {
                    JSONObject(trimmed).optJSONArray("albums") ?: JSONArray()
                }
                for (index in 0 until albums.length()) {
                    AlbumCard.fromJson(albums.optJSONObject(index))?.let { card ->
                        out.putIfAbsent(card.url, card)
                    }
                }
                if (out.isNotEmpty()) return out.values.toList()
            } catch (error: Throwable) {
                CrashGuard.note("favourites-import-json-failed")
                // Fall through to the line reader: a hand-edited file is common.
            }
        }
        for (line in raw.lineSequence()) {
            val text = line.trim()
            if (text.isEmpty() || text.startsWith("#")) continue
            val parts = text.split('\t')
            val url = (parts.lastOrNull() ?: "").trim()
            if (!Trust.isSiteUrl(url)) continue
            val title = if (parts.size > 1) {
                parts.dropLast(1).joinToString(" ").trim().ifBlank { "Album" }
            } else {
                "Album"
            }
            out.putIfAbsent(url, AlbumCard(url = url, title = title, cover = null, count = 0))
        }
        return out.values.toList()
    }
}
