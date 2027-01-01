package dev.josermorales.simpleradiobrowser.stations

import java.io.IOException
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

private const val LOGOS_URL =
    "https://raw.githubusercontent.com/JoseRMorales/SimpleRadioBrowserAndroid/main/logos/es.json"
private const val ATTEMPTS = 3
private val json = Json { ignoreUnknownKeys = true }

@Serializable
private data class LogoRecord(val logo: String, val stations: List<String>)

/**
 * Downloads the logos chosen by hand for stations that have none in Radio Browser, or only a tiny one.
 *
 * They live in this project's repository, so they can be corrected without a new version of the app.
 *
 * @param fetch downloads the text of an address, or throws [IOException].
 * @return address of the logo by station id; empty when they cannot be downloaded, because they are not essential.
 */
suspend fun chosenLogos(fetch: suspend (String) -> String): Map<String, String> {
    repeat(ATTEMPTS) {
        try {
            return parseLogos(fetch(LOGOS_URL))
        } catch (_: IOException) {
            return@repeat
        } catch (_: IllegalArgumentException) {
            return emptyMap()
        }
    }
    return emptyMap()
}

/**
 * Reads the list of chosen logos, without the ones that are not web addresses.
 *
 * @throws IllegalArgumentException when it is not usable.
 */
fun parseLogos(text: String): Map<String, String> = json
    .decodeFromString<List<LogoRecord>>(text)
    .filter { isWebAddress(it.logo) }
    .flatMap { record -> record.stations.map { it to record.logo } }
    .toMap()

/** @return the same stations, with the logos of [logos] instead of their own. */
fun List<Station>.withLogos(logos: Map<String, String>): List<Station> =
    map { station -> logos[station.id]?.let { station.copy(logoUrl = it) } ?: station }
