package si.whitesmoke.obd

import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.ev.HvChooser
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** Primer lastnika (27. 12. 2026): Lexus CT 200h 2011 ni kazal hibridnih podatkov, ker uporablja starejši zapis. */
class Ct200hTest {

    @Test fun olderHybridSendsBatteryMotorsAndBlocks() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(SimulatedElm327Transport(VehicleSimulator(car = DemoCar.CT200H), latencyMs = 0L..0L), demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected || obd.vehicle.value == null) delay(20) }
            assertEquals("Lexus", obd.vehicle.value?.make)
            val choice = HvChooser.choose("Lexus", FuelType.HYBRID, null, toyotaOn = false, demo = false, socPid = true)!!
            assertTrue(choice.toyota)
            obd.setHybridChoice(choice)
            obd.setHybridDemand("test", true)
            var d: HybridData? = null
            val end = System.nanoTime() + 20_000_000_000L
            while (System.nanoTime() < end) {
                d = obd.hybrid.value
                if (d != null && d.blocks.isNotEmpty() && d.blockResistance.isNotEmpty() && d.soc != null) break
                delay(100)
            }
            val h = d!!
            assertEquals("TY-21", h.variant)
            assertTrue(h.responding && !h.silent)
            assertEquals(14, h.blocks.size)
            assertTrue(h.blocks.all { it in 10.0..20.0 })
            assertTrue(h.blocks.sum() in 180.0..240.0)
            assertEquals(14, h.blockResistance.size)
            assertEquals(34.0, h.blockResistance[4], 0.01)
            listOf(h.soc, h.hvVoltage, h.hvCurrent, h.motorRpm, h.motorTorque, h.genRpm, h.genT, h.motorT, h.genInverterT,
                h.motorInverterT, h.inverterCoolantT, h.converterT, h.voltageAfterBoost, h.fanPercent).forEach { assertNotNull(h.toString(), it) }
            assertEquals(40.0 to 80.0, h.socWindow)
            assertEquals(3, h.batteryTemps.size)
            val codes = obd.readEcuCodes()
            assertEquals(listOf("C1214", "C1253"), (codes[ToyotaEcu.BRAKES] as EcuDtc.Codes).codes)
        } finally { obd.disconnect() }
    }
}
