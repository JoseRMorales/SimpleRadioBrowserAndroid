package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.compose.ui.geometry.Size
import org.junit.Assert.assertEquals
import org.junit.Test

class LogoScaleTest {
    @Test
    fun `a square logo fills the cover`() {
        assertEquals(2f, scale(Size(192f, 192f), cover = 384f), 0.001f)
    }

    @Test
    fun `an almost square logo is cropped instead of leaving a gap`() {
        assertEquals(2f, scale(Size(220f, 200f), cover = 400f), 0.001f)
    }

    @Test
    fun `a wide logo is shown whole, with some air around it`() {
        assertEquals(0.85f, scale(Size(400f, 100f), cover = 400f), 0.001f)
    }

    @Test
    fun `a small logo is enlarged three times at most`() {
        assertEquals(3f, scale(Size(64f, 64f), cover = 384f), 0.001f)
    }

    @Test
    fun `a tiny logo still takes part of the cover`() {
        assertEquals(0.3f * 384f, 16f * scale(Size(16f, 16f), cover = 384f), 0.001f)
    }

    private fun scale(logo: Size, cover: Float) = LogoScale.computeScaleFactor(logo, Size(cover, cover)).scaleX
}
