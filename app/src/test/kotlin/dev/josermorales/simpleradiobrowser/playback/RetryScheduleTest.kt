package dev.josermorales.simpleradiobrowser.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

private const val AUDIO = 1
private const val LIST = 2

class RetryScheduleTest {
    private val schedule = RetrySchedule()

    private fun fail(isFirst: Boolean = false, isStationFault: Boolean = true, kind: Int = AUDIO) =
        schedule.waitAfterFailure(kind, isFirst, isStationFault)

    @Test
    fun `waits longer each time and then gives up`() {
        val waits = List(6) { fail(isFirst = it == 0) }
        assertEquals(listOf(1_000L, 2_000L, 5_000L, 10_000L, 15_000L, null), waits)
    }

    @Test
    fun `never gives up while the station cannot be reached`() {
        val waits = List(500) { fail(isFirst = it == 0, isStationFault = false) }
        assertEquals(List(10) { 2_000L } + List(490) { 5_000L }, waits)
    }

    @Test
    fun `starts counting when the station answers`() {
        repeat(4) { fail(isFirst = it == 0) }
        fail(isStationFault = false)
        assertEquals(1_000L, fail())
        assertEquals(2_000L, fail())
    }

    @Test
    fun `starts again after a success`() {
        repeat(6) { fail(isFirst = it == 0) }
        assertNull(fail())
        assertEquals(1_000L, fail(isFirst = true))
    }

    @Test
    fun `counts each kind of download apart`() {
        repeat(3) { fail(isFirst = it == 0) }
        assertEquals(1_000L, fail(isFirst = true, kind = LIST))
        assertEquals(10_000L, fail())
    }
}
