package si.whitesmoke.obd.health

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.formatNumber

/**
 * Povezovanje kod napak in živih meritev v sklep, kot ga naredi mehanik (FS-HLT-08, od 2.1.4). Vsako pravilo
 * pove, kaj je ugotovljeno, iz česa in kaj najprej preveriti. Sklepi so ocene: aplikacija ne vidi v motor, zato
 * vedno predlaga preverjanje, ki vzrok potrdi, preden se kaj zamenja.
 */
internal object Links {
    private const val MIN = 60_000.0

    fun analyze(i: HealthInput, fuel: FuelType, running: Boolean, out: MutableList<Insight>) {
        val engine = (i.storedCodes + i.pendingCodes).map { it.uppercase() }.distinct()
        val other = i.otherCodes.map { it.uppercase().substringBefore('-') }.distinct()
        // električno vozilo nima motorja z notranjim izgorevanjem: motorni sklepi bi bili nesmisel, tudi ob čudni kodi
        val combustion = fuel != FuelType.ELECTRIC
        if (combustion) misfire(i, engine, fuel, out)
        chassis(i, engine, other, out)
        voltage(i, engine, other, running, out)
        if (!combustion) return
        thermostat(i, engine, running, out)
        lean(i, engine, fuel, running, out)
        catalyst(i, engine, out)
        boost(i, engine, fuel, out)
        dpf(i, engine, fuel, running, out)
    }

    /** P0301 … P0308: valj z izpadi in neenakomeren prosti tek */
    private fun misfire(i: HealthInput, codes: List<String>, fuel: FuelType, out: MutableList<Insight>) {
        val cyl = codes.mapNotNull { c -> if (c.length == 5 && c.startsWith("P030") && c[4] in '1'..'8') c[4] - '0' else null }.distinct().sorted()
        if (cyl.isEmpty()) return
        val list = cyl.joinToString(", ")
        val shake = idleSpread(i)
        val seen = L(
            "Koda ${cyl.joinToString(", ") { "P030$it" }} (izpadi v valju $list)" + (shake?.let { ", obrati v prostem teku nihajo za ±${n(it)} obr/min" } ?: "") + ".",
            "Code ${cyl.joinToString(", ") { "P030$it" }} (misfire in cylinder $list)" + (shake?.let { ", idle speed swings by ±${e(it)} rpm" } ?: "") + ".",
        )
        out += if (fuel == FuelType.DIESEL) Insight("link-injector", Severity.WARN, InsightKind.NOW,
            L("Najverjetneje šoba valja $list", "Most likely the injector of cylinder $list"), seen,
            L("Pri dizlu s skupnim vodom je to najpogosteje šoba, ki vbrizga preveč ali premalo (izven tolerance). Servis preveri korekcijske " +
                "vrednosti šob in naredi test povratnega goriva (leak-off); slabo šobo zamenja in kodira. Ne odlašajte: nezgorelo gorivo redči olje. " +
                "Pri Toyoti in nekaterih drugih znamkah se ob tem prižgeta še lučki VSC in ABS.",
                "On a common-rail diesel this is most often an injector delivering too much or too little (out of tolerance). A workshop checks " +
                    "the injector correction values and does a leak-off (back-flow) test, then replaces and codes the faulty injector. Do not wait: " +
                    "unburnt fuel dilutes the oil. On Toyota and some other makes the VSC and ABS lights come on as well."),
            listOf(HealthKeys.RPM))
        else Insight("link-misfire", Severity.WARN, InsightKind.NOW,
            L("Izpadi vžiga v valju $list", "Misfire in cylinder $list"), seen,
            L("Preizkus, ki ga naredi mehanik: tuljavo valja $list zamenjajte s sosednjo, izbrišite napake in se peljite. Če se napaka preseli " +
                "v drug valj, je kriva tuljava; če ostane, preverite svečko, šobo in kompresijo tega valja.",
                "The mechanic's test: swap the ignition coil of cylinder $list with a neighbouring one, clear the codes and drive. If the misfire " +
                    "moves to the other cylinder, the coil is faulty; if it stays, check that cylinder's spark plug, injector and compression."),
            listOf(HealthKeys.RPM))
    }

    /** Toyota/Lexus C1201/C1203: VSC in ABS sta izklopljena zaradi napake motorja, ne zavor */
    private fun chassis(i: HealthInput, engine: List<String>, other: List<String>, out: MutableList<Insight>) {
        val c = other.filter { it in setOf("C1201", "C1203") }
        if (c.isEmpty()) return
        val engineKnown = engine.filter { it.startsWith("P") }
        val count = i.value(HealthKeys.MONITOR_STATUS)?.roundToInt() ?: 0
        out += Insight("link-chassis", Severity.WARN, InsightKind.NOW,
            L("Lučke VSC/ABS so posledica napake motorja", "The VSC/ABS lights come from the engine fault"),
            L("Krmilnik zavor in stabilnosti ima ${c.joinToString()} (napaka sistema motorja)" +
                (if (engineKnown.isNotEmpty()) ", krmilnik motorja pa ${engineKnown.joinToString()}." else if (count > 0) ", krmilnik motorja pa sporoča $count napak." else "."),
                "The brake and stability control unit stores ${c.joinToString()} (engine system malfunction)" +
                    (if (engineKnown.isNotEmpty()) " and the engine control unit ${engineKnown.joinToString()}." else if (count > 0) " and the engine control unit reports $count codes." else ".")),
            L("Zavore niso vzrok. Toyota in Lexus ob vsaki napaki motorja izklopita VSC in TRC, zato se lučke prižgejo skupaj. Najprej odpravite " +
                "napako motorja" + (if (engineKnown.isEmpty()) " (Diagnoza → Napake)" else "") + ", nato izbrišite napake – lučke VSC/ABS ugasnejo z njo.",
                "The brakes are not the cause. Toyota and Lexus switch VSC and TRC off whenever the engine reports a fault, so the lights come on " +
                    "together. Repair the engine fault first" + (if (engineKnown.isEmpty()) " (Diagnosis → Faults)" else "") + ", then clear the codes – the VSC/ABS lights go out with it."))
    }

    /** nizka napetost kot skupni vzrok več napak; stara koda nizke napetosti, ko polnjenje deluje */
    private fun voltage(i: HealthInput, engine: List<String>, other: List<String>, running: Boolean, out: MutableList<Insight>) {
        val all = engine + other
        val related = all.filter { it in VOLTAGE_CODES || it.startsWith("U0") }
        if (related.isEmpty()) return
        val key = if (i.value(PidKeys.ADAPTER_VOLTAGE) != null) PidKeys.ADAPTER_VOLTAGE else HealthKeys.ECU_VOLTAGE
        val v = HealthAnalyzer.avg(i.history(key, MIN)) ?: i.value(key) ?: return
        val low = if (running) v < 13.2 else v < 12.2
        if (low) out += Insight("link-voltage", if (running && v < 12.8) Severity.DANGER else Severity.WARN, InsightKind.NOW,
            L("Nizka napetost je skupni vzrok napak", "Low voltage is the common cause of these codes"),
            L("Napetost je ${n(v, 1)} V" + (if (running) " pri delujočem motorju" else "") + ", v krmilnikih pa so kode ${related.joinToString()}.",
                "The voltage is ${e(v, 1)} V" + (if (running) " with the engine running" else "") + " and the control units store ${related.joinToString()}."),
            L("Krmilniki ob prenizki napetosti zapišejo napake, ki same niso okvara (ABS, ESP, komunikacija). Najprej popravite polnjenje: " +
                "jermen, alternator, priključki in masa akumulatorja. Šele nato izbrišite napake – večina ne bo več prišla.",
                "With too low a voltage the control units store codes that are not faults themselves (ABS, ESP, communication). Fix the " +
                    "charging first: belt, alternator, battery terminals and ground. Only then clear the codes – most will not return."),
            listOf(key))
        // nad 13,5 V vozilo polni (alternator ali pri električnem vozilu pretvornik DC/DC), ne glede na obrate
        else if (v >= 13.5 && related.any { it in setOf("C1241", "P0562") }) out += Insight("link-old-voltage", Severity.INFO, InsightKind.NOW,
            L("Koda nizke napetosti je stara", "The low-voltage code is from earlier"),
            L("Shranjena je ${related.filter { it in setOf("C1241", "P0562") }.joinToString()}, polnjenje pa zdaj deluje (${n(v, 1)} V).",
                "${related.filter { it in setOf("C1241", "P0562") }.joinToString()} is stored, but charging works now (${e(v, 1)} V)."),
            L("Najverjetneje je nastala ob praznem akumulatorju, zagonu s kabli ali menjavi akumulatorja. Napako lahko izbrišete; če se vrne, " +
                "dajte preizkusiti akumulator.",
                "It most likely came from a flat battery, a jump start or a battery change. You can clear it; if it returns, have the battery tested."),
            listOf(key))
    }

    /** P0128 in živa temperatura: potrditev ali ovržba termostata */
    private fun thermostat(i: HealthInput, engine: List<String>, running: Boolean, out: MutableList<Insight>) {
        if ("P0128" !in engine || !running) return
        val c = i.value(HealthKeys.COOLANT) ?: return
        val speed = HealthAnalyzer.avg(i.history(HealthKeys.SPEED, 3 * MIN)) ?: return
        val minutes = i.runningMin ?: 0.0
        if (c < 72 && speed > 20 && minutes >= 5) out += Insight("link-thermostat", Severity.WARN, InsightKind.NOW,
            L("Termostat ostaja odprt – potrjeno", "Thermostat stuck open – confirmed"),
            L("Koda P0128 in meritev se ujemata: po ${minutes.roundToInt()} min vožnje ima hladilna tekočina le ${n(c)} °C.",
                "Code P0128 and the live data agree: after ${minutes.roundToInt()} min of driving the coolant is only ${e(c)} °C."),
            L("Zamenjava termostata je razmeroma poceni. Hladen motor porabi več goriva, slabše greje kabino in se hitreje obrablja.",
                "Replacing the thermostat is fairly cheap. A cold engine uses more fuel, heats the cabin poorly and wears faster."),
            listOf(HealthKeys.COOLANT, HealthKeys.SPEED))
        else if (c >= 85) out += Insight("link-thermostat-ok", Severity.INFO, InsightKind.NOW,
            L("Motor se zdaj ogreje normalno", "The engine now warms up normally"),
            L("Shranjena je P0128, a hladilna tekočina ima ${n(c)} °C.", "P0128 is stored, but the coolant is ${e(c)} °C."),
            L("Termostat morda obstaja le občasno ali je kodo povzročila zelo hladna vožnja. Lahko je tudi tipalo temperature. Opazujte nekaj voženj.",
                "The thermostat may stick only sometimes, or very cold weather caused the code. It can also be the temperature sensor. Watch a few drives."),
            listOf(HealthKeys.COOLANT))
    }

    /** revna mešanica: v prostem teku ali povsod – puščanje zraka ali dovod goriva/MAF */
    private fun lean(i: HealthInput, engine: List<String>, fuel: FuelType, running: Boolean, out: MutableList<Insight>) {
        if (fuel == FuelType.DIESEL || !running) return
        val code = engine.any { it == "P0171" || it == "P0174" }
        val rpm = i.history(HealthKeys.RPM, 5 * MIN)
        val trims = sum(i.history(HealthKeys.STFT1, 5 * MIN), i.history(HealthKeys.LTFT1, 5 * MIN))
        if (rpm.isEmpty() || trims.isEmpty()) return
        fun near(t: Double) = rpm.minByOrNull { abs(it.timeMs - t) }?.takeIf { abs(it.timeMs - t) < 3_000 }?.value
        val idle = trims.filter { s -> near(s.timeMs)?.let { it < 1_100 } == true }.map { it.value }
        val load = trims.filter { s -> near(s.timeMs)?.let { it > 1_800 } == true }.map { it.value }
        val idleAvg = idle.takeIf { it.size >= 3 }?.average()
        val loadAvg = load.takeIf { it.size >= 3 }?.average()
        if (idleAvg == null || (!code && idleAvg < 12)) return
        val keys = listOf(HealthKeys.STFT1, HealthKeys.LTFT1, HealthKeys.RPM)
        when {
            loadAvg == null -> if (code || idleAvg >= 12) out += Insight("link-lean", Severity.INFO, InsightKind.NOW,
                L("Revna mešanica – potrebna še vožnja", "Lean mixture – a drive is needed"),
                L("V prostem teku krmilnik dodaja ${n(idleAvg)} % goriva" + (if (code) " (koda P0171)" else "") + ".",
                    "At idle the ECU adds ${e(idleAvg)} % fuel" + (if (code) " (code P0171)" else "") + "."),
                L("Za ločitev vzroka se peljite z obrati nad 1.800 obr/min: aplikacija bo primerjala korekcijo v prostem teku in pod obremenitvijo.",
                    "To find the cause, drive above 1,800 rpm: the app will compare the correction at idle and under load."), keys)
            idleAvg >= 12 && loadAvg < idleAvg - 7 -> out += Insight("link-lean", Severity.WARN, InsightKind.NOW,
                L("Najverjetneje puščanje zraka", "Most likely an air (vacuum) leak"),
                L("Krmilnik dodaja ${n(idleAvg)} % goriva v prostem teku, pod obremenitvijo pa le ${n(loadAvg)} %" + (if (code) " (koda P0171)" else "") + ".",
                    "The ECU adds ${e(idleAvg)} % fuel at idle but only ${e(loadAvg)} % under load" + (if (code) " (code P0171)" else "") + "."),
                L("Revno le v prostem teku pomeni zrak, ki ga merilnik ne zazna: počena cev za podtlak, tesnilo sesalnega kolektorja, ventil PCV. " +
                    "Poslušajte sikanje pri prostem teku; servis najde puščanje s testom dima.",
                    "Lean only at idle means air the meter does not see: a cracked vacuum hose, intake gasket or PCV valve. Listen for hissing at idle; " +
                        "a workshop finds the leak with a smoke test."), keys)
            idleAvg >= 12 && loadAvg >= 10 -> out += Insight("link-lean", Severity.WARN, InsightKind.NOW,
                L("Revno povsod – gorivo ali merilnik zraka", "Lean everywhere – fuel supply or air meter"),
                L("Krmilnik dodaja ${n(idleAvg)} % goriva v prostem teku in ${n(loadAvg)} % pod obremenitvijo.",
                    "The ECU adds ${e(idleAvg)} % fuel at idle and ${e(loadAvg)} % under load."),
                L("Ko je mešanica revna tudi pod obremenitvijo, je verjetnejši premajhen dovod goriva (črpalka, filter, tlak) ali umazan merilnik zraka (MAF) kot puščanje.",
                    "When it is lean under load too, low fuel delivery (pump, filter, pressure) or a dirty MAF sensor is more likely than a leak."), keys)
        }
    }

    /** P0420 in signal lambda sonde za katalizatorjem */
    private fun catalyst(i: HealthInput, engine: List<String>, out: MutableList<Insight>) {
        if (engine.none { it == "P0420" || it == "P0430" }) return
        val down = HealthAnalyzer.sd(i.history(HealthKeys.O2_B1S2, MIN).map { it.value }) ?: return
        if (i.history(HealthKeys.O2_B1S2, MIN).size < 8) return
        out += if (down > 0.2) Insight("link-catalyst", Severity.WARN, InsightKind.NOW,
            L("Katalizator ne dela več – potrjeno", "The catalyst no longer works – confirmed"),
            L("Koda P0420 in meritev se ujemata: sonda za katalizatorjem niha za ±${n(down, 2)} V, skoraj kot sonda pred njim.",
                "Code P0420 and the live data agree: the sensor after the catalyst swings by ±${e(down, 2)} V, almost like the one before it."),
            L("Pred menjavo katalizatorja (draga) izključite netesnost izpuha pred sondo in pretekle izpade vžiga, ki bi ga lahko spet uničili.",
                "Before replacing the catalyst (expensive) rule out exhaust leaks before the sensor and past misfires that could destroy it again."),
            listOf(HealthKeys.O2_B1S1, HealthKeys.O2_B1S2))
        else Insight("link-catalyst", Severity.INFO, InsightKind.NOW,
            L("P0420, a sonda za katalizatorjem je mirna", "P0420, but the sensor after the catalyst is steady"),
            L("Sonda za katalizatorjem zdaj niha le ±${n(down, 2)} V, kar je značilno za delujoč katalizator.",
                "The sensor after the catalyst now swings only ±${e(down, 2)} V, typical of a working catalyst."),
            L("Katalizator morda ni kriv: preverite sondo za katalizatorjem in netesnost izpuha, nato izbrišite napako in opazujte.",
                "The catalyst may not be at fault: check the downstream sensor and exhaust leaks, then clear the code and watch."),
            listOf(HealthKeys.O2_B1S2))
    }

    /** P0299 in tlak pri polni obremenitvi */
    private fun boost(i: HealthInput, engine: List<String>, fuel: FuelType, out: MutableList<Insight>) {
        if ("P0299" !in engine) return
        val map = i.history(HealthKeys.MAP, 5 * MIN)
        val load = i.history(HealthKeys.LOAD, 5 * MIN)
        val baro = i.value(HealthKeys.BARO) ?: 101.0
        val full = map.filter { m -> load.minByOrNull { abs(it.timeMs - m.timeMs) }?.let { abs(it.timeMs - m.timeMs) < 3_000 && it.value > 80 } == true }
        val best = full.maxOfOrNull { (it.value - baro) / 100 }
        out += if (best == null) Insight("link-boost", Severity.INFO, InsightKind.NOW,
            L("Premajhen polnilni tlak (P0299) – potrebna meritev", "Underboost (P0299) – a measurement is needed"),
            L("Shranjena je P0299, meritve pri polni obremenitvi pa še ni.", "P0299 is stored, but there is no full-load reading yet."),
            L("Na varnem mestu v 3. prestavi pospešite s polnim plinom od 1.500 do 3.500 obr/min; aplikacija bo izmerila nadtlak.",
                "In a safe place, accelerate in 3rd gear at full throttle from 1,500 to 3,500 rpm; the app will measure the boost."),
            listOf(HealthKeys.MAP, HealthKeys.LOAD))
        else Insight("link-boost", Severity.WARN, InsightKind.NOW,
            L("Turbo ne doseže tlaka – najprej preverite cevi", "The turbo does not reach pressure – check the hoses first"),
            L("Koda P0299 in meritev se ujemata: pri polni obremenitvi je nadtlak največ ${n(best, 2)} bar" +
                (if (fuel == FuelType.DIESEL) " (dizli običajno 1,0–1,8 bar)." else " (turbo bencinarji običajno 0,6–1,5 bar)."),
                "Code P0299 and the live data agree: at full load the boost is at most ${e(best, 2)} bar" +
                    (if (fuel == FuelType.DIESEL) " (diesels usually 1.0–1.8 bar)." else " (turbo petrol engines usually 0.6–1.5 bar).")),
            L("Najpogostejši in najcenejši vzrok je počena ali sneta cev polnilnega zraka ali hladilnika (intercooler) – poslušajte piskanje " +
                "ali sikanje pod obremenitvijo. Nato ventil za regulacijo tlaka, lopatice turbine (VGT) in šele nazadnje turbina.",
                "The most common and cheapest cause is a split or loose boost or intercooler hose – listen for whistling or hissing under load. " +
                    "Then the boost control valve, the turbine vanes (VGT) and only last the turbo itself."),
            listOf(HealthKeys.MAP, HealthKeys.LOAD))
    }

    /** zamašen filter delcev: diferenčni tlak v ogretem prostem teku */
    private fun dpf(i: HealthInput, engine: List<String>, fuel: FuelType, running: Boolean, out: MutableList<Insight>) {
        if (fuel != FuelType.DIESEL) return
        val code = engine.any { it in DPF_CODES }
        val dp = PidKeys.sub(0x7A, 0)
        // vzorci v prostem teku (vozilo stoji, nizki obrati) zadnje 3 minute – tam je pretok majhen in tlak
        // zamašenega filtra izstopa; dovolj sta dva vzorca (adapter bere počasi, semafor je kratek)
        val speed = i.history(HealthKeys.SPEED, 3 * MIN)
        val rpm = i.history(HealthKeys.RPM, 3 * MIN)
        fun near(l: List<Sample>, t: Double) = l.minByOrNull { abs(it.timeMs - t) }?.takeIf { abs(it.timeMs - t) < 2_500 }?.value
        val idleSamples = if (!running) emptyList() else i.history(dp, 3 * MIN).filter { s ->
            (near(speed, s.timeMs) ?: 99.0) < 1 && (near(rpm, s.timeMs) ?: 9_999.0) < 1_100
        }
        val idleDp = idleSamples.takeIf { it.size >= 2 }?.let { HealthAnalyzer.avg(it) }
        if (idleDp != null && idleDp > 6) out += Insight("link-dpf", if (idleDp > 15) Severity.DANGER else Severity.WARN, InsightKind.NOW,
            L("Filter delcev je zamašen", "The particulate filter is clogged"),
            L("V prostem teku je diferenčni tlak filtra ${n(idleDp, 1)} kPa (prazen filter pod ~2 kPa)" + (if (code) ", shranjena je tudi koda filtra." else "."),
                "At idle the filter's differential pressure is ${e(idleDp, 1)} kPa (an empty filter is below about 2 kPa)" + (if (code) "; a filter code is stored too." else ".")),
            L("Kjer je dovoljeno in varno, vozite 20–30 minut po avtocesti nad ~2.500 obr/min, da se filter očisti. Če tlak ostane visok, je potrebna " +
                "prisilna regeneracija na servisu. Preverite tudi cevki tipala tlaka – počena cevka kaže napačno vrednost.",
                "Where legal and safe, drive 20–30 minutes on a motorway above about 2,500 rpm so the filter can clean itself. If the pressure stays " +
                    "high, a workshop forced regeneration is needed. Also check the pressure sensor hoses – a split hose gives false readings."),
            listOf(dp, HealthKeys.SPEED))
        else if (code && i.value(dp) == null) out += Insight("link-dpf", Severity.INFO, InsightKind.NOW,
            L("Koda filtra delcev", "Particulate filter code"),
            L("Shranjena je koda filtra delcev, vozilo pa diferenčnega tlaka ne pošilja.", "A particulate filter code is stored, but the car does not send the differential pressure."),
            L("Vzrok potrdi servis z diagnostiko proizvajalca (zapolnjenost s sajami).", "A workshop confirms the cause with the maker's tool (soot load)."))
    }

    /** nihanje obratov v ogretem prostem teku (±obr/min) ali null */
    fun idleSpread(i: HealthInput): Double? {
        val sp = i.history(HealthKeys.SPEED, 30_000.0)
        if (sp.isEmpty() || sp.any { it.value >= 1 }) return null
        val r = i.history(HealthKeys.RPM, 30_000.0).map { it.value }.filter { it in 400.0..1_600.0 }
        if (r.size < 8) return null
        val m = r.average()
        return sqrt(r.sumOf { (it - m) * (it - m) } / r.size).takeIf { it > 60 }
    }

    /** vsota dveh zgodovin po času (kratkoročna + dolgoročna korekcija) */
    private fun sum(a: List<Sample>, b: List<Sample>): List<Sample> =
        a.mapNotNull { s -> b.minByOrNull { abs(it.timeMs - s.timeMs) }?.takeIf { abs(it.timeMs - s.timeMs) < 3_000 }?.let { Sample(s.timeMs, s.value + it.value) } }

    private val VOLTAGE_CODES = setOf("P0560", "P0562", "P0563", "C1241", "C1242")
    private val DPF_CODES = setOf("P2002", "P2003", "P2463", "P244A", "P244B", "P2452", "P2453", "P2454", "P2455", "P242F")

    private fun n(x: Double, d: Int = 0) = formatNumber(x, d, grouping = '.', point = ',')
    private fun e(x: Double, d: Int = 0) = formatNumber(x, d, grouping = ',')
}
