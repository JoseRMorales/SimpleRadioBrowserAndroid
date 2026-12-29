package dev.josermorales.simpleradiobrowser.playback

/**
 * Decides what "previous" and "next" walk through, on screen and on the steering wheel. The list wraps around.
 *
 * A station outside the list goes before the first one: "next" enters by the first and "previous" by the last.
 *
 * @param current chosen station.
 * @param favourites presets in their order; they always win.
 * @param browsed stations of the list where the current one was pressed, used while there are no favourites.
 */
fun stationOrder(current: String, favourites: List<String>, browsed: List<String>): List<String> {
    val walk = favourites.ifEmpty { browsed }
    return if (current in walk) walk else listOf(current) + walk
}
