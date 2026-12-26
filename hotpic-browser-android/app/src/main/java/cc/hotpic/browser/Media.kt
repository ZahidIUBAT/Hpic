package cc.hotpic.browser

import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

const val KIND_IMAGE = "image"
const val KIND_VIDEO = "video"

private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "gif", "avif", "bmp", "heic")
private val VIDEO_EXTENSIONS = setOf("mp4", "webm", "mov", "m4v", "mkv", "ts")
private val STREAM_EXTENSIONS = setOf("m3u8", "mpd")

/**
 * The URL the app should actually request.
 *
 * HotPic lists `https://hotpic.cc/uploads/...` but that path is not served from the
 * site host: the same file lives on the media CDN (`cdn3.kiwi99.space`). The site's own
 * downloader script rewrites exactly this way, and keeps the original only as a fallback.
 */
fun canonicalMediaUrl(raw: String?): String? {
    val value = raw?.trim().orEmpty().replace("&amp;", "&").replace("\\/", "/")
    if (value.isEmpty()) return null
    val withScheme = when {
        value.startsWith("//") -> "https:$value"
        value.startsWith("http://") -> "https://" + value.removePrefix("http://")
        value.startsWith("https://") -> value
        else -> return null
    }
    // A cached album may still hold a CDN address the site has retired; the live one
    // serves the same /uploads/ tree, so the name is swapped on the way in.
    return Trust.cdnVariant(withScheme) ?: Trust.repairCdn(withScheme) ?: withScheme
}

/** One picture or video inside an album. */
data class MediaItem(
    val url: String,
    val kind: String = KIND_IMAGE,
    val poster: String? = null,
    val page: String? = null,
    val title: String? = null,
    /** True while [url] is only the grid thumbnail; the item page still has to be read. */
    val provisional: Boolean = false
) {
    val isVideo: Boolean get() = kind == KIND_VIDEO

    fun extension(): String {
        val path = Trust.parse(url)?.path ?: ""
        val raw = path.substringAfterLast('.', "").lowercase(Locale.US)
        if (raw.isNotEmpty()) {
            if (raw == "jpeg") return "jpg"
            if (IMAGE_EXTENSIONS.contains(raw) || VIDEO_EXTENSIONS.contains(raw) || STREAM_EXTENSIONS.contains(raw)) {
                return raw
            }
        }
        return if (isVideo) "mp4" else "jpg"
    }

    fun mimeType(): String {
        return when (extension()) {
            "jpg" -> "image/jpeg"
            "png" -> "image/png"
            "webp" -> "image/webp"
            "gif" -> "image/gif"
            "avif" -> "image/avif"
            "bmp" -> "image/bmp"
            "heic" -> "image/heic"
            "mp4" -> "video/mp4"
            "m4v" -> "video/mp4"
            "webm" -> "video/webm"
            "mov" -> "video/quicktime"
            "mkv" -> "video/x-matroska"
            "ts" -> "video/mp2t"
            "m3u8" -> "application/vnd.apple.mpegurl"
            "mpd" -> "application/dash+xml"
            else -> if (isVideo) "video/mp4" else "image/jpeg"
        }
    }

    fun isStreamManifest(): Boolean = STREAM_EXTENSIONS.contains(extension())

    fun thumbUrl(): String? {
        val candidate = poster
        if (!candidate.isNullOrBlank() && Trust.isMediaUrl(candidate)) return candidate
        if (!isVideo && Trust.isMediaUrl(url)) return url
        return null
    }

    /** 001_name.jpg style name so the album keeps its original order in a ZIP. */
    fun suggestedName(position: Int): String {
        val source = title?.takeIf { it.isNotBlank() } ?: rawName()
        var stem = sanitizeFileName(source)
        val dot = stem.lastIndexOf('.')
        if (dot > 0) stem = stem.substring(0, dot)
        if (stem.isBlank()) stem = if (isVideo) "video" else "photo"
        val numbered = String.format(Locale.US, "%03d_%s", position + 1, stem)
        return (numbered + "." + extension()).take(140)
    }

    private fun rawName(): String {
        val uri = Trust.parse(url) ?: return ""
        val last = uri.lastPathSegment ?: return ""
        return try {
            android.net.Uri.decode(last)
        } catch (error: Exception) {
            last
        }
    }

    fun toJson(): JSONObject {
        val json = JSONObject()
        json.put("url", url)
        json.put("kind", kind)
        if (!poster.isNullOrBlank()) json.put("poster", poster)
        if (!page.isNullOrBlank()) json.put("page", page)
        if (!title.isNullOrBlank()) json.put("title", title)
        if (provisional) json.put("prov", true)
        return json
    }

    companion object {
        fun fromJson(json: JSONObject?): MediaItem? {
            if (json == null) return null
            val url = canonicalMediaUrl(json.optString("url")) ?: return null
            val kind = if (json.optString("kind").equals(KIND_VIDEO, ignoreCase = true)) KIND_VIDEO else KIND_IMAGE
            val poster = json.optString("poster").takeIf { it.isNotBlank() }?.let { canonicalMediaUrl(it) }
            val page = json.optString("page").takeIf { it.isNotBlank() }
            val title = json.optString("title").takeIf { it.isNotBlank() }
            val provisional = json.optBoolean("prov", false)
            return MediaItem(
                url = url,
                kind = kind,
                poster = poster,
                page = page,
                title = title,
                provisional = provisional
            )
        }

        fun listFromJson(array: JSONArray?): List<MediaItem> {
            if (array == null) return emptyList()
            val items = ArrayList<MediaItem>()
            var index = 0
            while (index < array.length() && items.size < 2000) {
                val item = fromJson(array.optJSONObject(index))
                if (item != null) items.add(item)
                index++
            }
            return items
        }
    }
}

/** Who uploaded an album: the name the page shows, and the profile it links to. */
data class Author(val name: String, val url: String) {

    fun toJson(): JSONObject = JSONObject().put("name", name).put("url", url)

    companion object {
        fun fromJson(json: JSONObject?): Author? {
            if (json == null) return null
            val url = json.optString("url").takeIf { it.isNotBlank() } ?: return null
            if (!Trust.isSiteUrl(url)) return null
            val name = json.optString("name").takeIf { it.isNotBlank() } ?: "Uploader"
            return Author(name, url)
        }
    }
}

/** Everything the gallery needs to know about the page it was opened from. */
data class AlbumPayload(
    val title: String,
    val pageUrl: String,
    val items: List<MediaItem>,
    /** Author, tags and counts scraped from the album page; empty when unknown. */
    val details: String = "",
    /** The uploader, when the page says who it was. */
    val author: Author? = null
) {
    fun toJson(): JSONObject {
        val array = JSONArray()
        for (item in items) array.put(item.toJson())
        return JSONObject()
            .put("title", title)
            .put("pageUrl", pageUrl)
            .put("details", details)
            .put("author", author?.toJson())
            .put("items", array)
    }
}

/** One album card on the home feed. */
data class AlbumCard(
    val url: String,
    val title: String,
    val cover: String? = null,
    val count: Int = 0
) {
    fun toJson(): JSONObject {
        return JSONObject()
            .put("url", url)
            .put("title", title)
            .put("cover", cover ?: "")
            .put("count", count)
    }

    companion object {
        fun fromJson(json: JSONObject?): AlbumCard? {
            if (json == null) return null
            val url = json.optString("url")
            if (!Trust.isSiteUrl(url)) return null
            val title = json.optString("title").ifBlank { "Album" }
            val cover = canonicalMediaUrl(json.optString("cover"))
                ?.takeIf { Trust.isMediaUrl(it) }
            return AlbumCard(url = url, title = title, cover = cover, count = json.optInt("count", 0))
        }
    }
}

/**
 * One entry of an album grid: the item page plus the thumbnail shown for it.
 * The real file URL only exists after that item page has been read.
 */
data class AlbumLink(
    val page: String,
    val thumb: String? = null,
    val kind: String = KIND_IMAGE,
    val title: String? = null
) {
    fun toJson(): JSONObject {
        return JSONObject()
            .put("page", page)
            .put("thumb", thumb ?: "")
            .put("kind", kind)
            .put("title", title ?: "")
    }

    companion object {
        fun fromJson(json: JSONObject?): AlbumLink? {
            if (json == null) return null
            val page = json.optString("page").trim()
            if (page.isEmpty()) return null
            val thumb = canonicalMediaUrl(json.optString("thumb"))
            val kind = if (json.optString("kind").equals(KIND_VIDEO, true)) KIND_VIDEO else KIND_IMAGE
            val title = json.optString("title").takeIf { it.isNotBlank() }
            return AlbumLink(page = page, thumb = thumb, kind = kind, title = title)
        }
    }
}

/** Hand-off object between activities; avoids putting megabytes into an Intent. */
object AlbumBus {
    var pending: AlbumPayload? = null
    var last: AlbumPayload? = null
    var feed: List<AlbumCard> = emptyList()
    var feedIndex: Int = 0
    var readerItems: List<MediaItem> = emptyList()
    var readerIndex: Int = 0
    var readerTitle: String = "HotPic album"
    var readerPageUrl: String = Trust.HOME_URL
}

object MediaMerge {

    private val sizeSuffix = Regex("[-_](?:\\d{2,4})x(?:\\d{2,4})(?=\\.[a-z0-9]{2,5}$)", RegexOption.IGNORE_CASE)
    private val thumbMarker = Regex("(?:thumb|thumbnail|small|tiny|preview|lowres|watermark)", RegexOption.IGNORE_CASE)
    private val variantMarker = Regex("[-_](?:thumb|thumbnail|small|tiny|preview|lowres)(?=[-_.])", RegexOption.IGNORE_CASE)

    /**
     * Combines media found in the page (DOM/JSON-LD) with media the WebView
     * actually requested. The first list wins when both describe the same file.
     */
    fun merge(primary: List<MediaItem>, extra: List<MediaItem>): List<MediaItem> {
        val merged = LinkedHashMap<String, Pair<MediaItem, Int>>()
        for (item in primary) add(merged, item)
        for (item in extra) add(merged, item)
        return merged.values.map { it.first }
    }

    private fun add(target: LinkedHashMap<String, Pair<MediaItem, Int>>, item: MediaItem) {
        if (!Trust.isMediaUrl(item.url)) return
        if (item.url.length > 2048) return
        val key = keyOf(item)
        val score = scoreOf(item)
        val existing = target[key]
        if (existing == null || score > existing.second) {
            val poster = item.poster ?: existing?.first?.poster
            val page = item.page ?: existing?.first?.page
            val title = item.title ?: existing?.first?.title
            target[key] = Pair(item.copy(poster = poster, page = page, title = title), maxOf(score, existing?.second ?: score))
        }
    }

    private fun keyOf(item: MediaItem): String {
        val path = Trust.parse(item.url)?.path ?: item.url
        var name = path.substringAfterLast('/', path).lowercase(Locale.US)
        name = sizeSuffix.replace(name, "")
        name = variantMarker.replace(name, "")
        return item.kind + "|" + name
    }

    private fun scoreOf(item: MediaItem): Int {
        var score = 0
        if (!item.page.isNullOrBlank()) score += 4
        if (!item.poster.isNullOrBlank()) score += 2
        val path = Trust.parse(item.url)?.path.orEmpty()
        if (path.startsWith("/uploads/")) score += 3
        if (thumbMarker.containsMatchIn(path)) score -= 5
        if (item.url.startsWith("https://")) score += 1
        return score
    }
}

fun sanitizeFileName(input: String): String {
    val cleaned = input
        .replace(Regex("[\\\\/:*?\"<>|\\r\\n\\t]"), "_")
        .replace(Regex("\\s+"), " ")
        .trim()
        .trimEnd('.')
    return cleaned.take(90)
}

/** Best-effort media kind from the URL extension (images and videos only). */
fun detectMediaKind(url: String): String? {
    if (!Trust.isMediaUrl(url)) return null
    val path = Trust.parse(url)?.path?.lowercase(Locale.US) ?: return null
    val ext = path.substringAfterLast('.', "")
    return when (ext) {
        "jpg", "jpeg", "png", "webp", "gif", "avif", "bmp", "heic" -> KIND_IMAGE
        "mp4", "webm", "mov", "m4v", "mkv", "ts", "m3u8", "mpd" -> KIND_VIDEO
        else -> null
    }
}
