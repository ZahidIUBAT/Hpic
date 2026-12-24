package cc.hotpic.browser

import android.net.Uri
import java.util.Collections

/**
 * Single source of truth for "is this URL part of HotPic?".
 *
 * The app only ever loads pages from the HotPic family of domains, and only ever
 * downloads media from those domains or a CDN host that was actually observed
 * while browsing a HotPic page.
 */
object Trust {

    const val HOME_URL = "https://hotpic.cc/"

    /** hotpic.cc, hotpic3.cc, m.hotpic.cc, cdn3.kiwi99.space ... */
    private val siteHostPattern = Regex(
        "^(?:[a-z0-9-]+\\.)*(?:hotpic\\d*\\.(?:cc|com|net)|kiwi99\\.space)$",
        RegexOption.IGNORE_CASE
    )

    private val extraMediaHosts: MutableSet<String> =
        Collections.synchronizedSet(HashSet<String>())

    fun isSiteHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        return siteHostPattern.matches(host)
    }

    fun isSiteUrl(raw: String?): Boolean {
        val uri = parse(raw) ?: return false
        val scheme = uri.scheme?.lowercase()
        return (scheme == "https" || scheme == "http") && isSiteHost(uri.host)
    }

    fun isMediaHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        val normalized = host.lowercase()
        if (siteHostPattern.matches(normalized)) return true
        return extraMediaHosts.contains(normalized)
    }

    /**
     * Remembers a CDN host that served real media while a HotPic page was open.
     * Blocked hosts are never remembered.
     */
    fun registerMediaHost(host: String?) {
        if (host.isNullOrBlank()) return
        val normalized = host.lowercase()
        if (siteHostPattern.matches(normalized)) return
        if (AdBlocker.isBlockedHost(normalized)) return
        if (extraMediaHosts.size > 64) return
        extraMediaHosts.add(normalized)
    }

    private val itemPath = Regex(
        "^/(?:i|x|v|p|pic|picture|image|photo|post|watch|view|video|videos)/[A-Za-z0-9_-]+/?$"
    )

    /** A single picture or video page (`/i/<id>`, `/v/<id>`), not an album. */
    fun isItemUrl(raw: String?): Boolean {
        if (!isSiteUrl(raw)) return false
        val path = parse(raw)?.path ?: return false
        return itemPath.matches(path)
    }

    /** A file extension that is only ever served as media, never as a page. */
    private val mediaFile = Regex(
        "\\.(?:jpe?g|png|webp|gif|avif|bmp|jfif|mp4|m4v|webm|mov|mkv|ts|m3u8|mpd|aac|m4a)$",
        RegexOption.IGNORE_CASE
    )

    /**
     * True for an address the app may fetch as media.
     *
     * A known HotPic/CDN host is enough. A host the app has not seen before is accepted
     * only when the address is plainly a media file — the site has moved its CDN before,
     * and refusing an unknown host is what turns every thumbnail, picture and clip blank
     * at once. Such a host is remembered, so later checks are a set lookup.
     */
    fun isMediaUrl(raw: String?): Boolean {
        val uri = parse(raw) ?: return false
        if (uri.scheme?.lowercase() != "https") return false
        val host = uri.host
        if (isMediaHost(host)) return true
        if (host.isNullOrBlank() || AdBlocker.isBlockedHost(host.lowercase())) return false
        val path = uri.path.orEmpty()
        val trailing = uri.toString().substringBefore('?')
        if (!mediaFile.containsMatchIn(path) && !mediaFile.containsMatchIn(trailing)) return false
        registerMediaHost(host)
        return true
    }

    fun hostOf(raw: String?): String? = parse(raw)?.host

    fun sameSiteAsHome(raw: String?): Boolean = isSiteUrl(raw)

    fun parse(raw: String?): Uri? {
        if (raw.isNullOrBlank()) return null
        return try {
            Uri.parse(raw)
        } catch (error: Exception) {
            null
        }
    }

    /**
     * The site-host copy of a CDN URL, used as a second attempt for images.
     * Returns null when [raw] is not a CDN media URL.
     */
    fun originalVariant(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        return try {
            val uri = Uri.parse(raw)
            if (uri.host?.lowercase() != "cdn3.kiwi99.space") return null
            val path = uri.path ?: return null
            if (!path.startsWith("/uploads/")) return null
            uri.buildUpon().authority("hotpic.cc").build().toString()
        } catch (error: Exception) {
            null
        }
    }

    /** Rewrites a HotPic /uploads/ path onto the public media CDN. */
    fun cdnVariant(raw: String): String? {
        return try {
            val uri = Uri.parse(raw)
            val host = uri.host?.lowercase() ?: return null
            if (!isSiteHost(host)) return null
            val path = uri.path ?: return null
            if (!path.startsWith("/uploads/")) return null
            val builder = uri.buildUpon().authority("cdn3.kiwi99.space")
            builder.build().toString()
        } catch (error: Exception) {
            null
        }
    }
}
