package dev.josermorales.simpleradiobrowser.stations

import org.junit.Assert.assertEquals
import org.junit.Test

class StationSearchTest {
    private val search =
        StationSearch(
            listOf("Radio Clásica", "COPE Córdoba", "LOS40 Classic", "Cadena SER+ Madrid", "Classic Rock")
                .map { Station(id = it, name = it, streamUrl = "https://a.es") }
        )

    @Test
    fun `an empty search gives every station in its order`() {
        assertEquals("Radio Clásica", find("  ").first())
        assertEquals(5, find("").size)
    }

    @Test
    fun `accents, capitals and symbols do not matter`() {
        assertEquals(listOf("COPE Córdoba"), find("cordoba"))
        assertEquals(listOf("Radio Clásica"), find("CLÁSICA"))
        assertEquals(listOf("Cadena SER+ Madrid"), find("ser madrid"))
    }

    @Test
    fun `words can go in any order`() {
        assertEquals(listOf("Cadena SER+ Madrid"), find("madrid cadena"))
    }

    @Test
    fun `names that start with the search go first`() {
        assertEquals(listOf("Classic Rock", "LOS40 Classic"), find("classic"))
    }

    @Test
    fun `finds nothing when no name matches`() {
        assertEquals(emptyList<String>(), find("zzz"))
    }

    private fun find(query: String) = search.find(query).map(Station::name)
}
