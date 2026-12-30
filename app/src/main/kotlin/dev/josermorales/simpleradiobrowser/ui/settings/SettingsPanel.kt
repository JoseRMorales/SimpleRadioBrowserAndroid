package dev.josermorales.simpleradiobrowser.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.playback.ReceivedButton
import dev.josermorales.simpleradiobrowser.ui.CatalogueUpdate
import dev.josermorales.simpleradiobrowser.ui.StationListState
import dev.josermorales.simpleradiobrowser.ui.theme.Dimens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * What can be changed in the app and, below, the data of the car's screen.
 *
 * @param playOnStart whether the last station sounds by itself when the app starts.
 * @param catalogue the saved stations, to say how many there are and from when.
 * @param update how the last update asked from here is going.
 * @param buttons the last physical buttons received, newest first.
 * @param appUpdate the version of the app and how to change it.
 */
@Composable
fun SettingsPanel(
    playOnStart: Boolean,
    catalogue: StationListState,
    update: CatalogueUpdate,
    buttons: List<ReceivedButton>,
    onPlayOnStartChange: (Boolean) -> Unit,
    onUpdate: () -> Unit,
    modifier: Modifier = Modifier,
    appUpdate: @Composable () -> Unit
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(Dimens.gap)
    ) {
        PlayOnStartRow(isOn = playOnStart, onChange = onPlayOnStartChange)
        HorizontalDivider()
        CatalogueRow(catalogue = catalogue, update = update, onUpdate = onUpdate)
        HorizontalDivider()
        appUpdate()
        HorizontalDivider()
        DeviceInfo(buttons)
    }
}

@Composable
private fun PlayOnStartRow(isOn: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.touchTarget)
                .toggleable(value = isOn, role = Role.Switch, onValueChange = onChange),
        horizontalArrangement = Arrangement.spacedBy(Dimens.gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingText(
            title = stringResource(R.string.settings_play_on_start),
            detail = stringResource(R.string.settings_play_on_start_detail),
            modifier = Modifier.weight(1f)
        )
        Switch(checked = isOn, onCheckedChange = null)
    }
}

@Composable
private fun CatalogueRow(catalogue: StationListState, update: CatalogueUpdate, onUpdate: () -> Unit) {
    val isRunning = update == CatalogueUpdate.RUNNING
    SettingRow(
        title = stringResource(R.string.settings_stations),
        detail =
            when {
                isRunning -> stringResource(R.string.catalogue_loading)
                update == CatalogueUpdate.FAILED -> stringResource(R.string.catalogue_failed)
                else -> catalogueDetail(catalogue)
            },
        button = stringResource(R.string.settings_update),
        isEnabled = !isRunning,
        onClick = onUpdate
    )
}

/** A setting with its explanation on the left and a button on the right, if [button] has a text. */
@Composable
internal fun SettingRow(title: String, detail: String, button: String?, isEnabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(Dimens.gap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingText(title = title, detail = detail, modifier = Modifier.weight(1f))
        if (button != null) {
            FilledTonalButton(
                onClick = onClick,
                enabled = isEnabled,
                modifier = Modifier.heightIn(min = Dimens.touchTarget)
            ) {
                Text(text = button, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun SettingText(title: String, detail: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = title, style = MaterialTheme.typography.titleLarge)
        Text(
            text = detail,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun catalogueDetail(catalogue: StationListState): String = when (catalogue) {
    StationListState.Loading -> stringResource(R.string.catalogue_loading)

    StationListState.Failed -> stringResource(R.string.catalogue_failed)

    is StationListState.Ready -> {
        val date = remember(catalogue.fetchedAt) { shortDate(catalogue.fetchedAt) }
        stringResource(R.string.settings_stations_detail, catalogue.popular.size, date)
    }
}

private fun shortDate(millis: Long): String = SimpleDateFormat("d MMM, H:mm", Locale.getDefault()).format(Date(millis))
