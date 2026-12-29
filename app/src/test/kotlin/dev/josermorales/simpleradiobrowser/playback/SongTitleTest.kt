package dev.josermorales.simpleradiobrowser.playback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SongTitleTest {
    @Test
    fun `keeps a real title without the spaces around it`() {
        assertEquals("Mecano - Aire", songTitle("  Mecano - Aire ", "LOS40 Classic"))
    }

    @Test
    fun `hides titles with nothing to read`() {
        assertNull(songTitle(null, "RNE"))
        assertNull(songTitle("   ", "RNE"))
        assertNull(songTitle(" - ", "RNE"))
    }

    @Test
    fun `hides the station's own name`() {
        assertNull(songTitle("cadena 100", "Cadena 100"))
    }
}
