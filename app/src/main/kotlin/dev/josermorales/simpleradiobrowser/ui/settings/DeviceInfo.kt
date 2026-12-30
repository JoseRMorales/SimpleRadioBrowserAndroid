package dev.josermorales.simpleradiobrowser.ui.settings

import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.playback.ReceivedButton
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import dev.josermorales.simpleradiobrowser.ui.theme.Samples
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The last buttons received and the measures of the car's screen, plus samples to judge from the seat which sizes can be
 * read and pressed.
 *
 * @param buttons the last physical buttons received, newest first.
 */
@Composable
fun DeviceInfo(buttons: List<ReceivedButton>, modifier: Modifier = Modifier) {
    val density = LocalDensity.current
    val window = LocalWindowInfo.current.containerSize.let { Size(it.width, it.height) }
    val bars = safeDrawingEdges()
    val panel = panelSize(LocalContext.current)
    val windowDp = window.pxToDp(density.density)
    val usableDp = usableSize(window, bars).pxToDp(density.density)
    val barsDp = bars.pxToDp(density.density)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(Dimens.gap)
    ) {
        InfoRow(stringResource(R.string.device_buttons), buttonLines(buttons))
        InfoRow(
            stringResource(R.string.device_android),
            stringResource(R.string.device_android_value, Build.VERSION.RELEASE, Build.VERSION.SDK_INT)
        )
        InfoRow(stringResource(R.string.device_model), "${Build.MANUFACTURER} ${Build.MODEL}")
        InfoRow(
            stringResource(R.string.device_panel),
            stringResource(R.string.device_size_px, panel.width, panel.height)
        )
        InfoRow(
            stringResource(R.string.device_window),
            stringResource(R.string.device_size_both, windowDp.width, windowDp.height, window.width, window.height)
        )
        InfoRow(
            stringResource(R.string.device_usable),
            stringResource(R.string.device_size_dp, usableDp.width, usableDp.height)
        )
        InfoRow(
            stringResource(R.string.device_bars),
            stringResource(R.string.device_bars_value, barsDp.left, barsDp.top, barsDp.right, barsDp.bottom)
        )
        InfoRow(
            stringResource(R.string.device_density),
            stringResource(R.string.device_density_value, density.density, density.fontScale)
        )
        TextSamples()
        ButtonSamples()
    }
}

/** A piece of data with its name. */
@Composable
fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Dimens.gap)) {
        Text(text = label, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(2f)
        )
    }
}

@Composable
private fun buttonLines(buttons: List<ReceivedButton>): String {
    if (buttons.isEmpty()) return stringResource(R.string.device_buttons_none)
    val clock = remember { SimpleDateFormat("H:mm:ss", Locale.getDefault()) }
    val window = stringResource(R.string.device_buttons_window)
    return buttons.joinToString("\n") { "${clock.format(Date(it.time))} · ${it.name} · ${it.sender ?: window}" }
}

@Composable
private fun TextSamples() {
    Text(text = stringResource(R.string.device_text_samples), style = MaterialTheme.typography.titleLarge)
    Samples.textSizes.forEach { size ->
        Text(text = stringResource(R.string.device_text_sample, size.value.toInt()), fontSize = size)
    }
}

@Composable
private fun ButtonSamples() {
    var presses by remember { mutableStateOf(Samples.buttonSizes.associateWith { 0 }) }
    Text(text = stringResource(R.string.device_button_samples), style = MaterialTheme.typography.titleLarge)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(Dimens.gap),
        verticalArrangement = Arrangement.spacedBy(Dimens.gap),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        presses.forEach { (size, count) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                FilledTonalButton(
                    onClick = { presses = presses + (size to count + 1) },
                    modifier = Modifier.size(size)
                ) {
                    Text(text = count.toString(), style = MaterialTheme.typography.titleLarge)
                }
                Text(text = stringResource(R.string.device_button_sample, size.value.toInt()))
            }
        }
    }
}

@Composable
private fun safeDrawingEdges(): Edges {
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val insets = WindowInsets.safeDrawing
    return Edges(
        left = insets.getLeft(density, direction),
        top = insets.getTop(density),
        right = insets.getRight(density, direction),
        bottom = insets.getBottom(density)
    )
}

private fun panelSize(context: Context): Size {
    val manager = context.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager
    val mode = manager.getDisplay(Display.DEFAULT_DISPLAY).mode
    return Size(mode.physicalWidth, mode.physicalHeight)
}
