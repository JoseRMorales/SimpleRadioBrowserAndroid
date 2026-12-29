package dev.josermorales.simpleradiobrowser.playback

import android.os.Bundle
import androidx.core.net.toUri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.stations.isWebAddress

private const val BACKUPS_KEY = "backups"

/** Turns a station into what the player understands. The stream travels as a request, for the service to check. */
fun Station.toMediaItem(): MediaItem = MediaItem
    .Builder()
    .setMediaId(id)
    .setRequestMetadata(
        MediaItem.RequestMetadata
            .Builder()
            .setMediaUri(streamUrl.toUri())
            .build()
    ).setMediaMetadata(
        MediaMetadata
            .Builder()
            .setStation(name)
            .setDisplayTitle(name)
            .setArtworkUri(logoUrl?.toUri())
            .setExtras(Bundle().apply { putStringArrayList(BACKUPS_KEY, ArrayList(backupUrls)) })
            .setMediaType(MediaMetadata.MEDIA_TYPE_RADIO_STATION)
            .setIsPlayable(true)
            .setIsBrowsable(false)
            .build()
    ).build()

/** Recovers the station from an item made by [toMediaItem], or returns `null` when something is missing. */
fun MediaItem.toStation(): Station? {
    val name = mediaMetadata.station ?: return null
    val stream = requestMetadata.mediaUri ?: return null
    return Station(
        id = mediaId,
        name = name.toString(),
        streamUrl = stream.toString(),
        logoUrl = mediaMetadata.artworkUri?.toString(),
        backupUrls = mediaMetadata.extras?.getStringArrayList(BACKUPS_KEY).orEmpty()
    )
}

/** Makes a requested item playable, or returns `null` when its address is not a web one. */
fun MediaItem.toPlayable(): MediaItem? {
    val uri = requestMetadata.mediaUri ?: return null
    if (!isWebAddress(uri.toString())) return null
    return buildUpon().setUri(uri).build()
}

/** @return the same station on its next address, going back to the first after the last, or `null` if it has only one. */
fun MediaItem.onNextAddress(): MediaItem? {
    val station = toStation() ?: return null
    val next = nextAddress(station, current = localConfiguration?.uri.toString()) ?: return null
    return buildUpon().setUri(next).build()
}
