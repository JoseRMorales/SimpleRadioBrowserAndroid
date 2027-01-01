package dev.josermorales.simpleradiobrowser.playback

private const val UNREACHABLE_WAIT_MILLIS = 2_000L
private const val LONG_UNREACHABLE_WAIT_MILLIS = 5_000L
private const val QUICK_ATTEMPTS = 10
private val failureWaitsMillis = listOf(1_000L, 2_000L, 5_000L, 10_000L, 15_000L)

/**
 * How long to wait before trying a failing station again.
 *
 * @param failures attempts that have failed in a row, counting the last one.
 * @return milliseconds, or `null` when it is time to give up.
 */
fun retryWaitMillis(failures: Int): Long? = failureWaitsMillis.getOrNull(failures - 1)

/**
 * Decides when to repeat a failed download. It only gives up when the failures are the station's fault: while the server
 * cannot be reached it keeps trying, because Android may take minutes to notice that the coverage is poor.
 *
 * Each kind of download (the audio, or the list of pieces of an HLS station) keeps its own count.
 */
class RetrySchedule {
    private val failures = mutableMapOf<Int, Failures>()

    /**
     * Notes a failed download and says what to do.
     *
     * @param kind type of download.
     * @param isFirst whether the previous attempt had worked.
     * @param isStationFault whether the server answered, but badly.
     * @return milliseconds to wait before the next attempt, or `null` when it is time to give up.
     */
    fun waitAfterFailure(kind: Int, isFirst: Boolean, isStationFault: Boolean): Long? {
        val previous = if (isFirst) Failures() else failures.getOrElse(kind) { Failures() }
        val current =
            if (isStationFault) {
                Failures(answered = previous.answered + 1)
            } else {
                Failures(unreachable = previous.unreachable + 1)
            }
        failures[kind] = current
        return when {
            isStationFault -> retryWaitMillis(current.answered)
            current.unreachable <= QUICK_ATTEMPTS -> UNREACHABLE_WAIT_MILLIS
            else -> LONG_UNREACHABLE_WAIT_MILLIS
        }
    }
}

private data class Failures(val answered: Int = 0, val unreachable: Int = 0)
