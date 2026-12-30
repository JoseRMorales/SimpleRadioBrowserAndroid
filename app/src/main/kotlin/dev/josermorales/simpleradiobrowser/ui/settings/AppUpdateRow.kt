package dev.josermorales.simpleradiobrowser.ui.settings

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import dev.josermorales.simpleradiobrowser.BuildConfig
import dev.josermorales.simpleradiobrowser.R
import dev.josermorales.simpleradiobrowser.updates.UpdateProblem
import dev.josermorales.simpleradiobrowser.updates.UpdateState

/**
 * The version of the app and the button to look for a new one or install it.
 *
 * @param onCheck looks for a new version.
 * @param onInstall installs the one found; Android already lets the app do it.
 * @param onNotAllowed the app is still not allowed; receives how many milliseconds Android's question was on screen, or
 * `null` if it could not be opened.
 */
@Composable
fun AppUpdateRow(state: UpdateState, onCheck: () -> Unit, onInstall: () -> Unit, onNotAllowed: (Long?) -> Unit) {
    val context = LocalContext.current
    var askedAt by rememberSaveable { mutableLongStateOf(0L) }
    val permission =
        rememberLauncherForActivityResult(StartActivityForResult()) {
            if (context.canInstallApps()) onInstall() else onNotAllowed(SystemClock.elapsedRealtime() - askedAt)
        }
    val canInstall = state is UpdateState.Available || state is UpdateState.Installing
    val isOffered = (state as? UpdateState.Available)?.problem != UpdateProblem.NotOffered
    SettingRow(
        title = stringResource(R.string.settings_version),
        detail = updateDetail(state),
        button = if (isOffered) {
            stringResource(
                if (canInstall) R.string.settings_update else R.string.update_check
            )
        } else {
            null
        },
        isEnabled = state != UpdateState.Checking && state !is UpdateState.Downloading,
        onClick = {
            when {
                !canInstall -> onCheck()

                context.canInstallApps() -> onInstall()

                else ->
                    try {
                        askedAt = SystemClock.elapsedRealtime()
                        permission.launch(
                            Intent(
                                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                                Uri.fromParts("package", context.packageName, null)
                            )
                        )
                    } catch (_: ActivityNotFoundException) {
                        onNotAllowed(null)
                    }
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

        is UpdateState.Available ->
            when (val problem = state.problem) {
                null -> stringResource(R.string.update_available, state.release.versionName, installed)

                UpdateProblem.Download -> stringResource(R.string.update_download_failed, state.release.versionName)

                UpdateProblem.NotAllowed -> stringResource(R.string.update_not_allowed)

                UpdateProblem.NotOffered -> stringResource(
                    R.string.update_not_offered,
                    state.release.versionName,
                    installed
                )

                is UpdateProblem.Install -> stringResource(R.string.update_install_failed, problem.code)
            }
    }
}
