package cc.hotpic.browser

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Build
import android.view.WindowManager
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * The app lock.
 *
 * Off by default. When it is on, the app asks for the phone's fingerprint, face or
 * device PIN whenever it comes back to the foreground after being away — not when moving
 * between its own screens, because that would be a prompt every other tap.
 *
 * The prompt is the system's own ([BiometricPrompt]), so nothing about the fingerprint is
 * handled by this app: it only learns "yes" or "no".
 *
 * Hardening, in the order it matters:
 *
 * 1. **Every screen is behind the lock, not just the home grid.** The other screens cannot
 *    be started from outside the app, but Android restores the top screen from the recents
 *    task after a process death, so the album or reader could come back without the home
 *    screen ever being created. [enforce] sends any such screen back to home, which asks.
 * 2. **Nothing is visible while locked.** With the lock on, every window gets
 *    `FLAG_SECURE`, so the task switcher shows a blank card instead of the albums behind
 *    the prompt, and screenshots and screen recordings are refused.
 * 3. **Dismissing the prompt leaves nothing behind** — the whole task finishes (see
 *    `HomeActivity.askForUnlock`).
 * 4. **A cold start always asks**, even if the process was killed and recreated.
 */
object AppLock {

    /**
     * The screens of this app that are visible right now, by identity.
     *
     * This was a plain counter, which assumed every start was answered by exactly one stop.
     * One missing stop left it stuck above zero and the lock silently stopped arming; one
     * extra stop zeroed it while the app was still on screen and locked the user out
     * mid-task. A set cannot drift: a start is an idempotent add, a stop an idempotent
     * remove.
     */
    private val visible = HashSet<Activity>()

    /** When true the app must ask before it may be used again. */
    @Volatile
    private var pending = false

    /** Set the first time the app is created so a cold start also asks. */
    private var initialised = false

    fun noteVisible(activity: Activity?) {
        if (activity != null) synchronized(visible) { visible.add(activity) }
        if (!initialised) {
            initialised = true
            if (Settings.appLock) pending = true
        }
    }

    fun noteHidden(activity: Activity?) {
        if (activity != null) synchronized(visible) { visible.remove(activity) }
        val anyVisible = synchronized(visible) { visible.isNotEmpty() }
        if (!anyVisible && Settings.appLock) pending = true
    }

    /**
     * The screen went off.
     *
     * `onStop` covers the normal case, but a phone can sleep while this app is still
     * "started" (split screen, a translucent system dialog on top), which would otherwise
     * keep the app unlocked across a pocket-and-wake.
     */
    fun noteScreenOff() {
        if (Settings.appLock) pending = true
    }

    /** True when a prompt is owed (enabled and the app has been away). */
    fun shouldPrompt(): Boolean {
        if (!Settings.appLock) {
            pending = false
            return false
        }
        return pending
    }

    fun markUnlocked() {
        pending = false
    }

    /** True when the app should not be usable until the prompt is answered. */
    fun needsUnlock(): Boolean = Settings.appLock && pending

    /**
     * Marks a window private while the lock is on.
     *
     * Called for every screen as it starts, so the protection applies to whatever the user
     * was last looking at — which is the screen the task switcher would otherwise show.
     */
    fun secure(activity: Activity) {
        if (activity.isFinishing || activity.isDestroyed) return
        try {
            val window = activity.window ?: return
            if (Settings.appLock) {
                window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
            } else {
                window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        } catch (error: Throwable) {
            CrashGuard.note("lock-secure-failed")
        }
    }

    /**
     * Sends a screen that is not the home screen back home when an unlock is owed.
     *
     * The home screen is the only one that can show [BiometricPrompt] — the others are
     * plain `Activity`s — and it is also the only screen the lock was ever asked on. This
     * is what closes the recents-restore hole: a restored album screen is replaced by the
     * home screen, which immediately asks.
     *
     * @return true when the caller has been superseded and should not continue.
     */
    fun enforce(activity: Activity): Boolean {
        if (!needsUnlock()) return false
        if (activity is HomeActivity) return false
        if (activity.isFinishing || activity.isDestroyed) return true
        return try {
            activity.startActivity(
                Intent(activity, HomeActivity::class.java).addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                )
            )
            activity.finish()
            true
        } catch (error: Throwable) {
            CrashGuard.note("lock-enforce-failed")
            // Nothing safe to do but close the screen that should not be visible.
            activity.finish()
            true
        }
    }

    /**
     * Allowed authenticators, by Android version.
     *
     * Combining the sensor with the device PIN is only supported from API 30; asking for
     * that pair on Android 8–10 makes the library throw, so older phones get the sensor
     * alone (and are told so when nothing is enrolled).
     */
    private fun allowed(): Int =
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            BiometricManager.Authenticators.BIOMETRIC_WEAK or
                BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_WEAK
        }

    /** True when this phone can actually do it; false means the toggle must say why. */
    fun canUse(context: Context): Boolean {
        val manager = BiometricManager.from(context)
        return manager.canAuthenticate(allowed()) == BiometricManager.BIOMETRIC_SUCCESS
    }

    fun echo(context: Context): String {
        val manager = BiometricManager.from(context)
        return when (manager.canAuthenticate(allowed())) {
            BiometricManager.BIOMETRIC_SUCCESS -> "Ready — fingerprint, face or PIN"
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> "This phone has no fingerprint or face sensor"
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> "The sensor is not available right now"
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> "No fingerprint or PIN is set up on this phone"
            else -> "This phone cannot use the app lock"
        }
    }

    /**
     * Asks for the system check. [onDismissed] runs when the user backs out or fails;
     * the caller decides whether that closes the screen.
     */
    fun request(
        activity: FragmentActivity,
        onUnlocked: () -> Unit,
        onDismissed: () -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val prompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    markUnlocked()
                    onUnlocked()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    onDismissed()
                }

                override fun onAuthenticationFailed() {
                    // A single wrong finger is not the end; the system keeps the prompt up.
                }
            }
        )
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle("HotPic Browser is locked")
            .setSubtitle("Unlock with your fingerprint, face or PIN")
            .setAllowedAuthenticators(allowed())
        // Below API 30 the sensor stands alone, and a prompt without the device-PIN
        // fallback must offer a cancel button of its own.
        if (android.os.Build.VERSION.SDK_INT < 30) {
            builder.setNegativeButtonText("Cancel")
        }
        val info = builder.build()
        try {
            prompt.authenticate(info)
        } catch (error: Throwable) {
            // A phone that reports support but refuses the prompt must not crash the app.
            CrashGuard.note("lock-prompt-failed")
            onDismissed()
        }
    }
}
