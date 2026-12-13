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
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.elm.ReadOnlyViolation
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.obd.toyota.HybridMode
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridCatalog as C
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.sim.SimulatedElm327Transport

/** FS-TOY: Toyota hibrid – razbiranje, varovalo naslova in celotna pot skozi simuliran adapter. */
class ToyotaHybridTest {

    private fun ints(vararg b: Int) = b

    @Test fun decodesHybridValues() {
        var d = HybridData()
        d = ToyotaHybridDecoder.apply(d, C.SOC, ints(0x99))
        assertEquals(60.0, d.soc!!, 0.01)
        // 216 V (= 13824/64), tok −12,5 A (polnjenje)
        d = ToyotaHybridDecoder.apply(d, C.HV_POWER, ints(0, 0, 0x36, 0x00, 0xFF, 0x83))
        assertEquals(216.0, d.hvVoltage!!, 0.01)
        assertEquals(-12.5, d.hvCurrent!!, 0.01)
        assertEquals(-2.7, d.powerKw!!, 0.01)
        // motor 3000 obr/min, 50 Nm
        d = ToyotaHybridDecoder.apply(d, C.MOTOR, ints(0x8B, 0xB8, 0, 0, 0, 0, 0x81, 0x90))
        assertEquals(3000.0, d.motorRpm!!, 0.0)
        assertEquals(50.0, d.motorTorque!!, 0.01)
        d = ToyotaHybridDecoder.apply(d, C.MOTOR_INVERTER_T, ints(85))
        assertEquals(45.0, d.motorInverterT!!, 0.0)
        // celice: 3,7 V in 3,65 V, nato prazna mesta (FFFF) se izpustijo
        val c1 = (3.7 * 65535 / 5).toInt(); val c2 = (3.65 * 65535 / 5).toInt()
        d = ToyotaHybridDecoder.apply(d, C.CELL_VOLTAGES, ints(c1 shr 8, c1 and 0xFF, c2 shr 8, c2 and 0xFF, 0xFF, 0xFF))
        assertEquals(2, d.cells.size)
        assertEquals(3.7, d.cells[0], 0.001)
        // temperature: (raw/256) − 50
        d = ToyotaHybridDecoder.apply(d, C.BATTERY_TEMPS, ints(0x4E, 0x00, 0x4F, 0x00))
        assertEquals(28.0, d.batteryTemps[0], 0.01)
        assertEquals(29.0, d.batteryTemps[1], 0.01)
    }

    @Test fun findsPayloadAndNegativeResponse() {
        assertEquals(listOf(0x80), ToyotaHybridDecoder.payload(ints(0x62, 0x1F, 0x5B, 0x80), C.SOC)!!.toList())
        assertNull(ToyotaHybridDecoder.payload(ints(0x7F, 0x22, 0x31), C.SOC))
        assertEquals(0x31, ToyotaHybridDecoder.negative(ints(0x7F, 0x22, 0x31), 0x22))
        assertEquals(listOf("C1241", "B1421-1F"), ToyotaHybridDecoder.udsCodes(ints(0x59, 0x02, 0xFF, 0x52, 0x41, 0x00, 0x09, 0x94, 0x21, 0x1F, 0x08)))
        assertEquals(emptyList<String>(), ToyotaHybridDecoder.udsCodes(ints(0x59, 0x02, 0xFF)))
        assertEquals(listOf("B1421"), ToyotaHybridDecoder.legacyCodes(ints(0x53, 0x01, 0x94, 0x21), 0x53))
    }

    @Test fun healthFlagsWeakCellAndHeat() {
        val good = HybridHealth.assess(HybridData(cells = List(20) { 3.70 + it * 0.001 }))
        assertEquals(HybridHealth.Level.OK, good.single().level)
        val weak = HybridHealth.assess(HybridData(cells = List(20) { if (it == 7) 3.45 else 3.70 }, batteryTemps = listOf(30.0, 62.0)))
        assertTrue(weak.any { it.level == HybridHealth.Level.DANGER && "8" in it.text.en })
        assertTrue(weak.any { it.level == HybridHealth.Level.DANGER && "hot" in it.title.en })
    }

    @Test fun flowModeFromPowerAndEngine() {
        assertEquals(HybridMode.EV, HybridFlow.mode(HybridData(hvVoltage = 200.0, hvCurrent = 40.0), 0.0, 30.0))
        assertEquals(HybridMode.REGEN, HybridFlow.mode(HybridData(hvVoltage = 200.0, hvCurrent = -40.0), 0.0, 50.0))
        assertEquals(HybridMode.ENGINE_AND_MOTOR, HybridFlow.mode(HybridData(hvVoltage = 200.0, hvCurrent = 50.0), 2500.0, 90.0))
        assertEquals(HybridMode.CHARGING, HybridFlow.mode(HybridData(hvVoltage = 200.0, hvCurrent = -20.0), 1200.0, 0.0))
        assertEquals(HybridMode.STOPPED, HybridFlow.mode(HybridData(), 0.0, 0.0))
        // speljevanje, ko podatka o hitrosti še ni: motor dobiva moč, torej vozilo ne stoji
        assertEquals(HybridMode.EV, HybridFlow.mode(HybridData(hvVoltage = 200.0, hvCurrent = 75.0), 0.0, null))
    }

    /** naslov se v seji šteje le, ko ga adapter potrdi; standardne poizvedbe na drugem krmilniku niso mogoče */
    @Test fun sessionTracksHeaderAndBlocksStandardQueriesOnOtherEcu() = runBlocking {
        val t = SimulatedElm327Transport(latencyMs = 0L..0L)
        t.open()
        val s = Elm327Session(t)
        assertNull(s.header)
        s.execute("ATSH7D2", 1000)
        assertEquals("7D2", s.header)
        assertTrue(runCatching { s.execute("010C", 1000) }.exceptionOrNull() is ReadOnlyViolation)
        assertTrue(runCatching { s.execute("2E1F5B00", 1000) }.exceptionOrNull() is ReadOnlyViolation)
        val r = s.execute("221F5B", 1000)
        assertTrue(r.isOk)
        s.execute("ATSH7DF", 1000)
        assertNull(s.header)
    }

    @Test fun endToEndHybridDataAndEcuCodesInDemo() = runBlocking {
        val obd = ObdManager()
        try {
            obd.connect(SimulatedElm327Transport(latencyMs = 0L..0L), demo = true)
            withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected) delay(20) }
            assertTrue(obd.canAddressEcus)
            obd.setHybridDemand("test", true)
            val d = withTimeout(20_000) {
                while (obd.hybrid.value?.cells.isNullOrEmpty()) delay(50)
                obd.hybrid.value!!
            }
            assertTrue(d.responding)
            assertNotNull(d.soc)
            assertTrue(d.hvVoltage!! in 150.0..260.0)
            assertEquals(56, d.cells.size)
            assertEquals(4, d.batteryTemps.size)
            assertTrue(d.unsupported.isEmpty())

            val codes = obd.readEcuCodes()
            assertEquals(EcuDtc.Codes(listOf("C1241"), EcuDtc.Method.UDS), codes[ToyotaEcu.BRAKES])
            assertEquals(EcuDtc.Codes(listOf("B1421"), EcuDtc.Method.KWP), codes[ToyotaEcu.CLIMATE])
            assertEquals(EcuDtc.Codes(emptyList(), EcuDtc.Method.UDS), codes[ToyotaEcu.AIRBAG])

            // brisanje: ABS da, zračne blazine ne (niti ukaz se ne pošlje)
            assertEquals(ObdManager.ClearResult.Cleared, obd.clearEcuCodes(ToyotaEcu.BRAKES))
            assertEquals(EcuDtc.Codes(emptyList(), EcuDtc.Method.UDS), obd.ecuCodes.value[ToyotaEcu.BRAKES])
            assertFalse(obd.clearEcuCodes(ToyotaEcu.AIRBAG) == ObdManager.ClearResult.Cleared)
            assertEquals(ObdManager.ClearResult.Cleared, obd.clearEcuCodes(ToyotaEcu.CLIMATE))

            // po vsem tem standardno branje še vedno deluje (naslov je vrnjen na 7DF)
            assertTrue(obd.readCodes() is si.whitesmoke.obd.obd.DtcResult.Codes)
            val capture = obd.captureToyota()
            assertTrue("22182E" in capture && "221F5B" in capture)
            assertFalse(si.whitesmoke.obd.sim.VehicleSimulator.DEMO_VIN in capture)
        } finally {
            obd.disconnect()
        }
    }
}
