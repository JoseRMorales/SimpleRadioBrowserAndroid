package dev.josermorales.simpleradiobrowser.playback

import dev.josermorales.simpleradiobrowser.stations.Station

private const val NEIGHBOURS = 20

/**
 * Stations that "previous" and "next" walk through.
 *
 * @property startIndex position of the station that was pressed.
 */
data class StationPlaylist(val stations: List<Station>, val startIndex: Int)

/**
 * Takes the pressed station and its neighbours on the list, few enough to send to the service at once.
 *
 * @param pressed station to play; it is played alone if it is not on the list.
 */
fun playlistAround(stations: List<Station>, pressed: Station): StationPlaylist {
    val index = stations.indexOfFirst { it.id == pressed.id }
    if (index < 0) return StationPlaylist(listOf(pressed), startIndex = 0)
    val first = (index - NEIGHBOURS).coerceAtLeast(0)
    val last = (index + NEIGHBOURS).coerceAtMost(stations.lastIndex)
    return StationPlaylist(stations.subList(first, last + 1).toList(), startIndex = index - first)
}
