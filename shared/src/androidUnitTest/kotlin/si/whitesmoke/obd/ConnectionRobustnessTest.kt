package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import si.whitesmoke.obd.json.JSONException
import si.whitesmoke.obd.json.JSONObject
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.transport.ChannelTransport
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** Prekinitve sredi dela (2.1.1): zaprt zaslon, izgubljena povezava in pokvarjen odgovor ne smejo ustaviti aplikacije. */
class ConnectionRobustnessTest {

    /** navidezni adapter, ki ga je mogoče »izklopiti« med delom */
    private class Unplugged(private val inner: SimulatedElm327Transport) : ObdTransport by inner {
        @Volatile var lost = false
        override suspend fun write(bytes: ByteArray) { if (lost) throw java.io.IOException("lost"); inner.write(bytes) }
    }

    private suspend fun ObdManager.awaitConnected() = withTimeout(20_000) { state.first { it is ConnectionState.Connected } }

    /** Uporabnik zapre zaslon med branjem krmilnikov: naslov se vrne, običajno branje teče naprej v isti povezavi. */
    @Test fun leavingScreenDuringEcuReadKeepsConnection() = runBlocking {
        val obd = ObdManager()
        obd.setDemand("t", setOf(PidKeys.SPEED))
        obd.connect(SimulatedElm327Transport(latencyMs = 5L..10L))
        obd.awaitConnected()
        repeat(5) { n ->
            val j = launch { obd.readEcuCodes() }
            delay(20L + 23 * n)
            j.cancel()
            j.join()
            val before = obd.values.value[PidKeys.SPEED]?.timeMs ?: 0.0
            withTimeout(5_000) { obd.values.first { (it[PidKeys.SPEED]?.timeMs ?: 0.0) > before } }
            assertTrue(obd.state.value.toString(), obd.state.value is ConnectionState.Connected)
        }
        obd.disconnect()
    }

    /** Povezava se izgubi med branjem napak: sporočilo namesto sesutja. */
    @Test fun lostConnectionDuringReadsIsReported() = runBlocking {
        val obd = ObdManager()
        val t = Unplugged(SimulatedElm327Transport(latencyMs = 1L..2L))
        obd.connect(t)
        obd.awaitConnected()
        t.lost = true
        assertTrue(obd.readCodes() is DtcResult.Failed)
        obd.readMonitorTests()
        obd.readEcuCodes()
        obd.readFreezeFrame()
        obd.captureToyota { _, _ -> }
        obd.disconnect()
        assertEquals(ConnectionState.Disconnected, obd.state.value)
    }

    /** Prekinjena stara povezava ne sme prepisati stanja (prej je lahko ostalo »Povezovanje«). */
    @Test fun disconnectStaysDisconnected() = runBlocking {
        repeat(20) { n ->
            val obd = ObdManager()
            obd.setDemand("t", setOf(PidKeys.SPEED, PidKeys.RPM))
            obd.connect(SimulatedElm327Transport(latencyMs = 1L..2L))
            obd.awaitConnected()
            delay(n.toLong())
            obd.disconnect()
            delay(30)
            assertEquals(ConnectionState.Disconnected, obd.state.value)
        }
    }

    /** Ukaz, prekinjen med čakanjem: njegov pozni odgovor se ne sme prebrati kot odgovor naslednjega. */
    @Test fun cancelledCommandDoesNotShiftReplies() = runBlocking {
        class Echo : ChannelTransport() {
            override val label = "t"
            override suspend fun open() {}
            override suspend fun write(bytes: ByteArray) {
                val c = String(bytes).trim()
                launch { delay(120); inbound.trySend((if (c == "ATRV") "12.6V" else "41 0D 32").toByteArray() + "\r\r>".toByteArray()) }
            }
            override fun close() = closeInbound()
        }
        val s = Elm327Session(Echo())
        val j = launch { s.execute("010D", 1_000) }
        delay(40)
        j.cancel()
        j.join()
        assertEquals(listOf("12.6V"), s.execute("ATRV", 1_000).lines)
        assertEquals(0x32, ElmResponseParser.extractMode01(s.execute("010D", 1_000).lines, 0x0D)!![0])
    }

    /** Nesmiselno globok JSON (spletni odgovor) se zavrne kot vsaka druga napačna oblika. */
    @Test fun deeplyNestedJsonIsRejected() {
        try {
            JSONObject("{\"a\":" + "[".repeat(100_000))
            fail("zavrnitev pričakovana")
        } catch (_: JSONException) {
        }
        assertEquals(1, JSONObject("{\"a\":[[[1]]]}").getJSONArray("a").length())
    }
}
