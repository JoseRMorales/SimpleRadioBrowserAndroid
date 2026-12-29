package dev.josermorales.simpleradiobrowser.playback

import dev.josermorales.simpleradiobrowser.stations.Station
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StationAddressesTest {
    private val station =
        Station("1", "Radio", "https://a.es/1", backupUrls = listOf("https://a.es/2", "file:///etc/hosts"))

    @Test
    fun `ignores backups that are not web addresses`() {
        assertEquals(listOf("https://a.es/1", "https://a.es/2"), stationAddresses(station))
    }

    @Test
    fun `goes around the addresses`() {
        assertEquals("https://a.es/2", nextAddress(station, "https://a.es/1"))
        assertEquals("https://a.es/1", nextAddress(station, "https://a.es/2"))
    }

    @Test
    fun `has nowhere to go with a single address`() {
        assertNull(nextAddress(station.copy(backupUrls = emptyList()), "https://a.es/1"))
    }
}
