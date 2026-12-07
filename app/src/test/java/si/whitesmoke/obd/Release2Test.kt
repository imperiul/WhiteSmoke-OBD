package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.Coffee
import si.whitesmoke.obd.data.DashboardItem
import si.whitesmoke.obd.data.WidgetKind
import si.whitesmoke.obd.data.dashboardRows
import si.whitesmoke.obd.measure.PerfChartType
import si.whitesmoke.obd.measure.PerfMath
import si.whitesmoke.obd.measure.TracePoint
import si.whitesmoke.obd.obd.elm.Elm327Session
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.ui.components.KeyBars

/** 2.0.0: vmesni časi, vrste grafov, stolpci ključnih vrednosti, kava, zavrnitev brisanja (7F 04). */
class Release2Test {

    /** enakomeren pospešek 10 km/h na sekundo do 160 km/h */
    private val trace = (0..160).map { TracePoint(it / 10.0, it.toDouble()) }

    @Test fun splitsEvery20FromStandstill() {
        val s = PerfMath.splits(trace, 0.0, 160.0)
        assertEquals(listOf(60.0, 80.0, 100.0, 120.0, 140.0), s.map { it.kmh })
        assertEquals(6.0, s.first().timeS, 1e-6)
        assertEquals(14.0, s.last().timeS, 1e-6)
    }

    @Test fun splitsForIntervalAndShortRuns() {
        val interval = trace.filter { it.kmh >= 60 }.map { TracePoint(it.tS - 6.0, it.kmh) }
        assertEquals(listOf(80.0, 100.0, 120.0, 140.0), PerfMath.splits(interval, 60.0, 160.0).map { it.kmh })
        // 0–100: samo 60 in 80 (100 je rezultat)
        assertEquals(listOf(60.0, 80.0), PerfMath.splits(trace.filter { it.kmh <= 100 }, 0.0, 100.0).map { it.kmh })
    }

    @Test fun chartTypes() {
        val d = PerfChartType.DISTANCE_TIME.points(trace)
        // s = v²/(2a): 160 km/h = 44,44 m/s, a = 2,778 m/s² → ~355,6 m
        assertEquals(355.6, d.last().second, 1.0)
        val g = PerfChartType.ACCEL_TIME.points(trace)
        assertEquals(10 / 3.6 / 9.81, g[g.size / 2].second, 0.01)
        val sd = PerfChartType.SPEED_DISTANCE.points(trace)
        assertEquals(160.0, sd.last().second, 1e-9)
    }

    @Test fun keyBarsPickHybridFirstAndMaxSix() {
        val sup = setOf(0x5B, 0x5C, 0x05, 0x70, 0x0B, 0x0F, 0x2F, 0x04)
        val h = KeyBars.pick(hybrid = true, supported = sup)
        assertEquals(0x5B, h.first())
        assertTrue(h.size <= KeyBars.MAX)
        assertTrue(PidKeys.ADAPTER_VOLTAGE in h)
        assertFalse("MAP ni potreben, ko je pravi turbo", 0x0B in h)
        val p = KeyBars.pick(hybrid = false, supported = setOf(0x05, 0x0B, 0x0F))
        assertEquals(listOf(0x05, PidKeys.ADAPTER_VOLTAGE, 0x0B, 0x0F), p)
    }

    @Test fun coffeeNotTooOften() {
        val day = 24L * 3600 * 1000
        val first = 1_000_000_000_000L
        assertFalse(Coffee.shouldAsk(first + 2 * day, first, 10, 0, 0))   // premalo dni
        assertFalse(Coffee.shouldAsk(first + 10 * day, first, 2, 0, 0))   // premalo povezav
        assertTrue(Coffee.shouldAsk(first + 10 * day, first, 3, 0, 0))
        assertFalse(Coffee.shouldAsk(first + 20 * day, first, 9, first + 10 * day, 0)) // pred 21 dnevi
        assertTrue(Coffee.shouldAsk(first + 41 * day, first, 9, first + 10 * day, 0))
        assertFalse(Coffee.shouldAsk(first + 100 * day, first, 9, first + 10 * day, first + 10 * day)) // po kliku 120 dni
    }

    @Test fun negativeResponseBelongsToCommand() {
        assertTrue(Elm327Session.belongsTo("7F 04 22", Elm327Session.expectedHeader("04")!!))
        assertTrue(Elm327Session.belongsTo("44", "44"))
        assertFalse(Elm327Session.belongsTo("41 0C 1A F8", "44"))
    }

    @Test fun keyBarsStayFullInCompact() {
        val rows = dashboardRows(listOf(DashboardItem(id = "k", kind = WidgetKind.KEY_BARS), DashboardItem(id = "a"), DashboardItem(id = "b")), compact = true)
        assertEquals(listOf(listOf("k"), listOf("a", "b")), rows.map { r -> r.map { it.id } })
    }
}
