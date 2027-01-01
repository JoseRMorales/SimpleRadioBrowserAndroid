package dev.josermorales.simpleradiobrowser.library

import dev.josermorales.simpleradiobrowser.stations.Station
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LibraryTest {
    private fun station(id: Int) = Station(id = "$id", name = "Station $id", streamUrl = "https://a.es/$id")

    private fun List<Station>.ids() = map(Station::id)

    @Test
    fun `keeps favourites in the order they were saved`() {
        val library = Library().toggleFavourite(station(2)).toggleFavourite(station(1))
        assertEquals(listOf("2", "1"), library.favourites.ids())
        assertTrue(library.isFavourite("1"))
    }

    @Test
    fun `removes a favourite even if its details changed`() {
        val library = Library().toggleFavourite(station(1)).toggleFavourite(station(1).copy(name = "New name"))
        assertFalse(library.isFavourite("1"))
    }

    @Test
    fun `moves a favourite one place each time`() {
        val library = Library(favourites = listOf(station(1), station(2), station(3)))
        assertEquals(listOf("2", "1", "3"), library.moveFavourite("1", 1).favourites.ids())
        assertEquals(listOf("1", "3", "2"), library.moveFavourite("3", -1).favourites.ids())
    }

    @Test
    fun `leaves the order alone when there is nowhere to move`() {
        val library = Library(favourites = listOf(station(1), station(2)))
        assertEquals(library, library.moveFavourite("1", -1))
        assertEquals(library, library.moveFavourite("2", 1))
        assertEquals(library, library.moveFavourite("9", 1))
    }

    @Test
    fun `puts the last station first without repeating it`() {
        val library = listOf(1, 2, 3, 1).fold(Library()) { library, id -> library.addRecent(station(id)) }
        assertEquals(listOf("1", "3", "2"), library.recents.ids())
    }

    @Test
    fun `renews the logos of the saved stations`() {
        val library = Library(favourites = listOf(station(1), station(2)), recents = listOf(station(1)))
        val renewed = library.withLogos(mapOf("1" to "https://a.es/new.png"))
        assertEquals(listOf("https://a.es/new.png", null), renewed.favourites.map(Station::logoUrl))
        assertEquals("https://a.es/new.png", renewed.recents.single().logoUrl)
    }

    @Test
    fun `keeps the renewed logo when the station sounds with the old one`() {
        val old = station(1).copy(logoUrl = "https://a.es/old.png")
        val library = Library().addRecent(old).withLogos(mapOf("1" to "https://a.es/new.png")).addRecent(old)
        assertEquals("https://a.es/new.png", library.recents.single().logoUrl)
    }

    @Test
    fun `forgets the oldest recent stations`() {
        val library = (1..25).fold(Library()) { library, id -> library.addRecent(station(id)) }
        assertEquals(20, library.recents.size)
        assertEquals("25", library.recents.first().id)
        assertEquals("6", library.recents.last().id)
    }
}
