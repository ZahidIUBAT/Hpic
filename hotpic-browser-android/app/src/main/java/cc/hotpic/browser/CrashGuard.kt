package cc.hotpic.browser

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Keeps the last crash on disk so the app can show it on the next start.
 *
 * The phone is the only place this app actually runs, so a crash report the
 * user can read (and copy) beats a log they cannot reach.
 */
object CrashGuard {

    private const val FILE_NAME = "last-crash.txt"
    private const val SHOWN_NAME = "last-crash.shown"
    private const val STAGE_NAME = "stage.txt"

    @Volatile
    private var installed = false

    @Volatile
    private var wroteThisProcess = false

    @Volatile
    private var appContext: Context? = null

    /**
     * Where the previous run stopped, if it never reached the home screen.
     * This also catches crashes the JVM handler cannot see (native WebView
     * failures, low-level aborts).
     */
    var previousStage: String? = null
        private set

    /** Rough marker of what the app was doing, included in every report. */
    @Volatile
    var stage: String = "start"
        private set

    fun note(value: String) {
        // Compare-and-write under one lock: two threads noting different stages could
        // otherwise leave the file describing a stage the app had already left, which is
        // exactly the line a crash report is read for.
        synchronized(this) {
            if (value == stage) return
            stage = value
            val context = appContext ?: return
            try {
                File(context.filesDir, STAGE_NAME).writeText(value)
            } catch (ignored: Throwable) {
                // Diagnostics only.
            }
        }
    }

    fun install(context: Context) {
        if (installed) return
        installed = true
        val app = context.applicationContext
        appContext = app
        previousStage = readPreviousStage(app)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                write(app, format(error, thread.name), append = wroteThisProcess)
            } catch (ignored: Throwable) {
                // Never let reporting itself crash the crash handler.
            }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun format(error: Throwable, threadName: String): String {
        return buildString {
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            append("HotPic ").append(BuildConfig.VERSION_NAME)
            append(" (").append(BuildConfig.VERSION_CODE).append(") crash\n")
            append(stamp).append('\n')
            append("Android ").append(Build.VERSION.RELEASE)
            append(" (API ").append(Build.VERSION.SDK_INT).append(")\n")
            append("Device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
            append("Thread: ").append(threadName).append('\n')
            append("Stage: ").append(stage).append('\n')
            append("Previous run stopped at: ").append(previousStage ?: "n/a").append("\n\n")
            append("== engine ==\n")
            append("ready: ").append(Repository.isReady).append('\n')
            append("error: ").append(Repository.initError ?: "none").append("\n\n")
            append("== stack ==\n")
            append(android.util.Log.getStackTraceString(error))
        }
    }

    /** Saves a throwable caught by the app itself (not by the JVM handler yet). */
    fun report(context: Context, error: Throwable) {
        try {
            write(context.applicationContext, format(error, Thread.currentThread().name), append = wroteThisProcess)
        } catch (ignored: Throwable) {
            // Nothing else we can do.
        }
    }

    /**
     * The first crash of a session is the interesting one; anything that follows
     * is usually a side effect of it, so it is appended instead of replacing it.
     */
    private fun write(app: Context, text: String, append: Boolean) {
        val file = File(app.filesDir, FILE_NAME)
        if (append && file.exists()) {
            val existing = try {
                file.readText()
            } catch (error: Throwable) {
                ""
            }
            file.writeText(existing + "\n\n== later in the same run ==\n" + text)
        } else {
            file.writeText(text)
        }
        wroteThisProcess = true
    }

    /**
     * Returns the report only the first time after a crash, so a one-off failure
     * does not keep blocking the app every launch. The text stays available from
     * the Diagnostics dialog afterwards.
     */
    private fun readPreviousStage(context: Context): String? {
        return try {
            val file = File(context.filesDir, STAGE_NAME)
            if (!file.exists()) return null
            val value = file.readText().trim()
            if (value.isEmpty() || value == "ready" || value == "home-visible") null else value
        } catch (error: Throwable) {
            null
        }
    }

    fun takeUnseenReport(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            val shown = File(context.filesDir, SHOWN_NAME)
            if (!file.exists()) return null
            val text = file.readText()
            val current = "HotPic ${BuildConfig.VERSION_NAME} ("
            if (!text.startsWith(current)) {
                // A report from an older build says nothing about this one.
                file.delete()
                shown.delete()
                return null
            }
            if (shown.exists() && shown.lastModified() >= file.lastModified()) return null
            shown.writeText("1")
            if (text.isBlank()) null else text
        } catch (error: Throwable) {
            null
        }
    }

    fun lastReport(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            if (!file.exists()) return null
            val text = file.readText()
            if (text.isBlank()) null else text
        } catch (error: Throwable) {
            null
        }
    }

    fun clear(context: Context) {
        try {
            File(context.filesDir, FILE_NAME).delete()
            File(context.filesDir, SHOWN_NAME).delete()
        } catch (error: Throwable) {
            // Nothing to do.
        }
    }
}
