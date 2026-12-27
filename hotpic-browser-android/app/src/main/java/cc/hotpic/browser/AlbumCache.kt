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

    /**
     * The address a stored copy is filed under.
     *
     * Keyed by the album's *path*, not by the address that was typed or returned: the site
     * answers `hotpic.cc/album/x` with `www.hotpic.cc/album/x/`, so keying writes by the
     * served address and reads by the requested one meant the cache never hit on exactly
     * the albums that had been through a redirect - the "instant paint" it exists for never
     * happened. One album now has one key, whichever spelling reached it.
     */
    private fun key(url: String): String = "album:" + pathOf(url)

    /** Host, scheme, query, fragment and trailing slash all removed. */
    private fun pathOf(url: String): String {
        val bare = url.trim().substringBefore('#').substringBefore('?')
        val withoutScheme = bare.substringAfter("://", bare)
        val path = withoutScheme.substringAfter('/', "").trim('/')
        // No path at all (a bare host) keeps something stable rather than colliding on "".
        return path.ifEmpty { withoutScheme.trim('/').lowercase() }
    }

    private fun samePage(a: String, b: String): Boolean = pathOf(a) == pathOf(b)
}
