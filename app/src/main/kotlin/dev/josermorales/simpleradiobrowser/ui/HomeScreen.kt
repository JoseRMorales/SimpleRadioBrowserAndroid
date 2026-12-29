package dev.josermorales.simpleradiobrowser.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.Player
import dev.josermorales.simpleradiobrowser.playback.PlaybackStatus
import dev.josermorales.simpleradiobrowser.playback.StationPlaylist
import dev.josermorales.simpleradiobrowser.playback.playlistAround
import dev.josermorales.simpleradiobrowser.playback.songTitle
import dev.josermorales.simpleradiobrowser.playback.toMediaItem
import dev.josermorales.simpleradiobrowser.stations.Station
import dev.josermorales.simpleradiobrowser.ui.player.PlayerPanel
import dev.josermorales.simpleradiobrowser.ui.player.rememberPlayerConnection
import dev.josermorales.simpleradiobrowser.ui.player.rememberPlayerUiState
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** The only screen: the player on the left, next to the driver, and the stations on the right. */
@Composable
fun HomeScreen(viewModel: HomeViewModel) {
    val connection = rememberPlayerConnection()
    val player = connection.player
    val state = rememberPlayerUiState(connection)
    val library by viewModel.library.collectAsStateWithLifecycle()
    val station = state.station
    var requested by remember { mutableStateOf<StationPlaylist?>(null) }
    LifecycleStartEffect(viewModel) {
        viewModel.refresh()
        viewModel.checkAppUpdateIfNeeded()
        onStopOrDispose {}
    }
    LaunchedEffect(player, requested) {
        val playlist = requested
        if (player == null || playlist == null) return@LaunchedEffect
        player.choose(playlist)
        player.play()
        requested = null
    }
    RestoreLastStation(player, viewModel)
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Row(
            modifier =
                Modifier
                    .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                    .padding(Dimens.gap),
            horizontalArrangement = Arrangement.spacedBy(Dimens.gap)
        ) {
            PlayerPanel(
                station = station,
                title = station?.let { songTitle(state.rawTitle, it.name) },
                status = state.status,
                isFavourite = station != null && library?.isFavourite(station.id) == true,
                onPrevious = { player?.seekToPrevious() },
                onPlay = { player?.play() },
                onPause = { player?.pause() },
                onNext = { player?.seekToNext() },
                onToggleFavourite = { station?.let(viewModel::toggleFavourite) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            LibraryPanel(
                viewModel = viewModel,
                library = library,
                selectedId = station?.id,
                isPlaying = state.status == PlaybackStatus.PLAYING,
                onPlay = { stations, pressed -> requested = playlistAround(stations, pressed) },
                modifier = Modifier.weight(2f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun RestoreLastStation(player: Player?, viewModel: HomeViewModel) {
    LaunchedEffect(player, viewModel) {
        if (player == null || player.currentMediaItem != null) return@LaunchedEffect
        val library = viewModel.library.filterNotNull().first()
        val last = library.recents.firstOrNull() ?: return@LaunchedEffect
        if (player.currentMediaItem != null) return@LaunchedEffect
        player.choose(playlistAround(library.recents, last))
        if (library.playOnStart) player.play()
    }
}

private fun Player.choose(playlist: StationPlaylist) {
    setMediaItems(playlist.stations.map(Station::toMediaItem), playlist.startIndex, C.TIME_UNSET)
}
