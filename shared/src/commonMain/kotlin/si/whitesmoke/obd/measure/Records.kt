package si.whitesmoke.obd.measure

/** Najboljši pospešek za eno meritev; [partOf] = oznaka daljše meritve, v kateri je bil dosežen (null = samostojna meritev). */
data class AccelRecord(val spec: RunSpec, val timeS: Double, val timestampMs: Long, val partOf: String? = null)

/** Najkrajša zavorna pot za eno ciljno meritev; [partOf] kot pri [AccelRecord]. */
data class BrakeRecord(val spec: BrakeSpec, val distanceM: Double, val avgDecel: Double, val timestampMs: Long, val partOf: String? = null)

/**
 * Rekordi (FS-MER-09, zahteva lastnika 7. 12. 2026): najboljši rezultat vsake meritve – pri pospeških najkrajši čas,
 * pri ciljnem zaviranju najkrajša pot. Šteje tudi del daljše meritve (27. 12. 2026): 0–100 km/h, dosežen med meritvijo
 * 0–120, je rekord za 0–100. Izrez je isti kot v primerjavi ([Comparison]). Demo rezultati se ne štejejo.
 */
object Records {
    /** Vsi poskusi enega vozila za [spec], tudi izrezani iz daljših meritev; najhitrejši prvi. */
    fun accelRuns(results: List<AccelResult>, spec: RunSpec): List<CompareRun> =
        Comparison.accelRuns(listOf(VehicleResults("", "", results, emptyList())), spec)

    /** najboljši (najkrajši čas) po vrsti meritve, urejeno po vrstnem redu prednastavitev */
    fun bestAccel(results: List<AccelResult>): List<AccelRecord> {
        val all = listOf(VehicleResults("", "", results.filter { !it.demo }, emptyList()))
        return Comparison.accelTargets(all, 1).mapNotNull { (t, _) ->
            Comparison.accelRuns(all, t).firstOrNull()?.let { AccelRecord(t, it.timeS, it.timestampMs, it.partOf) }
        }
    }

    /** najkrajša zavorna pot po ciljni meritvi (samodejno zaznana zaviranja niso primerljiva) */
    fun bestBrake(events: List<BrakeEvent>): List<BrakeRecord> {
        val all = listOf(VehicleResults("", "", emptyList(), events.filter { !it.demo }))
        return Comparison.brakeTargets(all, 1).mapNotNull { (t, _) ->
            Comparison.brakeRuns(all, t).firstOrNull()?.let { BrakeRecord(t, it.distanceM, it.avgMs2, it.timestampMs, it.partOf) }
        }.sortedWith(compareByDescending<BrakeRecord> { it.spec.fromKmh }.thenBy { it.spec.toKmh })
    }
}
