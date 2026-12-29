package dev.josermorales.simpleradiobrowser.stations

import kotlinx.serialization.Serializable

/**
 * A radio station that can be played.
 *
 * @property id Radio Browser's `stationuuid`.
 * @property streamUrl address of the live audio.
 * @property logoUrl address of its picture, or `null` when it has none.
 * @property backupUrls other addresses of the same station, to use when [streamUrl] fails.
 * @property tags what its listeners say about it, in any language. Only for finding its genres.
 */
@Serializable
data class Station(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String? = null,
    val backupUrls: List<String> = emptyList(),
    val tags: List<String> = emptyList()
)
