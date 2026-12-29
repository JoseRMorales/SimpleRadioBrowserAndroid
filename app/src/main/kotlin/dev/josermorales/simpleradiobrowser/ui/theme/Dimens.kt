package dev.josermorales.simpleradiobrowser.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Sizes that do not depend on the screen. */
object Dimens {
    val gap = 16.dp
    val smallGap = 8.dp
    val tinyGap = 4.dp
    val touchTarget = 76.dp
    val genrePadding = 12.dp
    val icon = 40.dp
    val smallIcon = 32.dp
    val brandIcon = 44.dp
    val newsDot = 14.dp
    val playingBadge = 48.dp
    val selectedBorder = 6.dp
    val panelCorner = 24.dp
    val cardCorner = 16.dp
}

/**
 * Sizes that shrink on a screen as low as a phone's, so that nothing is left out.
 *
 * @property isCompact whether there is no room for the brand nor for the text of some buttons.
 */
data class ScreenSizes(
    val panelPadding: Dp,
    val cover: Dp,
    val sideButton: Dp,
    val mainButton: Dp,
    val buttonGap: Dp,
    val cardMinWidth: Dp,
    val isCompact: Boolean
)

internal val carSizes =
    ScreenSizes(
        panelPadding = 24.dp,
        cover = 300.dp,
        sideButton = 88.dp,
        mainButton = 112.dp,
        buttonGap = 20.dp,
        cardMinWidth = 210.dp,
        isCompact = false
    )

internal val phoneSizes =
    ScreenSizes(
        panelPadding = 12.dp,
        cover = 200.dp,
        sideButton = 76.dp,
        mainButton = 76.dp,
        buttonGap = 12.dp,
        cardMinWidth = 140.dp,
        isCompact = true
    )

/** Sizes chosen by the theme for the current screen. */
val LocalScreenSizes = staticCompositionLocalOf { carSizes }

/** Sizes shown in the car test to choose the final ones. */
object Samples {
    val textSizes = listOf(18.sp, 22.sp, 28.sp, 32.sp, 40.sp)
    val buttonSizes = listOf(76.dp, 96.dp, 120.dp)
}
