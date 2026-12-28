package cc.hotpic.browser

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * In-app updates.
 *
 * The releases in this repository are the distribution channel, so the app asks GitHub
 * for the newest release, compares its tag with the version it was built as, and — when
 * something is newer — downloads the `-release.apk` and hands it to the package
 * installer. Android will still ask the user to confirm the install (and once, for
 * permission to install from HotPic); that part cannot be automated without a system
 * signature.
 */
object Updater {

    data class Release(
        val tag: String,
        val version: String,
        val apkUrl: String,
        val apkSize: Long,
        val notes: String,
        /** Needed to download the asset of a private repository, see [openStream]. */
        val assetId: Long = 0L
    )

    private const val OWNER = "ZahidIUBAT"
    private const val REPO = "Hpic"
    private const val API = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    private const val PREFS_CHECKED = "update_checked_at"
    private const val PREFS_SKIPPED = "update_skipped_tag"
    private const val CHECK_EVERY_MS = 6L * 60L * 60L * 1000L
    private const val MAX_NOTES = 1400

    private val work = Executors.newFixedThreadPool(2)
    private val client by lazy {
        Http.client.newBuilder()
            .readTimeout(45, TimeUnit.SECONDS)
            .build()
    }

    /** Redirects are followed by hand: the signed download URL rejects our headers. */
    private val redirects by lazy {
        client.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
    }

    fun currentVersion(): String = BuildConfig.VERSION_NAME.substringBefore("-")

    private fun prefs(context: Context) = Settings.prefs(context.applicationContext)

    fun shouldAutoCheck(context: Context): Boolean {
        if (!Settings.autoUpdate) return false
        val last = prefs(context).getLong(PREFS_CHECKED, 0L)
        return System.currentTimeMillis() - last > CHECK_EVERY_MS
    }

    fun skipped(context: Context): String? = prefs(context).getString(PREFS_SKIPPED, null)

    fun skip(context: Context, tag: String) {
        prefs(context).edit().putString(PREFS_SKIPPED, tag).apply()
    }

    /** Checks the newest release; [release] is null when this build is already current. */
    fun check(context: Context, callback: (Release?, String?) -> Unit) {
        val app = context.applicationContext
        work.execute {
            var release: Release? = null
            var problem: String? = null
            try {
                fun apiRequest(withToken: Boolean): Request {
                    val builder = Request.Builder()
                        .url(API)
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
                    val token = Settings.updateToken
                    if (withToken && token.isNotBlank()) {
                        builder.header("Authorization", "Bearer " + token)
                    }
                    return builder.build()
                }
                var call = client.newCall(apiRequest(withToken = true)).execute()
                if (!call.isSuccessful && (call.code == 401 || call.code == 403) &&
                    Settings.updateToken.isNotBlank()
                ) {
                    // The repository has been made public while an old token is still
                    // stored. A revoked token must not hide every release, so ask again
                    // without it.
                    call.close()
                    crashNote("update-check-anonymous")
                    call = client.newCall(apiRequest(withToken = false)).execute()
                }
                call.use { response ->
                    if (!response.isSuccessful) {
                        problem = when (response.code) {
                            404 -> "GitHub can't see this repository. It is private, so it needs " +
                                "a read-only token in Settings → Updates (or make the repo public)."
                            401, 403 -> "GitHub refused the token (HTTP ${response.code})."
                            else -> "GitHub answered HTTP ${response.code}"
                        }
                        return@use
                    }
                    val body = response.body?.string().orEmpty()
                    if (body.isBlank()) {
                        problem = "Empty answer from GitHub"
                        return@use
                    }
                    val json = JSONObject(body)
                    val tag = json.optString("tag_name").trim()
                    val version = tag.removePrefix("v").removePrefix("V")
                    val assets = json.optJSONArray("assets")
                    var url = ""
                    var size = 0L
                    var assetId = 0L
                    if (assets != null) {
                        for (index in 0 until assets.length()) {
                            val asset = assets.optJSONObject(index) ?: continue
                            val name = asset.optString("name")
                            if (!name.endsWith("-release.apk", ignoreCase = true)) continue
                            url = asset.optString("browser_download_url")
                            size = asset.optLong("size", 0L)
                            assetId = asset.optLong("id", 0L)
                            break
                        }
                    }
                    if (version.isBlank() || url.isBlank()) {
                        problem = "No release APK published yet"
                        return@use
                    }
                    prefs(app).edit()
                        .putLong(PREFS_CHECKED, System.currentTimeMillis())
                        .apply()
                    if (isNewer(version, currentVersion())) {
                        release = Release(
                            tag = tag,
                            version = version,
                            apkUrl = url,
                            apkSize = size,
                            notes = trimNotes(json.optString("body")),
                            assetId = assetId
                        )
                    }
                }
            } catch (error: Throwable) {
                problem = error.message ?: error.javaClass.simpleName
            }
            val found = release
            val failure = problem
            CrashGuard.note("update-check")
            callback(found, failure)
        }
    }

    /** Semantic-ish compare: 1.5.2 beats 1.5.1, and 1.10 beats 1.9. */
    fun isNewer(candidate: String, current: String): Boolean {
        val left = numbers(candidate)
        val right = numbers(current)
        val size = maxOf(left.size, right.size)
        for (index in 0 until size) {
            val a = left.getOrElse(index) { 0 }
            val b = right.getOrElse(index) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun numbers(version: String): List<Int> =
        version.split('.', '-', '+').mapNotNull { part -> part.toIntOrNull() }

    private fun trimNotes(raw: String): String {
        val text = raw.trim()
        if (text.length <= MAX_NOTES) return text
        return text.take(MAX_NOTES).trimEnd() + "…"
    }

    /** Downloads the release APK into the cache; [done] gets the file. */
    fun download(
        context: Context,
        release: Release,
        progress: (written: Long, total: Long) -> Unit,
        done: (File) -> Unit,
        fail: (String) -> Unit
    ) {
        val app = context.applicationContext
        work.execute {
            val folder = File(app.cacheDir, "updates").apply { mkdirs() }
            val name = "HotPicBrowser-${release.version}.apk"
            val target = File(folder, name)
            val part = File(folder, "$name.part")
            var failure: String? = null
            try {
                // A private repository's browser_download_url answers 404 even with a
                // token; the asset has to come through the API, which redirects to a
                // short-lived signed URL.
                val token = Settings.updateToken
                val viaApi = token.isNotBlank() && release.assetId > 0L
                val apiUrl =
                    "https://api.github.com/repos/$OWNER/$REPO/releases/assets/${release.assetId}"
                var problem = if (viaApi) {
                    fetchInto(apiUrl, withAuth = true, part = part, release = release, progress = progress)
                } else {
                    fetchInto(release.apkUrl, withAuth = false, part = part, release = release, progress = progress)
                }
                if (problem != null && viaApi) {
                    // Same story as the check: a stale token against a public repository.
                    part.delete()
                    crashNote("update-download-anonymous")
                    val plain = fetchInto(
                        release.apkUrl,
                        withAuth = false,
                        part = part,
                        release = release,
                        progress = progress
                    )
                    problem = if (plain == null) null else "$problem / $plain"
                    if (problem == null) failure = null
                }
                failure = problem ?: failure
                if (failure == null) {
                    val verdict = apkProblem(app, part)
                    if (verdict != null) {
                        failure = verdict
                    } else {
                        if (target.exists()) target.delete()
                        if (!part.renameTo(target)) {
                            part.copyTo(target, overwrite = true)
                            part.delete()
                        }
                    }
                }
            } catch (error: Throwable) {
                failure = error.message ?: error.javaClass.simpleName
            }
            val problem = failure
            if (problem != null) {
                part.delete()
                fail(problem)
            } else {
                done(target)
            }
        }
    }

    /**
     * Streams an APK into [part]. Returns null on success, or the reason it failed.
     *
     * Kept separate from [download] so the same file can be attempted twice — once through
     * the private-repository API, once as a plain public asset — without duplicating the
     * copy loop.
     */
    private fun fetchInto(
        url: String,
        withAuth: Boolean,
        part: File,
        release: Release,
        progress: (written: Long, total: Long) -> Unit
    ): String? {
        return try {
            openStream(url, withAuth).use { response ->
                if (!response.isSuccessful) {
                    return if (response.code == 404 && withAuth) {
                        "HTTP 404 - the release asset is not reachable with this token"
                    } else {
                        "HTTP ${response.code}"
                    }
                }
                val body = response.body ?: return "empty answer"
                val total = body.contentLength().takeIf { it > 0 } ?: release.apkSize
                var written = 0L
                body.byteStream().use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(128 * 1024)
                        var last = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read <= 0) break
                            output.write(buffer, 0, read)
                            written += read
                            val now = System.currentTimeMillis()
                            if (now - last > 350) {
                                last = now
                                progress(written, total)
                            }
                        }
                    }
                }
                if (written <= 0L) return "empty file"
                progress(written, total)
                null
            }
        } catch (error: Throwable) {
            error.message ?: error.javaClass.simpleName
        }
    }

    private fun crashNote(stage: String) {
        try {
            CrashGuard.note(stage)
        } catch (error: Throwable) {
            // Diagnostics is best-effort.
        }
    }

    /**
     * Opens the byte stream for an APK, following redirects by hand.
     *
     * The first hop carries the token; every later hop is a signed storage URL that
     * rejects a request with an Authorization header, so the header is dropped there.
     */
    private fun openStream(url: String, withAuth: Boolean): okhttp3.Response {
        var current = url
        var auth = withAuth
        var hops = 0
        while (true) {
            val builder = Request.Builder()
                .url(current)
                .header("Accept", "application/octet-stream")
                .header("User-Agent", "HotPicBrowser/${BuildConfig.VERSION_NAME}")
            if (auth) builder.header("Authorization", "Bearer " + Settings.updateToken)
            val response = redirects.newCall(builder.build()).execute()
            if (!response.isRedirect) return response
            val location = response.header("Location")
            try {
                response.close()
            } catch (ignored: Throwable) {
                // Already consumed.
            }
            if (location.isNullOrBlank() || hops >= 6) {
                throw java.io.IOException("the download redirected too many times")
            }
            current = location
            auth = false
            hops++
        }
    }

    /**
     * What is wrong with this file as an update, or null when it looks like one.
     *
     * Two bytes of ZIP magic say "this is an archive", which an error page saved as .apk
     * also is. The manifest is read instead: the package has to be this app, and the
     * version code has to be higher than the one installed — an update that Android would
     * refuse is worth refusing here, with a sentence, rather than at the installer.
     *
     * It is a preflight, not a seal: Android still checks the signature, and that check is
     * the one that matters.
     */
    @Suppress("DEPRECATION")
    private fun apkProblem(context: Context, file: File): String? {
        if (!looksLikeApk(file)) return "that download wasn't an APK"
        return try {
            val manager = context.packageManager
            val archive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                manager.getPackageArchiveInfo(
                    file.absolutePath,
                    android.content.pm.PackageManager.PackageInfoFlags.of(0L)
                )
            } else {
                manager.getPackageArchiveInfo(file.absolutePath, 0)
            } ?: return "that download wasn't an APK"
            if (archive.packageName != context.packageName) {
                return "that APK is for another app (${archive.packageName})"
            }
            val installed = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    manager.getPackageInfo(context.packageName, 0).longVersionCode
                } else {
                    manager.getPackageInfo(context.packageName, 0).versionCode.toLong()
                }
            } catch (error: Throwable) {
                0L
            }
            val offered = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archive.longVersionCode
            } else {
                archive.versionCode.toLong()
            }
            if (offered <= installed) "that APK (version $offered) is not newer than this one ($installed)"
            else null
        } catch (error: Throwable) {
            "could not read that APK"
        }
    }

    /** A block page or an error document has no business being installed. */
    private fun looksLikeApk(file: File): Boolean {
        return try {
            file.inputStream().use { stream ->
                val head = ByteArray(2)
                stream.read(head) == 2 && head[0] == 'P'.code.toByte() && head[1] == 'K'.code.toByte()
            }
        } catch (error: Throwable) {
            false
        }
    }

    fun apkUri(context: Context, file: File): Uri = Provided.uri(context, file)

    fun canInstall(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                context.packageManager.canRequestPackageInstalls()
            } catch (error: Throwable) {
                true
            }
        } else {
            true
        }
    }

    /** Opens the one system screen that lets this app install packages. */
    fun askForInstallPermission(context: Context) {
        try {
            val intent = Intent(
                AndroidSettings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:" + context.packageName)
            )
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (error: Throwable) {
            CrashGuard.note("install-permission-screen-failed")
        }
    }

    fun install(context: Context, file: File) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
                .setDataAndType(apkUri(context, file), "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (error: Throwable) {
            CrashGuard.note("install-intent-failed")
        }
    }

    fun sizeLabel(bytes: Long, total: Long): String {
        val have = String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        if (total <= 0L) return "Downloading… $have"
        val percent = (bytes * 100 / total).coerceIn(0, 100)
        return "Downloading… $percent%  ($have of ${String.format(Locale.US, "%.1f MB", total / (1024.0 * 1024.0))})"
    }
}
