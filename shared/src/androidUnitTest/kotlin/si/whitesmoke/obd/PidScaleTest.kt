package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.pid.PidScale
import si.whitesmoke.obd.obd.transport.ChannelTransport

/** FS-PID-09: vozilo s PID 4F/50 spremeni merilo tlaka, lambde in pretoka zraka (izmišljeno vozilo). */
class PidScaleTest {
    private class Car(private val ranges: String?) : ChannelTransport() {
        override val label = "car"
        override suspend fun open() {}
        override fun close() = closeInbound()
        override suspend fun write(bytes: ByteArray) {
            val c = bytes.decodeToString().trim()
            val a = when {
                c == "ATZ" -> "ELM327 v1.5"
                c == "ATDPN" -> "A6"
                c == "ATRV" -> "14.1V"
                c.startsWith("AT") -> "OK"
                c.startsWith("ST") -> "?"
                c.startsWith("0100") -> "410000380001"
                c.startsWith("0120") -> "412000000001"
                c.startsWith("0140") -> if (ranges != null) "414000020000" else "414000000000"
                c.startsWith("014F") -> "414F$ranges"
                c.startsWith("010B") -> "410B96"
                c.startsWith("010C") -> "410C1F40"
                c.startsWith("010D") -> "410D32"
                else -> "NO DATA"
            }
            inbound.trySend((a + "\r\r>").encodeToByteArray())
        }
    }

    private fun map(ranges: String?): Double = runBlocking {
        val obd = ObdManager()
        obd.setDemand("test", setOf(0x0B))
        obd.connect(Car(ranges))
        val v = withTimeout(15_000) { while (obd.values.value[0x0B] == null) delay(20); obd.values.value[0x0B]!!.value }
        obd.disconnect()
        v
    }

    @Test fun manifoldPressureUsesTheRangeReportedByTheCar() {
        assertEquals(150.0, map(null), 1e-9)
        assertEquals(150.0, map("00000000"), 1e-9)       // 0 = običajno merilo
        assertEquals(200.0, map("00000022"), 1e-9)       // 0x22 = 34 → 340 kPa: 150 × 340 / 255
    }

    @Test fun otherSensorsAreScaledAndUnaffectedOnesAreNot() {
        val s = PidScale.of(intArrayOf(4, 16, 64, 0), intArrayOf(131, 0, 0, 0))
        assertEquals(2.0, s.apply(PidKeys.sub(0x24, 0), 1.0), 1e-9)
        assertEquals(2.0, s.apply(PidKeys.sub(0x34, 0), 1.0), 1e-9)
        assertEquals(2.0, s.apply(0x44, 1.0), 1e-9)
        assertEquals(6.0, s.apply(PidKeys.sub(0x24, 1), 3.0), 1e-9)
        assertEquals(-5.0, s.apply(PidKeys.sub(0x34, 1), -10.0), 1e-9)
        assertEquals(1310.0, s.apply(0x10, 655.35), 1e-9)
        assertEquals(150.0, s.apply(0x0B, 150.0), 1e-9)
        assertEquals(90.0, s.apply(0x05, 90.0), 1e-9)
        assertTrue(PidScale.of(null, null).isDefault)
    }
}
