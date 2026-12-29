package dev.josermorales.simpleradiobrowser.playback

import androidx.media3.common.MediaItem
import androidx.media3.common.Player

/**
 * Keeps the player's list in the order of [stationOrder] without touching the station that is sounding.
 *
 * @param player the player whose list is arranged.
 */
class StationQueue(private val player: Player) : Player.Listener {
    private var favourites: List<MediaItem> = emptyList()
    private var browsed: List<MediaItem> = emptyList()

    /** Changes the presets and arranges the list at once. */
    fun setFavourites(items: List<MediaItem>) {
        favourites = items
        arrange()
    }

    /** Remembers the list that is about to be played; it is arranged when the player receives it. */
    fun setBrowsed(items: List<MediaItem>) {
        browsed = items
    }

    override fun onEvents(player: Player, events: Player.Events) {
        if (events.containsAny(Player.EVENT_TIMELINE_CHANGED, Player.EVENT_MEDIA_ITEM_TRANSITION)) arrange()
    }

    private fun arrange() {
        val current = player.currentMediaItem?.mediaId ?: return
        val order = stationOrder(current, favourites.map(MediaItem::mediaId), browsed.map(MediaItem::mediaId))
        val queued = List(player.mediaItemCount) { player.getMediaItemAt(it).mediaId }
        if (queued == order) return
        val items = (browsed + favourites).associateBy(MediaItem::mediaId)
        val position = order.indexOf(current)
        player.removeMediaItems(player.currentMediaItemIndex + 1, player.mediaItemCount)
        player.removeMediaItems(0, player.currentMediaItemIndex)
        player.addMediaItems(order.drop(position + 1).mapNotNull(items::get))
        player.addMediaItems(0, order.take(position).mapNotNull(items::get))
    }
}
