package si.whitesmoke.obd.obd.toyota

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * Test pogonske baterije (FS-TOY-10, zahteva lastnika 20. 12. 2026): med vožnjo z nekaj odločnimi pospeški in
 * zaviranji zbira napetosti blokov ali celic skupaj s tokom in za vsak blok posebej izračuna notranjo upornost z
 * regresijo U = U0 − I·R. Blok, ki ima precej večjo upornost od ostalih, se pod obremenitvijo bolj sesede – to je
 * najzgodnejši znak slabšega bloka.
 *
 * Vse vrednosti so IZRAČUN iz podatkov vozila; meje »dobro / zmerno / slabo« so primerjava med bloki istega avta in
 * ne tovarniški podatek. Vzorec se zavrže, če se je tok med branjem napetosti preveč spremenil (napetosti in tok niso
 * v istem odgovoru); izračun se pokaže šele, ko je dovolj vzorcev in dovolj različnih tokov, sicer nič.
 */
class BatteryTest {

    data class Sample(val amps: Double, val volts: List<Double>)

    enum class Grade { GOOD, FAIR, WEAK }

    data class Block(
        val index: Int,
        /** notranja upornost (mΩ) ali null, če povezava med tokom in napetostjo ni jasna */
        val milliOhm: Double?,
        /** odstopanje od srednje vrednosti (0,25 = 25 % več) */
        val deviation: Double?,
        val grade: Grade?,
    )

    data class Result(
        val units: List<Block>,
        val medianMilliOhm: Double,
        /** indeks bloka z največjo upornostjo */
        val weakest: Int?,
        val grade: Grade,
        /** razlika med najvišjo in najnižjo napetostjo v mirovanju in pod obremenitvijo (mV) */
        val restSpreadMv: Double?,
        val loadSpreadMv: Double?,
        val samples: Int,
        val currentSpreadA: Double,
    )

    data class State(
        val running: Boolean,
        val samples: Int,
        val minA: Double,
        val maxA: Double,
        /** 0…1: koliko manjka do izračuna */
        val progress: Double,
        val result: Result?,
        /** število blokov (ali celic) */
        val units: Int,
        val blocks: Boolean,
    )

    private val samples = mutableListOf<Sample>()
    var rejected = 0
        private set

    val count: Int get() = samples.size
    val minA: Double get() = samples.minOfOrNull { it.amps } ?: 0.0
    val maxA: Double get() = samples.maxOfOrNull { it.amps } ?: 0.0

    /**
     * Doda vzorec: [ampsBefore] in [ampsAfter] = tok tik pred in tik po branju napetosti (pozitiven = praznjenje).
     * Vrne false, če je vzorec zavržen.
     */
    fun add(ampsBefore: Double, ampsAfter: Double, volts: List<Double>): Boolean {
        if (volts.size < 4 || volts.any { it <= 0.0 }) return false
        val first = samples.firstOrNull()
        if (first != null && first.volts.size != volts.size) return false
        if (abs(ampsBefore - ampsAfter) > MAX_DRIFT_A) { rejected++; return false }
        samples += Sample((ampsBefore + ampsAfter) / 2, volts)
        if (samples.size > MAX_SAMPLES) samples.removeAt(0)
        return true
    }

    val progress: Double get() = min(1.0, min(count.toDouble() / MIN_SAMPLES, (maxA - minA) / MIN_SPREAD_A).coerceAtLeast(0.0))

    val ready: Boolean get() = count >= MIN_SAMPLES && maxA - minA >= MIN_SPREAD_A

    fun result(): Result? {
        if (!ready) return null
        val n = samples.first().volts.size
        val amps = samples.map { it.amps }
        val r = (0 until n).map { j -> slope(amps, samples.map { it.volts[j] }) }
        val valid = r.filterNotNull()
        if (valid.size < max(4, n / 2)) return null
        val median = valid.sorted().let { s -> if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2 }
        if (median <= 0) return null
        val units = r.mapIndexed { i, mo ->
            val dev = mo?.let { (it - median) / median }
            Block(i, mo, dev, dev?.let { gradeOf(it) })
        }
        val worst = units.filter { it.milliOhm != null }.maxByOrNull { it.milliOhm!! }
        val grade = units.mapNotNull { it.grade }.maxByOrNull { it.ordinal } ?: Grade.GOOD
        fun spread(pick: (Sample) -> Boolean): Double? {
            val s = samples.filter(pick)
            if (s.size < 3) return null
            return s.map { (it.volts.max() - it.volts.min()) * 1000 }.average()
        }
        return Result(
            units = units, medianMilliOhm = median, weakest = worst?.index, grade = grade,
            restSpreadMv = spread { abs(it.amps) < REST_A }, loadSpreadMv = spread { it.amps > LOAD_A },
            samples = count, currentSpreadA = maxA - minA,
        )
    }

    /** upornost v mΩ (−naklon premice napetosti po toku) ali null, če povezava ni dovolj jasna */
    private fun slope(i: List<Double>, v: List<Double>): Double? {
        val mi = i.average(); val mv = v.average()
        var sii = 0.0; var svv = 0.0; var siv = 0.0
        for (k in i.indices) { val a = i[k] - mi; val b = v[k] - mv; sii += a * a; svv += b * b; siv += a * b }
        if (sii <= 0 || svv <= 0) return null
        if (siv / sqrt(sii * svv) > -MIN_CORRELATION) return null
        return (-siv / sii * 1000).takeIf { it in 0.05..1_000.0 }
    }

    companion object {
        const val MIN_SAMPLES = 30
        const val MAX_SAMPLES = 600
        /** najmanjši razpon toka (A) med vzorci – brez tega se upornosti ne da izračunati */
        const val MIN_SPREAD_A = 40.0
        /** največja sprememba toka med branjem napetosti (A) */
        const val MAX_DRIFT_A = 8.0
        const val MIN_CORRELATION = 0.7
        const val REST_A = 3.0
        const val LOAD_A = 30.0
        /** odstopanje od srednje vrednosti istega avta: do 25 % dobro, do 50 % zmerno, več slabo (okvirno) */
        const val FAIR_FROM = 0.25
        const val WEAK_FROM = 0.50

        fun gradeOf(deviation: Double): Grade = when {
            deviation >= WEAK_FROM -> Grade.WEAK
            deviation >= FAIR_FROM -> Grade.FAIR
            else -> Grade.GOOD
        }
    }
}
