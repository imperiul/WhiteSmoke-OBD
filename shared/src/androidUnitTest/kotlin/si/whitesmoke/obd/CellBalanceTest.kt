package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.toyota.CellBalance
import si.whitesmoke.obd.obd.toyota.CellBalance.Grade
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** FS-TOY-08 in FS-TOY-09: zdravje baterije po celicah in moč elektromotorja (izmišljeni podatki). */
class CellBalanceTest {
    private fun blocks(weak: Double = 0.0) = List(10) { if (it == 4) 16.0 - weak else 16.0 }
    private fun CellBalance.feed(n: Int, amp: Double, v: List<Double>) = repeat(n) { add(amp, v) }

    @Test fun weakBlockHidesAtRestAndShowsUnderLoad() {
        val b = CellBalance(blocks = true, loadA = CellBalance.LOAD_HYBRID)
        assertNull("brez meritev ni ocene", b.result)
        b.feed(CellBalance.MIN + 1, 0.5, blocks(0.1))
        val rest = b.result!!
        assertEquals(Grade.GOOD, rest.grade); assertFalse("samo mirovanje je predhodna ocena", rest.complete)
        b.feed(CellBalance.MIN + 1, 40.0, blocks(1.3))
        val r = b.result!!
        assertEquals(Grade.WEAK, r.grade); assertTrue(r.complete)
        assertEquals(5, r.weakest); assertEquals(0.1, r.restV!!, 0.001); assertEquals(1.3, r.loadV!!, 0.001)
    }

    @Test fun healthyPackIsGoodAndNoiseAveragesOut() {
        val b = CellBalance(blocks = false, loadA = CellBalance.LOAD_HYBRID)
        // šum tipal ±30 mV na drugi celici vsakič: ena sama meritev bi kazala 60 mV razlike
        repeat(40) { k -> b.add(if (k < 20) 0.0 else 30.0, List(56) { 3.7 + if (it == k) 0.03 else if (it == k + 1) -0.03 else 0.0 }) }
        assertEquals(Grade.GOOD, b.result!!.grade)
        assertTrue(b.result!!.loadV!! < 0.01)
    }

    @Test fun changingCurrentIsNotMixedIn() {
        val b = CellBalance(blocks = true, loadA = CellBalance.LOAD_HYBRID)
        // tok se je med branjem spremenil (pospeševanje → zaviranje ali močan skok): meritev se zavrže
        repeat(10) { b.add(60.0, blocks(1.5)); b.add(-40.0, blocks()) }
        repeat(10) { b.add(25.0, blocks(1.5)); b.add(90.0, null) }
        assertNull(b.result)
    }

    @Test fun onlyMinAndMaxGivesNoCellNumber() {
        val b = CellBalance(blocks = false, loadA = CellBalance.LOAD_EV)
        b.feed(5, 1.0, listOf(3.80, 3.68))
        assertEquals(Grade.WEAK, b.result!!.grade); assertNull(b.result!!.weakest)
    }

    @Test fun motorPowerFromSpeedAndTorque() {
        assertEquals(15.71, HybridData(motorRpm = 3000.0, motorTorque = 50.0).motorKw!!, 0.01)
        assertEquals(-12.57, HybridData(motorRpm = 2000.0, motorTorque = -60.0).motorKw!!, 0.01)
        assertEquals(0.0, HybridData(motorRpm = -1.0, motorTorque = 0.0).motorKw!!, 0.001)
        assertNull("brez navora ni moči", HybridData(motorRpm = 3000.0).motorKw)
    }

    @Test fun simulatedHybridIsRatedEndToEnd() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        t.toyota.nimh = true
        val obd = ObdManager()
        try {
            obd.connect(t, demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
            obd.setHybridDemand("test", true)
            withTimeout(90_000) { while (obd.hybrid.value?.balance == null) delay(100) }
            val r = obd.hybrid.value!!.balance!!
            assertTrue(r.blocks); assertEquals(5, r.weakest)
        } finally { obd.disconnect() }
    }
}
