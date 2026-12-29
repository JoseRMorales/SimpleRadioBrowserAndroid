package dev.josermorales.simpleradiobrowser.playback

import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.LoadEventInfo
import androidx.media3.exoplayer.source.MediaLoadData
import java.io.IOException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val STEADY_SOUND_MILLIS = 10_000L

/**
 * Starts the station again when it closes the broadcast or falls behind it, and reports what is happening.
 *
 * When an address fails too many times, it tries the next one of the same station before giving up.
 *
 * Failed downloads are repeated by [StationRetryPolicy]; this covers what the player cannot repeat by itself. A pause or
 * another station cancels it.
 *
 * @param scope where the waits run; it must use the main thread.
 * @param isOnline whether the device has a connection right now.
 * @param onOutage receives the current outage, or `null` when it is over.
 */
@OptIn(UnstableApi::class)
class Reconnector(
    private val player: ExoPlayer,
    private val scope: CoroutineScope,
    private val isOnline: () -> Boolean,
    private val onOutage: (Outage?) -> Unit
) : Player.Listener {
    private var pending: Job? = null
    private var drops = 0
    private var failedAddresses = 0
    private var replacement: MediaItem? = null
    private var soundingSince: Long? = null
    private var outage: Outage? = null

    private val downloads =
        object : AnalyticsListener {
            override fun onLoadError(
                eventTime: AnalyticsListener.EventTime,
                loadEventInfo: LoadEventInfo,
                mediaLoadData: MediaLoadData,
                error: IOException,
                wasCanceled: Boolean
            ) {
                if (!wasCanceled) report(if (isOnline()) Outage.RETRYING else Outage.OFFLINE)
            }
        }

    /** Begins to watch the player. */
    fun start() {
        player.addListener(this)
        player.addAnalyticsListener(downloads)
    }

    override fun onPlaybackStateChanged(playbackState: Int) {
        if (playbackState == Player.STATE_READY) report(null)
    }

    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        val isSameStation = mediaItem != null && mediaItem == replacement
        replacement = null
        if (isSameStation) return
        drops = 0
        failedAddresses = 0
        reset()
    }

    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
        when {
            reason == Player.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM -> restart()

            playWhenReady && pending?.isActive == true -> return

            else -> {
                if (!playWhenReady) failedAddresses = 0
                if (!playWhenReady && outage != null) player.stop()
                reset()
            }
        }
    }

    override fun onPlayerError(error: PlaybackException) {
        if (error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW) restart() else tryNextAddress()
    }

    override fun onIsPlayingChanged(isPlaying: Boolean) {
        if (isPlaying) soundingSince = SystemClock.elapsedRealtime() else forgetDropsIfSteady()
    }

    private fun restart() {
        forgetDropsIfSteady()
        drops += 1
        val wait = retryWaitMillis(drops)
        player.stop()
        player.seekToDefaultPosition()
        if (wait == null) {
            tryNextAddress()
            return
        }
        report(Outage.RETRYING)
        pending?.cancel()
        pending =
            scope.launch {
                delay(wait)
                if (player.playbackState == Player.STATE_IDLE) player.prepare()
            }
        player.play()
    }

    private fun tryNextAddress() {
        drops = 0
        failedAddresses += 1
        val item = player.currentMediaItem
        val next = item?.onNextAddress()
        if (next == null || failedAddresses >= stationAddresses(checkNotNull(item.toStation())).size) {
            failedAddresses = 0
            report(Outage.GAVE_UP)
            return
        }
        report(Outage.RETRYING)
        pending?.cancel()
        pending =
            scope.launch {
                replacement = next
                player.replaceMediaItem(player.currentMediaItemIndex, next)
                player.prepare()
            }
        player.play()
    }

    private fun forgetDropsIfSteady() {
        val since = soundingSince ?: return
        if (SystemClock.elapsedRealtime() - since >= STEADY_SOUND_MILLIS) {
            drops = 0
            failedAddresses = 0
        }
        soundingSince = null
    }

    private fun reset() {
        pending?.cancel()
        report(null)
    }

    private fun report(current: Outage?) {
        if (current == outage) return
        outage = current
        onOutage(current)
    }
}
