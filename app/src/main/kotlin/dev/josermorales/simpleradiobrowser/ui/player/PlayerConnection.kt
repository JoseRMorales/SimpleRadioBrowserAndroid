package dev.josermorales.simpleradiobrowser.ui.player

import android.content.ComponentName
import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import dev.josermorales.simpleradiobrowser.playback.Outage
import dev.josermorales.simpleradiobrowser.playback.PlaybackService
import dev.josermorales.simpleradiobrowser.playback.PlaybackStatus
import dev.josermorales.simpleradiobrowser.playback.playbackStatus
import dev.josermorales.simpleradiobrowser.playback.toOutage
import dev.josermorales.simpleradiobrowser.playback.toStation
import dev.josermorales.simpleradiobrowser.stations.Station

/**
 * What the screen shows about the player.
 *
 * @property station the chosen one, or `null` when there is none or before connecting to the service.
 * @property rawTitle title sent by the station, not cleaned.
 */
data class PlayerUiState(
    val station: Station? = null,
    val status: PlaybackStatus = PlaybackStatus.PAUSED,
    val rawTitle: String? = null
)

/**
 * The screen's link with [PlaybackService].
 *
 * @property player remote control of the player, or `null` while it connects.
 * @property outage why the station is silent, if the service says so.
 */
@Stable
class PlayerConnection {
    var player by mutableStateOf<Player?>(null)
        internal set
    var outage by mutableStateOf<Outage?>(null)
        internal set
}

/** Connects the screen to [PlaybackService] and disconnects when it leaves. */
@Composable
fun rememberPlayerConnection(): PlayerConnection {
    val context = LocalContext.current.applicationContext
    val connection = remember { PlayerConnection() }
    DisposableEffect(context) {
        val listener =
            object : MediaController.Listener {
                override fun onExtrasChanged(controller: MediaController, extras: Bundle) {
                    connection.outage = extras.toOutage()
                }
            }
        val token = SessionToken(context, ComponentName(context, PlaybackService::class.java))
        val pending = MediaController.Builder(context, token).setListener(listener).buildAsync()
        pending.addListener(
            {
                val controller = runCatching { pending.get() }.getOrNull()
                connection.outage = controller?.sessionExtras?.toOutage()
                connection.player = controller
            },
            ContextCompat.getMainExecutor(context)
        )
        onDispose {
            connection.player = null
            MediaController.releaseFuture(pending)
        }
    }
    return connection
}

/** Reads the player's state and keeps it up to date while the screen is visible. */
@Composable
fun rememberPlayerUiState(connection: PlayerConnection): PlayerUiState {
    val player = connection.player
    val outage = connection.outage
    var state by remember(player, outage) { mutableStateOf(player?.toUiState(outage) ?: PlayerUiState()) }
    DisposableEffect(player, outage) {
        val listener =
            object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    state = player.toUiState(outage)
                }
            }
        player?.addListener(listener)
        onDispose { player?.removeListener(listener) }
    }
    return state
}

private fun Player.toUiState(outage: Outage?): PlayerUiState = PlayerUiState(
    station = currentMediaItem?.toStation(),
    status =
        playbackStatus(
            playWhenReady = playWhenReady,
            playbackState = playbackState,
            isSuppressed = playbackSuppressionReason != Player.PLAYBACK_SUPPRESSION_REASON_NONE,
            hasError = playerError != null,
            outage = outage
        ),
    rawTitle = mediaMetadata.title?.toString()
)
