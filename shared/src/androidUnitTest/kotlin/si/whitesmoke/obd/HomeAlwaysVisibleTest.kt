package si.whitesmoke.obd

import androidx.compose.ui.geometry.Rect
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.HomeTiles
import si.whitesmoke.obd.data.WidgetKind
import si.whitesmoke.obd.data.withPinned
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator
import si.whitesmoke.obd.ui.components.ReorderState
import si.whitesmoke.obd.ui.components.moved
import si.whitesmoke.obd.ui.components.stepped

/** Stolpci in slika pogona so vedno na prvi strani (FS-DSH-10, -16), vrstni red s prstom (FS-DSH-17). */
class HomeAlwaysVisibleTest {

    /** avto, ki na ukaz utihne (ugasnjen kontakt): na vsako poizvedbo Mode 01 pride NO DATA */
    private class Sleepy(private val inner: SimulatedElm327Transport) : ObdTransport by inner {
        @Volatile var asleep = false
        @Volatile var refused = 0
        private var reply: ByteArray? = null
        override suspend fun write(bytes: ByteArray) {
            if (asleep && bytes.decodeToString().startsWith("01")) { refused++; reply = "NO DATA\r\r>".encodeToByteArray() } else inner.write(bytes)
        }
        override suspend fun readChunk(timeoutMs: Long): ByteArray? = reply?.also { reply = null } ?: inner.readChunk(timeoutMs)
    }

    @Test fun `senzor, ki je ze posiljal, po molku avta ne izgine`() = runBlocking {
        val t = Sleepy(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.DIESEL), latencyMs = 0L..0L))
        val obd = ObdManager()
        obd.connect(t, demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
        val keys = setOf(PidKeys.RPM, PidKeys.COOLANT)
        obd.setDemand("t", keys)
        withTimeout(20_000) { while (!obd.values.value.keys.containsAll(keys)) delay(20) }
        t.asleep = true
        withTimeout(40_000) { while (t.refused < 24) delay(50) }
        assertTrue("skriti: ${obd.unavailable.value}", keys.none { it in obd.unavailable.value })
        val before = obd.values.value.getValue(PidKeys.RPM)
        t.asleep = false
        withTimeout(20_000) { while (obd.values.value.getValue(PidKeys.RPM) == before) delay(20) }
        obd.disconnect()
    }

    @Test fun `odstranjeni stalni kartici se vrneta, vrstni red ostalih ostane`() {
        val a = DashboardItem(id = "a", pid = PidKeys.RPM); val b = DashboardItem(id = "b", pid = PidKeys.SPEED)
        val bars = DashboardItem(id = "k", kind = WidgetKind.KEY_BARS); val drive = DashboardItem(id = "d", kind = WidgetKind.DRIVETRAIN)
        assertEquals(listOf(WidgetKind.KEY_BARS, WidgetKind.DRIVETRAIN, WidgetKind.SENSOR, WidgetKind.SENSOR), withPinned(listOf(a, b)).map { it.kind })
        assertEquals(listOf("a", "k", null, "b"), withPinned(listOf(a, bars, b)).map { i -> i.id.takeIf { i.kind != WidgetKind.DRIVETRAIN } })
        // uporabnikova razporeditev se ne spreminja
        listOf(b, drive, a, bars).let { assertEquals(it, withPinned(it)) }
    }

    @Test fun `prosta mesta izbranih ploscic zapolnijo samodejne`() {
        val auto = listOf(5, 6, 7, 8)
        assertEquals(auto, HomeTiles.visible(null, auto) { true })
        assertEquals(listOf(1, 2), HomeTiles.visible(listOf(1, 2), auto) { true })
        assertEquals(listOf(6, 5, 7), HomeTiles.visible(listOf(1, 6, 3), auto) { it > 4 })
    }

    @Test fun `premik postavi kartico na mesto druge`() {
        val l = listOf(1, 2, 3, 4)
        assertEquals(listOf(2, 3, 1, 4), l.moved(1, 3))
        assertEquals(listOf(4, 1, 2, 3), l.moved(4, 1))
        assertEquals(l, l.moved(9, 1))
        assertEquals(listOf(2, 1, 3, 4), l.stepped(2, -1))
        assertEquals(l, l.stepped(1, -1))
        assertEquals(l, l.stepped(4, 1))
        assertEquals(l, l.stepped(9, 1))
    }

    @Test fun `nizka kartica ob visoki ne skace`() {
        val me = Rect(0f, 0f, 100f, 50f); val tall = Rect(0f, 50f, 100f, 350f)
        assertFalse(ReorderState.shouldSwap(me, tall, 100f))
        assertTrue(ReorderState.shouldSwap(me, tall, 310f))
        // po zamenjavi je držana spodaj; pri istem prstu se ne zamenja nazaj
        assertFalse(ReorderState.shouldSwap(Rect(0f, 300f, 100f, 350f), Rect(0f, 0f, 100f, 300f), 310f))
        assertTrue(ReorderState.shouldSwap(me, Rect(100f, 0f, 200f, 50f), 20f))
    }
}
