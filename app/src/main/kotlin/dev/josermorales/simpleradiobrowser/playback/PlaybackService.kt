package dev.josermorales.simpleradiobrowser.playback

import android.app.PendingIntent
import android.content.Intent
import android.net.ConnectivityManager
import androidx.annotation.OptIn
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dev.josermorales.simpleradiobrowser.App
import dev.josermorales.simpleradiobrowser.MainActivity
import dev.josermorales.simpleradiobrowser.stations.Station
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Owns the only player of the app and keeps it sounding when the screen shows something else. */
class PlaybackService : MediaSessionService() {
    private val scope: CoroutineScope = MainScope()
    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        val connectivity = getSystemService(ConnectivityManager::class.java)
        val player = createPlayer(connectivity::isOnline)
        val queue = StationQueue(player)
        val library = (application as App).container.libraryRepository
        player.addListener(PrepareOnStationChange(player))
        player.addListener(queue)
        player.addListener(SoundingStation(player) { scope.launch { library.addRecent(it) } })
        scope.launch {
            library.library.map { it.favourites }.distinctUntilChanged().collect { favourites ->
                queue.setFavourites(favourites.mapNotNull { it.toMediaItem().toPlayable() })
            }
        }
        val session =
            MediaSession
                .Builder(this, LivePlayer(player))
                .setSessionActivity(openAppIntent())
                .setCallback(PlayableItems(onRequested = queue::setBrowsed))
                .build()
        mediaSession = session
        Reconnector(player, scope, connectivity::isOnline) { session.setSessionExtras(it.toBundle()) }.start()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession

    override fun onDestroy() {
        scope.cancel()
        mediaSession?.run {
            player.release()
            release()
        }
        mediaSession = null
        super.onDestroy()
    }

    @OptIn(UnstableApi::class)
    private fun createPlayer(isOnline: () -> Boolean): ExoPlayer {
        val dataSource = OkHttpDataSource.Factory((application as App).container.httpClient)
        val audioAttributes =
            AudioAttributes
                .Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()
        return ExoPlayer
            .Builder(this)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(dataSource).setLoadErrorHandlingPolicy(StationRetryPolicy(isOnline))
            )
            .setAudioAttributes(audioAttributes, true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .setMaxSeekToPreviousPositionMs(Long.MAX_VALUE)
            .setPauseAtEndOfMediaItems(true)
            .setStuckBufferingDetectionTimeoutMs(Int.MAX_VALUE)
            .setStuckSuppressedDetectionTimeoutMs(Int.MAX_VALUE)
            .build()
            .apply { repeatMode = Player.REPEAT_MODE_ALL }
    }

    private fun openAppIntent(): PendingIntent = PendingIntent.getActivity(
        this,
        0,
        Intent(this, MainActivity::class.java),
        PendingIntent.FLAG_IMMUTABLE
    )
}

private class PrepareOnStationChange(private val player: Player) : Player.Listener {
    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
        if (player.playWhenReady && player.playbackState == Player.STATE_IDLE) {
            player.prepare()
        }
    }
}

private class SoundingStation(private val player: Player, private val onSounding: (Station) -> Unit) : Player.Listener {
    override fun onIsPlayingChanged(isPlaying: Boolean) {
        if (isPlaying) player.currentMediaItem?.toStation()?.let(onSounding)
    }
}

private class PlayableItems(private val onRequested: (List<MediaItem>) -> Unit) : MediaSession.Callback {
    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: List<MediaItem>
    ): ListenableFuture<List<MediaItem>> {
        val playable = mediaItems.mapNotNull(MediaItem::toPlayable)
        onRequested(playable)
        return Futures.immediateFuture(playable)
    }
}
