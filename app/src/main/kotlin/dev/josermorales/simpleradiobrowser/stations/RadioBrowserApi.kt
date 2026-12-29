package dev.josermorales.simpleradiobrowser.stations

import java.io.IOException
import kotlinx.coroutines.CancellationException

private const val SERVERS_URL = "https://all.api.radio-browser.info/json/servers"
private const val FALLBACK_SERVER = "de1.api.radio-browser.info"
private const val STATIONS_PATH =
    "/json/stations/search?countrycode=ES&hidebroken=true&order=clickcount&reverse=true&limit=5000"

/**
 * Downloads stations from Radio Browser, a free service kept by volunteers.
 *
 * @param fetch downloads the text of an address, or throws [IOException].
 */
class RadioBrowserApi(private val fetch: suspend (String) -> String) {
    /**
     * Downloads every working Spanish station, most listened first, trying one server after another.
     *
     * @throws IOException when no server gives a usable answer.
     */
    suspend fun stations(): List<Station> {
        for (server in servers()) {
            val stations = attempt { parseStations(fetch("https://$server$STATIONS_PATH")) }
            if (!stations.isNullOrEmpty()) return stations
        }
        throw IOException("No Radio Browser server answered")
    }

    private suspend fun servers(): List<String> {
        val found = attempt { parseServers(fetch(SERVERS_URL)) }.orEmpty()
        return (found.shuffled() + FALLBACK_SERVER).distinct()
    }

    private suspend fun <T> attempt(block: suspend () -> T): T? = try {
        block()
    } catch (error: CancellationException) {
        throw error
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    }
}
