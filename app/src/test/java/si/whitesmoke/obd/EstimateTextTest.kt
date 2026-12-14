package si.whitesmoke.obd

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.health.BatteryMonitor
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.health.WarmUp
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.measure.TripComputer
import si.whitesmoke.obd.obd.toyota.BatteryResistance
import si.whitesmoke.obd.obd.toyota.CellBalance
import si.whitesmoke.obd.obd.toyota.HybridHealth
import si.whitesmoke.obd.ui.components.Basis
import java.io.File

/** FS-UI-16: razlage ocen so popolne v vseh jezikih, številke v njih pa se ujemajo z mejami v kodi. */
class EstimateTextTest {
    private val langs = listOf("", "-en", "-de", "-fr", "-es", "-it", "-pt", "-pl")

    private fun load(lang: String): Map<String, String> {
        val path = "src/main/res/values$lang/strings.xml"
        val f = File(path).takeIf { it.exists() } ?: File("app/$path")
        return Regex("<string name=\"(est_[a-z_]+)\">(.*?)</string>").findAll(f.readText()).associate { it.groupValues[1] to it.groupValues[2] }
    }

    /** številke brez ločil tisočic in z decimalno piko */
    private fun numbers(s: String): List<Double> =
        Regex("\\d+(?:[.,]\\d+)?").findAll(s.replace(Regex("(?<![\\d.,])([1-9])[ .,](\\d{3})(?!\\d)"), "$1$2")).map { it.value.replace(',', '.').toDouble() }.sorted().toList()

    private val explained = setOf("est_tag", "est_how", "est_trust", "est_data", "est_notice", "est_notice_title")

    @Test fun everyExplanationSaysHowAndHowReliable() {
        val en = load("-en")
        val keys = en.keys - explained
        assertEquals(Basis.entries.size, keys.size)
        for (lang in langs) {
            val t = load(lang)
            for (k in keys) {
                val text = t.getValue(k)
                assertEquals("$lang $k: dva odstavka", 2, text.split("\\n\\n").count { it.length > 40 })
                assertEquals("$lang $k: številke", numbers(en.getValue(k)), numbers(text))
            }
        }
    }

    @Test fun numbersInExplanationsMatchTheCode() {
        val t = load("-en")
        fun has(key: String, vararg x: Number) = x.forEach { assertTrue("$key: $it", it.toDouble() in numbers(t.getValue(key))) }
        has("est_warm", WarmUp.OIL_COLD, WarmUp.OIL_READY, WarmUp.COOLANT_COLD, WarmUp.COOLANT_READY,
            WarmUp.of(20.0, null, null)!!.maxRpm!!, WarmUp.of(60.0, null, null)!!.maxRpm!!)
        has("est_findings", HybridHealth.BATTERY_WARM_HYBRID, HybridHealth.BATTERY_WARM_EV, HybridHealth.INVERTER_WARM)
        has("est_cells", CellBalance.MIN, CellBalance.REST_A, CellBalance.LOAD_HYBRID, CellBalance.LOAD_EV, HybridHealth.BLOCK_SPREAD_OK,
            HybridHealth.BLOCK_SPREAD_WARN, HybridHealth.CELL_SPREAD_OK * 1000, HybridHealth.CELL_SPREAD_WARN * 1000)
        has("est_resistance", BatteryResistance.MIN_POINTS, BatteryResistance.MIN_SPREAD_A)
        has("est_soh", HybridHealth.SOH_WARRANTY)
        // 12 V: 11,9 V = 0 %, 12,7 V = 100 %; meje zagona in polnjenja
        assertEquals(0, BatteryMonitor.socOf(11.9)); assertEquals(100, BatteryMonitor.socOf(12.71))
        assertEquals(BatteryMonitor.Crank.OK, BatteryMonitor.crankOf(10.0)); assertEquals(BatteryMonitor.Crank.WEAK, BatteryMonitor.crankOf(9.6))
        assertEquals(BatteryMonitor.Charging.OK, BatteryMonitor.chargingOf(13.5)); assertEquals(BatteryMonitor.Charging.OK, BatteryMonitor.chargingOf(15.0))
        assertEquals(BatteryMonitor.Charging.LOW, BatteryMonitor.chargingOf(12.69))
        // 14,7 kg zraka/s = 1 kg goriva/s; 1 l = 0,745 kg
        assertEquals(3600 / 0.745 / 1000, TripComputer(true).lph(null, 14.7)!!.first, 1e-6)
    }

    @Test fun forecastsAndConclusionsAreExplainedDifferently() {
        fun i(id: String) = Insight(id, Severity.WARN, InsightKind.NOW, L("a", "a"), L("a", "a"))
        assertEquals(Basis.TREND, Basis.of(i("trend-battery")))
        assertEquals(Basis.TREND, Basis.of(i("coolant-forecast")))
        assertEquals(Basis.INSIGHT, Basis.of(i("m06-33")))
    }
}
