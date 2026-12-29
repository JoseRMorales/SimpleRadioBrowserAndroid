package dev.josermorales.simpleradiobrowser.playback

import androidx.media3.common.Player
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaybackStatusTest {
    @Test
    fun `is playing when the driver wants sound and there is audio`() {
        assertEquals(PlaybackStatus.PLAYING, status())
    }

    @Test
    fun `is connecting while there is no audio yet`() {
        assertEquals(PlaybackStatus.CONNECTING, status(playbackState = Player.STATE_BUFFERING))
        assertEquals(PlaybackStatus.CONNECTING, status(playbackState = Player.STATE_IDLE))
    }

    @Test
    fun `is paused when the driver paused it, even during a call`() {
        assertEquals(PlaybackStatus.PAUSED, status(playWhenReady = false, isSuppressed = true))
    }

    @Test
    fun `is interrupted when Android holds the sound back`() {
        assertEquals(PlaybackStatus.INTERRUPTED, status(isSuppressed = true))
    }

    @Test
    fun `an error wins over everything else`() {
        assertEquals(
            PlaybackStatus.FAILED,
            status(playWhenReady = false, playbackState = Player.STATE_IDLE, isSuppressed = true, hasError = true)
        )
    }

    @Test
    fun `says why it is silent while it waits to come back`() {
        val state = Player.STATE_BUFFERING
        assertEquals(PlaybackStatus.OFFLINE, status(playbackState = state, outage = Outage.OFFLINE))
        assertEquals(PlaybackStatus.RECONNECTING, status(playbackState = state, outage = Outage.RETRYING))
    }

    @Test
    fun `reconnecting wins over the error that caused it`() {
        val state = Player.STATE_IDLE
        assertEquals(
            PlaybackStatus.RECONNECTING,
            status(playbackState = state, hasError = true, outage = Outage.RETRYING)
        )
    }

    @Test
    fun `keeps playing what is in memory during an outage`() {
        assertEquals(PlaybackStatus.PLAYING, status(outage = Outage.OFFLINE))
    }

    @Test
    fun `fails after giving up and connects again when asked`() {
        val outage = Outage.GAVE_UP
        assertEquals(PlaybackStatus.FAILED, status(playbackState = Player.STATE_IDLE, outage = outage))
        assertEquals(PlaybackStatus.CONNECTING, status(playbackState = Player.STATE_BUFFERING, outage = outage))
    }

    @Test
    fun `a pause wins over an outage`() {
        assertEquals(
            PlaybackStatus.PAUSED,
            status(playWhenReady = false, playbackState = Player.STATE_BUFFERING, outage = Outage.OFFLINE)
        )
    }

    private fun status(
        playWhenReady: Boolean = true,
        playbackState: Int = Player.STATE_READY,
        isSuppressed: Boolean = false,
        hasError: Boolean = false,
        outage: Outage? = null
    ) = playbackStatus(playWhenReady, playbackState, isSuppressed, hasError, outage)
}
