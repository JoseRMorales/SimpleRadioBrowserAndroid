package dev.josermorales.simpleradiobrowser.updates

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import dev.josermorales.simpleradiobrowser.files.APK_TYPE
import dev.josermorales.simpleradiobrowser.files.DOWNLOADS_FOLDER
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import okhttp3.OkHttpClient

/** Leaves a version of the app in the device's downloads, to be installed by hand. */
@RequiresApi(Build.VERSION_CODES.Q)
class ApkSaver(context: Context, private val httpClient: OkHttpClient) {
    private val ownPackage = context.packageName
    private val resolver = context.contentResolver
    private val downloads = MediaStore.Downloads.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)

    /**
     * Downloads, checks and saves a version, in place of the ones saved before. Nobody else sees the file until it is
     * complete.
     *
     * @param onProgress receives the downloaded percentage.
     * @throws IOException when the file does not arrive whole or cannot be saved.
     */
    suspend fun save(release: AppRelease, onProgress: (Int) -> Unit) = runInterruptible(Dispatchers.IO) {
        try {
            deleteSaved()
            val file = resolver.insert(downloads, pendingFile(release)) ?: throw IOException("No place for the file")
            var isComplete = false
            try {
                download(release, file, onProgress)
                publish(file)
                isComplete = true
            } finally {
                if (!isComplete) resolver.delete(file, null, null)
            }
        } catch (error: SecurityException) {
            throw IOException(error)
        } catch (error: IllegalStateException) {
            throw IOException(error)
        } catch (error: IllegalArgumentException) {
            throw IOException(error)
        }
    }

    private fun deleteSaved() {
        resolver.delete(
            downloads,
            "${MediaStore.Downloads.RELATIVE_PATH} = ? AND ${MediaStore.Downloads.OWNER_PACKAGE_NAME} = ?",
            arrayOf("$DOWNLOADS_FOLDER/", ownPackage)
        )
    }

    private fun pendingFile(release: AppRelease) = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, release.apk)
        put(MediaStore.Downloads.MIME_TYPE, APK_TYPE)
        put(MediaStore.Downloads.RELATIVE_PATH, DOWNLOADS_FOLDER)
        put(MediaStore.Downloads.IS_PENDING, 1)
    }

    private fun download(release: AppRelease, file: Uri, onProgress: (Int) -> Unit) {
        val output = resolver.openOutputStream(file) ?: throw IOException("The file cannot be written")
        output.use { httpClient.downloadRelease(release, it, onProgress) }
    }

    private fun publish(file: Uri) {
        val changes = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
        if (resolver.update(file, changes, null, null) == 0) throw IOException("The file is gone")
    }
}
