package dev.josermorales.simpleradiobrowser.stations

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runInterruptible
import okhttp3.OkHttpClient
import okhttp3.Request

/**
 * Downloads a text without blocking the screen.
 *
 * @throws IOException when there is no connection or the server answers with an error.
 */
suspend fun OkHttpClient.fetchText(url: String): String = runInterruptible(Dispatchers.IO) {
    val request =
        Request
            .Builder()
            .url(url)
            .build()
    newCall(request).execute().use { response ->
        if (!response.isSuccessful) throw IOException("HTTP ${response.code}")
        response.body.string()
    }
}
