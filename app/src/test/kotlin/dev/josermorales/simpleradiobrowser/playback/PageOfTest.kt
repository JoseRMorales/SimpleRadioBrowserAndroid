package dev.josermorales.simpleradiobrowser.playback

import org.junit.Assert.assertEquals
import org.junit.Test

class PageOfTest {
    private val items = listOf("a", "b", "c", "d", "e")

    @Test
    fun `takes each page and what is left on the last one`() {
        assertEquals(listOf("a", "b"), pageOf(items, page = 0, pageSize = 2))
        assertEquals(listOf("e"), pageOf(items, page = 2, pageSize = 2))
    }

    @Test
    fun `is empty past the end`() {
        assertEquals(emptyList<String>(), pageOf(items, page = 3, pageSize = 2))
        assertEquals(emptyList<String>(), pageOf(items, page = 1, pageSize = Int.MAX_VALUE))
    }

    @Test
    fun `gives everything when there is no limit`() {
        assertEquals(items, pageOf(items, page = 0, pageSize = Int.MAX_VALUE))
    }

    @Test
    fun `rejects impossible pages`() {
        assertEquals(emptyList<String>(), pageOf(items, page = -1, pageSize = 2))
        assertEquals(emptyList<String>(), pageOf(items, page = 0, pageSize = 0))
    }
}
