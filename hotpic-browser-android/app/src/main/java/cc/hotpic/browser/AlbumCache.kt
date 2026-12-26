package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject

/**
 * Remembers album descriptions on disk.
 *
 * An album's item list changes rarely, and the first paint of the album screen is the
 * difference between "an app" and "a spinner". The stored copy is served immediately and
 * the live page replaces it when it arrives.
 */
object AlbumCache {

    fun read(url: String): AlbumPayload? {
        val text = DiskCache.readText(key(url)) ?: return null
        return try {
            val json = JSONObject(text)
            val items = ArrayList<MediaItem>()
            val array = json.optJSONArray("items") ?: JSONArray()
            for (index in 0 until array.length()) {
                MediaItem.fromJson(array.optJSONObject(index))?.let { items.add(it) }
            }
            if (items.isEmpty()) return null
            // The stored copy must be this album. Anything else is a miss, not a hit:
            // showing one album's contents under another name is the worst bug there is.
            val storedUrl = json.optString("pageUrl")
            if (storedUrl.isNotBlank() && !samePage(storedUrl, url)) return null
            AlbumPayload(
                title = json.optString("title").ifBlank { "HotPic album" },
                pageUrl = storedUrl.ifBlank { url },
                items = items,
                details = json.optString("details"),
                author = Author.fromJson(json.optJSONObject("author"))
            )
        } catch (error: Throwable) {
            null
        }
    }

    fun write(payload: AlbumPayload) {
        if (payload.items.isEmpty()) return
        try {
            DiskCache.writeText(key(payload.pageUrl), payload.toJson().toString())
        } catch (error: Throwable) {
            // Cache only.
        }
    }

    private fun key(url: String): String = "album:$url"

    private fun samePage(a: String, b: String): Boolean =
        a.trimEnd('/').equals(b.trimEnd('/'), ignoreCase = true)
}
