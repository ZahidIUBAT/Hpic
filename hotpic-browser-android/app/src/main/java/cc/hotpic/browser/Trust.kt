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

    /**
     * True for an address on a HotPic host, over http or https.
     *
     * The scheme is *not* part of "is this ours": a page can hand the app an absolute
     * `http://hotpic.cc/album/…` link, and refusing that link drops an album out of a
     * grid that looks perfectly fine on the site. What must be https is the transfer, and
     * that is enforced twice, in the two places bytes are actually fetched:
     * `network_security_config.xml` forbids cleartext for the whole app, and both
     * [secure] call sites — `Http.get` and the WebView's navigation — rewrite an http
     * address to https before a single byte is requested.
     */
    fun isSiteUrl(raw: String?): Boolean {
        val uri = parse(raw) ?: return false
        val scheme = uri.scheme?.lowercase()
        return (scheme == "https" || scheme == "http") && isSiteHost(uri.host)
    }

    /**
     * The https form of a HotPic address that arrived as http, or [raw] unchanged.
     *
     * This is how an http link keeps working after [isSiteUrl] stopped accepting it: the
     * host is the same one the app already trusts, so the upgrade cannot point anywhere new.
     */
    fun secure(raw: String?): String? {
        if (raw.isNullOrBlank()) return raw
        val uri = parse(raw) ?: return raw
        if (uri.scheme?.lowercase() != "http") return raw
        if (!isSiteHost(uri.host)) return raw
        return try {
            uri.buildUpon().scheme("https").build().toString()
        } catch (error: Throwable) {
            raw
        }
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

    /**
     * The site's own thumbnail for a media file: the same host, `/thumb/<name>.webp`.
     *
     * The album grid lists `/thumbs/...` for items it has previews for, but a resolved
     * item is often known only by its file (`/uploads/x/name.jpg`). Asking for the
     * derived thumbnail is what turns a grid of blank cells into a grid of pictures:
     * the file is several megabytes and often refused, while its 12 KB preview loads.
     */
    fun thumbVariant(raw: String?): String? {
        val uri = parse(raw) ?: return null
        if (uri.scheme?.lowercase() != "https") return null
        val host = uri.host ?: return null
        val path = uri.path.orEmpty()
        if (path.isBlank() || path.contains("/thumb")) return null
        val segment = path.substringAfterLast('/')
        if (segment.isBlank() || !segment.contains('.')) return null
        val name = segment.substringBeforeLast('.')
        if (name.isBlank()) return null
        val cleaned = Uri.encode(name)
        return "https://$host/thumb/$cleaned.webp"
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

    /** The numbered CDN names this site has used, the one in use today first. */
    private val cdnNames = listOf(
        "cdn5.kiwi99.space", "cdn6.kiwi99.space", "cdn4.kiwi99.space",
        "cdn1.kiwi99.space", "cdn3.kiwi99.space", "cdn2.kiwi99.space"
    )

    private val cdnHost = Regex("^cdn\\d+\\.kiwi99\\.space$", RegexOption.IGNORE_CASE)

    private val liveCdn = java.util.concurrent.atomic.AtomicReference<String?>(null)

    private val probing = java.util.concurrent.atomic.AtomicBoolean(false)

    /** The CDN name the site has used most recently, used only as a last guess. */
    const val DEFAULT_CDN = "cdn5.kiwi99.space"

    /**
     * The CDN host that actually answers, chosen once per session.
     *
     * The site moved its files to `cdn5.kiwi99.space` while the app kept rewriting every
     * upload path to `cdn3` — and `cdn2`/`cdn3` no longer have a DNS record at all, which is
     * why every thumbnail, picture and clip failed at the same moment. The page's own HTML
     * names `cdn5`; this asks the ordinary resolver which of the numbered names still
     * exists and remembers the answer.
     */
    fun liveCdnHost(): String? {
        liveCdn.get()?.let { return it }
        // Read on demand, not at class load: Trust can be touched before the app's
        // preferences exist, and a value read too early is a value lost for the session.
        val stored = Settings.liveCdn ?: return null
        liveCdn.compareAndSet(null, stored)
        return liveCdn.get()
    }

    /**
     * Looks up which numbered CDN answers, off the calling thread, at most once at a time.
     *
     * This used to resolve six names *inline*, and it is called from
     * [Media.playableUrl] and [Thumbs.variants] - which run on the main thread while a
     * grid binds. One slow or failing lookup therefore stalled the list under the user's
     * finger: the "scrolling sticks" report. The answer is also written to Settings, so a
     * restart does not have to ask again.
     */
    fun refreshCdnHost() {
        if (liveCdn.get() != null) return
        if (!probing.compareAndSet(false, true)) return
        val thread = Thread {
            try {
                for (name in cdnNames) {
                    val answers = try {
                        HostResolver.systemOnly(name)
                    } catch (error: Throwable) {
                        emptyList()
                    }
                    if (answers.isEmpty()) continue
                    liveCdn.set(name)
                    Settings.liveCdn = name
                    extraMediaHosts.add(name)
                    return@Thread
                }
                // Nothing answered. Keep the last known name (or the default) and let the
                // next app start ask again rather than hammering DNS on this one.
            } finally {
                probing.set(false)
            }
        }
        thread.isDaemon = true
        thread.name = "cdn-probe"
        thread.start()
    }

    /** Forget the chosen CDN host, and look again in the background. */
    fun resetCdnHost() {
        liveCdn.set(null)
        Settings.liveCdn = null
        refreshCdnHost()
    }

    /**
     * Rewrites a retired CDN name onto the live one, keeping the path.
     *
     * Everything the app shows is a `/uploads/...` path, and every numbered CDN serves the
     * same tree, so a cached album full of `cdn3` addresses keeps working after the move.
     */
    fun repairCdn(raw: String?): String? {
        if (raw.isNullOrBlank()) return raw
        val uri = parse(raw) ?: return raw
        val host = uri.host?.lowercase() ?: return raw
        if (!cdnHost.matches(host)) return raw
        // Only a *known* live name is worth rewriting to: guessing here would replace a
        // working address with a dead one.
        val live = liveCdnHost() ?: return raw
        if (live.equals(host, ignoreCase = true)) return raw
        return try {
            uri.buildUpon().authority(live).build().toString()
        } catch (error: Throwable) {
            raw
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
            val host = uri.host?.lowercase() ?: return null
            // Every numbered CDN is a sub-domain of the site's own zone, so "is this a
            // site host" is true for them too — what matters is that it is not the site
            // itself and that the path is one the site also serves.
            if (host == "hotpic.cc" || host == "www.hotpic.cc") return null
            if (!host.endsWith(".kiwi99.space")) return null
            val path = uri.path ?: return null
            if (!path.startsWith("/uploads/")) return null
            uri.buildUpon().authority("hotpic.cc").build().toString()
        } catch (error: Exception) {
            null
        }
    }

    /** Rewrites a HotPic /uploads/ path onto the CDN that is live today. */
    fun cdnVariant(raw: String): String? {
        return try {
            val uri = Uri.parse(raw)
            val host = uri.host?.lowercase() ?: return null
            if (!isSiteHost(host)) return null
            val path = uri.path ?: return null
            if (!path.startsWith("/uploads/")) return null
            val target = liveCdnHost() ?: DEFAULT_CDN
            uri.buildUpon().authority(target).build().toString()
        } catch (error: Exception) {
            null
        }
    }
}
