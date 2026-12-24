package cc.hotpic.browser

import android.app.Activity
import android.app.Application
import android.app.Application.ActivityLifecycleCallbacks
import android.webkit.WebSettings
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

class HotPicApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        // First thing in the process: catch a crash and keep it on disk.
        CrashGuard.install(this)
        CrashGuard.note("app-start")
        try {
            instance = this
            DownloadStore.attach(this)
        } catch (error: Throwable) {
            CrashGuard.report(this, error)
        }
        // Anything favourited but not finished being saved is picked up again here.
        try {
            Offline.resume(this)
        } catch (error: Throwable) {
            CrashGuard.note("offline-resume-failed")
        }
        // The lock cares about the whole app, not one screen: it is armed when the last
        // of these screens goes away and asked for when one comes back.
        try {
            registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
                override fun onActivityStarted(activity: android.app.Activity) {
                    AppLock.noteVisible()
                }

                override fun onActivityStopped(activity: android.app.Activity) {
                    AppLock.noteHidden()
                }

                override fun onActivityCreated(activity: android.app.Activity, state: android.os.Bundle?) = Unit
                override fun onActivityResumed(activity: android.app.Activity) = Unit
                override fun onActivityPaused(activity: android.app.Activity) = Unit
                override fun onActivitySaveInstanceState(activity: android.app.Activity, state: android.os.Bundle) = Unit
                override fun onActivityDestroyed(activity: android.app.Activity) = Unit
            })
        } catch (error: Throwable) {
            CrashGuard.note("app-lock-callbacks-failed")
        }
    }

    /** Same UA the WebView uses, so image CDNs treat us like the browser. */
    val userAgent: String by lazy {
        val base = try {
            WebSettings.getDefaultUserAgent(this)
        } catch (error: Throwable) {
            "Mozilla/5.0 (Linux; Android)"
        }
        "$base HotPicBrowser/${BuildConfig.VERSION_NAME}"
    }

    override fun newImageLoader(): ImageLoader {
        val client = OkHttpClient.Builder()
            // Thumbnails must fail fast: a blocked host otherwise holds a queue
            // slot for half a minute and the grid stays blank.
            .connectTimeout(7, TimeUnit.SECONDS)
            .readTimeout(12, TimeUnit.SECONDS)
            .callTimeout(20, TimeUnit.SECONDS)
            .followRedirects(true)
            .addInterceptor { chain ->
                val original = chain.request()
                val builder = original.newBuilder()
                    .header("User-Agent", userAgent)
                    .header("Accept", "image/avif,image/webp,image/*,*/*;q=0.8")
                // Callers set the Referer to the HotPic page that exposed the media;
                // the CDN rejects a bare or site-root referer.
                if (original.header("Referer").isNullOrBlank()) {
                    builder.header("Referer", Trust.HOME_URL)
                }
                chain.proceed(builder.build())
            }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(client)
            .crossfade(true)
            .build()
    }

    companion object {
        @Volatile
        var instance: HotPicApp? = null

        fun userAgentOf(context: android.content.Context): String {
            instance?.let { return it.userAgent }
            return try {
                WebSettings.getDefaultUserAgent(context)
            } catch (error: Throwable) {
                "Mozilla/5.0 (Linux; Android)"
            }
        }
    }
}
