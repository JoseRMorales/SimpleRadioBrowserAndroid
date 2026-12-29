package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import coil3.toBitmap
import dev.josermorales.simpleradiobrowser.R

private const val FALLBACK_SHARE = 0.62f
private const val FALLBACK_ALPHA = 0.55f

/**
 * A station's logo on a dark square, a light one if it would not be seen, or the app's radio when it has none or it cannot be loaded.
 *
 * It is decorative: the station's name is always written next to it.
 */
@Composable
fun StationLogo(url: String?, shape: Shape, modifier: Modifier = Modifier) {
    var hasFailed by remember(url) { mutableStateOf(false) }
    var isOnLight by remember(url) { mutableStateOf(false) }
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = modifier.clip(shape).background(if (isOnLight) colors.inverseSurface else colors.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        if (url == null || hasFailed) {
            Image(
                painter = painterResource(R.drawable.ic_logo),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(FALLBACK_SHARE).alpha(FALLBACK_ALPHA)
            )
        } else {
            AsyncImage(
                model = url,
                contentDescription = null,
                onSuccess = { isOnLight = needsLightCover(it.result.image.toBitmap().sampleColors()) },
                onError = { hasFailed = true },
                contentScale = LogoScale,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
