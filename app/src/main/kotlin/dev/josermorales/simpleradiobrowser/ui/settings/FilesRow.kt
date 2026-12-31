package dev.josermorales.simpleradiobrowser.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.files.openDeviceFiles

/** The button that opens Android's file explorer. */
@Composable
fun FilesRow() {
    val context = LocalContext.current
    var isMissing by remember { mutableStateOf(false) }
    SettingRow(
        title = stringResource(R.string.files_title),
        detail = stringResource(if (isMissing) R.string.files_missing else R.string.files_detail),
        button = stringResource(R.string.files_open),
        isEnabled = true,
        onClick = { isMissing = !context.openDeviceFiles() }
    )
}
