package cc.hotpic.browser

import android.content.Context
import android.content.SharedPreferences

/**
 * One place for the app's preferences.
 *
 * The cache sizes live here because two very different stores read them: the picture
 * cache ([DiskCache]) and the video cache ([MediaCache]). Both watch these values, so
 * a change in the settings screen takes effect without restarting the app.
 */
object Settings {

    private const val PREFS = "hotpic"
    private const val KEY_IMAGE_MB = "cache_image_mb"
    private const val KEY_VIDEO_MB = "cache_video_mb"
    private const val KEY_SOFTWARE_VIDEO = "video_software"
    private const val KEY_PRELOAD = "preload_albums"
    private const val KEY_OFFLINE_FAVOURITES = "offline_favourites"
    private const val KEY_SEARCH_TEMPLATE = "search_template"
    private const val KEY_LIVE_CDN = "live_cdn"
    private const val KEY_APP_LOCK = "app_lock"
    private const val KEY_PARALLEL_FETCH = "parallel_fetch"
    private const val KEY_AUTO_UPDATE = "auto_update"
    private const val KEY_UPDATE_TOKEN = "update_token"

    /** Picture bytes on disk: thumbnails and the full-size pictures already opened. */
    private val IMAGE_STEPS = intArrayOf(300, 750, 1500, 3000, 6000)
    /** Video bytes on disk: anything watched is kept, so a rewatch is instant. */
    private val VIDEO_STEPS = intArrayOf(500, 1000, 2000, 4000, 8000)

    const val DEFAULT_IMAGE_MB = 1500
    const val DEFAULT_VIDEO_MB = 2000

    private fun prefs(): SharedPreferences? {
        val context = HotPicApp.instance ?: return null
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var imageCacheMb: Int
        get() = (prefs()?.getInt(KEY_IMAGE_MB, DEFAULT_IMAGE_MB) ?: DEFAULT_IMAGE_MB).coerceAtLeast(100)
        set(value) {
            prefs()?.edit()?.putInt(KEY_IMAGE_MB, value.coerceAtLeast(100))?.apply()
            DiskCache.forgetTrim()
        }

    var videoCacheMb: Int
        get() = (prefs()?.getInt(KEY_VIDEO_MB, DEFAULT_VIDEO_MB) ?: DEFAULT_VIDEO_MB).coerceAtLeast(100)
        set(value) {
            prefs()?.edit()?.putInt(KEY_VIDEO_MB, value.coerceAtLeast(100))?.apply()
            // The evictor's limit is fixed when the cache opens, so drop it and let
            // the next playback reopen it at the new size.
            MediaCache.release()
        }

    /** Some phones advertise a hardware video decoder that never draws a frame. */
    var softwareVideo: Boolean
        get() = prefs()?.getBoolean(KEY_SOFTWARE_VIDEO, false) ?: false
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_SOFTWARE_VIDEO, value)?.apply()
        }

    /** Look for a new release in the background (at most every few hours). */
    var autoUpdate: Boolean
        get() = prefs()?.getBoolean(KEY_AUTO_UPDATE, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_AUTO_UPDATE, value)?.apply()
        }

    /**
     * Optional GitHub token for a private repository.
     *
     * This repository is private, and GitHub answers 404 to anonymous requests for a
     * private repository — on purpose, so it cannot be discovered. A fine-grained token
     * limited to this repository with read-only contents is enough to check releases and
     * download the APK. Left blank, updates are only found for a public repository.
     */
    var updateToken: String
        get() = prefs()?.getString(KEY_UPDATE_TOKEN, "").orEmpty()
        set(value) {
            prefs()?.edit()?.putString(KEY_UPDATE_TOKEN, value.trim())?.apply()
        }

    /**
     * A search address that is known to work, with `%s` where the query goes.
     *
     * Discovered on the device the first time a search URL answers with albums, then
     * kept, so later searches cost exactly one request.
     */
    /** The numbered CDN that answered last time, so a restart need not probe again. */
    var liveCdn: String?
        get() = prefs()?.getString(KEY_LIVE_CDN, null)?.takeIf { it.isNotBlank() }
        set(value) {
            val editor = prefs()?.edit() ?: return
            if (value.isNullOrBlank()) editor.remove(KEY_LIVE_CDN) else editor.putString(KEY_LIVE_CDN, value)
            editor.apply()
        }

    var searchTemplate: String?
        get() = prefs()?.getString(KEY_SEARCH_TEMPLATE, null)
        set(value) {
            prefs()?.edit()?.putString(KEY_SEARCH_TEMPLATE, value)?.apply()
        }

    /**
     * Fetch one file over several connections.
     *
     * The CDN honours `Range`, and a phone with a fast link usually reaches its ceiling
     * per connection rather than in total; three ranges on one file is worth roughly
     * three times one connection. Off only for a network that dislikes it.
     */
    var parallelFetch: Boolean
        get() = prefs()?.getBoolean(KEY_PARALLEL_FETCH, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_PARALLEL_FETCH, value)?.apply()
        }

    /** Ask for fingerprint, face or PIN when the app comes back. Off unless asked. */
    var appLock: Boolean
        get() = prefs()?.getBoolean(KEY_APP_LOCK, false) ?: false
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_APP_LOCK, value)?.apply()
        }

    /**
     * Keep favourited albums on the phone, in private storage.
     *
     * On by default: a favourite is meant to still be there when the network is not. The
     * files never appear in the gallery or in `Download/`, and clearing the caches does
     * not touch them.
     */
    var offlineFavourites: Boolean
        get() = prefs()?.getBoolean(KEY_OFFLINE_FAVOURITES, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_OFFLINE_FAVOURITES, value)?.apply()
        }

    /** Read the next few albums before the user gets to them. */
    var preload: Boolean
        get() = prefs()?.getBoolean(KEY_PRELOAD, true) ?: true
        set(value) {
            prefs()?.edit()?.putBoolean(KEY_PRELOAD, value)?.apply()
        }

    fun nextImageStep(current: Int): Int = next(IMAGE_STEPS, current)

    fun nextVideoStep(current: Int): Int = next(VIDEO_STEPS, current)

    private fun next(steps: IntArray, current: Int): Int {
        for (step in steps) if (step > current) return step
        return steps.last()
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0) return "empty"
        val kb = bytes / 1024.0
        if (kb < 1024) return String.format(java.util.Locale.US, "%.0f KB", kb)
        val mb = kb / 1024.0
        if (mb < 1024) return String.format(java.util.Locale.US, "%.0f MB", mb)
        return String.format(java.util.Locale.US, "%.1f GB", mb / 1024.0)
    }
}
