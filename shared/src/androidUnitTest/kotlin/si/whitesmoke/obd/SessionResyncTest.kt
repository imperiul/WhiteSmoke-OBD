package si.whitesmoke.obd

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.transport.ChannelTransport

/**
 * Pravi adapter v vozilu (preizkus lastnika 7. 12. 2026): če odgovor pride šele po izteku časa, ga je prejšnja
 * različica prebrala kot odgovor NASLEDNJEGA ukaza – od tam naprej je vsak odgovor »zamaknjen za enega«, nobena
 * vrednost se ne osveži več (obrati obstanejo pri ~800). Seja se mora sama uskladiti.
 */
class SessionResyncTest {

    /** Navidezni adapter: za vsak ukaz vrne pripravljen odgovor po podani zakasnitvi. */
    private class SlowAdapter(private val replies: Map<String, Pair<Long, String>>) : ChannelTransport() {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        override val label = "test"
        override suspend fun open() {}
        override suspend fun write(bytes: ByteArray) {
            val cmd = String(bytes).trim()
            val (wait, text) = replies[cmd] ?: (5L to "?")
            scope.launch { delay(wait); inbound.trySend("$text\r\r>".toByteArray()) }
        }
        override fun close() { scope.cancel(); closeInbound() }
    }

    @Test fun lateReplyDoesNotShiftFollowingReplies() = runBlocking {
        val t = SlowAdapter(mapOf(
            "0105" to (400L to "41 05 7B"),   // pozen odgovor (hladen zagon, počasen krmilnik)
            "010C" to (300L to "41 0C 27 10"), // 2500 obr/min (pride za zaostalim 41 05)
            "010D" to (300L to "41 0D 32"),
        ))
        val s = Elm327Session(t)
        assertEquals(ElmStatus.TIMEOUT, s.execute("0105", 150).status)
        repeat(3) {
            val rpm = s.execute("010C", 1_000)
            val data = need(ElmResponseParser.extractMode01(rpm.lines, 0x0C))
            assertEquals(0x2710, (data[0] shl 8) or data[1])
            val speed = s.execute("010D", 1_000)
            assertEquals(0x32, ElmResponseParser.extractMode01(speed.lines, 0x0D)!![0])
        }
        t.close()
    }

    @Test fun staleReplyAlreadyInBufferIsSkipped() = runBlocking {
        val t = SlowAdapter(mapOf("010C" to (30L to "41 0C 0C 80"), "0105" to (5L to "41 05 7B")))
        val s = Elm327Session(t)
        // zaostal odgovor nekega prejšnjega ukaza pride tik po pošiljanju novega
        t.write("0105\r".toByteArray()) // mimo seje: odgovor 41 05 pride po 5 ms, ko seja že čaka na 010C
        val r = s.execute("010C", 1_000)
        assertEquals(ElmStatus.OK, r.status)
        assertNotNull(ElmResponseParser.extractMode01(r.lines, 0x0C))
        t.close()
    }

    @Test fun expectedHeaders() {
        assertEquals("410C", Elm327Session.expectedHeader("010C"))
        assertEquals("410C", Elm327Session.expectedHeader("010C1"))
        assertEquals("4902", Elm327Session.expectedHeader("0902"))
        assertEquals("43", Elm327Session.expectedHeader("03"))
        assertEquals("4A", Elm327Session.expectedHeader("0A"))
        assertEquals(null, Elm327Session.expectedHeader("ATRV"))
        org.junit.Assert.assertTrue(Elm327Session.belongsTo("7E8 04 41 0C 0B B8\r", "410C"))
        org.junit.Assert.assertTrue(Elm327Session.belongsTo("410C0BB8", "410C"))
        org.junit.Assert.assertTrue(Elm327Session.belongsTo("SEARCHING...\rNO DATA", "410C"))
        org.junit.Assert.assertFalse(Elm327Session.belongsTo("41 05 7B", "410C"))
    }

    private fun <T : Any> need(v: T?): T { assertNotNull(v); return v!! }
}
