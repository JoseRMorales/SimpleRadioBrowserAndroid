package dev.josermorales.simpleradiobrowser.updates

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

private val sha = "a".repeat(64)

private fun description(code: Int = 2, apk: String = "app-0.2.0.apk", size: Long = 10, sha256: String = sha) =
    """{"versionCode": $code, "versionName": "0.2.0", "apk": "$apk", "size": $size, "sha256": "$sha256", "x": 1}"""

class AppReleaseTest {
    @Test
    fun `reads a version and ignores unknown fields`() {
        val release = parseRelease(description())
        assertEquals(AppRelease(2, "0.2.0", "app-0.2.0.apk", 10, sha), release)
        assertTrue(release.url.endsWith("/latest/download/app-0.2.0.apk"))
    }

    @Test
    fun `rejects unusable descriptions`() {
        val wrong =
            listOf(
                "<html>",
                "{}",
                description(code = 0),
                description(apk = "../other/app.apk"),
                description(apk = "https://a.es/app.apk"),
                description(size = 0),
                description(sha256 = "abc")
            )
        wrong.forEach { text ->
            assertThrows(text, IllegalArgumentException::class.java) { parseRelease(text) }
        }
    }
}
