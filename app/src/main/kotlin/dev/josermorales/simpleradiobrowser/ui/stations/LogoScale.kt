package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.ScaleFactor

private const val SQUARE_ENOUGH = 1.2f
private const val WIDE_LOGO_SHARE = 0.85f
private const val MAX_ENLARGEMENT = 3f
private const val SMALLEST_SHARE = 0.3f

/**
 * Fits logos of any size and shape in a square: square ones fill it, wide ones are shown whole, and tiny ones stay
 * small in the middle instead of being stretched until they blur.
 */
object LogoScale : ContentScale {
    override fun computeScaleFactor(srcSize: Size, dstSize: Size): ScaleFactor {
        val toWidth = dstSize.width / srcSize.width
        val toHeight = dstSize.height / srcSize.height
        val fit = minOf(toWidth, toHeight)
        val fill = maxOf(toWidth, toHeight)
        val shape = srcSize.maxDimension / srcSize.minDimension
        val wanted = if (shape <= SQUARE_ENOUGH) fill else fit * WIDE_LOGO_SHARE
        val limit = maxOf(MAX_ENLARGEMENT, fit * SMALLEST_SHARE)
        val scale = minOf(wanted, limit)
        return ScaleFactor(scale, scale)
    }
}
