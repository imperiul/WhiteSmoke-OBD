package si.whitesmoke.obd

import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault

/** Merila, ki jih mora izpolniti vsaka analiza v vsakem scenariju (FS-HLT-08). */
internal object ScenarioChecks {
    /** sklepi (WARN ali hujši), ki pripadajo posamezni okvari – pri drugi okvari ali zdravem vozilu so lažni alarm */
    val family = mapOf(
        "link-injector" to setOf(Fault.INJECTOR, Fault.INJECTOR_LEAK), "link-misfire" to setOf(Fault.INJECTOR),
        "link-dpf" to setOf(Fault.DPF_CLOGGED), "link-thermostat" to setOf(Fault.THERMOSTAT),
        "link-lean" to setOf(Fault.VACUUM_LEAK), "link-boost" to setOf(Fault.BOOST_LEAK),
        "link-catalyst" to setOf(Fault.CATALYST), "link-voltage" to setOf(Fault.ALTERNATOR),
        "charging" to setOf(Fault.ALTERNATOR), "boost" to setOf(Fault.BOOST_LEAK),
    )
    val engineOnly = setOf("thermostat", "idle-rough", "idle-high", "trim-lean", "trim-rich", "trim-bank", "catalyst",
        "boost", "oil", "over-rev", "link-injector", "link-misfire", "link-thermostat", "link-lean", "link-catalyst", "link-boost", "link-dpf", "dpf-regen")
    val petrolOnly = setOf("trim-lean", "trim-rich", "trim-bank", "link-lean", "link-misfire")
    val dieselOnly = setOf("link-injector", "link-dpf", "dpf-regen")

    fun textProblems(i: Insight): List<String> {
        val p = mutableListOf<String>()
        for (l in listOfNotNull(i.title, i.text, i.advice, i.missing) + i.chain + i.proof) {
            if (l.sl.isBlank() || l.en.isBlank()) p += "prazno besedilo"
            for (bad in listOf("NaN", "Infinity", "null", "  ", "..")) if (bad in l.sl || bad in l.en) p += "'$bad' v besedilu"
            if ("(s)" in l.sl) p += "angleška množina v slovenščini"
            if (Regex("[čšžČŠŽ]").containsMatchIn(l.en)) p += "slovenska črka v angleščini: ${l.en.take(60)}"
        }
        return p
    }

    /** preveri eno analizo; [extraCodes] = ali so bile dodane izmišljene kode (takrat so sklepi drugih družin dovoljeni) */
    fun check(tag: String, car: DemoCar, f: Fault, out: List<Insight>, problems: MutableList<String>, extraCodes: Boolean = false) {
        val ids = out.map { it.id }
        if (ids.size != ids.toSet().size) problems += "$tag: podvojen sklep $ids"
        out.forEach { i -> textProblems(i).forEach { problems += "$tag ${i.id}: $it" } }
        if ("ok" in ids && out.any { it.severity >= Severity.WARN }) problems += "$tag: »vse v redu« ob opozorilu"
        if (f == Fault.NONE && !extraCodes) out.filter { it.severity == Severity.DANGER }.forEach { problems += "$tag: rdeči alarm pri zdravem vozilu: ${it.id} (${it.title.en})" }
        if (!extraCodes) for (i in out) {
            val fam = family[i.id]
            if (fam != null && i.severity >= Severity.WARN && f !in fam) problems += "$tag: lažni alarm ${i.id} (${i.title.en})"
        }
        if (car.electric) ids.filter { it in engineOnly }.forEach { problems += "$tag: motorni sklep pri EV: $it" }
        if (car.diesel) ids.filter { it in petrolOnly }.forEach { problems += "$tag: bencinski sklep pri dizlu: $it" }
        if (!car.diesel) ids.filter { it in dieselOnly }.forEach { problems += "$tag: dizelski sklep pri bencinarju: $it" }
    }

    fun applicable(car: DemoCar, f: Fault): Boolean = when (f) {
        Fault.NONE, Fault.ALTERNATOR -> true
        Fault.INJECTOR, Fault.THERMOSTAT -> !car.electric
        Fault.INJECTOR_LEAK -> car.diesel
        Fault.VACUUM_LEAK -> !car.electric && !car.diesel && 0x06 in car.pids
        Fault.CATALYST -> !car.electric && !car.diesel
        Fault.BOOST_LEAK -> car.diesel || 0x70 in car.pids
        Fault.DPF_CLOGGED -> car.diesel
    }

    /** id-ji, ki jih mora analiza najti po 7 minutah vožnje */
    fun expected(car: DemoCar, f: Fault, other: List<String>): Set<String> = buildSet {
        when (f) {
            Fault.INJECTOR -> add(if (car.diesel) "link-injector" else "link-misfire")
            Fault.INJECTOR_LEAK -> add("link-injector")
            Fault.ALTERNATOR -> if (!car.electric) add("charging")
            Fault.THERMOSTAT -> add("link-thermostat")
            Fault.VACUUM_LEAK -> add("link-lean")
            Fault.CATALYST -> if (0x15 in car.pids) add("link-catalyst")
            Fault.BOOST_LEAK -> add("link-boost")
            Fault.DPF_CLOGGED -> if (0x7A in car.pids) add("link-dpf")
            Fault.NONE -> Unit
        }
        if ("C1201" in other && f != Fault.NONE && f != Fault.ALTERNATOR && !car.electric) add("link-chassis")
        if ("C1241" in other && f == Fault.ALTERNATOR && !car.electric) add("link-voltage")
        if ("C1241" in other && f != Fault.ALTERNATOR) add("link-old-voltage")
    }
}
