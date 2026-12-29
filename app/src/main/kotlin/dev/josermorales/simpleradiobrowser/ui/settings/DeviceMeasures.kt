package dev.josermorales.simpleradiobrowser.ui.settings

import kotlin.math.roundToInt

/** Space taken from each side of the window, in pixels. */
data class Edges(val left: Int, val top: Int, val right: Int, val bottom: Int)

/** A width and a height, in whichever unit the caller works with. */
data class Size(val width: Int, val height: Int)

/** Part of the window that the bars leave free. */
fun usableSize(window: Size, bars: Edges): Size = Size(
    width = (window.width - bars.left - bars.right).coerceAtLeast(0),
    height = (window.height - bars.top - bars.bottom).coerceAtLeast(0)
)

/**
 * Converts pixels to dp, the unit used to design the screens.
 *
 * @param density pixels in one dp.
 */
fun Int.pxToDp(density: Float): Int = (this / density).roundToInt()

/** Converts a size in pixels to dp. */
fun Size.pxToDp(density: Float): Size = Size(width.pxToDp(density), height.pxToDp(density))

/** Converts the bars from pixels to dp. */
fun Edges.pxToDp(density: Float): Edges = Edges(
    left = left.pxToDp(density),
    top = top.pxToDp(density),
    right = right.pxToDp(density),
    bottom = bottom.pxToDp(density)
)
