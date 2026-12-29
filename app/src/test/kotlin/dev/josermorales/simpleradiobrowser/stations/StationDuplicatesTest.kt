package dev.josermorales.simpleradiobrowser.stations

import org.junit.Assert.assertEquals
import org.junit.Test

class StationDuplicatesTest {
    private fun entry(
        id: String,
        name: String,
        stream: String = "https://$id.es/live",
        homepage: String = "https://www.radio.es/",
        region: String = "",
        logo: String? = null
    ) = StationEntry(Station(id, name, stream, logo), homepage, region)

    private fun ids(vararg entries: StationEntry) = mergeDuplicates(entries.toList()).map(Station::id)

    @Test
    fun `joins the same name and website, keeping the other addresses`() {
        val stations =
            mergeDuplicates(
                listOf(
                    entry("1", "Rock FM"),
                    entry("2", "Other"),
                    entry("3", "ROCK  FM", homepage = "http://radio.es/live", logo = "https://a.es/logo.png")
                )
            )
        assertEquals(listOf("1", "2"), stations.map(Station::id))
        assertEquals(listOf("https://3.es/live"), stations[0].backupUrls)
        assertEquals("https://a.es/logo.png", stations[0].logoUrl)
    }

    @Test
    fun `does not keep the same address as a backup`() {
        val stream = "https://a.es/live"
        val stations =
            mergeDuplicates(
                listOf(
                    entry("1", "SER", stream = stream, homepage = ""),
                    entry("2", "Ser", stream = "http://a.es/live/", homepage = "")
                )
            )
        assertEquals(1, stations.size)
        assertEquals(emptyList<String>(), stations[0].backupUrls)
    }

    @Test
    fun `keeps apart stations that only share the name or the website`() {
        assertEquals(listOf("1", "2"), ids(entry("1", "Radio", homepage = ""), entry("2", "Radio", homepage = "")))
        assertEquals(listOf("1", "2"), ids(entry("1", "COPE Vigo"), entry("2", "COPE Granada")))
    }

    @Test
    fun `keeps apart the same name in different regions`() {
        assertEquals(
            listOf("1", "2"),
            ids(entry("1", "Radio Marca", region = "Galicia"), entry("2", "Radio Marca", region = "Andalucía"))
        )
    }

    @Test
    fun `a plus sign makes another station`() {
        assertEquals(listOf("1", "2"), ids(entry("1", "Cadena SER Sevilla"), entry("2", "Cadena SER + Sevilla")))
    }
}
