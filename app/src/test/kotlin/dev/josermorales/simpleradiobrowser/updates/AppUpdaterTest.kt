package dev.josermorales.simpleradiobrowser.updates

import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

private val release = AppRelease(2, "0.2.0", "app.apk", 10, "a".repeat(64))
private val latest =
    """{"versionCode": 2, "versionName": "0.2.0", "apk": "app.apk", "size": 10, "sha256": "${release.sha256}"}"""

private fun updater(
    installed: Int = 1,
    now: () -> Long = { 0 },
    fetch: suspend (String) -> String = { latest },
    handOver: suspend (AppRelease, (Int) -> Unit) -> Unit = { _, _ -> },
    save: (suspend (AppRelease, (Int) -> Unit) -> Unit)? = { _, _ -> }
) = AppUpdater(installed, fetch, handOver, save, now)

@OptIn(ExperimentalCoroutinesApi::class)
class AppUpdaterTest {
    @Test
    fun `offers only newer versions`() = runTest {
        val states =
            listOf(1, 2, 3).map { installed -> updater(installed).apply { check() }.state.value }
        assertEquals(listOf(UpdateState.Available(release), UpdateState.UpToDate, UpdateState.UpToDate), states)
    }

    @Test
    fun `says when it could not check`() = runTest {
        val offline = updater(fetch = { throw IOException() }).apply { check() }
        val nonsense = updater(fetch = { "404" }).apply { check() }
        assertEquals(UpdateState.CheckFailed, offline.state.value)
        assertEquals(UpdateState.CheckFailed, nonsense.state.value)
    }

    @Test
    fun `checks again only after a while or after a failure`() = runTest {
        var time = 0L
        var isOnline = false
        var requests = 0
        val updater =
            updater(installed = 2, now = { time }, fetch = {
                requests++
                if (isOnline) latest else throw IOException()
            })
        updater.checkIfNeeded()
        isOnline = true
        updater.checkIfNeeded()
        updater.checkIfNeeded()
        assertEquals(2, requests)
        time = 13 * 60 * 60 * 1000L
        updater.checkIfNeeded()
        assertEquals(3, requests)
    }

    @Test
    fun `downloads, waits for Android and can be repeated`() = runTest {
        var attempts = 0
        lateinit var updater: AppUpdater
        val seen = mutableListOf<UpdateState>()
        updater =
            updater(handOver = { _, onProgress ->
                attempts++
                onProgress(40)
                seen += updater.state.value
            })
        updater.check()
        updater.install()
        assertEquals(listOf<UpdateState>(UpdateState.Downloading(release, 40)), seen)
        assertEquals(UpdateState.Installing(release), updater.state.value)
        updater.install()
        assertEquals(2, attempts)
    }

    @Test
    fun `keeps offering the version after a problem`() = runTest {
        val broken = updater(handOver = { _, _ -> throw IOException() })
        broken.check()
        broken.install()
        assertEquals(UpdateState.Available(release, UpdateProblem.Download), broken.state.value)

        val rejected = updater()
        rejected.check()
        rejected.install()
        rejected.onInstallFailed(code = 2)
        assertEquals(UpdateState.Available(release, UpdateProblem.Install(2)), rejected.state.value)
    }

    @Test
    fun `leaves the version at hand when it cannot install it`() = runTest {
        var saved = 0
        var checks = 0
        val updater =
            updater(
                now = { checks * 24 * 60 * 60 * 1000L },
                fetch = {
                    checks++
                    latest
                },
                handOver = { _, _ -> error("Not allowed") },
                save = { _, _ -> saved++ }
            )
        updater.check()
        updater.saveToInstallByHand()
        updater.checkIfNeeded()
        assertEquals(UpdateState.Saved(release), updater.state.value)
        assertEquals(listOf(1, 1), listOf(saved, checks))
    }

    @Test
    fun `says why it cannot leave the version at hand`() = runTest {
        val offline = updater(save = { _, _ -> throw IOException() }).apply { check() }
        val old = updater(save = null).apply { check() }
        offline.saveToInstallByHand()
        old.saveToInstallByHand()
        assertEquals(UpdateState.Available(release, UpdateProblem.Download), offline.state.value)
        assertEquals(UpdateState.Available(release, UpdateProblem.NotAllowed), old.state.value)
    }

    @Test
    fun `ignores an old answer from Android while downloading`() = runTest {
        val updater = updater(handOver = { _, _ -> awaitCancellation() })
        updater.check()
        val job = launch { updater.install() }
        runCurrent()
        updater.onInstallFailed(code = 3)
        assertEquals(UpdateState.Downloading(release, 0), updater.state.value)
        job.cancel()
        runCurrent()
        assertEquals(UpdateState.Available(release), updater.state.value)
    }
}
