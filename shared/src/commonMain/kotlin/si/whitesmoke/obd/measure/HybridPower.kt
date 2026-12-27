package si.whitesmoke.obd.measure

import si.whitesmoke.obd.platform.Lock
import si.whitesmoke.obd.platform.withLock
import kotlin.math.abs

/** Moč baterije v kW ob času [timeMs]: pozitivna = baterija daje, negativna = se polni. */
data class BatteryPoint(val timeMs: Double, val kw: Double)

/** Skupna moč ob času [timeMs] = moč motorja z notranjim izgorevanjem + moč baterije (ob polnjenju se odšteje). */
data class CombinedPoint(val timeMs: Double, val engineKw: Double, val batteryKw: Double) {
    val kw: Double get() = engineKw + batteryKw
}

/** Vrtljaji, navor in moč elektromotorja iz istega odgovora vozila. */
data class MotorPoint(val timeMs: Double, val rpm: Double, val nm: Double, val kw: Double)

/**
 * Rekord električnega dela (FS-NAV-04). [nm] je null, če vozilo navora elektromotorja ne pošilja – takrat je [kw]
 * največja moč, ki jo je dala baterija, in krivulje po vrtljajih ni.
 */
data class ElectricRecord(val kw: Double, val kwRpm: Double?, val nm: Double?, val nmRpm: Double?, val curve: List<PowerPoint>) {
    val fromMotor: Boolean get() = nm != null
}

/** Največja skupna moč in potek okrog nje; časi v [trace] so v milisekundah glede na vrh (0 = vrh). */
data class CombinedRecord(val engineKw: Double, val batteryKw: Double, val trace: List<CombinedPoint>) {
    val kw: Double get() = engineKw + batteryKw
}

/**
 * Elektromotor in skupna moč hibrida (FS-NAV-04, zahteva lastnika 21. 12. 2026). Dobi le vrednosti, ki jih je vozilo
 * pravkar poslalo, s časom branja. Skupna moč je motor + baterija, ne motor + elektromotor: del moči motorja gre prek
 * generatorja v elektromotor in bi bil štet dvakrat. Navora se ne seštevata (različna prestavna razmerja).
 */
class HybridPower {
    private val lock = Lock()
    private val motor = ArrayDeque<MotorPoint>()
    private val battery = ArrayDeque<BatteryPoint>()
    private val combined = ArrayDeque<CombinedPoint>()
    private val bins = mutableMapOf<Int, PowerPoint>()
    private var lastEngine: BatteryPoint? = null
    private var maxMotorKw: MotorPoint? = null
    private var maxMotorNm: MotorPoint? = null
    private var maxBattery: BatteryPoint? = null
    private var maxCombined: CombinedPoint? = null
    private val trace = ArrayDeque<CombinedPoint>()

    fun reset() = lock.withLock {
        motor.clear(); battery.clear(); combined.clear(); bins.clear(); trace.clear()
        lastEngine = null; maxMotorKw = null; maxMotorNm = null; maxBattery = null; maxCombined = null
    }

    fun addMotor(timeMs: Double, rpm: Double, nm: Double) = lock.withLock {
        val p = MotorPoint(timeMs, rpm, nm, rpm * nm / 9549.3)
        motor.push(p, timeMs) { it.timeMs }
        // rekord velja za poganjanje naprej; zaviranje (rekuperacija) in vzvratna vožnja se ne štejeta
        if (rpm < 0 || nm <= 0) return@withLock
        if (p.kw > (maxMotorKw?.kw ?: 0.0)) maxMotorKw = p
        if (nm > (maxMotorNm?.nm ?: 0.0)) maxMotorNm = p
        val bin = (rpm / BIN_RPM).toInt()
        // navor, moč in vrtljaji pasu so iz istega odgovora
        if (p.kw > (bins[bin]?.kw ?: -1.0)) bins[bin] = PowerPoint(rpm, nm, p.kw)
    }

    fun addBattery(timeMs: Double, kw: Double) = lock.withLock {
        val p = BatteryPoint(timeMs, kw)
        battery.push(p, timeMs) { it.timeMs }
        if (kw > (maxBattery?.kw ?: 0.0)) maxBattery = p
        pair(timeMs)
    }

    /** Moč motorja z notranjim izgorevanjem (ugasnjen motor = 0 kW, ker so vrtljaji 0). */
    fun addEngine(timeMs: Double, kw: Double) = lock.withLock {
        lastEngine = BatteryPoint(timeMs, kw)
        pair(timeMs)
    }

    /** Sešteje le zadnji vrednosti, prebrani največ [PAIR_MS] narazen; star podatek bi dal izmišljeno vsoto. */
    private fun pair(now: Double) {
        val e = lastEngine ?: return
        val b = battery.lastOrNull() ?: return
        if (abs(e.timeMs - b.timeMs) > PAIR_MS) return
        val p = CombinedPoint(now, e.kw, b.kw)
        combined.push(p, now) { it.timeMs }
        val best = maxCombined
        if (best == null || p.kw > best.kw) {
            maxCombined = p
            trace.clear(); trace.addAll(combined.filter { it.timeMs >= now - TRACE_BEFORE_MS })
        } else if (now - best.timeMs <= TRACE_AFTER_MS) trace.addLast(p)
    }

    fun motorPoints(fromMs: Double): List<MotorPoint> = lock.withLock { motor.filter { it.timeMs >= fromMs } }
    fun batteryPoints(fromMs: Double): List<BatteryPoint> = lock.withLock { battery.filter { it.timeMs >= fromMs } }
    fun combinedPoints(fromMs: Double): List<CombinedPoint> = lock.withLock { combined.filter { it.timeMs >= fromMs } }

    /** Ali električni del pravkar močno vleče (takrat se bere vsak krog). */
    fun pulling(nowMs: Double): Boolean = lock.withLock {
        val b = battery.lastOrNull()?.takeIf { nowMs - it.timeMs < 5_000 }?.kw ?: 0.0
        val m = motor.lastOrNull()?.takeIf { nowMs - it.timeMs < 5_000 }?.kw ?: 0.0
        maxOf(b, m) >= PULL_KW
    }

    fun electric(): ElectricRecord? = lock.withLock {
        val k = maxMotorKw; val n = maxMotorNm
        if (k != null && n != null) ElectricRecord(k.kw, k.rpm, n.nm, n.rpm, bins.entries.sortedBy { it.key }.map { it.value })
        else maxBattery?.let { ElectricRecord(it.kw, null, null, null, emptyList()) }
    }

    fun combined(): CombinedRecord? = lock.withLock {
        maxCombined?.let { m -> CombinedRecord(m.engineKw, m.batteryKw, trace.map { it.copy(timeMs = it.timeMs - m.timeMs) }) }
    }

    private fun <T> ArrayDeque<T>.push(p: T, now: Double, time: (T) -> Double) {
        addLast(p)
        while (size > MAX_POINTS || time(first()) < now - WINDOW_MS) removeFirst()
    }

    companion object {
        /** največja razlika v času branja motorja in baterije */
        const val PAIR_MS = 1_000.0
        const val PULL_KW = 12.0
        /** elektromotor se vrti do približno 17.000 vrt/min, zato širši pasovi kot pri motorju */
        const val BIN_RPM = 500
        const val TRACE_BEFORE_MS = 10_000.0
        const val TRACE_AFTER_MS = 5_000.0
        const val WINDOW_MS = 3_600_000.0
        const val MAX_POINTS = 6_000
    }
}
