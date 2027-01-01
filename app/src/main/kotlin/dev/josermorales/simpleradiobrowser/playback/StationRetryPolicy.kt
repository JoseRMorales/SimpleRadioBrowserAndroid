package dev.josermorales.simpleradiobrowser.playback

import androidx.annotation.OptIn
import androidx.media3.common.C
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.upstream.DefaultLoadErrorHandlingPolicy
import androidx.media3.exoplayer.upstream.LoadErrorHandlingPolicy.LoadErrorInfo

/**
 * Tells the player when to repeat a failed download, following [RetrySchedule].
 *
 * The player keeps "loading" meanwhile, so Android neither stops the service nor forgets that the radio wants to sound.
 *
 * @param isOnline whether the device has a connection right now.
 */
@OptIn(UnstableApi::class)
class StationRetryPolicy(private val isOnline: () -> Boolean) : DefaultLoadErrorHandlingPolicy() {
    private val schedule = RetrySchedule()

    override fun getRetryDelayMsFor(loadErrorInfo: LoadErrorInfo): Long = schedule.waitAfterFailure(
        kind = loadErrorInfo.mediaLoadData.dataType,
        isFirst = loadErrorInfo.errorCount == 1,
        isStationFault = isOnline() && isStationFault(loadErrorInfo.exception)
    ) ?: C.TIME_UNSET

    override fun getMinimumLoadableRetryCount(dataType: Int): Int = Int.MAX_VALUE
}
