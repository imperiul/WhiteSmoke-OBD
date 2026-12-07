package si.whitesmoke.obd.health

import si.whitesmoke.obd.platform.currentTimeMillis

import si.whitesmoke.obd.obd.pid.PidKeys

/**
 * Zbira povzetek trenutne vožnje (FS-HLT-03). Kliče se približno vsaki 2 s z zadnjimi vrednostmi; čista logika brez
 * Androida (preizkus: HealthAnalyzerTest). Vožnja se začne, ko motor teče (> 400 obr/min), in konča ob prekinitvi
 * povezave ali ko motor stoji več kot 60 s.
 */
class DriveTracker {
    private var startMs: Double? = null
    private var lastRunningMs: Double? = null
    private var lastSampleMs: Double? = null
    private var restVoltage: Double? = null
    private var lastOffVoltage: Double? = null
    private var coldStart = false
    private var warmupMin: Double? = null
    private var maxCoolant: Double? = null
    private var km = 0.0
    private val runV = Avg()
    private val lt1 = Avg()
    private val lt2 = Avg()
    private val idle = Avg()

    /** minute od zagona motorja v tej vožnji (null, če motor ne teče) */
    fun runningMinutes(nowMs: Double): Double? = startMs?.let { (nowMs - it) / 60_000 }

    /** Vrne končan povzetek, če se je vožnja s tem vzorcem končala (motor stoji > 60 s), sicer null. */
    fun sample(nowMs: Double, v: (Int) -> Double?): DriveSummary? {
        val rpm = v(HealthKeys.RPM)
        val volt = v(PidKeys.ADAPTER_VOLTAGE) ?: v(HealthKeys.ECU_VOLTAGE)
        val running = rpm != null && rpm > 400
        val dtS = lastSampleMs?.let { ((nowMs - it) / 1000).coerceIn(0.0, 10.0) } ?: 0.0
        lastSampleMs = nowMs

        if (!running) {
            if (startMs == null) { if (volt != null) lastOffVoltage = volt; return null }
            val last = lastRunningMs ?: nowMs
            return if (nowMs - last > 60_000) finish(nowMs) else null
        }
        lastRunningMs = nowMs
        if (startMs == null) {
            startMs = nowMs
            restVoltage = lastOffVoltage
            coldStart = (v(HealthKeys.COOLANT) ?: 99.0) < 40
        }
        val minutes = (nowMs - startMs!!) / 60_000
        val coolant = v(HealthKeys.COOLANT)
        val speed = v(HealthKeys.SPEED)
        if (coolant != null) {
            maxCoolant = maxOf(maxCoolant ?: coolant, coolant)
            if (coldStart && warmupMin == null && coolant >= 80) warmupMin = minutes
        }
        if (speed != null) km += speed * dtS / 3600
        if (volt != null && minutes >= 2) runV.add(volt)
        if (coolant != null && coolant > 75) {
            v(HealthKeys.LTFT1)?.let { lt1.add(it) }
            v(HealthKeys.LTFT2)?.let { lt2.add(it) }
            if ((speed ?: 1.0) < 1 && rpm < 1_400) idle.add(rpm)
        }
        return null
    }

    /** Konča vožnjo (npr. ob prekinitvi povezave). Vožnje, krajše od 3 min, se ne shranijo. */
    fun finish(nowMs: Double): DriveSummary? {
        val s = startMs ?: return null
        val minutes = ((lastRunningMs ?: nowMs) - s) / 60_000
        val out = if (minutes < 3) null else DriveSummary(
            startMs = currentTimeMillis() - ((nowMs - s)).toLong(),
            minutes = minutes, km = km, restVoltage = restVoltage, runVoltage = runV.value(), ltft1 = lt1.value(),
            ltft2 = lt2.value(), warmupMin = warmupMin, maxCoolant = maxCoolant, idleRpm = idle.value(),
        )
        reset()
        return out
    }

    private fun reset() {
        startMs = null; lastRunningMs = null; restVoltage = null; coldStart = false; warmupMin = null; maxCoolant = null
        km = 0.0; runV.clear(); lt1.clear(); lt2.clear(); idle.clear()
    }

    private class Avg {
        private var sum = 0.0
        private var n = 0
        fun add(x: Double) { sum += x; n++ }
        fun value() = if (n >= 5) sum / n else null
        fun clear() { sum = 0.0; n = 0 }
    }
}
