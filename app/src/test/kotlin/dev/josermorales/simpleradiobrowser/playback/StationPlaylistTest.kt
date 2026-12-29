package dev.josermorales.simpleradiobrowser.playback

import dev.josermorales.simpleradiobrowser.stations.Station
import org.junit.Assert.assertEquals
import org.junit.Test

class StationPlaylistTest {
    private val stations = List(100) { Station(id = "$it", name = "Station $it", streamUrl = "https://a.es/$it") }

    @Test
    fun `takes the neighbours on both sides`() {
        val playlist = playlistAround(stations, stations[50])
        assertEquals(41, playlist.stations.size)
        assertEquals("50", playlist.stations[playlist.startIndex].id)
    }

    @Test
    fun `stops at the ends of the list`() {
        val first = playlistAround(stations, stations.first())
        val last = playlistAround(stations, stations.last())
        assertEquals(0, first.startIndex)
        assertEquals(21, first.stations.size)
        assertEquals("99", last.stations[last.startIndex].id)
        assertEquals(21, last.stations.size)
    }

    @Test
    fun `plays a station that is not on the list alone`() {
        val other = Station("x", "Other", "https://a.es/x")
        assertEquals(StationPlaylist(listOf(other), 0), playlistAround(stations, other))
    }
}
