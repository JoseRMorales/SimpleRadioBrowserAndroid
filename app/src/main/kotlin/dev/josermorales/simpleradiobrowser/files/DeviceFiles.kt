package dev.josermorales.simpleradiobrowser.files

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.DocumentsContract.Document
import android.provider.DocumentsContract.Root

private const val STORAGE = "com.android.externalstorage.documents"
private const val MAIN_STORAGE = "primary"

/** Where the app leaves files for the person, inside the main storage. */
val DOWNLOADS_FOLDER = "${Environment.DIRECTORY_DOWNLOADS}/SimpleRadioBrowser"

/** Type of the files that install apps. */
const val APK_TYPE = "application/vnd.android.package-archive"

/**
 * Opens Android's file explorer, which some devices have without an icon.
 *
 * @param folder where to start, inside the main storage, or `null` for the beginning.
 * @return whether anything was opened.
 */
fun Context.openDeviceFiles(folder: String? = null): Boolean = fileExplorers(folder).any(::tryToOpen)

private fun fileExplorers(folder: String?): List<Intent> = buildList {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        if (folder != null) {
            val document = DocumentsContract.buildDocumentUri(STORAGE, "$MAIN_STORAGE:$folder")
            add(Intent(Intent.ACTION_VIEW).setDataAndType(document, Document.MIME_TYPE_DIR))
        }
        val root = DocumentsContract.buildRootUri(STORAGE, MAIN_STORAGE)
        add(Intent(Intent.ACTION_VIEW).setDataAndType(root, Root.MIME_TYPE_ITEM))
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        add(Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_FILES))
    }
    add(Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*"))
}

private fun Context.tryToOpen(explorer: Intent): Boolean = try {
    startActivity(explorer.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
} catch (_: ActivityNotFoundException) {
    false
} catch (_: SecurityException) {
    false
}
