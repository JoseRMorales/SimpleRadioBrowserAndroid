package dev.josermorales.simpleradiobrowser.updates

import java.io.ByteArrayOutputStream
import java.io.IOException
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

private const val ABC_SHA256 = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
private val abc = "abc".toByteArray()

class VerifiedCopyTest {
    @Test
    fun `copies the expected file`() {
        val output = ByteArrayOutputStream()
        val progress = mutableListOf<Int>()
        copyVerified(abc.inputStream(), output, size = 3, sha256 = ABC_SHA256, onProgress = progress::add)
        assertArrayEquals(abc, output.toByteArray())
        assertEquals(listOf(100), progress)
    }

    @Test
    fun `rejects a cut, longer or different file`() {
        listOf("ab", "abcd", "abd").forEach { text ->
            assertThrows(text, IOException::class.java) {
                copyVerified(text.byteInputStream(), ByteArrayOutputStream(), 3, ABC_SHA256) {}
            }
        }
    }
}
