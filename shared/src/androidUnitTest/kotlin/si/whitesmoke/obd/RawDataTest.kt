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
import si.whitesmoke.obd.obd.raw.RawCatalog
import si.whitesmoke.obd.obd.raw.RawFamily
import si.whitesmoke.obd.obd.raw.RawSignal
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.SimulatedElm327Transport
import si.whitesmoke.obd.sim.VehicleSimulator

/** FS-VSE: vsi javno znani podatki krmilnikov vseh znamk. */
class RawDataTest {

    /** Vsak zapis se razbere, ima ime in enoto; nobeno branje poljubnega odgovora se ne sesuje. */
    @Test fun everyRecordOfEveryMakeIsUsable() {
        var n = 0
        val answers = listOf(IntArray(0), IntArray(1), IntArray(80) { 0xFF }, IntArray(80), IntArray(80) { it * 37 and 0xFF })
        for (f in RawFamily.entries) {
            assertTrue(f.name, f.commands.isNotEmpty())
            assertEquals(f.name, f.commands.size, f.commands.map { it.key }.toSet().size)
            for (c in f.commands) for (s in c.signals) {
                n++
                assertTrue(c.key, s.label.isNotBlank() && s.len in 1..32)
                assertNull(s.read(answers[0]))
                for (a in answers) (s.read(a) as? RawSignal.Reading.Number)?.let { assertTrue("${c.key} ${s.label}", it.value.isFinite()) }
                assertFalse(s.label, Regex("\\bVIN\\b|latitude|longitude|serial", RegexOption.IGNORE_CASE).containsMatchIn(s.label))
            }
        }
        assertTrue("$n", n > 20_000)
    }

    /** Preverba izračuna z ročno določenim zapisom: 16 bitov, deljeno z 10, minus 40, območje do 200. */
    @Test fun valueIsCalculatedAndImplausibleIsHidden() {
        val c = RawCatalog.parse(listOf("=7E2/7EA///\n2101;8:16:0.1:-40:4:c::200::Test;0:1::::cv::::Bit")).single()
        val (t, bit) = c.signals
        assertEquals(RawSignal.Reading.Number(60.0, 1), t.read(intArrayOf(0x80, 0x03, 0xE8)))
        assertNull(t.read(intArrayOf(0, 0xFF, 0xFF))); assertNull(t.read(intArrayOf(0, 0xF0, 0))); assertNull(t.read(intArrayOf(0, 3)))
        assertTrue(t.confirmed && !t.varies && bit.varies)
        assertEquals("7E2", c.ecu.header)
    }

    private suspend fun connect(obd: ObdManager, car: DemoCar) {
        obd.connect(SimulatedElm327Transport(VehicleSimulator(car = car), latencyMs = 0L..0L), demo = true)
        withTimeout(20_000) { while (obd.state.value !is ConnectionState.Connected || obd.vehicle.value == null) delay(20) }
    }

    /** Iskanje pri Lexusu CT 200h: najde vse, na kar avto odgovori, molčeče krmilnike preskoči, znane odgovore zna prebrati hitro. */
    @Test fun searchFindsEverythingTheCarAnswers() = runBlocking {
        val obd = ObdManager()
        try {
            connect(obd, DemoCar.CT200H)
            obd.setRawFamily(RawFamily.TOYOTA, emptySet())
            obd.startRaw()
            withTimeout(60_000) { while (obd.raw.value?.running != false) delay(50) }
            val d = obd.raw.value!!
            assertTrue(d.searched); assertEquals(d.total, d.done)
            assertEquals(RawFamily.TOYOTA.commands.size, d.total)
            assertTrue("${d.answers.size}", d.answers.size > 50)
            assertTrue(d.answers.keys.any { it.ecu.header == "7E2" && it.cmd == "2198" })
            val known = obd.rawKnown
            assertEquals(d.answers.keys.map { it.key }.toSet(), known)
            // naslednja povezava: le znani ukazi
            obd.setRawFamily(null, emptySet()); obd.setRawFamily(RawFamily.TOYOTA, known)
            assertTrue(obd.raw.value!!.answers.isEmpty() && obd.raw.value!!.searched)
            obd.startRaw(onlyKnown = true)
            withTimeout(30_000) { while (obd.raw.value?.running != false) delay(50) }
            assertEquals(known.size, obd.raw.value!!.total); assertEquals(known, obd.rawKnown)
            // iskanje se lahko ustavi
            obd.startRaw(); obd.stopRaw(); assertFalse(obd.raw.value!!.running)
        } finally { obd.disconnect() }
    }

    /** »Beri vse« iskanje začne sam. */
    @Test fun readAllStartsTheSearch() = runBlocking {
        val obd = ObdManager()
        try {
            connect(obd, DemoCar.CT200H)
            obd.setRawFamily(RawFamily.TOYOTA, emptySet()); obd.setReadAll(true)
            withTimeout(30_000) { while (obd.raw.value?.running != true) delay(20) }
        } finally { obd.disconnect() }
    }
}
