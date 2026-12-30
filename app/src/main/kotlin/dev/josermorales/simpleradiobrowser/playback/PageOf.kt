package dev.josermorales.simpleradiobrowser.playback

/**
 * Takes one page of a list, or nothing when the page is past the end.
 *
 * @param page position of the page, starting at 0.
 * @param pageSize how many items fit in each page.
 */
fun <T> pageOf(items: List<T>, page: Int, pageSize: Int): List<T> {
    val from = page.toLong() * pageSize
    if (page < 0 || pageSize < 1 || from >= items.size) return emptyList()
    val to = (from + pageSize).coerceAtMost(items.size.toLong())
    return items.subList(from.toInt(), to.toInt()).toList()
}
