package dev.josermorales.simpleradiobrowser.ui.stations

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LogoBackgroundTest {
    private val navy = Color(0xFF232B4E)

    private fun logo(vararg parts: Pair<Color, Int>) = parts.flatMap { (color, amount) -> List(amount) { color } }

    @Test
    fun `dark letters without a background need a light cover`() {
        assertTrue(needsLightCover(logo(Color.Transparent to 90, navy to 10)))
        assertTrue(needsLightCover(logo(Color.Transparent to 70, Color.Red to 20, Color.Black to 10)))
    }

    @Test
    fun `a dark logo with its own background stays as it is`() {
        assertFalse(needsLightCover(logo(Color.Transparent to 22, Color.Black to 70, Color.White to 8)))
        assertFalse(needsLightCover(logo(Color.Black to 100)))
    }

    @Test
    fun `light letters stay on the dark cover`() {
        assertFalse(needsLightCover(logo(Color.Transparent to 60, Color.Black to 25, Color.White to 15)))
    }

    @Test
    fun `bright colours stay on the dark cover`() {
        assertFalse(needsLightCover(logo(Color.Transparent to 80, Color.Red to 20)))
    }

    @Test
    fun `an empty picture stays on the dark cover`() {
        assertFalse(needsLightCover(logo(Color.Transparent to 100)))
    }
}
