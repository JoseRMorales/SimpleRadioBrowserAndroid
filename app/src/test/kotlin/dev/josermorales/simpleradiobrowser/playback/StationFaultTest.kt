package dev.josermorales.simpleradiobrowser.playback

import androidx.media3.common.ParserException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StationFaultTest {
    @Test
    fun `an unreachable server is not the station's fault`() {
        listOf(UnknownHostException(), ConnectException(), SocketTimeoutException(), null).forEach {
            assertFalse(isStationFault(it))
        }
    }

    @Test
    fun `an answer that is not audio is the station's fault`() {
        assertTrue(isStationFault(ParserException.createForMalformedContainer("", null)))
    }
}
