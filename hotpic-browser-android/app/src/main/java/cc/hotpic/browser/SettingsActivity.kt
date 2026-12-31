package cc.hotpic.browser

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import java.util.concurrent.Executors

/**
 * Storage and playback settings.
 *
 * The caches are the reason the app feels fast, so they are worth showing: how much
 * is on disk, how much may be, and one tap to get the space back.
 */
class SettingsActivity : Activity() {

    private lateinit var imageUsage: TextView
    private lateinit var videoUsage: TextView
    private lateinit var cacheNote: TextView
    private lateinit var offlineUsage: TextView
    private lateinit var updateStatus: TextView
    private lateinit var tokenStatus: TextView
    private val worker = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("settings-screen")
        setContentView(R.layout.activity_settings)

        imageUsage = findViewById(R.id.imageUsage)
        videoUsage = findViewById(R.id.videoUsage)
        cacheNote = findViewById(R.id.cacheNote)
        offlineUsage = findViewById(R.id.offlineUsage)
        updateStatus = findViewById(R.id.updateStatus)
        tokenStatus = findViewById(R.id.tokenStatus)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<Button>(R.id.btnImageLimit).setOnClickListener {
            chooseLimit(
                title = "Pictures on disk",
                current = Settings.imageCacheMb,
                steps = intArrayOf(300, 750, 1500, 3000, 6000)
            ) { chosen ->
                Settings.imageCacheMb = chosen
                refresh()
                worker.execute {
                    // Apply the new ceiling now rather than at the next write.
                    DiskCache.trimNow()
                }
            }
        }

        findViewById<Button>(R.id.btnVideoLimit).setOnClickListener {
            chooseLimit(
                title = "Videos on disk",
                current = Settings.videoCacheMb,
                steps = intArrayOf(500, 1000, 2000, 4000, 8000)
            ) { chosen ->
                Settings.videoCacheMb = chosen
                refresh()
            }
        }

        findViewById<Button>(R.id.btnClearPictures).setOnClickListener {
            confirm("Clear the picture cache?") {
                DiskCache.clear()
                Thumbs.forget()
                refresh()
                toast("Pictures cleared")
            }
        }

        findViewById<Button>(R.id.btnClearVideos).setOnClickListener {
            confirm("Clear the video cache?") {
                MediaCache.clear()
                Clips.clear(this)
                refresh()
                toast("Videos cleared")
            }
        }

        // Playback positions are a convenience, not a cache, so they are forgotten on
        // their own terms rather than by "clear every cache".
        findViewById<Button>(R.id.btnClearResume).setOnClickListener {
            val kept = Resume.count()
            if (kept == 0) {
                toast("No saved positions")
                return@setOnClickListener
            }
            confirm("Forget where you stopped in $kept clip${if (kept == 1) "" else "s"}?", "Forget") {
                Resume.clear()
                refresh()
                toast("Positions forgotten")
            }
        }

        findViewById<Button>(R.id.btnClearAll).setOnClickListener {
            confirm("Clear every cache?") {
                DiskCache.clear()
                MediaCache.clear()
                Clips.clear(this)
                Thumbs.forget()
                refresh()
                toast("Cache cleared")
            }
        }

        val parallel = findViewById<CheckBox>(R.id.checkParallel)
        parallel.isChecked = Settings.parallelFetch
        parallel.setOnCheckedChangeListener { _, checked -> Settings.parallelFetch = checked }

        val lock = findViewById<CheckBox>(R.id.checkLock)
        val lockNote = findViewById<TextView>(R.id.lockNote)
        fun paintLock() {
            lock.isChecked = Settings.appLock
            lockNote.text = if (Settings.appLock) {
                "On. The app asks when it comes back to the front."
            } else {
                AppLock.echo(this)
            }
        }
        paintLock()
        lock.setOnCheckedChangeListener { _, checked ->
            if (checked && !AppLock.canUse(this)) {
                lock.isChecked = false
                toast(AppLock.echo(this))
                return@setOnCheckedChangeListener
            }
            Settings.appLock = checked
            if (checked) AppLock.markUnlocked()
            // Applies to this window immediately; every other screen picks it up when it
            // starts, so turning the lock off does not need a restart.
            AppLock.secure(this)
            paintLock()
            toast(if (checked) "App lock on" else "App lock off")
        }

        val software = findViewById<CheckBox>(R.id.checkSoftware)
        software.isChecked = Settings.softwareVideo
        software.setOnCheckedChangeListener { _, checked ->
            Settings.softwareVideo = checked
            toast(if (checked) "Software decoding on" else "Software decoding off")
        }

        val offline = findViewById<CheckBox>(R.id.checkOffline)
        offline.isChecked = Settings.offlineFavourites
        offline.setOnCheckedChangeListener { _, checked ->
            Settings.offlineFavourites = checked
            if (checked) Offline.resume(this)
            toast(if (checked) "Favourites are kept on the phone" else "Favourites stay online only")
        }
        findViewById<Button>(R.id.btnOfflinePrune).setOnClickListener {
            worker.execute {
                val gone = Offline.removeUnfavourited()
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    toast(if (gone > 0) "Removed $gone album${if (gone == 1) "" else "s"}" else "Nothing to remove")
                    refresh()
                }
            }
        }
        findViewById<Button>(R.id.btnClearOffline).setOnClickListener {
            confirm("Remove every offline copy?") {
                worker.execute {
                    val gone = Offline.removeAll()
                    runOnUiThread {
                        if (isFinishing || isDestroyed) return@runOnUiThread
                        toast(if (gone > 0) "Removed $gone album${if (gone == 1) "" else "s"}" else "Nothing to remove")
                        refresh()
                    }
                }
            }
        }

        val updates = findViewById<CheckBox>(R.id.checkUpdates)
        updates.isChecked = Settings.autoUpdate
        updates.setOnCheckedChangeListener { _, checked -> Settings.autoUpdate = checked }
        updateStatus.text = "This build: ${Updater.currentVersion()}"
        findViewById<Button>(R.id.btnCheckUpdates).setOnClickListener { checkForUpdates() }
        findViewById<Button>(R.id.btnUpdateToken).setOnClickListener { askForToken() }
        findViewById<Button>(R.id.btnReleasesPage).setOnClickListener { openReleases() }
        showTokenState()

        val preload = findViewById<CheckBox>(R.id.checkPreload)
        preload.isChecked = Settings.preload
        preload.setOnCheckedChangeListener { _, checked -> Settings.preload = checked }

        refresh()
    }

    override fun onDestroy() {
        worker.shutdownNow()
        super.onDestroy()
    }

    private fun chooseLimit(
        title: String,
        current: Int,
        steps: IntArray,
        apply: (Int) -> Unit
    ) {
        val labels = steps.map { mb ->
            val gb = mb / 1024f
            val size = if (mb >= 1024) String.format(java.util.Locale.US, "%.1f GB", gb)
            else "$mb MB"
            if (mb == current) "$size  (current)" else size
        }.toTypedArray()
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(title)
            .setItems(labels) { _, which -> apply(steps[which]) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirm(message: String, positive: String = "Clear", run: () -> Unit) {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle(message)
            .setPositiveButton(positive) { _, _ -> run() }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    /** Sizes are measured on disk, so they happen off the main thread. */
    private fun refresh() {
        val imageLimit = Settings.imageCacheMb
        val videoLimit = Settings.videoCacheMb
        imageUsage.text = "Up to ${Settings.formatBytes(imageLimit.toLong() * 1024 * 1024)}…"
        videoUsage.text = "Up to ${Settings.formatBytes(videoLimit.toLong() * 1024 * 1024)}…"
        worker.execute {
            val pictures = DiskCache.sizeBytes()
            val count = DiskCache.count()
            val videos = MediaCache.sizeBytes() + Clips.sizeBytes(this@SettingsActivity)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                imageUsage.text =
                    "${Settings.formatBytes(pictures)} used of " +
                        Settings.formatBytes(imageLimit.toLong() * 1024 * 1024) +
                        "  ·  $count files"
                videoUsage.text =
                    "${Settings.formatBytes(videos)} used of " +
                        Settings.formatBytes(videoLimit.toLong() * 1024 * 1024)
                val offlineAlbums = Offline.albumCount()
                val offlineBytes = Offline.totalBytes()
                offlineUsage.text = if (offlineAlbums <= 0) {
                    "No albums saved offline yet — starring one saves it."
                } else {
                    "$offlineAlbums album${if (offlineAlbums == 1) "" else "s"} kept offline · " +
                        Settings.formatBytes(offlineBytes) + " · private to this app"
                }
                cacheNote.text =
                    "Clearing a cache never touches what you downloaded: those files live in " +
                        "Download/HotPic and stay until you delete them."
            }
        }
    }

    private fun showTokenState() {
        tokenStatus.text = if (Settings.updateToken.isBlank()) {
            "No access token — only a public repository can be checked."
        } else {
            "Access token saved — private repository updates work."
        }
    }

    private fun askForToken() {
        val input = android.widget.EditText(this)
        input.setSingleLine(true)
        input.hint = "github_pat_…"
        input.setText(Settings.updateToken)
        val pad = (16 * resources.displayMetrics.density).toInt()
        input.setPadding(pad, pad, pad, pad)
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("GitHub access token")
            .setMessage("A fine-grained token for ZahidIUBAT/Hpic with read-only Contents.")
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                Settings.updateToken = input.text.toString()
                showTokenState()
                updateStatus.text = "Checking…"
                // Prove the token immediately instead of leaving the old error on screen.
                checkForUpdates()
            }
            .setNeutralButton("Clear") { _, _ ->
                Settings.updateToken = ""
                showTokenState()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openReleases() {
        try {
            startActivity(
                Intent(Intent.ACTION_VIEW, android.net.Uri.parse(RELEASES_PAGE))
            )
        } catch (error: Throwable) {
            toast("No browser answered")
        }
    }

    private fun checkForUpdates() {
        updateStatus.text = "Checking GitHub…"
        Updater.check(this) { release, problem ->
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (release != null) {
                    updateStatus.text = "Version ${release.version} is available"
                    promptUpdate(release)
                } else {
                    updateStatus.text = "Up to date (${Updater.currentVersion()})"
                    if (problem != null) updateStatus.text = "Couldn't check: $problem"
                }
            }
        }
    }

    private fun promptUpdate(release: Updater.Release) {
        AlertDialog.Builder(this, R.style.HotPicDialog)
            .setTitle("Update ${release.version} available")
            .setMessage(release.notes.ifBlank { "A newer build is published on GitHub." })
            .setPositiveButton("Download & install") { _, _ -> installUpdate(release) }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun installUpdate(release: Updater.Release) {
        if (!Updater.canInstall(this)) {
            Updater.askForInstallPermission(this)
            toast("Allow installs from HotPic, then tap Check now again")
            return
        }
        updateStatus.text = "Downloading ${release.version}…"
        Updater.download(
            context = this,
            release = release,
            progress = { written, total ->
                runOnUiThread {
                    if (!isFinishing) updateStatus.text = Updater.sizeLabel(written, total)
                }
            },
            done = { file ->
                runOnUiThread {
                    updateStatus.text = "Version ${release.version} downloaded"
                    Updater.install(this, file)
                }
            },
            fail = { message ->
                runOnUiThread { updateStatus.text = "Download failed: $message" }
            }
        )
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_SHORT).show()
    }

    companion object {
        private const val RELEASES_PAGE = "https://github.com/ZahidIUBAT/Hpic/releases"

        fun open(activity: Activity) {
            try {
                activity.startActivity(Intent(activity, SettingsActivity::class.java))
            } catch (error: Throwable) {
                CrashGuard.note("settings-open-failed")
            }
        }
    }
}
