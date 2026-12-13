package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.gps.GeoMath
import si.whitesmoke.obd.health.VehicleReport
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.toyota.BatteryResistance
import si.whitesmoke.obd.obd.transport.ObdIoException
import si.whitesmoke.obd.obd.transport.ObdTransport
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** FS-ELM-08, FS-POV-06, FS-DTC-10, FS-HLT-05 (simulirana vozila, izmišljeni podatki). */
class CapableAdapterTest {

    private suspend fun connected(obd: ObdManager) =
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }

    /** prenos, ki se po [afterWrites] ukazih prekine (izguba Bluetooth povezave) */
    private class Flaky(private val inner: ObdTransport, private val afterWrites: Int) : ObdTransport by inner {
        private var n = 0
        override suspend fun write(bytes: ByteArray) { if (++n > afterWrites) throw ObdIoException("izpad"); inner.write(bytes) }
    }

    private fun sim(stn: Boolean = false) = SimulatedElm327Transport(latencyMs = 0L..0L, stn = stn)

    @Test fun obdLinkReadsSeveralValuesPerQuery() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(sim(stn = true)); connected(obd)
            assertTrue(obd.diagnostics.value.capable)
            assertTrue(obd.diagnostics.value.elmVersion!!.contains("OBDLink"))
            obd.setDemand("t", setOf(0x0C, 0x0D, 0x05, 0x04, 0x0B))
            withTimeout(10_000) { while (!obd.values.value.keys.containsAll(setOf(0x0C, 0x0D, 0x05, 0x04, 0x0B))) delay(20) }
            assertTrue(obd.log.value.joinToString("\n"), Regex("01(0C|0D|05|04|0B){3,}").containsMatchIn(obd.log.value.joinToString("\n")))
        } finally { obd.disconnect() }
    }

    @Test fun cheapCloneStaysInSingleQueries() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(sim()); connected(obd)
            assertFalse(obd.diagnostics.value.capable)
            obd.setDemand("t", setOf(0x0C, 0x0D))
            withTimeout(10_000) { while (!obd.values.value.keys.containsAll(setOf(0x0C, 0x0D))) delay(20) }
            assertFalse(Regex("010C0D").containsMatchIn(obd.log.value.joinToString("\n")))
        } finally { obd.disconnect() }
    }

    @Test fun lostConnectionIsReopenedAndChartContinues() = runBlocking {
        val obd = ObdManager()
        try {
            obd.setDemand("t", setOf(0x0C))
            obd.connect(Flaky(sim(), 60), reopen = { sim() }); connected(obd)
            withTimeout(10_000) { while (obd.history(0x0C, 60_000.0).isEmpty()) delay(10) }
            val first = obd.history(0x0C, 60_000.0).first()
            withTimeout(15_000) { while (obd.state.value !is ConnectionState.Connecting) delay(5) }
            connected(obd)
            val before = obd.history(0x0C, 60_000.0).size
            withTimeout(10_000) { while (obd.history(0x0C, 60_000.0).size <= before) delay(20) }
            assertEquals(first, obd.history(0x0C, 60_000.0).first())
        } finally { obd.disconnect() }
    }

    @Test fun freezeFrameAndReportWithoutVin() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(sim()); connected(obd)
            obd.readCodes(); obd.readReadiness()
            val f = obd.readFreezeFrame()!!
            assertNotNull(f.code)
            assertEquals(43.0, f.values.first { it.first.key == 0x0D }.second, 0.0)
            assertEquals(41.0, f.values.first { it.first.key == 0x05 }.second, 0.0)
            val v = Vehicle(name = "Test", vin = "JTDTESTVIN0000001", make = "Demo", year = 2019)
            val r = VehicleReport.build(v, obd.dtc.value, f, obd.readiness.value, emptyList(), obd.values.value, emptyMap(), "1. 1. 2026")
            assertTrue(r, r.contains(f.code!!) && r.contains("Demo"))
            assertFalse(r.contains("JTDTESTVIN"))
            assertTrue(VehicleReport.build(v, null, null, null, emptyList(), emptyMap(), emptyMap(), "").contains("not read") ||
                VehicleReport.build(v, null, null, null, emptyList(), emptyMap(), emptyMap(), "").contains("ni prebrano"))
        } finally { obd.disconnect() }
    }

    @Test fun resistanceNeedsRealLoadChanges() {
        val flat = BatteryResistance(); repeat(60) { flat.add(220.0 + it % 2, 5.0 + it % 3) }
        assertNull(flat.milliOhm)
        val r = BatteryResistance(); repeat(60) { val i = -40.0 + it * 2; r.add(220.0 - 0.3 * i, i) }
        assertEquals(300.0, r.milliOhm!!, 1.0)
    }

    @Test fun compassMath() {
        assertEquals(0, GeoMath.octant(359.0)); assertEquals(2, GeoMath.octant(90.0)); assertEquals(7, GeoMath.octant(-45.0))
        assertEquals(2.0, GeoMath.turn(359.0, 1.0), 1e-9); assertEquals(-2.0, GeoMath.turn(361.0, 359.0), 1e-9)
        assertEquals(111.3, GeoMath.distanceM(46.0, 14.5, 46.001, 14.5), 0.2)
    }
}
