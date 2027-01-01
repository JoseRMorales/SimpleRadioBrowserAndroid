package dev.josermorales.simpleradiobrowser

import android.content.Context
import android.os.Build
import dev.josermorales.simpleradiobrowser.library.LibraryRepository
import dev.josermorales.simpleradiobrowser.library.libraryStore
import dev.josermorales.simpleradiobrowser.playback.ButtonLog
import dev.josermorales.simpleradiobrowser.playback.streamClient
import dev.josermorales.simpleradiobrowser.stations.CatalogueStore
import dev.josermorales.simpleradiobrowser.stations.RadioBrowserApi
import dev.josermorales.simpleradiobrowser.stations.StationRepository
import dev.josermorales.simpleradiobrowser.stations.chosenLogos
import dev.josermorales.simpleradiobrowser.stations.fetchText
import dev.josermorales.simpleradiobrowser.updates.ApkInstaller
import dev.josermorales.simpleradiobrowser.updates.ApkSaver
import dev.josermorales.simpleradiobrowser.updates.AppUpdater
import java.io.File
import okhttp3.OkHttpClient

private const val USER_AGENT = "SimpleRadioBrowser/${BuildConfig.VERSION_NAME}"

/** Builds the pieces shared by the screen and the audio service, once for the whole app. */
class AppContainer(context: Context) {
    val httpClient =
        OkHttpClient
            .Builder()
            .addInterceptor { chain ->
                chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
            }.build()
    val streamClient = streamClient(httpClient)
    private val api = RadioBrowserApi(fetch = httpClient::fetchText)
    val stationRepository =
        StationRepository(
            store = CatalogueStore(File(context.filesDir, "catalogue.json")),
            download = api::stations,
            downloadLogos = { chosenLogos(httpClient::fetchText) }
        )
    val libraryRepository = LibraryRepository(libraryStore(File(context.filesDir, "library.json")))
    val buttonLog = ButtonLog()
    val appUpdater =
        AppUpdater(
            installedVersion = BuildConfig.VERSION_CODE,
            fetch = httpClient::fetchText,
            handOver = ApkInstaller(context, httpClient)::install,
            save =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) ApkSaver(context, httpClient)::save else null
        )
}
