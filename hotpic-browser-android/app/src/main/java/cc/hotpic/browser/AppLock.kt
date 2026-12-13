package cc.hotpic.browser

import android.content.Context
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
 */
object AppLock {

    /** How many of this app's screens are visible right now. */
    private var visible = 0

    /** When true the app must ask before it may be used again. */
    private var pending = false

    /** Set the first time the app is created so a cold start also asks. */
    private var initialised = false

    fun noteVisible() {
        visible++
        if (!initialised) {
            initialised = true
            if (Settings.appLock) pending = true
        }
    }

    fun noteHidden() {
        visible = (visible - 1).coerceAtLeast(0)
        if (visible == 0 && Settings.appLock) pending = true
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
