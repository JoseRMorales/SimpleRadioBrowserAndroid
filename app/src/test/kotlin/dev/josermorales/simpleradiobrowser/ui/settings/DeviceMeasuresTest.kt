package dev.josermorales.simpleradiobrowser.ui.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class DeviceMeasuresTest {
    @Test
    fun `usable size leaves out the bars on every side`() {
        assertEquals(
            Size(width = 2300, height = 1280),
            usableSize(Size(width = 2560, height = 1440), Edges(left = 200, top = 60, right = 60, bottom = 100))
        )
    }

    @Test
    fun `usable size is never negative`() {
        assertEquals(Size(0, 0), usableSize(Size(10, 10), Edges(20, 20, 0, 0)))
    }

    @Test
    fun `pixels become dp, rounded to the nearest`() {
        assertEquals(Size(width = 1707, height = 960), Size(width = 2560, height = 1440).pxToDp(density = 1.5f))
        assertEquals(Edges(0, 24, 0, 49), Edges(0, 48, 0, 97).pxToDp(density = 2f))
    }
}
