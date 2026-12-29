package dev.josermorales.simpleradiobrowser.stations

import org.junit.Assert.assertEquals
import org.junit.Test

class GenreTest {
    private fun station(name: String, vararg tags: String) = Station(name, name, "https://a.es", tags = tags.toList())

    private fun genres(name: String, vararg tags: String) = genresOf(station(name, *tags))

    @Test
    fun `reads tags in several languages`() {
        assertEquals(setOf(Genre.NEWS), genres("Radio Uno", "Información", "talk", "local"))
        assertEquals(setOf(Genre.POP, Genre.ROCK), genres("Radio Uno", "Pop Rock"))
    }

    @Test
    fun `the name counts when there are no tags`() {
        assertEquals(setOf(Genre.DECADES), genres("Free FM 80s"))
        assertEquals(emptySet<Genre>(), genres("Rockola"))
    }

    @Test
    fun `big networks ignore their tags`() {
        assertEquals(setOf(Genre.NEWS), genres("COPE Cartagena", "religious", "pop"))
        assertEquals(emptySet<Genre>(), genres("RADIO MARÍA ESPAÑA", "talk"))
    }

    @Test
    fun `the longest known name wins`() {
        assertEquals(setOf(Genre.POP), genres("LOS40 Sevilla"))
        assertEquals(setOf(Genre.DANCE), genres("Los 40 Dance"))
        assertEquals(setOf(Genre.CLASSICAL), genres("RNE - Radio Clásica"))
    }

    @Test
    fun `lists keep the order and leave out empty genres`() {
        val stations = listOf(station("Rock FM"), station("COPE"), station("RockFM Vigo"))
        val lists = stationsByGenre(stations)
        assertEquals(listOf(Genre.NEWS, Genre.ROCK), lists.keys.toList())
        assertEquals(listOf("Rock FM", "RockFM Vigo"), lists.getValue(Genre.ROCK).map(Station::name))
    }
}
