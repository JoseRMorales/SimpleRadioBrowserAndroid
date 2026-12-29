package dev.josermorales.simpleradiobrowser.ui.stations

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private const val SAMPLES_PER_SIDE = 32
private const val VISIBLE_ALPHA = 0.5f
private const val DARK_LUMINANCE = 0.1f
private const val LIGHT_LUMINANCE = 0.5f
private const val MIN_TRANSPARENT_SHARE = 0.35f
private const val MIN_DARK_SHARE = 0.25f
private const val MAX_LIGHT_SHARE = 0.15f

/**
 * Whether a logo would be lost on the dark cover and needs a light one.
 *
 * That happens when much of it is transparent and what is drawn is dark. Logos with their own background have little
 * transparency, and the ones with light parts would be lost on the light cover instead.
 *
 * @param pixels colours taken all over the logo.
 */
fun needsLightCover(pixels: List<Color>): Boolean {
    val visible = pixels.filter { it.alpha >= VISIBLE_ALPHA }
    if (visible.isEmpty() || pixels.size - visible.size < pixels.size * MIN_TRANSPARENT_SHARE) return false
    val luminances = visible.map { it.copy(alpha = 1f).luminance() }
    return luminances.count { it < DARK_LUMINANCE } >= visible.size * MIN_DARK_SHARE &&
        luminances.count { it > LIGHT_LUMINANCE } <= visible.size * MAX_LIGHT_SHARE
}

/** Takes colours all over the picture, always the same few whatever its size. */
fun Bitmap.sampleColors(): List<Color> = List(SAMPLES_PER_SIDE * SAMPLES_PER_SIDE) { index ->
    val x = (2 * (index % SAMPLES_PER_SIDE) + 1) * width / (2 * SAMPLES_PER_SIDE)
    val y = (2 * (index / SAMPLES_PER_SIDE) + 1) * height / (2 * SAMPLES_PER_SIDE)
    Color(getPixel(x, y))
}
