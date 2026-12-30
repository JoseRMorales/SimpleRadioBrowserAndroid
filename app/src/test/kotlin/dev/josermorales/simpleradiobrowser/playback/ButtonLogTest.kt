package dev.josermorales.simpleradiobrowser.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class ButtonLogTest {
    private var time = 0L
    private val log = ButtonLog(now = { ++time })

    @Test
    fun `starts empty`() {
        assertEquals(emptyList<ReceivedButton>(), log.buttons.value)
    }

    @Test
    fun `shows the newest first with its sender`() {
        log.note("MEDIA_NEXT", sender = "a.car")
        log.note("MEDIA_PAUSE", sender = null)
        assertEquals(
            listOf(ReceivedButton("MEDIA_PAUSE", null, 2), ReceivedButton("MEDIA_NEXT", "a.car", 1)),
            log.buttons.value
        )
    }

    @Test
    fun `keeps only the last five`() {
        repeat(8) { log.note("$it", sender = null) }
        assertEquals(listOf("7", "6", "5", "4", "3"), log.buttons.value.map { it.name })
    }
}
