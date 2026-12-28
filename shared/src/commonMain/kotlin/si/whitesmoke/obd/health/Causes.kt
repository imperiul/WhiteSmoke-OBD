package si.whitesmoke.obd.health

import kotlin.math.abs
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.formatNumber

/**
 * Skupni vzrok več napak (FS-HLT-10, zahteva lastnika 25. 12. 2026): iz kombinacije kod vseh krmilnikov in meritev poišče
 * okvaro, ki jih pojasni, ter pove verigo vzrok → posledica, dokaze, kode, ki jih vzrok pojasni, in tiste, ki jih ne.
 *
 * Pravila temeljijo na pomenu standardnih kod SAE J2012 in – pri Toyoti – na servisnih navodilih (P1238 samostojno = mehanska
 * napaka šobe ali kompresija, z P0093 = šoba pušča, z P0200 = električni del). Meje, ki niso iz standarda, so ocene in tako označene.
 */
internal object Causes {
    private const val MIN = 60_000.0
    private enum class Kind { MISFIRE, CIRCUIT, BALANCE }

    private class Ctx(val i: HealthInput, val fuel: FuelType, val running: Boolean) {
        val engine = (i.storedCodes + i.pendingCodes).map { it.uppercase() }.distinct()
        val otherAll = i.otherCodes.map { it.uppercase().substringBefore('-') }
        val other = otherAll.distinct()
        val all = (engine + other).distinct()
        val diesel = fuel == FuelType.DIESEL
        private val make = i.make?.lowercase()?.trim()?.takeIf { it.isNotEmpty() }
        /** brez znane znamke zadošča koda, ki jo pozna le Toyotin krmilnik zavor */
        val toyota = make in setOf("toyota", "lexus") || (make == null && other.any { it == "C1201" || it == "C1203" })
        val makeUnknown = make == null && !toyota
        fun any(vararg c: String) = c.any { it in all }
        fun pick(set: Collection<String>) = all.filter { it in set }
    }

    /** valj in vrsta kode: P030n izpadi, P020n in P0261 … električni del šobe, P0263 … prispevek valja */
    private fun cylinder(c: String): Pair<Int, Kind>? {
        val num = c.takeIf { it.length == 5 && it[0] == 'P' }?.substring(1)?.toIntOrNull() ?: return null
        return when (num) {
            in 301..308 -> num - 300 to Kind.MISFIRE
            in 201..208 -> num - 200 to Kind.CIRCUIT
            in 261..284 -> (num - 261) / 3 + 1 to if ((num - 261) % 3 == 2) Kind.BALANCE else Kind.CIRCUIT
            else -> null
        }
    }

    fun analyze(i: HealthInput, fuel: FuelType, running: Boolean, out: MutableList<Insight>) {
        val c = Ctx(i, fuel, running)
        if (fuel != FuelType.ELECTRIC) {
            oilPressure(c, out)
            timing(c, out)
            if (!cylinders(c, out)) fuelPressure(c, out)
            airMeter(c, out)
            egr(c, out)
            throttle(c, out)
            purge(c, out)
            heaters(c, out)
            glow(c, out)
            cooling(c, out)
            adBlue(c, out)
            gearbox(c, out)
        }
        sensorSupply(c, out)
        network(c, out)
        wheelSpeed(c, out)
        brakeBooster(c, out)
        hybrid(c, out)
        // P1238 je pri Toyoti okvara šobe, drugod nekaj drugega: brez znamke se pomena ne ugiba
        if (c.makeUnknown && "P1238" in c.engine) out += Insight("cause-make", Severity.INFO, InsightKind.NOW,
            L("Vpišite znamko vozila", "Enter the make of your car"),
            L("Pomen kode P1238 je odvisen od proizvajalca, znamka pa ni znana.", "The meaning of code P1238 depends on the manufacturer, and the make is not known."),
            L("Znamko vpišete pod Meni → Vozila in povezava; aplikacija bo nato kodo upoštevala pri iskanju vzroka.", "Enter it under Menu → Vehicles and connection; the app will then use the code when looking for the cause."))
        finish(c, out)
    }

    // ------------------------------------------------------------------------------------------- dokazi iz meritev

    /** izpadi po valjih: samopreverjanje (Mode 06) in števci krmilnika */
    private fun misfireCounts(i: HealthInput): Map<Int, Double> {
        val m = mutableMapOf<Int, Double>()
        i.monitor.filter { it.cylinder != null && it.tid in setOf(0x0B, 0x0C) && it.value > 0 }
            .forEach { t -> m[t.cylinder!!] = maxOf(m[t.cylinder!!] ?: 0.0, t.value) }
        MISFIRES.forEachIndexed { k, item -> i.car[item]?.takeIf { it > 0 }?.let { m[k + 1] = maxOf(m[k + 1] ?: 0.0, it) } }
        return m
    }

    /** valj, ki izrazito izstopa: vsaj 10 izpadov in več kot trikrat toliko kot vsi ostali skupaj */
    private fun dominant(m: Map<Int, Double>): Int? {
        val top = m.maxByOrNull { it.value } ?: return null
        return top.key.takeIf { top.value >= 10 && top.value > 3 * (m.values.sum() - top.value) }
    }

    /** popravki šob, ki jih avto pošlje; (valj, vrednost) → izstopajoči valj, če je odmik vsaj trikratnik drugega največjega */
    private fun corrections(i: HealthInput): Pair<Map<Int, Double>, Int?>? {
        for (list in listOf(FACTORS, INJECTORS)) {
            val v = list.mapIndexedNotNull { k, item -> i.car[item]?.let { k + 1 to it } }.toMap()
            if (v.size < 3) continue
            val s = v.values.sorted()
            val mid = if (s.size % 2 == 1) s[s.size / 2] else (s[s.size / 2 - 1] + s[s.size / 2]) / 2
            val dev = v.mapValues { abs(it.value - mid) }.toList().sortedByDescending { it.second }
            val out = dev[0].takeIf { it.second > 0.02 && it.second >= 3 * dev[1].second }?.first
            return v to out
        }
        return null
    }

    private class Rail(val low: Boolean, val text: L)

    /** tlak goriva v vodu: razmerje z zahtevanim ali – pri dizlu – vrednost v prostem teku */
    private fun rail(c: Ctx): Rail? {
        if (!c.running) return null
        val i = c.i
        val target = i.history(HealthKeys.RAIL_TARGET, MIN)
        val pairs = i.history(HealthKeys.RAIL_ACTUAL, MIN).mapNotNull { a ->
            target.minByOrNull { abs(it.timeMs - a.timeMs) }?.takeIf { abs(it.timeMs - a.timeMs) < 1_500 && it.value > 1_000 }?.let { it.value to a.value } }
        if (pairs.size >= 4) {
            val t = pairs.map { it.first }.average(); val a = pairs.map { it.second }.average()
            return Rail(a < 0.8 * t, L("Tlak goriva v vodu je ${n(a / 100)} bar, krmilnik pa zahteva ${n(t / 100)} bar.",
                "The fuel rail pressure is ${e(a / 100)} bar while the control unit asks for ${e(t / 100)} bar."))
        }
        if (!c.diesel) return null
        val rpm = i.history(HealthKeys.RPM, MIN); val speed = i.history(HealthKeys.SPEED, MIN)
        fun at(l: List<si.whitesmoke.obd.obd.Sample>, t: Double) = l.minByOrNull { abs(it.timeMs - t) }?.takeIf { abs(it.timeMs - t) < 2_500 }?.value
        val idle = i.history(HealthKeys.RAIL, MIN).filter { s -> (at(rpm, s.timeMs) ?: 9e9) in 500.0..1_100.0 && (at(speed, s.timeMs) ?: 9e9) < 1 }
        if (idle.size < 3) return null
        val bar = idle.sumOf { it.value } / idle.size / 100
        return Rail(bar < IDLE_RAIL_LOW_BAR, L("Tlak goriva v prostem teku je ${n(bar)} bar (pri dizlih s skupnim vodom običajno okrog 200–400 bar).",
            "The fuel rail pressure at idle is ${e(bar)} bar (common-rail diesels usually about 200–400 bar)."))
    }

    /** razmere ob napaki iz zamrznjene slike, če se nanaša na eno od [codes] */
    private fun frozen(c: Ctx, codes: Collection<String>): L? {
        val f = c.i.freeze?.takeIf { it.code != null && it.code.uppercase() in codes } ?: return null
        fun v(k: Int) = f.values.firstOrNull { it.first.key == k }?.second
        val sl = mutableListOf<String>(); val en = mutableListOf<String>()
        v(HealthKeys.RPM)?.let { sl += "${n(it)} obr/min"; en += "${e(it)} rpm" }
        v(HealthKeys.SPEED)?.let { sl += "${n(it)} km/h"; en += "${e(it)} km/h" }
        v(HealthKeys.COOLANT)?.let { sl += "motor ${n(it)} °C"; en += "engine ${e(it)} °C" }
        (v(HealthKeys.RAIL_ACTUAL) ?: v(HealthKeys.RAIL))?.let { sl += "tlak goriva ${n(it / 100)} bar"; en += "fuel pressure ${e(it / 100)} bar" }
        if (sl.isEmpty()) return null
        return L("Ko je nastala ${f.code}: ${sl.joinToString(", ")}.", "When ${f.code} was set: ${en.joinToString(", ")}.")
    }

    private fun codesProof(l: List<String>) = L("Shranjene kode: ${l.joinToString(", ")}.", "Stored codes: ${l.joinToString(", ")}.")

    // ------------------------------------------------------------------------------------------- pravila

    /** šobe, izpadi vžiga in prispevki valjev; true = pravilo je pojasnilo tudi kode tlaka goriva */
    private fun cylinders(c: Ctx, out: MutableList<Insight>): Boolean {
        val i = c.i
        val byCyl = c.engine.mapNotNull { k -> cylinder(k)?.let { k to it } }
        val p1238 = c.toyota && "P1238" in c.engine
        val random = "P0300" in c.engine
        val circuit = byCyl.filter { it.second.second == Kind.CIRCUIT }.map { it.first } + c.engine.filter { it in INJECTOR_SUPPLY }
        if (byCyl.isEmpty() && !p1238 && !random && circuit.isEmpty()) return false

        val counts = misfireCounts(i)
        val corr = corrections(i)
        val coded = byCyl.map { it.second.first }.distinct().sorted()
        val found = coded.ifEmpty { listOfNotNull(dominant(counts) ?: corr?.second) }
        val r = rail(c)
        val press = c.engine.filter { it in PRESSURE_LOW }
        val leak = press.isNotEmpty() || r?.low == true
        val own = c.engine.filter { k -> byCyl.any { it.first == k } || k == "P0300" || k == "P0313" || (p1238 && k == "P1238") || k in INJECTOR_SUPPLY }
        val shake = Links.idleSpread(i)

        val proof = buildList {
            add(codesProof(own + press))
            if (counts.isNotEmpty()) counts.toList().sortedByDescending { it.second }.take(4).let { l ->
                add(L("Krmilnik je štel izpade: ${l.joinToString(", ") { "valj ${it.first}: ${n(it.second)}" }}.",
                    "The control unit counted misfires: ${l.joinToString(", ") { "cylinder ${it.first}: ${e(it.second)}" }}.")) }
            shake?.let { add(L("Obrati v prostem teku nihajo za ±${n(it)} obr/min.", "Idle speed swings by ±${e(it)} rpm.")) }
            r?.let { add(it.text) }
            corr?.let { (v, odd) -> add(L("Popravki šob: ${v.toList().joinToString(", ") { "${it.first}: ${n(it.second, 2)}" }}" + (odd?.let { " – najbolj odstopa šoba $it." } ?: "."),
                "Injector corrections: ${v.toList().joinToString(", ") { "${it.first}: ${e(it.second, 2)}" }}" + (odd?.let { " – injector $it deviates most." } ?: "."))) }
            frozen(c, own + press)?.let { add(it) }
        }
        val keys = buildList { add(HealthKeys.RPM); if (r != null) add(if (i.value(HealthKeys.RAIL_ACTUAL) != null) HealthKeys.RAIL_ACTUAL else HealthKeys.RAIL) }
        val one = found.size == 1
        val cyl = found.joinToString(", ")
        val ofSl = if (found.isEmpty()) "" else if (one) " (valj $cyl)" else " (valji $cyl)"
        val ofEn = if (found.isEmpty()) "" else if (one) " (cylinder $cyl)" else " (cylinders $cyl)"
        val rough = L("Motor teče neenakomerno, trese se in ima manj moči.", "The engine runs unevenly, shakes and has less power.")
        val agree = (if (shake != null) 1 else 0) + (if (dominant(counts) != null && (coded.isEmpty() || dominant(counts) in coded)) 1 else 0) +
            (if (r?.low == true) 1 else 0) + (if (corr?.second != null && (coded.isEmpty() || corr.second in coded)) 1 else 0)
        val sure = if (agree > 0) Certainty.CONFIRMED else Certainty.LIKELY
        val explained = own + (if (circuit.isEmpty() || c.diesel) press else emptyList())

        when {
            // električni del: tokokrog šobe ali njenega napajanja
            circuit.isNotEmpty() -> out += Insight("link-injector-circuit", Severity.WARN, InsightKind.NOW,
                L("Električna napaka šobe$ofSl", "Electrical fault of an injector$ofEn"),
                L("Kode kažejo na tokokrog šobe: ${circuit.joinToString(", ")}.", "The codes point to the injector circuit: ${circuit.joinToString(", ")}."),
                L("Najprej preverite vtič in kable šobe (oksidacija, zlomljena žica), nato upornost šobe. Če je prizadetih več šob, je verjetnejši " +
                    "skupni kabel ali krmilnik šob (pri Toyoti EDU). Šele nazadnje zamenjajte šobo.",
                    "First check the injector connector and wiring (corrosion, broken wire), then the injector resistance. If several injectors are " +
                        "affected, a shared wire or the injector driver (EDU on Toyota) is more likely. Replace the injector only last."),
                keys, Certainty.LIKELY,
                listOf(L("Prekinitev ali slab stik v tokokrogu šobe.", "A break or bad contact in the injector circuit."),
                    L("Šoba ne vbrizga pravilno, valj ne dela.", "The injector does not spray properly and the cylinder does not work."), rough),
                explained, proof)

            // več valjev hkrati: skupni vzrok, ne posamezna šoba ali tuljava
            coded.size >= 3 || (random && found.isEmpty() && !p1238) -> out += Insight("link-misfire-all", Severity.WARN, InsightKind.NOW,
                L("Izpadi na več valjih – skupni vzrok", "Misfires on several cylinders – a common cause"),
                L("Izpadi niso omejeni na en valj$ofSl, zato ena sama šoba ali tuljava ni verjetna.",
                    "The misfires are not limited to one cylinder$ofEn, so a single injector or coil is unlikely."),
                if (c.diesel) L("Preverite, kar je skupno vsem valjem: filter goriva, zrak ali vodo v gorivu, visokotlačno črpalko in tlak v vodu. Če je to v redu, servis primerja popravke vseh šob in izmeri kompresijo.",
                    "Check what all cylinders share: fuel filter, air or water in the fuel, the high-pressure pump and rail pressure. If that is fine, a workshop compares the corrections of all injectors and measures compression.")
                else L("Preverite, kar je skupno vsem valjem: starost svečk, tlak goriva, puščanje zraka in napajanje tuljav." + (if ("P0313" in c.engine) " Koda P0313 pove, da je bilo v rezervoarju malo goriva – najprej dotočite." else ""),
                    "Check what all cylinders share: age of the spark plugs, fuel pressure, air leaks and the coil supply." + (if ("P0313" in c.engine) " Code P0313 says the tank was almost empty – refuel first." else "")),
                keys, if (r?.low == true) Certainty.CONFIRMED else Certainty.LIKELY,
                listOf(L(if (leak) "Premalo tlaka goriva za vse valje." else "Skupna težava z gorivom, zrakom ali vžigom.", if (leak) "Too little fuel pressure for all cylinders." else "A shared fuel, air or ignition problem."), rough), explained, proof,
                missing = countsHint(c, counts))

            c.diesel -> {
                val which = if (found.isEmpty()) L("ene od šob", "one of the injectors") else if (one) L("šobe valja $cyl", "the injector of cylinder $cyl") else L("šob valjev $cyl", "the injectors of cylinders $cyl")
                out += Insight("link-injector", Severity.WARN, InsightKind.NOW,
                    if (leak) L("Najverjetneje puščanje ${which.sl}", "Most likely a leak of ${which.en}")
                    else L("Najverjetneje okvara ${which.sl}", "Most likely a fault of ${which.en}"),
                    if (leak) L("Valj dela slabše od drugih, hkrati pa je tlak goriva prenizek. Oboje skupaj pojasni šoba, ki pušča ali preveč goriva vrača v povratni vod.",
                        "One cylinder works worse than the others and the fuel pressure is too low. An injector that leaks or returns too much fuel explains both.")
                    else L("En valj dela slabše od drugih, tlak goriva pa ni javljen kot prenizek. Najpogosteje je to šoba izven tolerance, redkeje slaba kompresija tega valja.",
                        "One cylinder works worse than the others, while no low fuel pressure is reported. Most often this is an injector out of tolerance, less often poor compression of that cylinder."),
                    L("Na servisu naročite: primerjavo popravkov šob (Injection Feedback / Compensation), test povratnega goriva (leak-off) in kompresijo. " +
                        "Zamenjajte le šobo, ki izstopa, in jo kodirajte. Ne odlašajte: nezgorelo gorivo redči olje in maši filter delcev.",
                        "Ask the workshop for: a comparison of injector corrections (Injection Feedback / Compensation), a leak-off (back-flow) test and a compression test. " +
                            "Replace only the injector that stands out and have it coded. Do not wait: unburnt fuel dilutes the oil and clogs the particulate filter."),
                    keys, sure,
                    listOf(if (leak) L("Šoba pušča, zato v vodu ni dovolj tlaka.", "The injector leaks, so the rail does not hold enough pressure.") else L("Šoba vbrizga preveč ali premalo goriva.", "The injector delivers too much or too little fuel."), rough),
                    explained, proof, missing = countsHint(c, counts))
            }

            else -> out += Insight("link-misfire", Severity.WARN, InsightKind.NOW,
                if (found.isEmpty()) L("Izpadi vžiga", "Misfires") else L("Izpadi vžiga v valju $cyl", "Misfire in cylinder $cyl"),
                L("Zmes v valju$ofSl ne zgori vsakič. Najpogosteje je vzrok vžigalna tuljava ali svečka, redkeje šoba ali kompresija.",
                    "The mixture$ofEn does not burn every time. Most often the ignition coil or spark plug is the cause, less often the injector or compression."),
                L("Preizkus, ki ga naredi mehanik: tuljavo zamenjajte s sosednjo, izbrišite napake in se peljite. Če se napaka preseli v drug valj, je kriva " +
                    "tuljava; če ostane, preverite svečko, šobo in kompresijo tega valja. Če lučka motorja utripa, vozite čim manj – uničuje se katalizator.",
                    "The mechanic's test: swap the ignition coil with a neighbouring one, clear the codes and drive. If the misfire moves to the other cylinder, " +
                        "the coil is faulty; if it stays, check that cylinder's spark plug, injector and compression. If the engine light flashes, drive as little as possible – the catalyst is being damaged."),
                keys, sure, listOf(L("Slaba tuljava ali svečka valja.", "A bad coil or spark plug of the cylinder."), rough), explained, proof, missing = countsHint(c, counts))
        }
        return press.isEmpty() || press.all { it in explained }
    }

    private fun countsHint(c: Ctx, counts: Map<Int, Double>) = if (counts.isEmpty() && c.i.monitor.isEmpty())
        L("Odprite Diagnoza → Samopreverjanja: če avto pošilja število izpadov po valjih, bo aplikacija povedala, kateri valj izstopa.",
            "Open Diagnosis → Self-tests: if the car sends misfire counts by cylinder, the app will tell which cylinder stands out.") else null

    private fun fuelPressure(c: Ctx, out: MutableList<Insight>) {
        val low = c.engine.filter { it in PRESSURE_LOW }
        val high = c.engine.filter { it == "P0088" }
        if (low.isEmpty() && high.isEmpty()) return
        val r = rail(c)
        val proof = listOfNotNull(codesProof(low + high), r?.text, frozen(c, low + high))
        val lean = c.engine.filter { it in LEAN }
        if (low.isNotEmpty()) out += Insight("link-fuel-pressure", Severity.WARN, InsightKind.NOW,
            L("Motor ne dobi dovolj goriva", "The engine does not get enough fuel"),
            L("Krmilnik javlja prenizek tlak goriva" + (if (lean.isNotEmpty()) ", zato je tudi mešanica revna." else "."),
                "The control unit reports low fuel pressure" + (if (lean.isNotEmpty()) ", which also makes the mixture lean." else ".")),
            L("Od cenejšega k dražjemu: filter goriva, netesnost ali zrak v ceveh, črpalka v rezervoarju, regulator tlaka" +
                (if (c.diesel) ", puščanje šob (test povratnega goriva)" else "") + ", visokotlačna črpalka. Če vonjate gorivo, vozila ne zaganjajte.",
                "From cheap to expensive: fuel filter, a leak or air in the lines, the pump in the tank, the pressure regulator" +
                    (if (c.diesel) ", leaking injectors (back-flow test)" else "") + ", the high-pressure pump. If you smell fuel, do not start the car."),
            listOf(if (c.i.value(HealthKeys.RAIL_ACTUAL) != null) HealthKeys.RAIL_ACTUAL else HealthKeys.RAIL), if (r?.low == true) Certainty.CONFIRMED else Certainty.LIKELY,
            listOf(L("Dovod goriva je prešibek ali pušča.", "The fuel supply is too weak or leaks."), L("Motor pod obremenitvijo nima moči ali ugaša.", "The engine lacks power under load or stalls.")),
            low + lean, proof)
        else out += Insight("link-fuel-pressure", Severity.WARN, InsightKind.NOW,
            L("Tlak goriva je previsok", "The fuel pressure is too high"), L("Krmilnik javlja previsok tlak goriva v vodu.", "The control unit reports too high a fuel rail pressure."),
            L("Najpogosteje se zatika regulator (ventil) tlaka goriva ali pa tipalo tlaka kaže napačno. Servis primerja zahtevani in izmerjeni tlak.",
                "Most often the fuel pressure regulator (valve) sticks or the pressure sensor reads wrong. A workshop compares commanded and measured pressure."),
            listOf(HealthKeys.RAIL), Certainty.LIKELY, listOf(L("Ventil ne spusti odvečnega tlaka.", "The valve does not release excess pressure."), L("Motor teče trdo ali preklopi v varni način.", "The engine runs hard or goes into limp mode.")), high, proof)
    }

    private fun oilPressure(c: Ctx, out: MutableList<Insight>) {
        val cam = c.engine.filter { it in TIMING || it == "P0011" || it == "P0021" }
        val sensor = c.engine.filter { it in setOf("P0520", "P0521", "P0522", "P0523") }
        if ("P0524" in c.engine) out += Insight("link-oil", Severity.DANGER, InsightKind.NOW,
            L("Prenizek tlak olja – ustavite motor", "Oil pressure too low – stop the engine"),
            L("Krmilnik je zaznal prenizek tlak motornega olja (P0524).", "The control unit detected too low engine oil pressure (P0524)."),
            L("Motorja ne zaganjajte. Preverite nivo olja; če je pravilen, naj servis tlak izmeri z merilnikom. Brez mazanja se motor uniči v nekaj minutah.",
                "Do not run the engine. Check the oil level; if it is correct, have a workshop measure the pressure with a gauge. Without lubrication the engine is ruined within minutes."),
            certainty = Certainty.LIKELY,
            chain = listOf(L("Premalo olja, iztrošena črpalka ali zamašeno sito.", "Too little oil, a worn pump or a clogged strainer."), L("Deli motorja niso dovolj mazani" + (if (cam.isEmpty()) "." else ", nastavljalnik odmične gredi ne dobi tlaka."),
                "Engine parts are not lubricated enough" + (if (cam.isEmpty()) "." else " and the camshaft adjuster gets no pressure."))),
            codes = listOf("P0524") + sensor + cam, proof = listOf(codesProof(listOf("P0524") + sensor + cam)))
        else if (sensor.isNotEmpty()) out += Insight("link-oil-sensor", Severity.WARN, InsightKind.NOW,
            L("Tipalo tlaka olja ali tlak sam", "The oil pressure sensor or the pressure itself"),
            L("Kode ${sensor.joinToString(", ")} se nanašajo na signal tipala tlaka olja.", "Codes ${sensor.joinToString(", ")} concern the oil pressure sensor signal."),
            L("Pred nadaljnjo vožnjo preverite nivo olja. Pogosto je kriv vtič ali tipalo, vendar naj servis tlak potrdi z merilnikom, preden tipalo zamenja.",
                "Check the oil level before driving on. Often the connector or sensor is at fault, but have a workshop confirm the pressure with a gauge before replacing the sensor."),
            certainty = Certainty.POSSIBLE, codes = sensor, proof = listOf(codesProof(sensor)))
    }

    private fun timing(c: Ctx, out: MutableList<Insight>) {
        val t = c.engine.filter { it in TIMING }
        if (t.isEmpty() || "P0524" in c.engine) return
        val sensor = c.engine.filter { it in CAM_SENSORS }
        val vvt = c.engine.filter { it in setOf("P0010", "P0011", "P0012", "P0013", "P0014", "P0020", "P0021", "P0022") }
        out += Insight("link-timing", Severity.WARN, InsightKind.NOW,
            if (sensor.isEmpty()) L("Krmilni časi se ne ujemajo – veriga ali jermen", "Engine timing is off – chain or belt")
            else L("Krmilni časi se ne ujemajo – najprej preverite tipalo", "Engine timing is off – check the sensor first"),
            L("Ročična in odmična gred nista usklajeni (${t.joinToString(", ")})" + (if (sensor.isEmpty()) "." else ", hkrati pa javlja napako tudi tipalo (${sensor.joinToString(", ")})."),
                "The crankshaft and camshaft are not aligned (${t.joinToString(", ")})" + (if (sensor.isEmpty()) "." else ", and a sensor reports a fault as well (${sensor.joinToString(", ")}).")),
            L((if (sensor.isEmpty()) "" else "Tipalo in njegov vtič sta najcenejša, zato začnite tam. ") +
                "Nato nivo in kakovost olja, ventil nastavljalnika gredi ter raztegnjena veriga ali napenjalnik. Ropot ob hladnem zagonu je znak verige. Ne odlašajte: če veriga preskoči, se motor lahko uniči.",
                (if (sensor.isEmpty()) "" else "The sensor and its connector are the cheapest, so start there. ") +
                    "Then oil level and quality, the camshaft adjuster valve and a stretched chain or tensioner. Rattling at a cold start points to the chain. Do not wait: if the chain jumps, the engine can be destroyed."),
            listOf(HealthKeys.RPM), if (sensor.isEmpty()) Certainty.LIKELY else Certainty.POSSIBLE,
            listOf(L("Raztegnjena veriga, slab napenjalnik ali premalo tlaka olja.", "A stretched chain, weak tensioner or low oil pressure."), L("Ventili se odpirajo ob napačnem času.", "The valves open at the wrong time."),
                L("Slabši zagon, tresenje in manj moči.", "Harder starting, shaking and less power.")),
            t + sensor + vvt, listOfNotNull(codesProof(t + sensor + vvt), frozen(c, t)))
    }

    private fun airMeter(c: Ctx, out: MutableList<Insight>) {
        val maf = c.engine.filter { it in setOf("P0100", "P0101", "P0102", "P0103", "P0104") }
        val rel = c.engine.filter { it in LEAN || it in setOf("P0172", "P0175", "P0299", "P0401", "P2263") || it in DPF }
        if (maf.isEmpty() || rel.isEmpty()) return
        out += Insight("link-maf", Severity.WARN, InsightKind.NOW,
            L("Najverjetneje merilnik zraka ali puščanje za njim", "Most likely the air meter or a leak behind it"),
            L("Merilnik zraka javlja napako (${maf.joinToString(", ")}), ostale kode pa so značilna posledica napačno izmerjenega zraka.",
                "The air meter reports a fault (${maf.joinToString(", ")}) and the other codes are a typical result of wrongly measured air."),
            L("Preverite zračni filter in cevi med merilnikom in motorjem, nato očistite merilnik s čistilom za MAF. Šele če ne pomaga, ga zamenjajte.",
                "Check the air filter and the hoses between the meter and the engine, then clean the meter with MAF cleaner. Replace it only if that does not help."),
            listOf(HealthKeys.MAF), Certainty.LIKELY,
            listOf(L("Krmilnik dobi napačen podatek o količini zraka.", "The control unit gets a wrong air quantity."), L("Zato napačno odmeri gorivo, polnilni tlak ali vračanje izpuha.", "So it sets fuel, boost or exhaust gas recirculation wrongly.")),
            maf + rel, listOfNotNull(codesProof(maf + rel), frozen(c, maf + rel)))
    }

    private fun egr(c: Ctx, out: MutableList<Insight>) {
        val egr = c.engine.filter { it in setOf("P0400", "P0401", "P0402", "P0403", "P0404", "P0405", "P0406", "P0409") }
        val rel = c.engine.filter { it in DPF || (c.diesel && it == "P0299") }
        if (egr.isEmpty() || rel.isEmpty() || out.any { it.id == "link-maf" }) return
        out += Insight("link-egr", Severity.WARN, InsightKind.NOW,
            L("Najverjetneje ventil EGR", "Most likely the EGR valve"),
            L("Vračanje izpušnih plinov ne deluje pravilno (${egr.joinToString(", ")}), kar pojasni tudi ${rel.joinToString(", ")}.",
                "Exhaust gas recirculation does not work properly (${egr.joinToString(", ")}), which also explains ${rel.joinToString(", ")}."),
            L("Servis preveri, ali se ventil EGR premika in tesni, ter ga očisti. Filter delcev čistite šele, ko EGR deluje, sicer se bo znova zamašil.",
                "A workshop checks that the EGR valve moves and seals, and cleans it. Clean the particulate filter only once the EGR works, or it will clog again."),
            certainty = Certainty.LIKELY,
            chain = listOf(L("Ventil EGR se zatika zaradi saj.", "The EGR valve sticks because of soot."), L("Motor dobi preveč ali premalo izpušnih plinov, nastaja več saj.", "The engine gets too much or too little exhaust gas and makes more soot.")),
            codes = egr + rel, proof = listOf(codesProof(egr + rel)))
    }

    private fun throttle(c: Ctx, out: MutableList<Insight>) {
        val t = c.engine.filter { it in setOf("P0121", "P0505", "P0506", "P0507", "P0638", "P2111", "P2112", "P2119") }
        if (t.size < 2) return
        out += Insight("link-throttle", Severity.WARN, InsightKind.NOW,
            L("Najverjetneje umazana ali zataknjena dušilna loputa", "Most likely a dirty or sticking throttle body"),
            L("Več kod hkrati govori o loputi in prostem teku: ${t.joinToString(", ")}.", "Several codes together concern the throttle and idle: ${t.joinToString(", ")}."),
            L("Očistite dušilno loputo in preverite vtič. Po čiščenju je pri mnogih vozilih potrebna prilagoditev lopute na servisu.",
                "Clean the throttle body and check its connector. Many cars need a throttle adaptation at a workshop afterwards."),
            listOf(HealthKeys.RPM), Certainty.LIKELY, listOf(L("Obloge ovirajo loputo.", "Deposits hinder the throttle."), L("Prosti tek je previsok, prenizek ali niha.", "Idle speed is too high, too low or unstable.")), t, listOfNotNull(codesProof(t), frozen(c, t)))
    }

    private fun purge(c: Ctx, out: MutableList<Insight>) {
        val p = c.engine.filter { it in setOf("P0441", "P0443", "P0496") }
        val m = c.engine.filter { it in LEAN || it in setOf("P0172", "P0175", "P0507") }
        if (c.diesel || p.isEmpty() || m.isEmpty()) return
        out += Insight("link-purge", Severity.WARN, InsightKind.NOW,
            L("Najverjetneje ventil za hlape goriva (EVAP)", "Most likely the fuel vapour (EVAP) purge valve"),
            L("Koda ventila (${p.joinToString(", ")}) in napačna mešanica (${m.joinToString(", ")}) gresta skupaj.", "The valve code (${p.joinToString(", ")}) and the wrong mixture (${m.joinToString(", ")}) belong together."),
            L("Pri delujočem motorju v prostem teku snemite cev ventila: če stalno vleče zrak, ventil ne tesni. Je razmeroma poceni del.",
                "With the engine idling, take off the valve hose: if it sucks air all the time, the valve does not seal. It is a fairly cheap part."),
            certainty = Certainty.LIKELY, chain = listOf(L("Ventil ostane odprt.", "The valve stays open."), L("Motor vleče zrak ali hlape mimo merjenja, mešanica je napačna.", "The engine draws unmeasured air or vapour and the mixture is wrong.")), codes = p + m, proof = listOf(codesProof(p + m)))
    }

    private fun heaters(c: Ctx, out: MutableList<Insight>) {
        val h = c.engine.filter { it in setOf("P0030", "P0036", "P0050", "P0056", "P0135", "P0141", "P0155", "P0161") }
        if (h.size < 2) return
        out += Insight("link-o2-heaters", Severity.WARN, InsightKind.NOW,
            L("Skupno napajanje grelcev lambda sond", "Common supply of the O₂ sensor heaters"),
            L("Hkrati javlja napako več grelcev (${h.joinToString(", ")}). Da bi odpovedalo več sond naenkrat, je malo verjetno.", "Several heaters report a fault at once (${h.joinToString(", ")}). Several sensors failing at the same time is unlikely."),
            L("Najprej preverite varovalko in rele grelcev ter kable pri izpuhu. Sond ne menjajte, dokler napajanje ni potrjeno.",
                "First check the heater fuse and relay and the wiring near the exhaust. Do not replace the sensors until the supply is confirmed."),
            certainty = Certainty.LIKELY, chain = listOf(L("Pregorela varovalka ali prekinjen skupni kabel.", "A blown fuse or broken shared wire."), L("Sonde se ne ogrejejo in krmilnik zapiše napako vsake posebej.", "The sensors do not heat up and the control unit stores a code for each.")), codes = h, proof = listOf(codesProof(h)))
    }

    private fun glow(c: Ctx, out: MutableList<Insight>) {
        val g = c.engine.filter { it == "P0670" || it == "P0380" || (it.startsWith("P067") && it.length == 5 && it[4] in '1'..'8') }
        if (!c.diesel || g.size < 2) return
        out += Insight("link-glow", Severity.WARN, InsightKind.NOW,
            L("Sistem grelnih svečk – najprej krmilnik in napajanje", "Glow plug system – controller and supply first"),
            L("Javljenih je več kod gretja: ${g.joinToString(", ")}.", "Several glow plug codes are stored: ${g.joinToString(", ")}."),
            L("Izmerite upornost vseh svečk: če so v redu, je kriv krmilnik (rele) gretja ali varovalka. Pri starejšem avtu je lahko iztrošenih tudi več svečk hkrati.",
                "Measure the resistance of all plugs: if they are fine, the glow controller (relay) or fuse is at fault. On an older car several plugs can also be worn at once."),
            certainty = Certainty.LIKELY, chain = listOf(L("Svečke ne dobijo toka ali so iztrošene.", "The plugs get no current or are worn."), L("Hladen motor se težko zažene in kadi.", "The cold engine starts badly and smokes.")), codes = g, proof = listOf(codesProof(g)))
    }

    private fun cooling(c: Ctx, out: MutableList<Insight>) {
        val f = c.engine.filter { it in setOf("P0480", "P0481", "P0482") }
        val hot = (c.i.value(HealthKeys.COOLANT) ?: 0.0) >= 106
        if (f.isEmpty() || (!hot && "P0217" !in c.engine)) return
        out += Insight("link-fan", if (hot) Severity.DANGER else Severity.WARN, InsightKind.NOW,
            L("Motor se pregreva, ker ne dela ventilator", "The engine overheats because the fan does not work"),
            L("Koda ventilatorja (${f.joinToString(", ")}) in povišana temperatura se ujemata.", "The fan code (${f.joinToString(", ")}) and the high temperature agree."),
            L("Na varnem ustavite in počakajte, da se motor ohladi. Preverite varovalko, rele in motor ventilatorja. Do popravila se izogibajte zastojem.",
                "Stop safely and let the engine cool down. Check the fan fuse, relay and motor. Avoid traffic jams until it is repaired."),
            listOf(HealthKeys.COOLANT), if (hot) Certainty.CONFIRMED else Certainty.LIKELY,
            listOf(L("Ventilator ne dela.", "The fan does not work."), L("Pri počasni vožnji ni hlajenja, motor se pregreje.", "There is no cooling at low speed and the engine overheats.")),
            f + c.engine.filter { it == "P0217" }, listOfNotNull(codesProof(f), if (hot) L("Hladilna tekočina ima ${n(c.i.value(HealthKeys.COOLANT)!!)} °C.", "The coolant is ${e(c.i.value(HealthKeys.COOLANT)!!)} °C.") else null))
    }

    private fun adBlue(c: Ctx, out: MutableList<Insight>) {
        val nox = c.engine.filter { it in setOf("P20EE", "P2BAD") }
        val fluid = c.engine.filter { it in setOf("P203F", "P207F", "P20E8") }
        val sensor = c.engine.filter { it in setOf("P2200", "P2201", "P2202", "P2203") }
        if (nox.isEmpty() || (fluid.isEmpty() && sensor.isEmpty())) return
        out += Insight("link-scr", Severity.WARN, InsightKind.NOW,
            if (fluid.isNotEmpty()) L("Najverjetneje AdBlue, ne katalizator", "Most likely AdBlue, not the catalyst") else L("Najverjetneje tipalo NOx, ne katalizator", "Most likely the NOx sensor, not the catalyst"),
            L("Slabo čiščenje dušikovih oksidov (${nox.joinToString(", ")}) spremlja koda ${(fluid + sensor).joinToString(", ")}.", "Poor nitrogen oxide cleaning (${nox.joinToString(", ")}) comes together with ${(fluid + sensor).joinToString(", ")}."),
            if (fluid.isNotEmpty()) L("Preverite nivo in kakovost AdBlue ter tlak dozirne črpalke. Katalizator SCR je zadnji na vrsti.", "Check the AdBlue level and quality and the dosing pump pressure. The SCR catalyst comes last.")
            else L("Najprej preverite tipalo NOx in njegov vtič. Katalizator SCR je zadnji na vrsti.", "Check the NOx sensor and its connector first. The SCR catalyst comes last."),
            certainty = Certainty.LIKELY, chain = listOf(if (fluid.isNotEmpty()) L("AdBlue ne pride v izpuh v pravi količini ali kakovosti.", "AdBlue does not reach the exhaust in the right amount or quality.") else L("Tipalo NOx kaže napačno.", "The NOx sensor reads wrong."),
                L("Krmilnik zazna preveč dušikovih oksidov; nekatera vozila začnejo odštevati do prepovedi zagona.", "The control unit sees too much nitrogen oxide; some cars start a countdown to blocking the start.")), codes = nox + fluid + sensor, proof = listOf(codesProof(nox + fluid + sensor)))
    }

    private fun gearbox(c: Ctx, out: MutableList<Insight>) {
        val speed = c.all.filter { it in setOf("P0715", "P0716", "P0717", "P0720", "P0721", "P0722") }
        val ratio = c.all.filter { it.length == 5 && it.startsWith("P073") && it[4] in '0'..'6' }
        val p0700 = c.all.filter { it == "P0700" }
        if (speed.isNotEmpty() && ratio.isNotEmpty()) out += Insight("link-gearbox", Severity.WARN, InsightKind.NOW,
            L("Najprej tipalo hitrosti v menjalniku", "The gearbox speed sensor first"),
            L("Koda prestavnega razmerja (${ratio.joinToString(", ")}) je lahko le posledica napačnega signala tipala (${speed.joinToString(", ")}).", "The gear ratio code (${ratio.joinToString(", ")}) may only be a result of a wrong sensor signal (${speed.joinToString(", ")})."),
            L("Preverite vtič in tipalo hitrosti ter nivo in stanje olja v menjalniku, preden kdo predlaga popravilo menjalnika.", "Check the speed sensor and its connector and the gearbox oil level and condition before anyone suggests a gearbox repair."),
            certainty = Certainty.LIKELY, chain = listOf(L("Tipalo pošlje napačno hitrost gredi.", "The sensor sends a wrong shaft speed."), L("Krmilnik misli, da menjalnik drsi, in preklopi v varni način.", "The control unit thinks the gearbox slips and goes into limp mode.")), codes = speed + ratio + p0700, proof = listOf(codesProof(speed + ratio + p0700)))
        else if (p0700.isNotEmpty() && c.all.none { it.startsWith("P07") && it != "P0700" }) out += Insight("link-gearbox-read", Severity.INFO, InsightKind.NOW,
            L("Podrobnosti so v krmilniku menjalnika", "The details are in the gearbox control unit"),
            L("P0700 pove le, da ima menjalnik svojo napako; vzrok je zapisan v njegovem krmilniku.", "P0700 only says that the gearbox has its own code; the cause is stored in its control unit."),
            L("Preberite napake vseh krmilnikov (Diagnoza → Napake).", "Read the codes of all control units (Diagnosis → Faults)."), codes = p0700)
    }

    private fun sensorSupply(c: Ctx, out: MutableList<Insight>) {
        val ref = c.engine.filter { it in setOf("P0641", "P0651", "P0697") }
        val circuits = c.engine.filter { it in SENSOR_CIRCUITS }
        // brez kode napajanja je skupni vzrok smiseln šele pri vsaj treh različnih tipalih
        if (ref.isEmpty() && circuits.map { SENSOR_CIRCUITS.getValue(it) }.distinct().size < 3) return
        out += Insight("link-sensor-supply", Severity.WARN, InsightKind.NOW,
            L("Skupno napajanje ali masa tipal", "Common sensor supply or ground"),
            if (ref.isNotEmpty()) L("Napajanje tipal (5 V) ne deluje pravilno: ${ref.joinToString(", ")}" + (if (circuits.isEmpty()) "." else "; zato javljajo napako tudi tipala."), "The sensor supply (5 V) does not work properly: ${ref.joinToString(", ")}" + (if (circuits.isEmpty()) "." else "; that is why the sensors report faults as well."))
            else L("Hkrati javlja napako več različnih tipal (${circuits.joinToString(", ")}). Skupen vtič, kabel ali masa je verjetnejši kot okvara vseh.", "Several different sensors report a fault at once (${circuits.joinToString(", ")}). A shared connector, wire or ground is more likely than all of them failing."),
            L("Izklapljajte vtiče tipal enega za drugim in opazujte, kdaj se napajanje vrne – tako mehanik najde tipalo ali kabel s kratkim stikom. Preverite tudi maso motorja.",
                "Unplug the sensors one by one and watch when the supply returns – that is how a mechanic finds the shorted sensor or wire. Check the engine ground too."),
            certainty = if (ref.isNotEmpty()) Certainty.LIKELY else Certainty.POSSIBLE,
            chain = listOf(L("Kratek stik ali prekinitev v skupnem napajanju.", "A short or break in the common supply."), L("Več tipal hkrati pošilja napačne vrednosti.", "Several sensors send wrong values at once.")), codes = ref + circuits, proof = listOf(codesProof(ref + circuits)))
    }

    private fun network(c: Ctx, out: MutableList<Insight>) {
        val u = c.otherAll.filter { it.startsWith("U01") } + c.engine.filter { it.startsWith("U01") }
        if (u.size < 2 || out.any { it.id == "link-voltage" }) return
        val silent = u.distinct().singleOrNull()
        val name = silent?.let { UNITS[it] }
        out += Insight("link-network", Severity.WARN, InsightKind.NOW,
            if (name != null) L("Ne odziva se ${name.sl}", "No response from ${name.en}") else if (silent != null) L("En krmilnik se ne odziva", "One control unit does not respond") else L("Motena povezava med krmilniki", "Disturbed communication between control units"),
            if (silent != null) L("Več krmilnikov javlja isto izgubljeno povezavo ($silent), zato je težava pri tistem, ki manjka.", "Several control units report the same lost connection ($silent), so the problem is at the one that is missing.")
            else L("Shranjenih je več različnih kod izgubljene povezave: ${u.distinct().joinToString(", ")}.", "Several different lost-communication codes are stored: ${u.distinct().joinToString(", ")}."),
            if (silent != null) L("Preverite njegovo varovalko, napajanje, maso in vtič, šele nato krmilnik.", "Check its fuse, supply, ground and connector, and only then the unit itself.")
            else L("Izbrišite kode in jih preberite znova. Če se vrnejo, preverite akumulator, maso in napeljavo vodila CAN. Stare kode pogosto ostanejo po praznem akumulatorju.", "Clear the codes and read them again. If they return, check the battery, grounds and CAN bus wiring. Old codes often remain after a flat battery."),
            certainty = if (silent != null) Certainty.LIKELY else Certainty.POSSIBLE,
            chain = listOf(L("Krmilnik nima napajanja ali pa je prekinjena povezava.", "The control unit has no supply or the connection is broken."), L("Drugi krmilniki ne dobijo podatkov in vsak zapiše svojo napako.", "The others get no data and each stores its own code.")), codes = u.distinct(), proof = listOf(codesProof(u.distinct())))
    }

    private fun wheelSpeed(c: Ctx, out: MutableList<Insight>) {
        val w = c.other.filter { it in setOf("C0035", "C0040", "C0045", "C0050") }
        if (w.isEmpty()) return
        val speed = c.all.filter { it == "P0500" }
        out += Insight("link-wheel", Severity.WARN, InsightKind.NOW,
            L("Tipalo hitrosti kolesa – to je napaka ABS", "Wheel speed sensor – this is an ABS fault"),
            L("Krmilnik zavor javlja tokokrog tipala hitrosti kolesa (${w.joinToString(", ")})" + (if (speed.isEmpty()) "." else ", kar pojasni tudi kodo hitrosti vozila P0500."), "The brake control unit reports a wheel speed sensor circuit (${w.joinToString(", ")})" + (if (speed.isEmpty()) "." else ", which also explains the vehicle speed code P0500.")),
            L("Preverite tipalo, kabel in umazan ali počen obroč pri kolesu. Navadne zavore delujejo, ABS in ESP pa ne – na mokrem vozite previdneje.", "Check the sensor, its cable and a dirty or cracked ring at the wheel. Normal brakes work, but ABS and ESP do not – drive more carefully in the wet."),
            certainty = Certainty.LIKELY, chain = listOf(L("Signal hitrosti enega kolesa manjka.", "The speed signal of one wheel is missing."), L("ABS in ESP se izklopita in prižgeta svoji lučki.", "ABS and ESP switch off and turn on their lights.")), codes = w + speed, proof = listOf(codesProof(w + speed)))
    }

    /**
     * Toyota / Lexus hibrid: kode tlaka in črpalke skupaj kažejo na sklop ojačevalnika zavor (servisni bilteni T-SB-0089-20 …
     * vežejo C1391, C1252, C1253 in C1256 na notranjo okvaro sklopa). To je varnostna napaka, zato vedno DANGER.
     */
    private fun brakeBooster(c: Ctx, out: MutableList<Insight>) {
        if (!c.toyota) return
        val b = c.other.filter { it in BOOSTER }
        if (b.isEmpty()) return
        val several = b.size >= 2
        out += Insight("link-brakes", Severity.DANGER, InsightKind.NOW,
            L("Zavore: ojačevalnik zavor ali njegova črpalka", "Brakes: the brake booster or its pump"),
            L("Krmilnik zavor javlja ${b.joinToString()}. Kode tlaka in črpalke kažejo na sklop ojačevalnika zavor" + (if ("C1214" in b) ", lahko pa tudi na puščanje zavorne tekočine ali obrabljene obloge." else "."),
                "The brake unit reports ${b.joinToString()}. Pressure and pump codes point to the brake booster assembly" + (if ("C1214" in b) ", but also possibly to a brake fluid leak or worn pads." else ".")),
            L("Zavore naj servis pregleda čim prej. Preverite raven zavorne tekočine. Če sveti rdeča lučka zavor, pedal popusti ali postane trd, ne vozite. Vprašajte pooblaščeni servis, ali za vaš VIN obstaja akcija za ojačevalnik zavor.",
                "Have the brakes checked as soon as possible. Check the brake fluid level. If the red brake lamp is on, or the pedal sinks or gets hard, do not drive. Ask a dealer whether there is a campaign for the brake booster for your VIN."),
            certainty = if (several) Certainty.LIKELY else Certainty.POSSIBLE,
            chain = listOf(L("Črpalka ne vzdržuje tlaka ali ta uhaja.", "The pump does not maintain the pressure or it leaks away."), L("Pomoč pri zaviranju, ABS in VSC lahko odpovejo, zavorna pot se podaljša.", "Brake assistance, ABS and VSC may fail and the braking distance grows.")),
            codes = b, proof = listOf(codesProof(b)))
    }

    private fun hybrid(c: Ctx, out: MutableList<Insight>) {
        val bat = c.all.filter { it == "P0A80" || it == "P0A7F" }
        val cool = c.all.filter { it == "P0A93" }
        if (bat.isEmpty() && cool.isEmpty()) return
        val dep = if (c.toyota) c.other.filter { it == "C1259" || it == "C1310" } else emptyList()
        val lights = if (dep.isEmpty()) emptyList() else listOf(L("Krmilnik zavor (${dep.joinToString(", ")}) izve za okvaro hibridnega sistema in prižge svoje lučke – zavore same niso okvarjene.", "The brake unit (${dep.joinToString(", ")}) is told about the hybrid fault and turns on its lights – the brakes themselves are not faulty."))
        out += if (cool.isNotEmpty()) Insight("link-hybrid", Severity.DANGER, InsightKind.NOW,
            L("Hlajenje pretvornika hibridnega sistema", "Cooling of the hybrid inverter"), L("Krmilnik javlja slabo hlajenje pretvornika (${cool.joinToString()}).", "The control unit reports poor inverter cooling (${cool.joinToString()})."),
            L("Ne vozite naprej. Preverite nivo hladilne tekočine pretvornika in njegovo električno črpalko. Črpalka je bistveno cenejša od pretvornika, ki se brez hlajenja uniči.", "Do not drive on. Check the inverter coolant level and its electric pump. The pump is far cheaper than the inverter, which is destroyed without cooling."),
            certainty = Certainty.LIKELY, chain = listOf(L("Črpalka ne dela ali je premalo tekočine.", "The pump does not work or there is too little coolant."), L("Pretvornik se segreva, moč se zmanjša.", "The inverter heats up and power is reduced.")) + lights, codes = cool + bat + dep, proof = listOf(codesProof(cool + bat + dep)))
        else Insight("link-hybrid", Severity.WARN, InsightKind.NOW,
            L("Iztrošena visokonapetostna baterija", "Worn high-voltage battery"), L("Krmilnik je zaznal, da se deli baterije preveč razlikujejo (${bat.joinToString()}).", "The control unit found that parts of the battery differ too much (${bat.joinToString()})."),
            L("Najprej preverite, ali je ventilator baterije zaprašen, saj pregrevanje bateriji škodi. Nato v zaslonu Hibridni sistem poglejte, kateri blok odstopa; servis odloči o menjavi. Baterije ne odpirajte – nevarna napetost.", "First check whether the battery fan is clogged with dust, as overheating harms the battery. Then see on the Hybrid system screen which block deviates; a workshop decides on replacement. Never open the battery – dangerous voltage."),
            certainty = Certainty.LIKELY, chain = listOf(L("Eden ali več blokov baterije oslabi.", "One or more battery blocks weaken."), L("Manj električne pomoči, večja poraba, opozorilna lučka hibrida.", "Less electric assistance, higher consumption, hybrid warning light.")) + lights, codes = bat + dep, proof = listOf(codesProof(bat + dep)))
    }

    // ------------------------------------------------------------------------------------------- korenski vzrok in posledice

    /** Osnovnim sklepom ([Links]) doda zanesljivost in kode, izbere korenski vzrok ter mu pripiše posledice v drugih krmilnikih. */
    private fun finish(c: Ctx, out: MutableList<Insight>) {
        for (k in out.indices) META[out[k].id]?.let { m ->
            val i = out[k]
            if (i.severity >= Severity.WARN && i.certainty == null) out[k] = i.copy(certainty = if (i.id == "link-dpf" && i.keys.isEmpty()) Certainty.POSSIBLE else m.certainty, chain = m.chain, codes = c.all.filter { m.explains(it) },
                proof = c.all.filter { m.explains(it) }.let { l -> if (l.isEmpty()) emptyList() else listOf(codesProof(l)) })
        }
        val root = ORDER.firstNotNullOfOrNull { id -> out.firstOrNull { it.id == id && it.severity >= Severity.WARN && it.certainty != null && it.codes.isNotEmpty() } }
        if (root == null) {
            if (c.all.size >= 2) out += Insight("cause-none", Severity.INFO, InsightKind.NOW,
                L("Kode ne kažejo na en skupen vzrok", "The codes do not point to one common cause"),
                L("Med kodami ${c.all.joinToString(", ")} aplikacija ne pozna zanesljive povezave.", "The app knows no reliable link between codes ${c.all.joinToString(", ")}."),
                L("Obravnavajte vsako posebej (Diagnoza → Napake). Pokažite jih mehaniku skupaj s poročilom.", "Treat each one separately (Diagnosis → Faults). Show them to a mechanic together with the report."))
            return
        }
        val explained = root.codes.toMutableList()
        val chain = root.chain.toMutableList()
        val engineRoot = root.id in ENGINE_ROOTS
        if (engineRoot && chain.isNotEmpty()) {
            val burn = root.id in BURN
            c.engine.filter { it == "P0420" || it == "P0430" }.takeIf { burn && it.isNotEmpty() && !c.diesel }?.let {
                chain += L("Nezgorelo gorivo obremeni katalizator (${it.joinToString(", ")}) – ocenite ga šele po popravilu.", "Unburnt fuel overloads the catalyst (${it.joinToString(", ")}) – judge it only after the repair."); explained += it }
            c.engine.filter { it in DPF && it !in explained }.takeIf { c.diesel && it.isNotEmpty() && root.id != "link-dpf" }?.let {
                chain += L("Slabo zgorevanje dela več saj, ki mašijo filter delcev (${it.joinToString(", ")}).", "Poor combustion makes more soot, which clogs the particulate filter (${it.joinToString(", ")})."); explained += it }
            val lamp = root.codes.filter { it in c.engine && it in c.i.storedCodes.map(String::uppercase) }
            if (lamp.isNotEmpty()) chain += L("Krmilnik motorja zapiše ${lamp.joinToString(", ")} in prižge oranžno lučko motorja.", "The engine control unit stores ${lamp.joinToString(", ")} and turns on the amber engine light.")
            val dep = c.other.filter { (c.toyota || it.startsWith("U")) && it in setOf("C1201", "C1203", "U0401") }
            if (dep.isNotEmpty()) {
                chain += L("Krmilnik zavor (${dep.joinToString(", ")}) zato izklopi nadzor stabilnosti in prižge lučke VSC, ESP ali ABS. Zavore niso vzrok.",
                    "The brake unit (${dep.joinToString(", ")}) therefore switches stability control off and turns on the VSC, ESP or ABS lights. The brakes are not the cause.")
                explained += dep
            }
        }
        val rest = c.all.filter { it !in explained }
        val k = out.indexOf(root)
        val ask = if (engineRoot && c.i.otherCodes.isEmpty() && root.missing == null) L("Če gorijo tudi lučke ABS, VSC ali ESP, preberite še druge krmilnike: pri mnogih avtih jih prižge prav napaka motorja.",
            "If the ABS, VSC or ESP lights are on too, read the other control units as well: on many cars the engine fault itself turns them on.") else root.missing
        out[k] = root.copy(primary = true, codes = explained.distinct(), chain = chain, unexplained = rest, missing = ask)
        // lučke zavor so že pojasnjene v verigi – ločen sklep je le še pojasnilo, ne novo opozorilo
        out.indexOfFirst { it.id == "link-chassis" }.takeIf { it >= 0 && "C1201" !in rest && "C1203" !in rest }?.let { out[it] = out[it].copy(severity = Severity.INFO) }
    }

    private class Meta(val certainty: Certainty, val chain: List<L>, val explains: (String) -> Boolean)

    private val BOOSTER = setOf("C1214", "C1252", "C1253", "C1256", "C1391")
    private val LEAN = setOf("P0171", "P0174")
    private val DPF = setOf("P2002", "P2003", "P2463", "P244A", "P244B", "P242F")
    private val TIMING = setOf("P0008", "P0009", "P0016", "P0017", "P0018", "P0019")
    private val CAM_SENSORS = setOf("P0335", "P0336", "P0340", "P0341", "P0342", "P0343", "P0344", "P0345", "P0346", "P0365", "P0366", "P0390", "P0391")
    private val PRESSURE_LOW = setOf("P0087", "P0093", "P0094")
    private val INJECTOR_SUPPLY = setOf("P0200", "P0611", "P062D", "P2146", "P2149")
    /** koda tokokroga → tipalo */
    private val SENSOR_CIRCUITS = mapOf("P0102" to 1, "P0103" to 1, "P0107" to 2, "P0108" to 2, "P0112" to 3, "P0113" to 3, "P0117" to 4, "P0118" to 4,
        "P0122" to 5, "P0123" to 5, "P0192" to 6, "P0193" to 6, "P0237" to 7, "P0238" to 7, "P0405" to 8, "P0406" to 8, "P0452" to 9, "P0453" to 9, "P0522" to 10, "P0523" to 10, "P0532" to 11, "P0533" to 11)
    private val UNITS = mapOf("U0100" to L("krmilnik motorja", "the engine control unit"), "U0101" to L("krmilnik menjalnika", "the gearbox control unit"), "U0121" to L("krmilnik ABS", "the ABS control unit"))
    private val MISFIRES = listOf(CarItem.MIS_1, CarItem.MIS_2, CarItem.MIS_3, CarItem.MIS_4, CarItem.MIS_5, CarItem.MIS_6)
    private val INJECTORS = listOf(CarItem.INJ_1, CarItem.INJ_2, CarItem.INJ_3, CarItem.INJ_4, CarItem.INJ_5, CarItem.INJ_6)
    private val FACTORS = listOf(CarItem.INF_1, CarItem.INF_2, CarItem.INF_3, CarItem.INF_4)
    /** pod tem tlakom v prostem teku je dovod goriva pri skupnem vodu verjetno prešibek (ocena; običajno okrog 200–400 bar) */
    private const val IDLE_RAIL_LOW_BAR = 150.0

    private val META = mapOf(
        "link-voltage" to Meta(Certainty.CONFIRMED, listOf(L("Slabo polnjenje ali izpraznjen akumulator.", "Poor charging or a flat battery."), L("Napetost pade prenizko za krmilnike.", "The voltage drops too low for the control units."),
            L("Vsak zapiše svojo napako in prižge svojo lučko, čeprav njegov del ni okvarjen.", "Each stores its own code and turns on its light although its part is not faulty."))) { it in Links.VOLTAGE_CODES || it.startsWith("U0") },
        "link-thermostat" to Meta(Certainty.CONFIRMED, listOf(L("Termostat se ne zapre.", "The thermostat does not close."), L("Motor se ne ogreje na delovno temperaturo.", "The engine does not reach its working temperature."))) { it == "P0128" },
        "link-lean" to Meta(Certainty.LIKELY, listOf(L("V motor pride preveč zraka ali premalo goriva.", "Too much air or too little fuel enters the engine."), L("Krmilnik dodaja gorivo, dokler ne doseže meje.", "The control unit adds fuel until it reaches its limit."))) { it in LEAN },
        "link-catalyst" to Meta(Certainty.CONFIRMED, listOf(L("Katalizator ne čisti več dovolj.", "The catalyst no longer cleans enough."), L("Sonda za njim kaže skoraj enako kot sonda pred njim.", "The sensor after it reads almost the same as the one before it."))) { it == "P0420" || it == "P0430" },
        "link-boost" to Meta(Certainty.LIKELY, listOf(L("Polnilni zrak uhaja ali pa se tlak napačno krmili.", "Charge air escapes or the boost is controlled wrongly."), L("Turbo ne doseže zahtevanega tlaka, motor ima manj moči.", "The turbo does not reach the requested pressure and the engine has less power."))) { it in Links.BOOST_CODES },
        "link-dpf" to Meta(Certainty.CONFIRMED, listOf(L("V filtru se je nabralo preveč saj.", "Too much soot has collected in the filter."), L("Izpušni plini težje odtekajo, motor ima manj moči.", "Exhaust gas flows out with difficulty and the engine has less power."))) { it in Links.DPF_CODES },
    )

    /** od najbolj temeljnega vzroka k posledicam */
    private val ORDER = listOf("link-oil", "link-brakes", "link-voltage", "link-sensor-supply", "link-network", "link-timing", "link-injector-circuit", "link-injector", "link-fuel-pressure", "link-misfire", "link-misfire-all",
        "link-maf", "link-purge", "link-egr", "link-boost", "link-lean", "link-fan", "link-throttle", "link-hybrid", "link-scr", "link-dpf", "link-catalyst", "link-o2-heaters", "link-glow", "link-thermostat", "link-gearbox", "link-wheel", "link-oil-sensor")
    private val ENGINE_ROOTS = ORDER.toSet() - setOf("link-brakes", "link-voltage", "link-network", "link-hybrid", "link-wheel", "link-gearbox")
    private val BURN = setOf("link-injector", "link-injector-circuit", "link-misfire", "link-misfire-all", "link-timing", "link-fuel-pressure")

    private fun n(x: Double, d: Int = 0) = formatNumber(x, d, grouping = '.', point = ',')
    private fun e(x: Double, d: Int = 0) = formatNumber(x, d, grouping = ',')
}
