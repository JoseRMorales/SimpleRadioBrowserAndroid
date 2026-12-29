package dev.josermorales.simpleradiobrowser.playback

import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.stations.isWebAddress

/** Every usable address of the station, the main one first. */
fun stationAddresses(station: Station): List<String> =
    (listOf(station.streamUrl) + station.backupUrls).filter(::isWebAddress).distinct()

/**
 * Chooses the address to try when the current one fails.
 *
 * @return the one after [current], the first one after the last, or `null` if there is no other.
 */
fun nextAddress(station: Station, current: String): String? {
    val addresses = stationAddresses(station)
    if (addresses.size < 2) return null
    return addresses[(addresses.indexOf(current) + 1) % addresses.size]
}
