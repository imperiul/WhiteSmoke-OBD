package si.whitesmoke.obd.obd.toyota

import kotlin.math.sqrt

/**
 * Ocena notranje upornosti glavne baterije (FS-TOY-06) z regresijo napetosti po toku: U = U0 − I·R. Napetost in tok
 * prideta v istem odgovoru, zato sta sočasna. Ocena velja šele, ko je dovolj vzorcev, dovolj različnih tokov in jasna
 * povezava – sicer null (raje nič kot izmišljena številka).
 */
class BatteryResistance(private val max: Int = 120) {
    private val pts = ArrayDeque<Pair<Double, Double>>()

    /** [current] pozitiven = praznjenje */
    fun add(voltage: Double, current: Double) {
        if (voltage < 50 || pts.lastOrNull() == voltage to current) return
        pts.addLast(voltage to current)
        while (pts.size > max) pts.removeFirst()
    }

    fun clear() = pts.clear()

    /** upornost v mΩ ali null */
    val milliOhm: Double? get() {
        if (pts.size < MIN_POINTS || pts.maxOf { it.second } - pts.minOf { it.second } < MIN_SPREAD_A) return null
        val mv = pts.sumOf { it.first } / pts.size
        val mi = pts.sumOf { it.second } / pts.size
        val sii = pts.sumOf { (it.second - mi) * (it.second - mi) }
        val svv = pts.sumOf { (it.first - mv) * (it.first - mv) }
        val siv = pts.sumOf { (it.second - mi) * (it.first - mv) }
        if (sii <= 0 || svv <= 0 || siv / sqrt(sii * svv) > -0.8) return null
        return (-siv / sii * 1000).takeIf { it in 20.0..3_000.0 }
    }

    companion object { const val MIN_POINTS = 20; const val MIN_SPREAD_A = 40.0 }
}
