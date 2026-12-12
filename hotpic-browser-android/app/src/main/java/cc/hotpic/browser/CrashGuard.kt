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

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        installed = true
        val app = context.applicationContext
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            try {
                File(app.filesDir, FILE_NAME).writeText(format(error, thread.name))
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
            append("Thread: ").append(threadName).append("\n\n")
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
            File(context.filesDir, FILE_NAME).writeText(format(error, Thread.currentThread().name))
        } catch (ignored: Throwable) {
            // Nothing else we can do.
        }
    }

    /**
     * Returns the report only the first time after a crash, so a one-off failure
     * does not keep blocking the app every launch. The text stays available from
     * the Diagnostics dialog afterwards.
     */
    fun takeUnseenReport(context: Context): String? {
        return try {
            val file = File(context.filesDir, FILE_NAME)
            val shown = File(context.filesDir, SHOWN_NAME)
            if (!file.exists()) return null
            if (shown.exists() && shown.lastModified() >= file.lastModified()) return null
            val text = file.readText()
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
