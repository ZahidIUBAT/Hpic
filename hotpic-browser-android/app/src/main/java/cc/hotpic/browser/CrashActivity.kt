package cc.hotpic.browser

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

/**
 * Shows the previous crash so it can be read or copied on the phone itself.
 *
 * This is a separate activity on purpose: the home screen may have failed while
 * inflating, and calling setContentView twice in one activity is not safe (the
 * window replaces the content through a transition, so the new views are not in
 * the hierarchy yet).
 */
class CrashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.note("crash-screen")
        setContentView(R.layout.activity_crash)

        val report = CrashGuard.lastReport(this) ?: "No report was saved."
        val text = findViewById<TextView>(R.id.report)
        if (text != null) text.text = report

        findViewById<Button>(R.id.btnCopy)?.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("HotPic crash", report))
            android.widget.Toast.makeText(this, "Report copied", android.widget.Toast.LENGTH_SHORT).show()
        }

        val retry = {
            CrashGuard.clear(this)
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }
        findViewById<Button>(R.id.btnRetry)?.setOnClickListener { retry() }
        findViewById<Button>(R.id.btnClose)?.setOnClickListener { retry() }
    }
}
