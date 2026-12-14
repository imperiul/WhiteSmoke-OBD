package si.whitesmoke.obd.obd.toyota

import kotlin.math.abs

/**
 * Ocena zdravja pogonske baterije iz razlik med celicami ali bloki (FS-TOY-08, zahteva lastnika 14. 12. 2026).
 *
 * Baterija je močna toliko kot njena najšibkejša celica. Šibka celica se v mirovanju pogosto skrije, pri močnem toku pa
 * ji napetost pade bolj kot ostalim (večja notranja upornost, manjša kapaciteta). Zato se napetosti povprečijo ločeno
 * v mirovanju in pod obremenitvijo, primerja pa se razpon povprečij: posamezna meritev in šum tipala ne odločata.
 *
 * Vozilo napetosti celic in tok pošlje v ločenih odgovorih, zato meritev velja le, če je bil tok pred njo in po njej v
 * istem razredu (in pod obremenitvijo približno enak). To NI odstotek preostale kapacitete: tega iz napetosti ni mogoče izračunati. Meje so izkustvene.
 */
class CellBalance(
    /** true = bloki NiMH po 12 celic, false = posamezne litijeve celice */
    private val blocks: Boolean,
    /** tok (A), od katerega gre za obremenitev */
    private val loadA: Double,
) {
    enum class Grade { GOOD, FAIR, WEAK }

    data class Result(
        val grade: Grade,
        /** razlika med najmočnejšo in najšibkejšo celico (V) v mirovanju in pod obremenitvijo; null = še ni izmerjeno */
        val restV: Double?,
        val loadV: Double?,
        /** zaporedna številka najšibkejše (od 1) ali null, če vozilo pošlje le najnižjo in najvišjo */
        val weakest: Int?,
        val blocks: Boolean,
        val samples: Int,
    ) {
        /** izmerjeno je oboje; brez obremenitve je ocena le predhodna */
        val complete: Boolean get() = restV != null && loadV != null
    }

    private enum class Phase { REST, LOAD }
    private class Pending(val v: List<Double>, val phase: Phase, val amp: Double)
    private var pending: Pending? = null
    private val kept = mapOf(Phase.REST to ArrayDeque<List<Double>>(), Phase.LOAD to ArrayDeque())

    private fun phaseOf(amp: Double): Phase? = if (abs(amp) <= REST_A) Phase.REST else if (amp >= loadA) Phase.LOAD else null

    /** En krog branja: [current] (+ = praznjenje) in sveže napetosti [v] ali null, če v tem krogu niso bile prebrane. */
    fun add(current: Double, v: List<Double>?) {
        val now = phaseOf(current)
        pending?.let { p ->
            // pod obremenitvijo mora biti tok še enakomeren, sicer celice niso bile izmerjene pri istem toku
            val steady = p.phase == Phase.REST || abs(current - p.amp) <= p.amp * STEADY
            if (p.phase == now && steady) kept.getValue(p.phase).let { q ->
                if (q.lastOrNull()?.size != p.v.size) q.clear()
                q.addLast(p.v)
                while (q.size > KEEP) q.removeFirst()
            }
        }
        pending = if (v != null && v.size >= 2 && now != null) Pending(v, now, current) else null
    }

    fun clear() { pending = null; kept.values.forEach { it.clear() } }

    private fun means(p: Phase): List<Double>? = kept.getValue(p).takeIf { it.size >= MIN }?.let { q -> q.first().indices.map { i -> q.sumOf { it[i] } / q.size } }

    val result: Result? get() {
        val rest = means(Phase.REST); val load = means(Phase.LOAD)
        val lead = load ?: rest ?: return null
        fun spread(v: List<Double>?) = v?.let { it.max() - it.min() }
        val r = spread(rest); val l = spread(load)
        val grades = listOfNotNull(r?.let { grade(it, if (blocks) BLOCK_REST else CELL_REST) }, l?.let { grade(it, if (blocks) BLOCK_LOAD else CELL_LOAD) })
        return Result(grades.max(), r, l, if (lead.size >= 4) lead.indexOf(lead.min()) + 1 else null, blocks, kept.values.sumOf { it.size })
    }

    companion object {
        const val REST_A = 5.0
        /** hibrid (majhna baterija) in električno vozilo (velika baterija) */
        const val LOAD_HYBRID = 20.0
        const val LOAD_EV = 60.0
        const val MIN = 3
        private const val KEEP = 40
        private const val STEADY = 0.35

        // (dobro do, zmerno do) v voltih; pri blokih NiMH Toyota prižge opozorilo pri približno 1,2 V
        private val BLOCK_REST = HybridHealth.BLOCK_SPREAD_OK to 0.6
        private val BLOCK_LOAD = 0.5 to HybridHealth.BLOCK_SPREAD_WARN
        private val CELL_REST = HybridHealth.CELL_SPREAD_OK to 0.1
        private val CELL_LOAD = 0.08 to HybridHealth.CELL_SPREAD_WARN

        private fun grade(v: Double, limits: Pair<Double, Double>) = if (v <= limits.first) Grade.GOOD else if (v <= limits.second) Grade.FAIR else Grade.WEAK
    }
}
