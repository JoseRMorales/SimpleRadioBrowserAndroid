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
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import dev.josermorales.simpleradiobrowser.App
import dev.josermorales.simpleradiobrowser.MainActivity
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.stations.Station
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Sound kept before starting. Stations that send less at once take longer to start, but survive short cuts. */
private const val RESERVE_MILLIS = 6_000

/**
 * Owns the only player of the app and keeps it sounding when the screen shows something else.
 *
 * It is a library service so that the device sees a full media player, with the favourites as its list.
 */
class PlaybackService : MediaLibraryService() {
    private val scope: CoroutineScope = MainScope()
    private var mediaSession: MediaLibrarySession? = null

    override fun onCreate() {
        super.onCreate()
        val connectivity = getSystemService(ConnectivityManager::class.java)
        val player = createPlayer(connectivity::isOnline)
        val queue = StationQueue(player)
        val container = (application as App).container
        val library = container.libraryRepository
        val favourites =
            library.library
                .map { it.favourites }
                .distinctUntilChanged()
                .map { stations -> stations.mapNotNull { it.toMediaItem().toPlayable() } }
        player.addListener(PrepareOnStationChange(player))
        player.addListener(queue)
        player.addListener(SoundingStation(player) { scope.launch { library.addRecent(it) } })
        val session =
            MediaLibrarySession
                .Builder(
                    this,
                    LivePlayer(player),
                    FavouritesBrowser(
                        scope = scope,
                        title = getString(R.string.tab_favourites),
                        buttonLog = container.buttonLog,
                        favourites = { favourites.first() },
                        onRequested = queue::setBrowsed
                    )
                ).setSessionActivity(openAppIntent())
                .build()
        mediaSession = session
        scope.launch {
            favourites.collect { items ->
                queue.setFavourites(items)
                session.notifyChildrenChanged(FAVOURITES_FOLDER, items.size, null)
            }
        }
        Reconnector(player, scope, connectivity::isOnline) { session.setSessionExtras(it.toBundle()) }.start()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? = mediaSession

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
        val dataSource = OkHttpDataSource.Factory((application as App).container.streamClient)
        val audioAttributes =
            AudioAttributes
                .Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()
        val loadControl =
            DefaultLoadControl
                .Builder()
                .setBufferDurationsMsForStreaming(
                    DefaultLoadControl.DEFAULT_MIN_BUFFER_MS,
                    DefaultLoadControl.DEFAULT_MAX_BUFFER_MS,
                    RESERVE_MILLIS,
                    RESERVE_MILLIS
                ).build()
        return ExoPlayer
            .Builder(this)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(dataSource).setLoadErrorHandlingPolicy(StationRetryPolicy(isOnline))
            )
            .setLoadControl(loadControl)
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
