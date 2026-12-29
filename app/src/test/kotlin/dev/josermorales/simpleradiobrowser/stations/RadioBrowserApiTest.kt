package dev.josermorales.simpleradiobrowser.stations

import java.io.IOException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

private const val STATION = """[{"stationuuid": "1", "name": "RNE", "url_resolved": "https://a.es/1"}]"""

class RadioBrowserApiTest {
    @Test
    fun `tries the next server when one fails or answers nonsense`() = runTest {
        val api =
            RadioBrowserApi { url ->
                when {
                    url.endsWith("/json/servers") ->
                        """[{"name": "a.api.radio-browser.info"}, {"name": "b.api.radio-browser.info"}]"""

                    "//a." in url -> throw IOException()

                    "//b." in url -> "<html>"

                    else -> STATION
                }
            }
        assertEquals(listOf("RNE"), api.stations().map(Station::name))
    }

    @Test
    fun `uses the known server when the list of servers is not available`() = runTest {
        val api = RadioBrowserApi { url -> if (url.endsWith("/servers")) throw IOException() else STATION }
        assertEquals(1, api.stations().size)
    }

    @Test
    fun `fails when nobody answers`() {
        assertThrows(IOException::class.java) {
            runTest { RadioBrowserApi { throw IOException() }.stations() }
        }
    }
}
