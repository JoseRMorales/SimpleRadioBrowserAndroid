package dev.josermorales.simpleradiobrowser.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.josermorales.simpleradiobrowser.BuildConfig
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.files.DOWNLOADS_FOLDER
import dev.josermorales.simpleradiobrowser.files.openDeviceFiles
import dev.josermorales.simpleradiobrowser.updates.UpdateProblem
import dev.josermorales.simpleradiobrowser.updates.UpdateState

/**
 * The version of the app and the button to look for a new one, install it or open the place where it was saved.
 *
 * @param onCheck looks for a new version.
 * @param onInstall installs the one found; Android already lets the app do it.
 * @param onNotAllowed the app is not allowed to install, or the device has no place to allow it.
 */
@Composable
fun AppUpdateRow(state: UpdateState, onCheck: () -> Unit, onInstall: () -> Unit, onNotAllowed: () -> Unit) {
    val context = LocalContext.current
    var isExplorerMissing by remember { mutableStateOf(false) }
    val permission =
        rememberLauncherForActivityResult(StartActivityForResult()) {
            if (context.canInstallApps()) onInstall() else onNotAllowed()
        }
    val install = {
        if (context.canInstallApps()) {
            onInstall()
        } else {
            try {
                permission.launch(
                    Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.fromParts("package", context.packageName, null)
                    )
                )
            } catch (_: ActivityNotFoundException) {
                onNotAllowed()
            }
        }
    }
    SettingRow(
        title = stringResource(R.string.settings_version),
        detail = if (isExplorerMissing) stringResource(R.string.files_missing) else updateDetail(state),
        button =
            stringResource(
                when (state) {
                    is UpdateState.Saved -> R.string.files_open
                    is UpdateState.Available, is UpdateState.Installing -> R.string.settings_update
                    else -> R.string.update_check
                }
            ),
        isEnabled = state != UpdateState.Checking && state !is UpdateState.Downloading,
        onClick = {
            when (state) {
                is UpdateState.Saved -> isExplorerMissing = !context.openDeviceFiles(DOWNLOADS_FOLDER)
                is UpdateState.Available, is UpdateState.Installing -> install()
                else -> onCheck()
            }
        }
    )
}

private fun Context.canInstallApps(): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.O || packageManager.canRequestPackageInstalls()

@Composable
private fun updateDetail(state: UpdateState): String {
    val installed = BuildConfig.VERSION_NAME
    return when (state) {
        UpdateState.Unknown -> installed

        UpdateState.Checking -> stringResource(R.string.update_checking, installed)

        UpdateState.CheckFailed -> stringResource(R.string.update_check_failed, installed)

        UpdateState.UpToDate -> stringResource(R.string.update_none, installed)

        is UpdateState.Downloading ->
            stringResource(R.string.update_downloading, state.release.versionName, state.percent)

        is UpdateState.Installing -> stringResource(R.string.update_installing, state.release.versionName)

        is UpdateState.Saved -> stringResource(R.string.update_saved, state.release.versionName, DOWNLOADS_FOLDER)

        is UpdateState.Available ->
            when (val problem = state.problem) {
                null -> stringResource(R.string.update_available, state.release.versionName, installed)
                UpdateProblem.Download -> stringResource(R.string.update_download_failed, state.release.versionName)
                UpdateProblem.NotAllowed -> stringResource(R.string.update_not_allowed)
                is UpdateProblem.Install -> stringResource(R.string.update_install_failed, problem.code)
            }
    }
}
