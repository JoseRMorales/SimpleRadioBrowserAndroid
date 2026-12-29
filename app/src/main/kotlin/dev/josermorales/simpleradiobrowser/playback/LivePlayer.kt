package dev.josermorales.simpleradiobrowser.playback

import androidx.annotation.OptIn
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi

/**
 * A player for live radio: resuming after a pause returns to the live broadcast instead of the audio left in memory.
 *
 * @param player the player that does the work.
 */
@OptIn(UnstableApi::class)
class LivePlayer(player: Player) : ForwardingPlayer(player) {
    override fun play() {
        if (!playWhenReady && playbackState != Player.STATE_IDLE) {
            stop()
            seekToDefaultPosition()
        }
        if (playbackState == Player.STATE_IDLE) {
            prepare()
        }
        super.play()
    }
}
