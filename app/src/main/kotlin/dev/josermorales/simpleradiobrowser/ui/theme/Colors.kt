package dev.josermorales.simpleradiobrowser.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

private val Snow = Color(0xFFFAFAFA)
private val Zinc300 = Color(0xFFD4D4D8)
private val Zinc800 = Color(0xFF27272A)
private val Zinc900 = Color(0xFF18181B)
private val Card = Color(0xFF0A0A0A)
private val Blue400 = Color(0xFF51A2FF)
private val Blue500 = Color(0xFF2B7FFF)
private val Night = Color(0xFF24486F)

/** Colours of radio.josermorales.dev. */
internal val appColors =
    darkColorScheme(
        primary = Color.White,
        onPrimary = Color.Black,
        secondaryContainer = Zinc800,
        onSecondaryContainer = Snow,
        tertiary = Blue400,
        tertiaryContainer = Blue500,
        onTertiaryContainer = Color.White,
        background = Color.Black,
        onBackground = Snow,
        surface = Card,
        onSurface = Snow,
        surfaceVariant = Zinc800,
        onSurfaceVariant = Zinc300,
        inverseSurface = Snow
    )

/** Blue light at the top of the station list, as on the web. */
val libraryBackground = Brush.verticalGradient(0f to Night, 0.46f to Zinc900, 1f to Card)
