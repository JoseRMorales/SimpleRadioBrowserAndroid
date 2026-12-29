package dev.josermorales.simpleradiobrowser.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class StationOrderTest {
    private val favourites = listOf("a", "b", "c")
    private val browsed = listOf("x", "y", "z")

    @Test
    fun `walks the favourites wherever the station was pressed`() {
        assertEquals(favourites, stationOrder("b", favourites, listOf("b", "x")))
    }

    @Test
    fun `enters the favourites by the ends from another station`() {
        assertEquals(listOf("y", "a", "b", "c"), stationOrder("y", favourites, browsed))
    }

    @Test
    fun `walks the pressed list without favourites`() {
        assertEquals(browsed, stationOrder("y", emptyList(), browsed))
    }

    @Test
    fun `keeps a station that is on no list`() {
        assertEquals(listOf("q"), stationOrder("q", emptyList(), emptyList()))
    }
}
