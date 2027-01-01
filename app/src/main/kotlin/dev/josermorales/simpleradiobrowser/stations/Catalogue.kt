package dev.josermorales.simpleradiobrowser.stations

import kotlinx.serialization.Serializable

private const val MAX_AGE_MILLIS = 24 * 60 * 60 * 1000L

/**
 * Every station of the country, most listened first.
 *
 * @property fetchedAt when it was downloaded, in milliseconds since 1970.
 * @property logos the chosen logos already put in [stations], kept in case the next download of them fails.
 */
@Serializable
data class Catalogue(val fetchedAt: Long, val stations: List<Station>, val logos: Map<String, String> = emptyMap())

/**
 * Whether it is time to download the catalogue again.
 *
 * A date in the future also counts: the car's clock may have been wrong when it was saved.
 *
 * @param now current time, in milliseconds since 1970.
 */
fun Catalogue.isStale(now: Long): Boolean = now - fetchedAt !in 0 until MAX_AGE_MILLIS
