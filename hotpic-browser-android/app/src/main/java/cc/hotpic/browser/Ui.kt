package cc.hotpic.browser

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.widget.ImageView
import android.widget.Toast
import java.util.Locale

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

fun Context.toast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    if (bytes < 1024L) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.US, "%.0f kB", kb)
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.US, "%.1f MB", mb)
    return String.format(Locale.US, "%.2f GB", mb / 1024.0)
}

fun plural(count: Int, singular: String, plural: String): String {
    return if (count == 1) "$count $singular" else "$count $plural"
}

fun ImageView.showPlaceholder() {
    setImageDrawable(ColorDrawable(Color.parseColor("#1B1B23")))
}

fun hostLabel(url: String?): String {
    val host = Trust.hostOf(url) ?: return ""
    return if (host.startsWith("www.")) host.substring(4) else host
}
