package dev.josermorales.simpleradiobrowser.updates

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

private const val CHECK_INTERVAL_MILLIS = 12 * 60 * 60 * 1000L
private const val SHORTEST_ANSWER_MILLIS = 2_000L

/** Why the last attempt to update did not work. */
sealed interface UpdateProblem {
    /** The file did not arrive, or arrived damaged. */
    data object Download : UpdateProblem

    /** Android does not let this app install others. */
    data object NotAllowed : UpdateProblem

    /** The device has no place to allow it, so trying again is useless. */
    data object NotOffered : UpdateProblem

    /** Android did not install it; [code] is its reason. */
    data class Install(val code: Int) : UpdateProblem
}

/** What is known about new versions of the app. */
sealed interface UpdateState {
    /** Nobody has asked yet. */
    data object Unknown : UpdateState

    data object Checking : UpdateState

    data object CheckFailed : UpdateState

    data object UpToDate : UpdateState

    /** There is a newer version; [problem] tells how the last attempt to install it ended, if there was one. */
    data class Available(val release: AppRelease, val problem: UpdateProblem? = null) : UpdateState

    data class Downloading(val release: AppRelease, val percent: Int) : UpdateState

    /** Android has the file and may be asking for confirmation. */
    data class Installing(val release: AppRelease) : UpdateState
}

/**
 * Finds new versions of the app and installs them when asked.
 *
 * @param installedVersion version code of the running app.
 * @param fetch downloads the text of an address, or throws [IOException].
 * @param handOver downloads a version and gives it to Android, reporting the percentage, or throws [IOException].
 * @param now current time, in milliseconds since 1970.
 */
class AppUpdater(
    private val installedVersion: Int,
    private val fetch: suspend (String) -> String,
    private val handOver: suspend (AppRelease, (Int) -> Unit) -> Unit,
    private val now: () -> Long = System::currentTimeMillis
) {
    private val mutableState = MutableStateFlow<UpdateState>(UpdateState.Unknown)
    private var checkedAt: Long? = null

    val state: StateFlow<UpdateState> = mutableState.asStateFlow()

    /** Looks for a new version, unless it was done recently or one is already known. Safe to call often. */
    suspend fun checkIfNeeded() {
        val last = checkedAt
        val isRecent = last != null && now() - last < CHECK_INTERVAL_MILLIS
        if (!isRecent && releaseToInstall() == null) check()
    }

    /** Looks for a new version now. */
    suspend fun check() {
        if (state.value == UpdateState.Checking || isBusy()) return
        mutableState.value = UpdateState.Checking
        mutableState.value =
            try {
                val release = parseRelease(fetch(LATEST_RELEASE_URL))
                checkedAt = now()
                if (release.versionCode > installedVersion) UpdateState.Available(release) else UpdateState.UpToDate
            } catch (error: CancellationException) {
                mutableState.value = UpdateState.Unknown
                throw error
            } catch (_: IOException) {
                UpdateState.CheckFailed
            } catch (_: IllegalArgumentException) {
                UpdateState.CheckFailed
            }
    }

    /** Downloads the new version and gives it to Android. It can be repeated if Android never answered. */
    suspend fun install() {
        val release = releaseToInstall() ?: return
        mutableState.value = UpdateState.Downloading(release, percent = 0)
        try {
            handOver(release) { percent -> mutableState.value = UpdateState.Downloading(release, percent) }
            mutableState.value = UpdateState.Installing(release)
        } catch (error: CancellationException) {
            mutableState.value = UpdateState.Available(release)
            throw error
        } catch (_: IOException) {
            mutableState.value = UpdateState.Available(release, UpdateProblem.Download)
        }
    }

    /** Notes that Android did not install the version it was given. */
    fun onInstallFailed(code: Int) {
        val current = state.value
        if (current is UpdateState.Installing) fail(current.release, UpdateProblem.Install(code))
    }

    /**
     * Notes that this app is still not allowed to install others.
     *
     * @param shownMillis how long Android's question was on screen, or `null` if it could not be opened. One that closes
     * faster than anybody can answer means that the device does not offer it.
     */
    fun onNotAllowed(shownMillis: Long?) {
        val wasAsked = shownMillis != null && shownMillis >= SHORTEST_ANSWER_MILLIS
        releaseToInstall()?.let { fail(it, if (wasAsked) UpdateProblem.NotAllowed else UpdateProblem.NotOffered) }
    }

    private fun fail(release: AppRelease, problem: UpdateProblem) {
        mutableState.value = UpdateState.Available(release, problem)
    }

    private fun isBusy() = state.value is UpdateState.Downloading || state.value is UpdateState.Installing

    private fun releaseToInstall(): AppRelease? = when (val current = state.value) {
        is UpdateState.Available -> current.release
        is UpdateState.Installing -> current.release
        else -> null
    }
}
