package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.HomeTiles
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.HealthKeys
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator
import si.whitesmoke.obd.ui.components.Basis

/** FS-DEM-03 in popravki 2.1.4: demo vozila različnih znamk, gorivo iz krmilnika, shranjene napake, filter delcev. */
class DemoCarsTest {

    private suspend fun connect(car: DemoCar, block: suspend (ObdManager) -> Unit) {
        val obd = ObdManager()
        try {
            obd.connect(SimulatedElm327Transport(VehicleSimulator(car = car), latencyMs = 0L..0L), demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
            block(obd)
        } finally { obd.disconnect() }
    }

    @Test fun eachCarReportsItsOwnMakeFuelAndPids() = runBlocking {
        connect(DemoCar.DIESEL) { obd ->
            assertEquals("Peugeot", obd.vehicle.value?.make)
            assertEquals(4, obd.engine.value.fuelCode)
            assertEquals(true, obd.engine.value.diesel)
            assertTrue(0x8B in obd.supported.value); assertFalse("dizel nima korekcij lambde", 0x06 in obd.supported.value)
        }
        connect(DemoCar.EV) { obd ->
            assertEquals("Kia", obd.vehicle.value?.make)
            assertEquals(FuelType.ELECTRIC, FuelType.ofPid51(obd.engine.value.fuelCode))
            assertFalse("električno vozilo nima vrtljajev", PidKeys.RPM in obd.supported.value)
        }
        connect(DemoCar.OLD) { obd ->
            assertNull("star avto ne pošlje VIN", obd.vehicle.value)
            assertFalse(obd.canAddressEcus)
        }
    }

    @Test fun dieselHomeTilesComeFromTheCarWhenFuelIsNotEntered() {
        val diesel = DemoCar.DIESEL.pids
        val tiles = HomeTiles.auto(FuelType.ofPid51(4), diesel)
        assertTrue(PidKeys.sub(0x8B, 1) in tiles); assertTrue(0x7C in tiles)
        assertFalse("bencinska ploščica", 0x5C in tiles)
    }

    @Test fun storedCodeCountIsNotHiddenBehindAllFine() {
        fun run(values: Map<Int, Double>, stored: List<String> = emptyList()) =
            HealthAnalyzer.analyze(HealthInput({ values[it] }, { _, _ -> emptyList() }, storedCodes = stored))
        val healthy = mapOf(HealthKeys.RPM to 800.0, HealthKeys.COOLANT to 90.0)
        assertTrue(run(healthy + (HealthKeys.MONITOR_STATUS to 0.0)).any { it.id == "ok" })
        val two = run(healthy + (HealthKeys.MONITOR_STATUS to 2.0))
        assertTrue(two.any { it.id == "stored-count" }); assertTrue(two.first { it.id == "stored-count" }.text.sl.contains("sporoča 2 shranjeni napaki")); assertFalse(two.any { it.id == "ok" })
        assertFalse("ko so prebrane, se pokažejo kode", run(healthy + (HealthKeys.MONITOR_STATUS to 2.0), listOf("P0171")).any { it.id == "stored-count" })
        assertNull("napake so podatek vozila, ne ocena", Basis.of(two.first { it.id == "stored-count" }))
        val regen = run(healthy + (HealthKeys.DPF_REGEN to 1.0))
        assertTrue(regen.any { it.id == "dpf-regen" })
    }

    @Test fun dieselAftertreatmentAndGlowPlugDecode() {
        // A = podprto (stanje, zapolnjenost, razdalja), B = regeneracija poteka, C = 50 %, F-G = 412 km
        val d = intArrayOf(0x51, 0x01, 0x80, 0, 0, 0x01, 0x9C)
        assertEquals(1.0, PidCatalog[PidKeys.sub(0x8B, 0)]!!.decode(d), 0.0)
        assertEquals(50.2, PidCatalog[PidKeys.sub(0x8B, 1)]!!.decode(d), 0.1)
        assertEquals(412.0, PidCatalog[PidKeys.sub(0x8B, 2)]!!.decode(d), 0.0)
        assertTrue("brez podpore ni vrednosti", PidCatalog[PidKeys.sub(0x8B, 1)]!!.decode(intArrayOf(0x01, 1, 0x80, 0, 0, 0, 0)).isNaN())
        assertEquals(1.0, PidCatalog[PidKeys.sub(0x65, 0)]!!.decode(intArrayOf(0x08, 0x08)), 0.0)
        assertEquals(0.0, PidCatalog[PidKeys.sub(0x65, 0)]!!.decode(intArrayOf(0x08, 0x00)), 0.0)
    }
}
