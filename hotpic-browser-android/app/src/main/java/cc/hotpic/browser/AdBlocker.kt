package cc.hotpic.browser

import android.net.Uri
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * Offline pop-up / ad / tracker filter.
 *
 * This is deliberately independent of any EasyList download so the app keeps
 * working on a cold start with no network: a curated host denylist, a few path
 * patterns that only apply to third-party hosts, plus counters used by the UI.
 */
object AdBlocker {

    @Volatile
    var enabled: Boolean = true

    val blockCount = AtomicInteger(0)
    val popupCount = AtomicInteger(0)

    private val perHost = ConcurrentHashMap<String, AtomicInteger>()

    private val blockedHosts: Set<String> = hashSetOf(
        // Ad exchanges / SSPs / DSPs
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "pagead2.googlesyndication.com",
        "googletagservices.com", "adnxs.com", "rubiconproject.com",
        "pubmatic.com", "openx.net", "casalemedia.com", "contextweb.com",
        "33across.com", "sharethrough.com", "sovrn.com", "lijit.com",
        "3lift.com", "gumgum.com", "indexww.com", "media.net",
        "mookie1.com", "serving-sys.com", "smartadserver.com",
        "adform.net", "adform.com", "teads.tv", "tremorhub.com",
        "districtm.io", "bidswitch.net", "advertising.com", "amazon-adsystem.com",
        "criteo.com", "criteo.net", "taboola.com", "outbrain.com",
        "mgid.com", "revcontent.com", "zergnet.com", "adskeeper.com",
        "adskeeper.co.uk", "bidvertiser.com", "adcash.com", "evadav.com",
        "galaksion.com", "kadam.net", "adspyglass.com", "tsyndicate.com",
        "adtelligent.com", "trafmag.com", "yieldlab.net", "yieldmo.com",
        // Pop-unders, push-notification and "redirect" networks
        "popads.net", "popcash.net", "poptm.com", "popcpms.com",
        "popmyads.com", "popunderjs.com", "propellerads.com",
        "propellerclick.com", "propellerpops.com", "onclickads.net",
        "onclickmax.com", "onclckds.com", "adsterra.com", "adsterra.net",
        "hilltopads.net", "hilltopads.com", "clickadu.com", "admaven.com",
        "ad-maven.com", "push.house", "pushground.com", "pushsale.net",
        "richpush.co", "notix.io", "megapush.net", "exoclick.com",
        "exosrv.com", "exdynsrv.com", "exoclick.net", "trafficjunky.net",
        "trafficfactory.biz", "trafficstars.com", "traffichaus.com",
        "adnium.com", "eroadvertising.com", "juicyads.com", "juicyads.net",
        "zedo.com", "clickaine.com", "rocoads.com",
        "a-ads.com", "coinzilla.io", "cointraffic.io", "revenuehits.com",
        "clksite.com",
        // Trackers
        "google-analytics.com", "googletagmanager.com", "analytics.google.com",
        "scorecardresearch.com", "quantserve.com", "hotjar.com",
        "mixpanel.com", "segment.io", "segment.com", "amplitude.com",
        "connect.facebook.net", "analytics.tiktok.com", "ads-twitter.com",
        "bat.bing.com", "clarity.ms", "fullstory.com", "mouseflow.com",
        "crazyegg.com", "histats.com", "statcounter.com",
        "mc.yandex.ru", "top.mail.ru",
        // Common malicious / junk redirector hosts
        "adf.ly", "linkbucks.com", "bc.vc", "go.ad2up.com", "ad2up.com",
        "dtscout.com", "onclasrv.com", "servingclks.com"
    )

    /** Path fragments that never appear on legitimate media URLs of third-party hosts. */
    private val blockedPathPatterns: List<Regex> = listOf(
        Regex("/popunder", RegexOption.IGNORE_CASE),
        Regex("/adserver/", RegexOption.IGNORE_CASE),
        Regex("/prebid[.-]", RegexOption.IGNORE_CASE),
        Regex("/ads?\\.js", RegexOption.IGNORE_CASE),
        Regex("/advert(?:isement)?s?/", RegexOption.IGNORE_CASE),
        Regex("/vast\\.xml", RegexOption.IGNORE_CASE)
    )

    fun isBlockedHost(host: String?): Boolean {
        if (host.isNullOrBlank()) return false
        // Walk the labels instead of scanning the whole list: this runs for every subresource
        // of every page, and the old loop was ~200 string comparisons per request.
        var candidate = host.lowercase().trimEnd('.')
        while (true) {
            if (blockedHosts.contains(candidate)) return true
            val dot = candidate.indexOf('.')
            if (dot < 0) return false
            candidate = candidate.substring(dot + 1)
        }
    }

    fun isBlocked(uri: Uri?): Boolean {
        if (!enabled || uri == null) return false
        val host = uri.host ?: return false
        if (isBlockedHost(host)) return true
        // Never apply path heuristics to the site's own domains.
        if (Trust.isSiteHost(host)) return false
        val path = (uri.path ?: "") + (uri.query?.let { "?$it" } ?: "")
        for (pattern in blockedPathPatterns) {
            if (pattern.containsMatchIn(path)) return true
        }
        return false
    }

    fun isBlockedUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        return isBlocked(Trust.parse(url))
    }

    fun recordBlock(host: String?) {
        blockCount.incrementAndGet()
        val key = host?.lowercase() ?: "unknown"
        val counter = perHost[key]
        if (counter == null) {
            perHost[key] = AtomicInteger(1)
        } else {
            counter.incrementAndGet()
        }
    }

    fun recordPopup() {
        popupCount.incrementAndGet()
    }

    fun topHosts(limit: Int): List<Pair<String, Int>> {
        val rows = ArrayList<Pair<String, Int>>()
        for ((host, counter) in perHost) {
            rows.add(Pair(host, counter.get()))
        }
        rows.sortByDescending { it.second }
        return if (rows.size > limit) rows.subList(0, limit) else rows
    }

    fun resetStats() {
        blockCount.set(0)
        popupCount.set(0)
        perHost.clear()
    }

    fun snapshot(): Map<String, Int> {
        val copy = HashMap<String, Int>()
        for ((host, counter) in perHost) {
            copy[host] = counter.get()
        }
        return Collections.unmodifiableMap(copy)
    }
}
