package dev.josermorales.simpleradiobrowser.stations

import org.junit.Assert.assertEquals
import org.junit.Test

class RadioBrowserParserTest {
    @Test
    fun `reads a real response, cleaning names and logos`() {
        val stations = parseStations(checkNotNull(javaClass.getResource("/stations.json")).readText())

        assertEquals(listOf("Cadena 100", "Onda Cero Madrid"), stations.map(Station::name))
        assertEquals("http://cadena100-streamers-mp3.flumotion.com/cope/cadena100.mp3", stations[0].streamUrl)
    }

    @Test
    fun `leaves out television but not radios with a camera`() {
        val body =
            """
            [
              {"stationuuid": "1", "name": "TV", "url_resolved": "https://a.es/1", "codec": "AAC,H.264"},
              {"stationuuid": "2", "name": "Radio", "url_resolved": "https://a.es/2", "codec": "AAC+"},
              {"stationuuid": "d36fc860-2e78-4c8b-8d26-fb79473fd2c2", "name": "Radio Marbella",
               "url_resolved": "https://a.es/3", "codec": "AAC,H.264"}
            ]
            """
        assertEquals(listOf("Radio", "Radio Marbella"), parseStations(body).map(Station::name))
    }

    @Test
    fun `skips broken records and repeated stations, not the whole list`() {
        val body =
            """
            [
              {"stationuuid": "1", "name": "Good", "url_resolved": "https://a.es/1"},
              {"stationuuid": "1", "name": "Repeated", "url_resolved": "https://a.es/2"},
              {"stationuuid": "2", "name": "  ", "url_resolved": "https://a.es/3"},
              {"stationuuid": "3", "name": "Not a web address", "url_resolved": "file:///etc/hosts"},
              {"name": "No id", "url_resolved": "https://a.es/4"},
              "not a station",
              {"stationuuid": "4", "name": "Only url", "url": "http://a.es/5", "url_resolved": ""}
            ]
            """
        assertEquals(
            listOf(Station("1", "Good", "https://a.es/1"), Station("4", "Only url", "http://a.es/5")),
            parseStations(body)
        )
    }

    @Test
    fun `lists each server once and only inside Radio Browser's domain`() {
        val body =
            """
            [
              {"ip": "1.1.1.1", "name": "de1.api.radio-browser.info"},
              {"ip": "::1", "name": "de1.api.radio-browser.info"},
              {"ip": "2.2.2.2", "name": "evil.example.com"}
            ]
            """
        assertEquals(listOf("de1.api.radio-browser.info"), parseServers(body))
    }
}
