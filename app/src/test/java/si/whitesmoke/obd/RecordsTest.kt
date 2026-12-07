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
