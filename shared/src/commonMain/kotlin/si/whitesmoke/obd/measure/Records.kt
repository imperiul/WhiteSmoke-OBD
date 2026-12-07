package si.whitesmoke.obd.measure

/**
 * Rekordi (FS-MER-09, zahteva lastnika 7. 12. 2026): najboljši rezultat vsake meritve – pri pospeških najkrajši čas,
 * pri ciljnem zaviranju najkrajša pot. Demo rezultati se ne štejejo.
 */
object Records {
    /** najboljši (najkrajši čas) po vrsti meritve, urejeno po vrstnem redu prednastavitev */
    fun bestAccel(results: List<AccelResult>): List<AccelResult> =
        results.filter { !it.demo }.groupBy { it.spec.id }.values.map { l -> l.minBy { it.timeS } }
            .sortedWith(compareBy({ RunSpec.PRESETS.indexOfFirst { p -> p.id == it.spec.id }.let { i -> if (i < 0) 99 else i } }, { it.spec.id }))

    /** najkrajša zavorna pot po ciljni meritvi (samodejno zaznana zaviranja niso primerljiva) */
    fun bestBrake(events: List<BrakeEvent>): List<BrakeEvent> =
        events.filter { !it.demo && it.spec != null }.groupBy { it.spec!!.id }.values.map { l -> l.minBy { it.distanceM } }
            .sortedWith(compareByDescending<BrakeEvent> { it.spec!!.fromKmh }.thenBy { it.spec!!.toKmh })
}
