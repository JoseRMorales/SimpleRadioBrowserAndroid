package dev.josermorales.simpleradiobrowser.stations

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonArray

private const val SERVER_DOMAIN = ".api.radio-browser.info"
private val json = Json { ignoreUnknownKeys = true }
private val radiosWithVideo =
    setOf(
        "939ccc5f-465c-440d-9024-32c11084acd1",
        "d36fc860-2e78-4c8b-8d26-fb79473fd2c2"
    )
private val spaces = Regex("\\s+")

@Serializable
private data class StationRecord(
    @SerialName("stationuuid") val id: String,
    val name: String,
    val url: String = "",
    @SerialName("url_resolved") val resolvedUrl: String = "",
    val favicon: String? = null,
    val codec: String = "",
    val homepage: String? = null,
    val state: String? = null,
    val tags: String? = null
)

@Serializable
private data class ServerRecord(val name: String)

/**
 * Reads Radio Browser's list of stations. Broken records are skipped, never the whole list.
 *
 * Television channels are left out and repeated stations are joined.
 *
 * @param body the response, a JSON array.
 */
fun parseStations(body: String): List<Station> = mergeDuplicates(
    parseRecords<StationRecord>(body)
        .filterNot(StationRecord::isTelevision)
        .mapNotNull(StationRecord::toEntry)
        .distinctBy { it.station.id }
)

/**
 * Reads the names of Radio Browser's servers.
 *
 * @param body the response, a JSON array that repeats names.
 * @return names inside Radio Browser's own domain, without repeats.
 */
fun parseServers(body: String): List<String> =
    parseRecords<ServerRecord>(body).map(ServerRecord::name).filter { it.endsWith(SERVER_DOMAIN) }.distinct()

private inline fun <reified T> parseRecords(body: String): List<T> =
    json.parseToJsonElement(body).jsonArray.mapNotNull { record ->
        runCatching { json.decodeFromJsonElement<T>(record) }.getOrNull()
    }

private fun StationRecord.isTelevision(): Boolean = ',' in codec && id !in radiosWithVideo

private fun StationRecord.toEntry(): StationEntry? {
    val cleanName = name.trim().replace(spaces, " ")
    val streamUrl = listOf(resolvedUrl, url).firstOrNull(::isWebAddress)
    if (id.isBlank() || cleanName.isEmpty() || streamUrl == null) return null
    val station =
        Station(
            id = id,
            name = cleanName,
            streamUrl = streamUrl,
            logoUrl = favicon?.takeIf(::isWebAddress),
            tags = tags.orEmpty().split(',').map(String::trim).filter(String::isNotEmpty)
        )
    return StationEntry(station, homepage = homepage.orEmpty(), region = state.orEmpty())
}

/** Whether a text received from outside is an `http` or `https` address. */
fun isWebAddress(text: String): Boolean =
    text.startsWith("https://", ignoreCase = true) || text.startsWith("http://", ignoreCase = true)
