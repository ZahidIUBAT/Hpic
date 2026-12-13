package cc.hotpic.browser

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * One FileProvider for everything the app hands to other apps: saved clips for the
 * system player and update APKs for the package installer. The authority is declared
 * in the manifest as `${applicationId}.files`.
 */
object Provided {

    private const val SUFFIX = ".files"

    fun uri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, context.packageName + SUFFIX, file)
}
