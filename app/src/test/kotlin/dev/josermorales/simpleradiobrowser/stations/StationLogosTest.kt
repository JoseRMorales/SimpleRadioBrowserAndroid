package dev.josermorales.simpleradiobrowser.stations

import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private const val LOGOS = """[
    {"name": "One", "logo": "https://a.es/1.png", "stations": ["1", "2"]},
    {"name": "Wrong", "logo": "file:///etc/hosts", "stations": ["3"]}
]"""

class StationLogosTest {
    private fun station(id: Int) =
        Station(id = "$id", name = "Station $id", streamUrl = "https://a.es/$id", logoUrl = "https://a.es/old.png")

    @Test
    fun `replaces only the logos of the list`() {
        val logos = listOf(station(1), station(2), station(3)).withLogos(parseLogos(LOGOS)).map(Station::logoUrl)
        assertEquals(listOf("https://a.es/1.png", "https://a.es/1.png", "https://a.es/old.png"), logos)
    }

    @Test
    fun `goes on without them when they fail`() = runBlocking {
        assertTrue(chosenLogos { throw IOException() }.isEmpty())
        assertTrue(chosenLogos { "<html>" }.isEmpty())
    }

    @Test
    fun `tries again after a cut`() = runBlocking {
        var attempts = 0
        val logos = chosenLogos { if (++attempts < 3) throw IOException() else LOGOS }
        assertEquals(setOf("1", "2"), logos.keys)
    }

    @Test
    fun `the published list is right`() {
        val text = File("../logos/es.json").readText()
        val ids = Regex("\"([0-9a-f]{8}(?:-[0-9a-f]{4}){3}-[0-9a-f]{12})\"").findAll(text).map {
            it.groupValues[1]
        }.toList()
        assertEquals(ids, ids.distinct())
        assertEquals(ids.toSet(), parseLogos(text).keys)
    }
}
