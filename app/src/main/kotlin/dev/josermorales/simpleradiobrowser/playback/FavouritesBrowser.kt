package dev.josermorales.simpleradiobrowser.playback

import android.content.Intent
import android.view.KeyEvent
import androidx.annotation.OptIn
import androidx.core.content.IntentCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.LibraryResult
import androidx.media3.session.MediaLibraryService.LibraryParams
import androidx.media3.session.MediaLibraryService.MediaLibrarySession
import androidx.media3.session.MediaSession
import androidx.media3.session.SessionError
import com.google.common.collect.ImmutableList
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.SettableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/** Identifies the folder that holds the favourites. */
const val FAVOURITES_FOLDER = "favourites"

/**
 * Answers the device and the app's screen: shows the favourites as a folder, prepares what is asked to play and notes
 * the buttons that arrive.
 *
 * @param title name of the folder.
 * @param favourites reads the presets in their order, ready to play.
 * @param onRequested receives the stations that are about to be played.
 */
class FavouritesBrowser(
    private val scope: CoroutineScope,
    private val title: String,
    private val buttonLog: ButtonLog,
    private val favourites: suspend () -> List<MediaItem>,
    private val onRequested: (List<MediaItem>) -> Unit
) : MediaLibrarySession.Callback {
    override fun onGetLibraryRoot(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<MediaItem>> = Futures.immediateFuture(LibraryResult.ofItem(folder(), params))

    override fun onGetItem(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        mediaId: String
    ): ListenableFuture<LibraryResult<MediaItem>> = answer {
        val item = if (mediaId == FAVOURITES_FOLDER) folder() else favourites().find { it.mediaId == mediaId }
        item?.let { LibraryResult.ofItem(it, null) } ?: LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
    }

    override fun onGetChildren(
        session: MediaLibrarySession,
        browser: MediaSession.ControllerInfo,
        parentId: String,
        page: Int,
        pageSize: Int,
        params: LibraryParams?
    ): ListenableFuture<LibraryResult<ImmutableList<MediaItem>>> = answer {
        if (parentId == FAVOURITES_FOLDER) {
            LibraryResult.ofItemList(pageOf(favourites(), page, pageSize), params)
        } else {
            LibraryResult.ofError(SessionError.ERROR_BAD_VALUE)
        }
    }

    override fun onAddMediaItems(
        mediaSession: MediaSession,
        controller: MediaSession.ControllerInfo,
        mediaItems: List<MediaItem>
    ): ListenableFuture<List<MediaItem>> {
        if (mediaItems.all { it.requestMetadata.mediaUri != null }) {
            return Futures.immediateFuture(mediaItems.mapNotNull(MediaItem::toPlayable).also(onRequested))
        }
        return answer {
            val saved = favourites().associateBy(MediaItem::mediaId)
            mediaItems.mapNotNull { it.toPlayable() ?: saved[it.mediaId] }.also(onRequested)
        }
    }

    @OptIn(UnstableApi::class)
    override fun onMediaButtonEvent(
        session: MediaSession,
        controllerInfo: MediaSession.ControllerInfo,
        intent: Intent
    ): Boolean {
        IntentCompat
            .getParcelableExtra(intent, Intent.EXTRA_KEY_EVENT, KeyEvent::class.java)
            ?.let { buttonLog.note(it, controllerInfo.packageName) }
        return false
    }

    private fun folder(): MediaItem = MediaItem
        .Builder()
        .setMediaId(FAVOURITES_FOLDER)
        .setMediaMetadata(
            MediaMetadata
                .Builder()
                .setTitle(title)
                .setMediaType(MediaMetadata.MEDIA_TYPE_FOLDER_RADIO_STATIONS)
                .setIsBrowsable(true)
                .setIsPlayable(false)
                .build()
        ).build()

    private fun <T> answer(block: suspend () -> T): ListenableFuture<T> {
        val result = SettableFuture.create<T>()
        scope.launch { result.set(block()) }
        return result
    }
}
