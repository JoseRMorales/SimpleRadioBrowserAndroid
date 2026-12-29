package dev.josermorales.simpleradiobrowser.playback

import androidx.media3.common.Player

/** What the driver needs to know about the radio right now. */
enum class PlaybackStatus { CONNECTING, PLAYING, PAUSED, INTERRUPTED, OFFLINE, RECONNECTING, FAILED }

/**
 * Reduces the player's separate flags to a single status.
 *
 * @param playWhenReady whether the driver wants the radio to sound.
 * @param playbackState one of the `Player.STATE_*` values.
 * @param isSuppressed whether Android is holding the sound back, for example during a call.
 * @param hasError whether the player stopped because of an error.
 * @param outage what the service says about a station that does not sound, if anything.
 */
fun playbackStatus(
    playWhenReady: Boolean,
    playbackState: Int,
    isSuppressed: Boolean,
    hasError: Boolean,
    outage: Outage?
): PlaybackStatus = when {
    playbackState == Player.STATE_IDLE && outage == Outage.GAVE_UP -> PlaybackStatus.FAILED
    hasError && outage == null -> PlaybackStatus.FAILED
    !playWhenReady -> PlaybackStatus.PAUSED
    isSuppressed -> PlaybackStatus.INTERRUPTED
    playbackState == Player.STATE_READY -> PlaybackStatus.PLAYING
    outage == Outage.OFFLINE -> PlaybackStatus.OFFLINE
    outage == Outage.RETRYING -> PlaybackStatus.RECONNECTING
    else -> PlaybackStatus.CONNECTING
}
