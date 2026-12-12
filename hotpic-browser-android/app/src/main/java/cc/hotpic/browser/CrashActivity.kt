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
 * Deliberately dependency-free: no engine, no images, no theme tricks — it has
 * to work when everything else failed.
 */
class CrashActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_crash)

        val report = CrashGuard.lastReport(this) ?: "No report was saved."
        val text = findViewById<TextView>(R.id.report)
        text.text = report

        findViewById<Button>(R.id.btnCopy).setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            clipboard.setPrimaryClip(ClipData.newPlainText("HotPic crash", report))
            android.widget.Toast.makeText(this, "Report copied", android.widget.Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnRetry).setOnClickListener {
            CrashGuard.clear(this)
            startActivity(Intent(this, HomeActivity::class.java))
            finish()
        }

        findViewById<Button>(R.id.btnClose).setOnClickListener { finish() }
    }
}
