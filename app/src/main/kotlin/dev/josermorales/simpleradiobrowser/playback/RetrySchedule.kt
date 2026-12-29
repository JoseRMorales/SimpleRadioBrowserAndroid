package dev.josermorales.simpleradiobrowser.playback

private const val OFFLINE_WAIT_MILLIS = 2_000L
private val failureWaitsMillis = listOf(1_000L, 2_000L, 5_000L, 10_000L, 15_000L)

/**
 * How long to wait before trying a failing station again.
 *
 * @param failures attempts that have failed in a row, counting the last one.
 * @return milliseconds, or `null` when it is time to give up.
 */
fun retryWaitMillis(failures: Int): Long? = failureWaitsMillis.getOrNull(failures - 1)

/**
 * Counts the failures that are the station's fault: without a connection it waits as long as needed.
 *
 * Each kind of download (the audio, or the list of pieces of an HLS station) keeps its own count.
 */
class RetrySchedule {
    private val failures = mutableMapOf<Int, Int>()

    /**
     * Notes a failed download and says what to do.
     *
     * @param kind type of download.
     * @param isFirst whether the previous attempt had worked.
     * @param isOnline whether the device has a connection.
     * @return milliseconds to wait before the next attempt, or `null` when it is time to give up.
     */
    fun waitAfterFailure(kind: Int, isFirst: Boolean, isOnline: Boolean): Long? {
        if (!isOnline) {
            failures[kind] = 0
            return OFFLINE_WAIT_MILLIS
        }
        val count = if (isFirst) 1 else failures.getOrElse(kind) { 0 } + 1
        failures[kind] = count
        return retryWaitMillis(count)
    }
}
