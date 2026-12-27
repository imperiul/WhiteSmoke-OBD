package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Test
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.TileSize
import si.whitesmoke.obd.data.dashboardRows
import si.whitesmoke.obd.measure.AccelResult
import si.whitesmoke.obd.measure.BrakeEvent
import si.whitesmoke.obd.measure.BrakeSpec
import si.whitesmoke.obd.measure.Records
import si.whitesmoke.obd.measure.RunSpec
import si.whitesmoke.obd.measure.TracePoint
import si.whitesmoke.obd.measure.customDistance
import si.whitesmoke.obd.measure.parse

/** FS-MER-09 rekordi, FS-MER-07 poljubna razdalja, FS-UI-10 kompakten prikaz (izmišljeni rezultati). */
class RecordsTest {
    private fun acc(spec: RunSpec, t: Double, demo: Boolean = false) =
        AccelResult(spec, t, 100.0, 150.0, 100.0, null, 5.0, 0L, demo, emptyList())
    private fun brk(spec: BrakeSpec?, d: Double, demo: Boolean = false) =
        BrakeEvent(50.0, 0.0, 2.0, d, 7.0, 8.0, true, d, 0L, demo, emptyList(), spec)

    @Test fun bestAccelIsShortestTimeWithoutDemo() {
        val best = Records.bestAccel(listOf(acc(RunSpec.ZERO_100, 9.8), acc(RunSpec.ZERO_100, 8.9), acc(RunSpec.ZERO_100, 5.0, demo = true),
            acc(RunSpec.R80_120, 7.1)))
        assertEquals(listOf(8.9, 7.1), best.map { it.timeS })
    }

    @Test fun bestBrakeIsShortestDistanceOfBrakeTests() {
        val s50 = BrakeSpec(50.0, 0.0); val s100 = BrakeSpec(100.0, 0.0)
        val best = Records.bestBrake(listOf(brk(s50, 13.0), brk(s50, 12.2), brk(s100, 45.0), brk(null, 5.0), brk(s50, 3.0, demo = true)))
        assertEquals(listOf(45.0, 12.2), best.map { it.distanceM })
    }

    /** Poročilo lastnika 27. 12. 2026: samostojna 0–100 = 9,19 s, med meritvijo 0–120 pa 8,87 s – rekord je 8,87 s. */
    @Test fun partOfLongerRunCountsAsRecord() {
        val long = AccelResult(RunSpec.custom(0.0, 120.0), 12.0, 120.0, 220.0, 120.0, null, 5.0, 7L, false,
            listOf(TracePoint(0.0, 0.0), TracePoint(4.0, 60.0), TracePoint(8.87, 100.0), TracePoint(12.0, 120.0)))
        val best = Records.bestAccel(listOf(acc(RunSpec.ZERO_100, 9.19), long)).associateBy { it.spec.id }
        assertEquals(8.87, best.getValue("0-100").timeS, 1e-9)
        assertEquals("0-120", best.getValue("0-100").partOf)
        assertEquals(12.0, best.getValue("0-120").timeS, 1e-9)
        assertEquals(8.0, best.getValue("60-120").timeS, 1e-9)
        assertEquals(null, Records.bestAccel(listOf(acc(RunSpec.ZERO_100, 8.5), long)).first { it.spec.id == "0-100" }.partOf)
        // demo se ne šteje, tudi kot del daljše meritve ne
        assertEquals(9.19, Records.bestAccel(listOf(acc(RunSpec.ZERO_100, 9.19), long.copy(demo = true))).single().timeS, 1e-9)
    }

    @Test fun partOfLongerBrakingCountsAsRecord() {
        val e = BrakeEvent(100.0, 0.0, 4.0, 55.6, 6.9, 7.0, true, 55.6, 0L, false, listOf(TracePoint(0.0, 100.0), TracePoint(2.0, 50.0), TracePoint(4.0, 0.0)), BrakeSpec(100.0, 0.0))
        val best = Records.bestBrake(listOf(brk(BrakeSpec(50.0, 0.0), 14.5), e)).associateBy { it.spec.id }
        assertEquals(50 / 3.6, best.getValue("50-0").distanceM, 0.05)
        assertEquals("100-0", best.getValue("50-0").partOf)
        assertEquals(null, best.getValue("100-0").partOf)
    }

    @Test fun customDistanceAndParse() {
        val d = RunSpec.customDistance(201.0)
        assertEquals("0-201m", d.id); assertEquals(201.0, d.distanceM!!, 0.0)
        assertEquals(d, RunSpec.parse("0-201m"))
        RunSpec.PRESETS.forEach { assertEquals(it.id, RunSpec.parse(it.id)?.id) }
        assertEquals(50.0, RunSpec.parse("50-100")!!.fromKmh, 0.0)
    }

    @Test fun compactPairsFullTiles() {
        val f = { id: String -> DashboardItem(id = id, size = TileSize.FULL) }
        val rows = dashboardRows(listOf(f("a"), f("b"), DashboardItem(id = "c", size = TileSize.HALF), DashboardItem(id = "g", size = TileSize.LARGE)), compact = true)
        assertEquals(listOf(listOf("a", "b"), listOf("c"), listOf("g")), rows.map { r -> r.map { it.id } })
    }
}
