package si.whitesmoke.obd

import si.whitesmoke.obd.data.fromJson
import si.whitesmoke.obd.data.toJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.health.DriveSummary
import si.whitesmoke.obd.health.DriveTracker
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.HealthKeys
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.monitor.MonitorTest
import si.whitesmoke.obd.obd.pid.PidKeys

/** FS-HLT-01 … -05: celostna ocena iz več senzorjev, napovedi in povzetki voženj (izmišljeni podatki). */
class HealthAnalyzerTest {

    /** Vhod iz stalnih vrednosti; zgodovina = ista vrednost 30× v oknu (ali posebna zgodovina iz [hist]). */
    private fun input(
        values: Map<Int, Double>,
        hist: Map<Int, List<Sample>> = emptyMap(),
        spec: VehicleSpec? = null,
        runningMin: Double? = 10.0,
        monitor: List<MonitorTest> = emptyList(),
        drives: List<DriveSummary> = emptyList(),
        pending: List<String> = emptyList(),
    ) = HealthInput(
        value = { values[it] },
        history = { k, w -> hist[k] ?: values[k]?.let { v -> (0 until 30).map { Sample(it * w / 30, v) } }.orEmpty() },
        spec = spec, runningMin = runningMin, pendingCodes = pending, monitor = monitor, drives = drives,
    )

    private fun List<Insight>.byId(id: String) = firstOrNull { it.id == id }

    private val healthy = mapOf(
        HealthKeys.RPM to 820.0, HealthKeys.SPEED to 0.0, HealthKeys.COOLANT to 90.0,
        HealthKeys.STFT1 to 1.0, HealthKeys.LTFT1 to 2.0, PidKeys.ADAPTER_VOLTAGE to 14.1,
    )

    @Test fun healthyCarGivesOnlyOk() {
        val out = HealthAnalyzer.analyze(input(healthy))
        assertEquals(listOf("ok"), out.map { it.id })
        assertEquals(Severity.OK, out[0].severity)
    }

    @Test fun overheatingIsDanger() {
        val out = HealthAnalyzer.analyze(input(healthy + (HealthKeys.COOLANT to 115.0)))
        assertEquals(Severity.DANGER, out.byId("coolant")?.severity)
        // najbolj nujno je prvo
        assertEquals("coolant", out.first().id)
        assertNull(out.byId("ok"))
    }

    /** ogrevanje po hladnem zagonu (60 → 95 °C) ni pregrevanje */
    @Test fun normalWarmUpIsNotOverheating() {
        val h = (0..18).map { Sample(it * 10_000.0, 60.0 + it * 2) }
        val out = HealthAnalyzer.analyze(input(healthy + (HealthKeys.COOLANT to 96.0), hist = mapOf(HealthKeys.COOLANT to h)))
        assertNull(out.byId("coolant-forecast"))
    }

    @Test fun risingCoolantIsForecast() {
        // 2 °C na minuto v zadnjih 3 min, zdaj 100 °C → 112 °C čez ~6 min
        val h = (0..18).map { Sample(it * 10_000.0, 94.0 + it * 2.0 / 6) }
        val out = HealthAnalyzer.analyze(input(healthy + (HealthKeys.COOLANT to 100.0), hist = mapOf(HealthKeys.COOLANT to h)))
        val f = out.byId("coolant-forecast")
        assertNotNull(f)
        assertEquals(InsightKind.FORECAST, f!!.kind)
    }

    @Test fun lowRunningVoltageMeansNoCharging() {
        val out = HealthAnalyzer.analyze(input(healthy + (PidKeys.ADAPTER_VOLTAGE to 12.4)))
        assertEquals(Severity.DANGER, out.byId("charging")?.severity)
    }

    @Test fun leanMixtureOnPetrolButNotOnDiesel() {
        val lean = healthy + (HealthKeys.STFT1 to 8.0) + (HealthKeys.LTFT1 to 12.0)
        assertEquals(Severity.WARN, HealthAnalyzer.analyze(input(lean)).byId("trim-lean-1")?.severity)
        val diesel = VehicleSpec(fuel = FuelType.DIESEL)
        assertNull(HealthAnalyzer.analyze(input(lean, spec = diesel)).byId("trim-lean-1"))
    }

    @Test fun misfiresFromSelfTestsNameTheCylinder() {
        val m = listOf(
            MonitorTest(0xA4, 0x0C, 0x24, 14.0, 0.0, 65535.0, ""),
            MonitorTest(0xA2, 0x0C, 0x24, 0.0, 0.0, 65535.0, ""),
        )
        val f = HealthAnalyzer.analyze(input(healthy, monitor = m)).byId("misfire")
        assertNotNull(f)
        assertEquals(Severity.WARN, f!!.severity)
        assertTrue(f.title.sl.contains("3"))
    }

    @Test fun pendingCodeIsEarlyWarning() {
        val f = HealthAnalyzer.analyze(input(healthy, pending = listOf("P0301"))).byId("pending")
        assertEquals(InsightKind.FORECAST, f?.kind)
    }

    private fun drive(n: Int, rest: Double? = 12.6, ltft: Double? = 2.0) = DriveSummary(
        startMs = n * 86_400_000L, minutes = 20.0, km = 15.0, restVoltage = rest, runVoltage = 14.1,
        ltft1 = ltft, ltft2 = null, warmupMin = 8.0, maxCoolant = 95.0, idleRpm = 800.0,
    )

    @Test fun batteryTrendAcrossDrivesForecastsStartingProblems() {
        val drives = (0 until 8).map { drive(it, rest = 12.6 - it * 0.05) }
        val f = HealthAnalyzer.analyze(input(healthy, drives = drives)).byId("trend-battery")
        assertNotNull(f)
        assertEquals(InsightKind.FORECAST, f!!.kind)
        // stabilen akumulator → brez opozorila
        assertNull(HealthAnalyzer.analyze(input(healthy, drives = (0 until 8).map { drive(it) })).byId("trend-battery"))
        // premalo voženj → brez trenda
        assertNull(HealthAnalyzer.analyze(input(healthy, drives = drives.take(4))).byId("trend-battery"))
    }

    @Test fun growingFuelTrimTrend() {
        val drives = (0 until 8).map { drive(it, ltft = 2.0 + it * 1.0) }
        assertNotNull(HealthAnalyzer.analyze(input(healthy, drives = drives)).byId("trend-ltft-1"))
    }

    @Test fun driveSummaryRoundTripsThroughJson() {
        val d = drive(3).copy(ltft2 = null, idleRpm = 812.5)
        assertEquals(d, DriveSummary.fromJson(d.toJson()))
    }

    @Test fun driveTrackerSummarisesADrive() {
        val t = DriveTracker()
        var now = 0.0
        // pred zagonom: 12,5 V
        t.sample(now) { if (it == PidKeys.ADAPTER_VOLTAGE) 12.5 else if (it == HealthKeys.RPM) 0.0 else null }
        // 10 min vožnje, hladen zagon, ogrevanje do 90 °C
        while (now < 10 * 60_000.0) {
            now += 2_000.0
            val coolant = 20.0 + now / 60_000.0 * 10
            val v = mapOf(HealthKeys.RPM to 2000.0, HealthKeys.SPEED to 60.0, HealthKeys.COOLANT to coolant,
                PidKeys.ADAPTER_VOLTAGE to 14.2, HealthKeys.LTFT1 to 3.0)
            assertNull(t.sample(now) { v[it] })
        }
        assertEquals(10.0, t.runningMinutes(now)!!, 0.05)
        // motor ugasne; po več kot 60 s se vožnja konča
        val off = mapOf(HealthKeys.RPM to 0.0)
        assertNull(t.sample(now + 30_000) { off[it] })
        val s = t.sample(now + 62_000) { off[it] }
        assertNotNull(s)
        s!!
        assertEquals(12.5, s.restVoltage!!, 1e-9)
        assertEquals(14.2, s.runVoltage!!, 1e-9)
        assertEquals(6.0, s.warmupMin!!, 0.1)
        assertEquals(10.0, s.km, 0.1)
        assertEquals(3.0, s.ltft1!!, 1e-9)
        assertNull(s.ltft2)
        assertNull(t.runningMinutes(now + 70_000))
        // kratka vožnja (< 3 min) se ne shrani
        val t2 = DriveTracker()
        t2.sample(0.0) { if (it == HealthKeys.RPM) 900.0 else null }
        assertNull(t2.finish(60_000.0))
        assertFalse(t2.runningMinutes(70_000.0) != null)
    }
}
