package dev.josermorales.simpleradiobrowser.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LOW_SCREEN = 600.dp

/**
 * Applies the app's colours, text and sizes to everything inside it.
 *
 * @param content the UI that uses the theme.
 */
@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val height = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val isLow = height < LOW_SCREEN
    CompositionLocalProvider(LocalScreenSizes provides if (isLow) phoneSizes else carSizes) {
        MaterialTheme(
            colorScheme = appColors,
            typography = appTypography(stationName = if (isLow) 28.sp else 40.sp),
            content = content
        )
    }
}

private fun appTypography(stationName: TextUnit) = Typography(
    headlineLarge = TextStyle(fontSize = stationName, lineHeight = stationName * 1.15f, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 26.sp, lineHeight = 32.sp),
    titleMedium = TextStyle(fontSize = 24.sp, lineHeight = 30.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp)
)
