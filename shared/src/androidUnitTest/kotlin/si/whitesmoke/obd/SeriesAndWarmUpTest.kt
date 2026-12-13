package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.WarmUp
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.SeriesHistory
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.pid.PidBatch

/** FS-GRF-02, FS-DSH-12, FS-ELM-08 (izmišljeni podatki). */
class SeriesAndWarmUpTest {

    @Test fun oneHourStaysBoundedAndKeepsPeaks() {
        val h = SeriesHistory()
        val hour = 70 * 60_000
        for (t in 0 until hour step 200) h.add(Sample(t.toDouble(), if (t == 30 * 60_000) 999.0 else 50.0))
        val all = h.since(hour - 60 * 60_000.0)
        assertTrue("${all.size}", all.size < 3_000)
        assertEquals(999.0, all.maxOf { it.value }, 0.0)
        assertTrue(all.first().timeMs < hour - 59 * 60_000.0)
        assertTrue(all.zipWithNext().all { (a, b) -> a.timeMs <= b.timeMs })
    }

    @Test fun leadSampleStartsLineAtLeftEdge() {
        val h = SeriesHistory()
        listOf(0.0, 10_000.0, 70_000.0).forEach { h.add(Sample(it, 1.0)) }
        assertEquals(listOf(10_000.0, 70_000.0), h.since(20_000.0, lead = true).map { it.timeMs })
        assertEquals(1, h.since(90_000.0, lead = true).size)
        assertEquals(0, h.since(90_000.0).size)
    }

    @Test fun coldOilLimitsRevs() {
        val s = WarmUp.of(30.0, 88.0, FuelType.PETROL)!!
        assertEquals(WarmUp.Phase.COLD, s.phase) // voda je topla, olje pa še ne
        assertTrue(s.fromOil); assertEquals(2500, s.maxRpm)
        assertEquals(WarmUp.Phase.WARMING, WarmUp.of(null, 70.0, FuelType.DIESEL)!!.phase)
        assertNull(WarmUp.of(95.0, 90.0, FuelType.PETROL)!!.maxRpm)
        assertNull(WarmUp.of(null, null, FuelType.PETROL))
    }

    @Test fun batchIsParsedStrictly() {
        assertEquals("010C0D05", PidBatch.command(listOf(0x0C, 0x0D, 0x05)))
        val one = PidBatch.parse(listOf("410C1AF80D32"), listOf(0x0C, 0x0D))!!
        assertEquals(50, one[0x0D]!![0])
        val multi = PidBatch.parse(listOf("00A", "0:410C1AF80D32", "1:057B0B64AAAAAA"), listOf(0x0C, 0x0D, 0x05, 0x0B))!!
        assertEquals(setOf(0x0C, 0x0D, 0x05, 0x0B), multi.keys)
        assertEquals(0x7B, multi[0x05]!![0])
        // prepletena odgovora dveh krmilnikov se zavržeta
        assertNull(PidBatch.parse(listOf("00A", "0:410C1AF80D32", "00A", "0:410C1AF80D32", "1:057B0B64AAAAAA"), listOf(0x0C, 0x0D, 0x05, 0x0B)))
        assertEquals(listOf(listOf(0x0C, 0x0D), listOf(0x70)), PidBatch.group(listOf(0x0C, 0x70, 0x0D)))
    }

    @Test fun newReadOnlyCommands() {
        listOf("STI", "STDI", "010C0D05", "010C0D050B0F11", "020000", "020C00").forEach { assertTrue(it, CommandPolicy.isAllowed(it)) }
        listOf("STP53", "STPX", "STSBR2000000", "STSLCS", "010C0D050B0F110405", "020C01", "02", "0100FFF").forEach { assertFalse(it, CommandPolicy.isAllowed(it)) }
    }
}
