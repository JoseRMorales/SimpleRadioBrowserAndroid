package dev.josermorales.simpleradiobrowser.library

import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.stations.withLogos
import kotlinx.serialization.Serializable

internal const val MAX_RECENTS = 20

/**
 * What the driver has kept. Whole stations are saved, so they stay even if the catalogue drops them.
 *
 * @property favourites presets, in the order that "previous" and "next" follow.
 * @property recents last stations that sounded, newest first.
 * @property playOnStart whether the last station sounds by itself when the app starts.
 */
@Serializable
data class Library(
    val favourites: List<Station> = emptyList(),
    val recents: List<Station> = emptyList(),
    val playOnStart: Boolean = true
) {
    /** @return whether the station is one of the presets. */
    fun isFavourite(id: String): Boolean = favourites.any { it.id == id }

    /** @return the library with the station added after the other presets, or without it if it was one. */
    fun toggleFavourite(station: Station): Library = if (isFavourite(station.id)) {
        copy(favourites = favourites.filterNot { it.id == station.id })
    } else {
        copy(favourites = favourites + station)
    }

    /**
     * Swaps a preset with the one before or after it.
     *
     * @param id preset to move.
     * @param step -1 to move it towards the start, 1 towards the end.
     * @return the library in the new order, or the same one if there is nowhere to move.
     */
    fun moveFavourite(id: String, step: Int): Library {
        val from = favourites.indexOfFirst { it.id == id }
        val to = from + step
        if (from < 0 || to !in favourites.indices) return this
        return copy(favourites = favourites.toMutableList().apply { add(to, removeAt(from)) })
    }

    /**
     * Renews the logos of the saved stations, which were copied when they were chosen.
     *
     * @param logos address of the current logo by station id.
     */
    fun withLogos(logos: Map<String, String>): Library =
        copy(favourites = favourites.withLogos(logos), recents = recents.withLogos(logos))

    /**
     * Puts the station first in the recent ones, without repeating it.
     *
     * A logo already saved wins: the player may still carry the one from before [withLogos].
     */
    fun addRecent(station: Station): Library {
        val savedLogo = (recents + favourites).find { it.id == station.id }?.logoUrl
        val latest = station.copy(logoUrl = savedLogo ?: station.logoUrl)
        return copy(recents = (listOf(latest) + recents.filterNot { it.id == station.id }).take(MAX_RECENTS))
    }
}
