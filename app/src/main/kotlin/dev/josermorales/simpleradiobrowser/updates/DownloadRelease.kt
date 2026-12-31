package dev.josermorales.simpleradiobrowser.updates

import java.io.IOException
import java.io.OutputStream
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Downloads the file of a version and checks it.
 *
 * @param output receives the bytes; the caller closes it.
 * @param onProgress receives the downloaded percentage.
 * @throws IOException when the file does not arrive whole or is not the expected one.
 */
fun OkHttpClient.downloadRelease(release: AppRelease, output: OutputStream, onProgress: (Int) -> Unit) {
    val request =
        Request
            .Builder()
            .url(release.url)
            .build()
    newCall(request).execute().use { response ->
        if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
        copyVerified(response.body.byteStream(), output, release.size, release.sha256, onProgress)
    }
}
