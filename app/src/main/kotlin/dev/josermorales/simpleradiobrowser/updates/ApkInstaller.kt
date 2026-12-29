package dev.josermorales.simpleradiobrowser.updates

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInstaller
import android.content.pm.PackageInstaller.SessionParams
import android.os.Build
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import okhttp3.OkHttpClient
import okhttp3.Request

/** Downloads a version of the app straight into Android's installer. */
class ApkInstaller(private val context: Context, private val httpClient: OkHttpClient) {
    private val installer = context.packageManager.packageInstaller

    /**
     * Downloads, checks and installs a version. Android answers later, to [InstallStatusReceiver].
     *
     * @param onProgress receives the downloaded percentage.
     * @throws IOException when the file does not arrive whole or Android does not accept it.
     */
    suspend fun install(release: AppRelease, onProgress: (Int) -> Unit) = runInterruptible(Dispatchers.IO) {
        try {
            installer.mySessions.forEach { installer.abandonSession(it.sessionId) }
            val id = installer.createSession(sessionParams(release))
            installer.openSession(id).use { session ->
                try {
                    session.download(release, onProgress)
                    session.commit(statusReceiver(id).intentSender)
                } catch (error: IOException) {
                    session.abandon()
                    throw error
                }
            }
        } catch (error: SecurityException) {
            throw IOException(error)
        }
    }

    private fun PackageInstaller.Session.download(release: AppRelease, onProgress: (Int) -> Unit) {
        val request =
            Request
                .Builder()
                .url(release.url)
                .build()
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
            openWrite(release.apk, 0, release.size).use { output ->
                copyVerified(response.body.byteStream(), output, release.size, release.sha256, onProgress)
                fsync(output)
            }
        }
    }

    private fun sessionParams(release: AppRelease) = SessionParams(SessionParams.MODE_FULL_INSTALL).apply {
        setAppPackageName(context.packageName)
        setSize(release.size)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            setRequireUserAction(SessionParams.USER_ACTION_NOT_REQUIRED)
        }
    }

    private fun statusReceiver(sessionId: Int): PendingIntent {
        val mutable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0
        return PendingIntent.getBroadcast(
            context,
            sessionId,
            Intent(context, InstallStatusReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or mutable
        )
    }
}
