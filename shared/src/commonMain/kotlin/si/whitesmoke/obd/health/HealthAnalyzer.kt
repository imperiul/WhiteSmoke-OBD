package si.whitesmoke.obd.health

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.monitor.MonitorTest
import si.whitesmoke.obd.obd.monitor.MonitorTests
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.formatNumber

/** Vse, kar analiza potrebuje (FS-HLT-02). Funkcije namesto Androida → preizkus brez naprave. */
class HealthInput(
    /** zadnja vrednost senzorja ali null */
    val value: (Int) -> Double?,
    /** zgodovina senzorja v zadnjih [windowMs] milisekundah */
    val history: (key: Int, windowMs: Double) -> List<Sample>,
    val spec: VehicleSpec? = null,
    /** minute od zagona motorja v tej vožnji; null, če motor ne teče */
    val runningMin: Double? = null,
    val storedCodes: List<String> = emptyList(),
    val pendingCodes: List<String> = emptyList(),
    /** napake drugih krmilnikov (ABS/VSC, instrumenti …), npr. C1201 */
    val otherCodes: List<String> = emptyList(),
    /** gorivo, kot ga je vozilo sporočilo ob povezavi (PID 0x51 ali vrsta motorja iz PID 0x01) */
    val reportedFuel: FuelType = FuelType.UNKNOWN,
    val monitor: List<MonitorTest> = emptyList(),
    /** povzetki preteklih voženj, najstarejši prvi */
    val drives: List<DriveSummary> = emptyList(),
    /** znamka: nekatere kode imajo pomen le pri njej */
    val make: String? = null,
    /** podatki krmilnikov (izpadi po valjih, popravki šob) */
    val car: Map<si.whitesmoke.obd.obd.car.CarItem, Double> = emptyMap(),
    /** razmere ob nastanku napake */
    val freeze: si.whitesmoke.obd.obd.FreezeFrame? = null,
)

/**
 * Celostna ocena stanja vozila (FS-HLT-02 … -05, odločitev lastnika 7. 12. 2026): pravila povezujejo več senzorjev
 * hkrati (npr. napetost + obrati, korekcija goriva + temperatura + prosti tek), napovedi uporabijo trend (linearna
 * regresija) v trenutni vožnji ali skozi pretekle vožnje. Meje se prilagodijo vozilu ([VehicleSpec]).
 * Vse je informativno – ni diagnoza.
 */
object HealthAnalyzer {

    /** najprej nevarno, nato korenski vzrok, opozorila in informacije */
    val ORDER: Comparator<Insight> = compareByDescending<Insight> { it.severity }.thenByDescending { it.primary }.thenBy { it.kind }

    private const val MIN = 60_000.0

    fun analyze(i: HealthInput): List<Insight> {
        val out = mutableListOf<Insight>()
        val fuel = effectiveFuel(i)
        val rpm = i.value(HealthKeys.RPM)
        val running = rpm != null && rpm > 400

        coolant(i, running, out)
        thermostat(i, fuel, out)
        charging(i, running, out)
        if (fuel != FuelType.DIESEL) fuelTrims(i, running, out)
        idle(i, running, fuel, out)
        intakeAir(i, out)
        boost(i, fuel, out)
        catalyst(i, out)
        oil(i, out)
        overRev(i, fuel, out)
        codes(i, out)
        Links.analyze(i, fuel, running, out)
        Causes.analyze(i, fuel, running, out)
        monitor(i, out)
        trends(i, out)

        if (out.none { it.severity >= Severity.WARN }) {
            val seen = HealthKeys.BACKGROUND.count { it != HealthKeys.MONITOR_STATUS && it != HealthKeys.DPF_REGEN && i.value(it) != null }
            if (seen > 0) out += Insight(
                "ok", Severity.OK, InsightKind.NOW,
                L("Vse spremljane vrednosti so v redu", "All monitored values look fine"),
                L("Aplikacija sproti preverja ${skl(seen, "senzor", "senzorja", "senzorje", "senzorjev")} in njihovo medsebojno skladnost.",
                    "The app continuously checks $seen sensor${if (seen == 1) "" else "s"} and how they agree with each other."),
            )
        }
        return out.sortedWith(ORDER)
    }

    // ------------------------------------------------------------------------------------------- pravila zdaj

    private fun coolant(i: HealthInput, running: Boolean, out: MutableList<Insight>) {
        val c = i.value(HealthKeys.COOLANT) ?: return
        val k = listOf(HealthKeys.COOLANT)
        when {
            c >= 112 -> out += Insight("coolant", Severity.DANGER, InsightKind.NOW,
                L("Motor je pregret", "The engine is overheating"),
                L("Temperatura hladilne tekočine je ${n(c)} °C.", "Coolant temperature is ${e(c)} °C."),
                L("Ustavite na varnem in ugasnite motor. Nivo hladilne tekočine preverite šele, ko se motor ohladi – vroča tekočina je pod tlakom.",
                    "Stop safely and switch the engine off. Check the coolant only once the engine has cooled down – it is under pressure."), k)
            c >= 106 -> out += Insight("coolant", Severity.WARN, InsightKind.NOW,
                L("Temperatura motorja je povišana", "Engine temperature is elevated"),
                L("Hladilna tekočina ima ${n(c)} °C (običajno 85–105 °C).", "Coolant is at ${e(c)} °C (normally 85–105 °C)."),
                L("Vozite mirneje in spremljajte temperaturo. Preverite nivo hladilne tekočine in delovanje ventilatorja.",
                    "Drive gently and watch the temperature. Check the coolant level and the radiator fan."), k)
        }
        if (!running || c < 90 || c >= 112) return
        val recent = i.history(HealthKeys.COOLANT, 3 * MIN)
        // običajno ogrevanje po zagonu ni pregrevanje: napoved velja šele, ko je bil motor ves čas okna že ogret
        if (recent.isEmpty() || recent.minOf { it.value } < 88) return
        val slope = slopePerMin(recent) ?: return
        if (slope > 0.8) {
            val mins = ((112 - c) / slope).roundToInt()
            if (mins in 1..20) out += Insight("coolant-forecast", Severity.WARN, InsightKind.FORECAST,
                L("Motor se vse bolj segreva", "The engine keeps heating up"),
                L("Temperatura raste za ${n(slope, 1)} °C na minuto. Ob takšnem naraščanju bo dosegla 112 °C v približno $mins min.",
                    "Temperature is rising by ${e(slope, 1)} °C per minute. At this rate it will reach 112 °C in about $mins min."),
                L("Zmanjšajte obremenitev (nižji obrati, brez vleke). Če naraščanje ne preneha, ustavite in preverite hlajenje.",
                    "Reduce the load (lower revs, no towing). If it keeps rising, stop and check the cooling system."), k)
        }
    }

    private fun thermostat(i: HealthInput, fuel: FuelType, out: MutableList<Insight>) {
        val run = i.runningMin ?: return
        val c = i.value(HealthKeys.COOLANT) ?: return
        val (limitC, limitMin) = if (fuel == FuelType.DIESEL) 65.0 to 18.0 else 70.0 to 12.0
        val speed = avg(i.history(HealthKeys.SPEED, 5 * MIN)) ?: return
        if (run >= limitMin && c < limitC && speed > 30) out += Insight("thermostat", Severity.WARN, InsightKind.NOW,
            L("Motor se ne ogreje", "The engine does not warm up"),
            L("Po ${run.roundToInt()} min vožnje ima hladilna tekočina šele ${n(c)} °C.",
                "After ${run.roundToInt()} min of driving the coolant is only ${e(c)} °C."),
            L("Pogost vzrok je termostat, ki ostane odprt. Hladen motor porabi več goriva in se hitreje obrablja – pregled pri serviserju.",
                "A common cause is a thermostat stuck open. A cold engine uses more fuel and wears faster – have it checked."),
            listOf(HealthKeys.COOLANT, HealthKeys.SPEED))
    }

    private fun charging(i: HealthInput, running: Boolean, out: MutableList<Insight>) {
        val key = if (i.value(PidKeys.ADAPTER_VOLTAGE) != null) PidKeys.ADAPTER_VOLTAGE else HealthKeys.ECU_VOLTAGE
        val v = i.value(key) ?: return
        val k = listOf(key, HealthKeys.RPM)
        if (running) {
            if ((i.runningMin ?: 0.0) < 1) return
            val a = avg(i.history(key, MIN)) ?: v
            when {
                a < 12.8 -> out += Insight("charging", Severity.DANGER, InsightKind.NOW,
                    L("Alternator ne polni akumulatorja", "The alternator is not charging"),
                    L("Med delovanjem motorja je napetost le ${n(a, 1)} V (običajno 13,5–14,8 V).",
                        "With the engine running the voltage is only ${e(a, 1)} V (normally 13.5–14.8 V)."),
                    L("Vozilo deluje iz akumulatorja in lahko kmalu obstane. Preverite jermen in alternator čim prej.",
                        "The car is running on the battery and may stall soon. Have the belt and alternator checked as soon as possible."), k)
                a < 13.2 -> out += Insight("charging", Severity.WARN, InsightKind.NOW,
                    L("Polnjenje akumulatorja je šibko", "Battery charging is weak"),
                    L("Napetost med delovanjem je ${n(a, 1)} V (običajno 13,5–14,8 V).",
                        "Running voltage is ${e(a, 1)} V (normally 13.5–14.8 V)."),
                    L("Lahko gre za obrabljen jermen, alternator ali slabe priključke. Pri novejših vozilih s pametnim polnjenjem je kratkotrajno nižja napetost lahko normalna.",
                        "Possible causes: worn belt, alternator or poor connections. On newer cars with smart charging a short dip can be normal."), k)
                a > 15.2 -> out += Insight("charging", Severity.WARN, InsightKind.NOW,
                    L("Napetost polnjenja je previsoka", "Charging voltage is too high"),
                    L("Med delovanjem je napetost ${n(a, 1)} V (največ ~14,8 V).", "Running voltage is ${e(a, 1)} V (max about 14.8 V)."),
                    L("Previsoka napetost lahko poškoduje akumulator in elektroniko – preverite regulator alternatorja.",
                        "Overcharging can damage the battery and electronics – have the voltage regulator checked."), k)
            }
        } else {
            // motor zares stoji vsaj 30 s (ne zaganjanje, ko napetost za trenutek pade)
            val r = i.history(HealthKeys.RPM, 30_000.0)
            if (r.isNotEmpty() && r.any { it.value > 100 }) return
            val hist = i.history(key, 30_000.0)
            if (hist.size < 3) return
            val v = avg(hist) ?: return
            when {
                v < 11.8 -> out += Insight("battery", Severity.DANGER, InsightKind.NOW,
                    L("Akumulator je skoraj prazen", "The battery is nearly flat"),
                    L("Napetost pri ugasnjenem motorju je ${n(v, 1)} V (poln akumulator ima ~12,6 V).",
                        "Voltage with the engine off is ${e(v, 1)} V (a full battery has about 12.6 V)."),
                    L("Motor morda ne bo vžgal. Akumulator napolnite ali ga dajte preizkusiti; adapterja ne puščajte priklopljenega.",
                        "The engine may not start. Charge or test the battery; do not leave the adapter plugged in."), k)
                v < 12.2 -> out += Insight("battery", Severity.WARN, InsightKind.NOW,
                    L("Akumulator je šibak", "The battery is weak"),
                    L("Napetost pri ugasnjenem motorju je ${n(v, 1)} V (poln akumulator ima ~12,6 V).",
                        "Voltage with the engine off is ${e(v, 1)} V (a full battery has about 12.6 V)."),
                    L("Akumulator je napolnjen manj kot do polovice. Daljša vožnja ali polnilnik pomagata; če se ponavlja, ga dajte preizkusiti.",
                        "The battery is less than half charged. A longer drive or a charger helps; if it repeats, have it tested."), k)
            }
        }
    }

    private fun fuelTrims(i: HealthInput, running: Boolean, out: MutableList<Insight>) {
        if (!running || (i.value(HealthKeys.COOLANT) ?: 0.0) < 70) return
        val totals = mutableMapOf<Int, Double>()
        for ((bank, st, lt) in listOf(Triple(1, HealthKeys.STFT1, HealthKeys.LTFT1), Triple(2, HealthKeys.STFT2, HealthKeys.LTFT2))) {
            val s = avg(i.history(st, 2 * MIN)) ?: continue
            val l = avg(i.history(lt, 2 * MIN)) ?: i.value(lt) ?: continue
            val t = s + l
            totals[bank] = t
            val sev = when { abs(t) > 25 -> Severity.DANGER; abs(t) > 15 -> Severity.WARN; else -> continue }
            out += if (t > 0) Insight("trim-lean-$bank", sev, InsightKind.NOW,
                L("Mešanica je revna (banka $bank)", "The mixture runs lean (bank $bank)"),
                L("Krmilnik dodaja ${n(t)} % goriva (kratkoročno ${n(s)} % + dolgoročno ${n(l)} %), da ohrani pravo mešanico. Normalno je do ±10 %.",
                    "The ECU adds ${e(t)} % fuel (short ${e(s)} % + long ${e(l)} %) to keep the mixture right. Normal is within ±10 %."),
                L("Pogosti vzroki: puščanje zraka (cevi, tesnila sesalnega kolektorja), umazan merilnik zraka (MAF), šibka črpalka ali zamašen filter goriva.",
                    "Common causes: air leaks (hoses, intake gaskets), a dirty MAF sensor, a weak fuel pump or clogged fuel filter."),
                listOf(st, lt))
            else Insight("trim-rich-$bank", sev, InsightKind.NOW,
                L("Mešanica je bogata (banka $bank)", "The mixture runs rich (bank $bank)"),
                L("Krmilnik odvzema ${n(-t)} % goriva (kratkoročno ${n(s)} % + dolgoročno ${n(l)} %). Normalno je do ±10 %.",
                    "The ECU removes ${e(-t)} % fuel (short ${e(s)} % + long ${e(l)} %). Normal is within ±10 %."),
                L("Pogosti vzroki: puščajoč vbrizgalni ventil, previsok tlak goriva, okvarjena lambda sonda ali zamašen zračni filter.",
                    "Common causes: a leaking injector, high fuel pressure, a faulty O₂ sensor or a clogged air filter."),
                listOf(st, lt))
        }
        val t1 = totals[1]
        val t2 = totals[2]
        if (t1 != null && t2 != null && abs(t1 - t2) > 10) out += Insight("trim-banks", Severity.INFO, InsightKind.NOW,
            L("Banki valjev se razlikujeta", "The cylinder banks differ"),
            L("Korekcija goriva banke 1 je ${n(t1)} %, banke 2 pa ${n(t2)} %.", "Fuel trim is ${e(t1)} % on bank 1 and ${e(t2)} % on bank 2."),
            L("Razlika kaže na težavo samo na eni strani motorja (puščanje zraka, vbrizgalni ventil ali lambda sonda te banke).",
                "The difference points to a problem on one side only (air leak, injector or O₂ sensor of that bank)."),
            listOf(HealthKeys.LTFT1, HealthKeys.LTFT2))
    }

    private fun isIdle(i: HealthInput): Boolean {
        val sp = i.history(HealthKeys.SPEED, 30_000.0)
        return sp.isNotEmpty() && sp.all { it.value < 1 }
    }

    private fun idle(i: HealthInput, running: Boolean, fuel: FuelType, out: MutableList<Insight>) {
        if (!running || (i.value(HealthKeys.COOLANT) ?: 0.0) < 75 || !isIdle(i)) return
        val r = i.history(HealthKeys.RPM, 30_000.0).map { it.value }.filter { it in 400.0..1_600.0 }
        if (r.size < 8) return
        val mean = r.average()
        val sd = sqrt(r.sumOf { (it - mean) * (it - mean) } / r.size)
        if (sd > 80) out += Insight("idle-rough", Severity.WARN, InsightKind.NOW,
            L("Neenakomeren prosti tek", "Rough idle"),
            L("Obrati v prostem teku nihajo za ±${n(sd)} obr/min okoli ${n(mean)} obr/min.",
                "Idle speed varies by ±${e(sd)} rpm around ${e(mean)} rpm."),
            if (fuel == FuelType.DIESEL) L("Pri dizlu najpogosteje šoba izven tolerance (motor rahlo cuka), lahko tudi zrak v gorivu ali ventil EGR. Servis preveri korekcijske vrednosti šob in naredi test povratnega goriva.",
                "On a diesel most often an injector out of tolerance (the engine shudders slightly), or air in the fuel or the EGR valve. A workshop checks the injector correction values and does a leak-off test.")
            else L("Možni vzroki: izpadi vžiga (svečke, tuljave), puščanje zraka, umazana loputa za plin ali ventil EGR. Preberite samopreverjanja (izpadi vžiga po valjih).",
                "Possible causes: misfires (plugs, coils), air leaks, a dirty throttle body or EGR valve. Read the self-tests (misfires per cylinder)."),
            listOf(HealthKeys.RPM))
        val expected = i.spec?.idleRpm ?: 800.0
        if (mean > expected + 350) out += Insight("idle-high", Severity.INFO, InsightKind.NOW,
            L("Prosti tek je visok", "Idle speed is high"),
            L("Ogret motor v prostem teku ima ${n(mean)} obr/min (pričakovano ~${n(expected)}).",
                "The warm engine idles at ${e(mean)} rpm (expected about ${e(expected)})."),
            L("Lahko je normalno (vklopljena klima, gretje stekla), sicer pa kaže na puščanje zraka ali umazan ventil za prosti tek.",
                "It can be normal (A/C, heated screen); otherwise it suggests an air leak or a dirty idle valve."),
            listOf(HealthKeys.RPM))

        val disp = i.spec?.displacementL ?: return
        if (fuel == FuelType.DIESEL) return
        val maf = avg(i.history(HealthKeys.MAF, 30_000.0)) ?: return
        val perL = maf / disp
        if (perL < 1.0 || perL > 5.0) out += Insight("maf", Severity.WARN, InsightKind.NOW,
            L("Merilnik zraka (MAF) kaže nenavadno", "The air-flow sensor (MAF) reads oddly"),
            L("V prostem teku meri ${n(maf, 1)} g/s, kar je za ${n(disp, 1)} l motor ${if (perL < 1) "premalo" else "preveč"} (pričakovano ~${n(disp * 1.5, 1)}–${n(disp * 4, 1)} g/s).",
                "At idle it reads ${e(maf, 1)} g/s, ${if (perL < 1) "too low" else "too high"} for a ${e(disp, 1)} L engine (expected about ${e(disp * 1.5, 1)}–${e(disp * 4, 1)} g/s)."),
            L("Umazan ali okvarjen merilnik zraka povzroča slabšo vožnjo in večjo porabo. Pogosto pomaga čiščenje s posebnim čistilom.",
                "A dirty or faulty MAF causes poor running and higher consumption. Cleaning with a dedicated cleaner often helps."),
            listOf(HealthKeys.MAF, HealthKeys.RPM))
    }

    private fun intakeAir(i: HealthInput, out: MutableList<Insight>) {
        val iat = i.value(HealthKeys.IAT) ?: return
        val amb = i.value(HealthKeys.AMBIENT)
        val speed = avg(i.history(HealthKeys.SPEED, 2 * MIN)) ?: return
        if (speed < 50) return
        if (iat > 75 || (amb != null && iat - amb > 35)) out += Insight("iat", Severity.WARN, InsightKind.NOW,
            L("Zrak v motorju je prevroč", "Intake air is too hot"),
            L("Sesalni zrak ima ${n(iat)} °C" + (amb?.let { " (zunaj ${n(it)} °C)" } ?: "") + " med vožnjo.",
                "Intake air is ${e(iat)} °C" + (amb?.let { " (outside ${e(it)} °C)" } ?: "") + " while driving."),
            L("Vroč zrak zmanjša moč. Pri turbo motorjih preverite hladilnik polnilnega zraka (intercooler) in cevi; lahko je tudi napaka tipala.",
                "Hot air reduces power. On turbo engines check the intercooler and hoses; it may also be a sensor fault."),
            listOfNotNull(HealthKeys.IAT, amb?.let { HealthKeys.AMBIENT }))
    }

    private fun boost(i: HealthInput, fuel: FuelType, out: MutableList<Insight>) {
        val turbo = i.spec?.turbo ?: (fuel == FuelType.DIESEL)
        if (!turbo) return
        val map = i.value(HealthKeys.MAP) ?: return
        val baro = i.value(HealthKeys.BARO) ?: 101.0
        val load = i.value(HealthKeys.LOAD) ?: return
        val rpm = i.value(HealthKeys.RPM) ?: return
        if (load < 85 || rpm < 2_500) return
        val bar = (map - baro) / 100
        val expected = i.spec?.maxBoostBar
        val low = if (expected != null) bar < expected * 0.5 else bar < 0.3
        if (low) out += Insight("boost", Severity.WARN, InsightKind.NOW,
            L("Polnilni tlak je nizek", "Boost pressure is low"),
            L("Pri polni obremenitvi in ${n(rpm)} obr/min je nadtlak le ${n(bar, 2)} bar" + (expected?.let { " (pričakovano do ${n(it, 1)} bar)" } ?: "") + ".",
                "At full load and ${e(rpm)} rpm boost is only ${e(bar, 2)} bar" + (expected?.let { " (expected up to ${e(it, 1)} bar)" } ?: "") + "."),
            L("Možni vzroki: puščajoča cev polnilnega zraka, ventil za regulacijo tlaka, turbinska geometrija (dizel) ali sam turbopolnilnik.",
                "Possible causes: a leaking boost hose, wastegate/boost control valve, variable turbine geometry (diesel) or the turbo itself."),
            listOf(HealthKeys.MAP, HealthKeys.LOAD, HealthKeys.RPM))
    }

    private fun catalyst(i: HealthInput, out: MutableList<Insight>) {
        if ((i.value(HealthKeys.COOLANT) ?: 0.0) < 75) return
        val speed = avg(i.history(HealthKeys.SPEED, MIN)) ?: return
        if (speed < 40) return
        val down = sd(i.history(HealthKeys.O2_B1S2, MIN).map { it.value }) ?: return
        val up = sd(i.history(HealthKeys.O2_B1S1, MIN).map { it.value }) ?: return
        if (up > 0.2 && down > 0.25) out += Insight("catalyst", Severity.INFO, InsightKind.NOW,
            L("Katalizator morda slabi", "The catalyst may be weakening"),
            L("Lambda sonda za katalizatorjem niha skoraj tako kot sonda pred njim (nihanje ${n(down, 2)} V proti ${n(up, 2)} V).",
                "The O₂ sensor after the catalyst swings almost like the one before it (${e(down, 2)} V vs ${e(up, 2)} V)."),
            L("Dober katalizator signal umiri. Opazujte več voženj in preberite samopreverjanje katalizatorja.",
                "A healthy catalyst smooths the signal. Watch over several drives and read the catalyst self-test."),
            listOf(HealthKeys.O2_B1S1, HealthKeys.O2_B1S2))
    }

    private fun oil(i: HealthInput, out: MutableList<Insight>) {
        val o = i.value(HealthKeys.OIL) ?: return
        val sev = when { o >= 135 -> Severity.DANGER; o >= 125 -> Severity.WARN; else -> return }
        out += Insight("oil", sev, InsightKind.NOW,
            L("Motorno olje je prevroče", "Engine oil is too hot"),
            L("Olje ima ${n(o)} °C (običajno 90–120 °C).", "Oil is at ${e(o)} °C (normally 90–120 °C)."),
            L("Zmanjšajte obremenitev. Pregreto olje slabše maže – preverite nivo olja in hlajenje.",
                "Reduce the load. Overheated oil lubricates poorly – check the oil level and cooling."),
            listOf(HealthKeys.OIL))
    }

    private fun overRev(i: HealthInput, fuel: FuelType, out: MutableList<Insight>) {
        val rpm = i.value(HealthKeys.RPM) ?: return
        val red = i.spec?.redlineRpm ?: if (fuel == FuelType.DIESEL) 4_600.0 else 6_500.0
        if (rpm > red) out += Insight("overrev", Severity.INFO, InsightKind.NOW,
            L("Obrati so v rdečem polju", "Revs are in the red zone"),
            L("Motor ima ${n(rpm)} obr/min (rdeče polje od ~${n(red)}).", "The engine is at ${e(rpm)} rpm (red zone from about ${e(red)})."),
            L("Pogosta vožnja v rdečem polju pospeši obrabo.", "Frequent driving in the red zone speeds up wear."),
            listOf(HealthKeys.RPM))
    }

    private fun codes(i: HealthInput, out: MutableList<Insight>) {
        if (i.pendingCodes.isNotEmpty()) out += Insight("pending", Severity.WARN, InsightKind.FORECAST,
            L("Napaka v nastajanju", "A fault is developing"),
            L("Krmilnik je zaznal ${i.pendingCodes.joinToString(", ")}, a je še ni potrdil (čakajoča koda).",
                "The ECU detected ${i.pendingCodes.joinToString(", ")} but has not confirmed it yet (pending code)."),
            L("Če se ponovi v naslednjih vožnjah, se bo prižgala lučka napake. Zdaj je pravi čas za pregled – razlago najdete pod Napake.",
                "If it repeats in the next drives, the warning light will come on. Now is a good time to have it checked – see Faults."))
        if (i.storedCodes.isNotEmpty()) out += Insight("stored", Severity.WARN, InsightKind.NOW,
            L("Shranjene napake", "Stored trouble codes"),
            L("V krmilniku so shranjene napake: ${i.storedCodes.joinToString(", ")}.", "Stored codes: ${i.storedCodes.joinToString(", ")}."),
            L("Razlago, vzroke in nujnost najdete pod Napake.", "See Faults for meaning, causes and urgency."))
        // dizel sam sporoča, da čisti filter delcev – voznik naj vožnje ne prekine (podatek vozila, ne ocena)
        if ((i.value(HealthKeys.DPF_REGEN) ?: 0.0) > 0.5) out += Insight("dpf-regen", Severity.WARN, InsightKind.NOW,
            L("Filter delcev se čisti", "The particulate filter is cleaning itself"),
            L("Krmilnik sporoča, da prav zdaj poteka regeneracija filtra delcev (DPF).", "The ECU reports that a DPF regeneration is in progress."),
            L("Če lahko, vozite naprej še 10–20 minut in motorja ne ugašajte. Pogosto prekinjeno čiščenje zamaši filter.",
                "If you can, keep driving for another 10–20 minutes and do not switch off. Frequently interrupted cleaning clogs the filter."),
            listOf(HealthKeys.DPF_REGEN))
        // vozilo sporoča število shranjenih napak (PID 0x01), uporabnik pa jih še ni prebral – »vse v redu« bi bilo zavajajoče
        val count = i.value(HealthKeys.MONITOR_STATUS)?.roundToInt() ?: 0
        if (i.storedCodes.isEmpty() && count > 0) out += Insight("stored-count", Severity.WARN, InsightKind.NOW,
            L("Vozilo ima shranjene napake", "The car has stored trouble codes"),
            L("Krmilnik motorja sporoča ${skl(count, "shranjeno napako", "shranjeni napaki", "shranjene napake", "shranjenih napak")}.",
                "The engine control unit reports $count stored trouble code${if (count == 1) "" else "s"}."),
            L("Odprite Diagnoza → Napake in jih preberite – tam je tudi razlaga, vzroki in nujnost.",
                "Open Diagnosis → Faults to read them, with meaning, causes and urgency."),
            listOf(HealthKeys.MONITOR_STATUS))
    }

    private fun monitor(i: HealthInput, out: MutableList<Insight>) {
        if (i.monitor.isEmpty()) return
        // izpadi vžiga po valjih (TID 0B povprečje, 0C zadnja vožnja)
        val misfires = i.monitor.filter { it.cylinder != null && it.tid in setOf(0x0B, 0x0C) && it.value > 0 }
            .groupBy { it.cylinder!! }.mapValues { (_, t) -> t.maxOf { it.value } }.toList().sortedBy { it.first }.toMap()
        if (misfires.isNotEmpty()) {
            val list = misfires.keys.joinToString(", ")
            val worst = misfires.maxByOrNull { it.value }!!
            val one = misfires.size == 1 || worst.value > 3 * (misfires.values.sum() - worst.value)
            out += Insight("misfire", if (misfires.values.max() >= 10) Severity.WARN else Severity.INFO, InsightKind.FORECAST,
                L("Izpadi vžiga: valj $list", "Misfires: cylinder $list"),
                L("Krmilnik je štel izpade vžiga (največ ${n(worst.value)} na valju ${worst.key}). Lučka napake se prižge šele, ko jih je veliko.",
                    "The ECU counted misfires (up to ${e(worst.value)} on cylinder ${worst.key}). The warning light only comes on when there are many."),
                L(if (one) "Ker gre večinoma za en valj, najprej preverite svečko in vžigalno tuljavo valja ${worst.key} (zamenjava tuljave z drugim valjem pokaže, ali se napaka preseli)."
                else "Izpadi na več valjih kažejo na skupen vzrok: svečke, gorivo, puščanje zraka ali vžigalni modul.",
                    if (one) "Mostly one cylinder: check the spark plug and coil of cylinder ${worst.key} first (swapping the coil shows whether the fault moves)."
                    else "Misfires on several cylinders suggest a common cause: plugs, fuel, air leaks or the ignition module."))
        }
        val failed = i.monitor.filter { !it.passed && it.cylinder == null }
        for (t in failed.distinctBy { it.mid }) out += Insight("m06-${t.mid}", Severity.WARN, InsightKind.FORECAST,
            L("Samopreverjanje ni uspelo: ${MonitorTests.midName(t.mid).sl}", "Self-test failed: ${MonitorTests.midName(t.mid).en}"),
            L("Izmerjeno ${n(t.value, 3)} ${t.unit}, dovoljeno ${n(t.min, 3)}–${n(t.max, 3)} ${t.unit}.",
                "Measured ${e(t.value, 3)} ${t.unit}, allowed ${e(t.min, 3)}–${e(t.max, 3)} ${t.unit}."),
            L("Krmilnik je pri tem preizkusu izmeril vrednost izven dovoljenega razpona – pogosto še preden se prižge lučka napake. Ob ponovitvi pregled pri serviserju.",
                "The ECU measured a value outside the allowed range – often before the warning light comes on. If it repeats, have it checked."))
    }

    // -------------------------------------------------------------------------------------------- trendi

    private fun trends(i: HealthInput, out: MutableList<Insight>) {
        val d = i.drives.takeLast(20)
        if (d.size < 5) return

        series(d) { it.restVoltage }?.let { (ys, slope) ->
            val last = ys.last()
            if (slope < -0.01 && last < 12.6) {
                val drives = ((last - 12.0) / -slope).roundToInt().coerceAtLeast(1)
                out += Insight("trend-battery", Severity.WARN, InsightKind.FORECAST,
                    L("Akumulator slabi", "The battery is getting weaker"),
                    L("V zadnjih ${ys.size} vožnjah je napetost pred zagonom padla z ${n(ys.first(), 2)} na ${n(last, 2)} V. Ob tem trendu bo pod 12,0 V (težave z vžigom) čez približno ${skl(drives, "vožnjo", "vožnji", "vožnje", "voženj")}.",
                        "Over the last ${ys.size} drives the voltage before start fell from ${e(ys.first(), 2)} to ${e(last, 2)} V. At this rate it will be below 12.0 V (starting problems) in about $drives drive(s)."),
                    L("Akumulator dajte preizkusiti (preizkus obremenitve), preden vas pusti na cedilu – zlasti pred zimo.",
                        "Have the battery load-tested before it leaves you stranded – especially before winter."),
                    listOf(PidKeys.ADAPTER_VOLTAGE))
            }
        }
        series(d) { it.runVoltage }?.let { (ys, slope) ->
            if (slope < -0.02 && ys.last() < 13.6) out += Insight("trend-charging", Severity.WARN, InsightKind.TREND,
                L("Polnjenje slabi", "Charging is getting weaker"),
                L("Povprečna napetost med vožnjo pada (${n(ys.first(), 2)} → ${n(ys.last(), 2)} V v ${ys.size} vožnjah).",
                    "Average running voltage is falling (${e(ys.first(), 2)} → ${e(ys.last(), 2)} V over ${ys.size} drives)."),
                L("Preverite jermen in alternator.", "Have the belt and alternator checked."), listOf(PidKeys.ADAPTER_VOLTAGE))
        }
        for ((bank, sel) in listOf(1 to { s: DriveSummary -> s.ltft1 }, 2 to { s: DriveSummary -> s.ltft2 })) {
            val (ys, slope) = series(d, sel) ?: continue
            val last = ys.last()
            if (abs(last) > 6 && abs(slope) > 0.3 && slope * last > 0) {
                val drives = ((15 - abs(last)) / abs(slope)).roundToInt().coerceAtLeast(1)
                out += Insight("trend-ltft-$bank", Severity.WARN, InsightKind.FORECAST,
                    L("Dolgoročna korekcija goriva se povečuje (banka $bank)", "Long-term fuel trim keeps growing (bank $bank)"),
                    L("V ${ys.size} vožnjah se je spremenila z ${n(ys.first())} na ${n(last)} %. Ob tem trendu bo dosegla ±15 % (lučka napake) čez približno ${skl(drives, "vožnjo", "vožnji", "vožnje", "voženj")}.",
                        "Over ${ys.size} drives it moved from ${e(ys.first())} to ${e(last)} %. At this rate it will reach ±15 % (warning light) in about $drives drive(s)."),
                    L(if (last > 0) "Motor dobiva vse več odvečnega zraka – iščite puščanje zraka ali umazan merilnik zraka."
                    else "Motor dobiva vse več goriva – preverite vbrizgalne ventile, tlak goriva in lambda sondo.",
                        if (last > 0) "The engine gets more and more unmetered air – look for air leaks or a dirty MAF."
                        else "The engine gets more and more fuel – check injectors, fuel pressure and the O₂ sensor."),
                    listOf(if (bank == 1) HealthKeys.LTFT1 else HealthKeys.LTFT2))
            }
        }
        val wu = d.mapNotNull { it.warmupMin }
        if (wu.size >= 5) {
            val early = wu.take(3).average()
            val late = wu.takeLast(3).average()
            if (late > early * 1.4 && late > 12) out += Insight("trend-warmup", Severity.INFO, InsightKind.TREND,
                L("Motor se ogreva vse počasneje", "The engine warms up more slowly"),
                L("Do 80 °C je prej potreboval ~${n(early)} min, zdaj ~${n(late)} min.",
                    "It used to need about ${e(early)} min to reach 80 °C, now about ${e(late)} min."),
                L("Pozimi je to deloma normalno; sicer kaže na termostat, ki se ne zapre več popolnoma.",
                    "Partly normal in winter; otherwise it suggests a thermostat that no longer closes fully."),
                listOf(HealthKeys.COOLANT))
        }
        series(d) { it.maxCoolant }?.let { (ys, slope) ->
            if (slope > 0.5 && ys.last() > 100) out += Insight("trend-coolant", Severity.WARN, InsightKind.TREND,
                L("Motor je iz vožnje v vožnjo toplejši", "The engine runs hotter drive after drive"),
                L("Najvišja temperatura v vožnji raste (${n(ys.first())} → ${n(ys.last())} °C).",
                    "Peak temperature per drive is rising (${e(ys.first())} → ${e(ys.last())} °C)."),
                L("Preverite nivo hladilne tekočine, ventilator in hladilnik, preden pride do pregretja.",
                    "Check the coolant level, fan and radiator before it overheats."),
                listOf(HealthKeys.COOLANT))
        }
    }

    /** vrednosti v vrstnem redu voženj in naklon (sprememba na vožnjo); null, če je podatkov manj kot 5 */
    private fun series(d: List<DriveSummary>, sel: (DriveSummary) -> Double?): Pair<List<Double>, Double>? {
        val ys = d.mapNotNull(sel)
        if (ys.size < 5) return null
        return ys to (slope(ys.indices.map { it.toDouble() }, ys) ?: return null)
    }

    // -------------------------------------------------------------------------------------------- matematika

    fun avg(s: List<Sample>): Double? = if (s.isEmpty()) null else s.sumOf { it.value } / s.size

    fun sd(xs: List<Double>): Double? {
        if (xs.size < 8) return null
        val m = xs.average()
        return sqrt(xs.sumOf { (it - m) * (it - m) } / xs.size)
    }

    /** naklon premice (najmanjši kvadrati) */
    fun slope(xs: List<Double>, ys: List<Double>): Double? {
        if (xs.size < 3) return null
        val mx = xs.average()
        val my = ys.average()
        val den = xs.sumOf { (it - mx) * (it - mx) }
        if (den == 0.0) return null
        return xs.indices.sumOf { (xs[it] - mx) * (ys[it] - my) } / den
    }

    /** sprememba na minuto v zgodovini (vsaj 6 vzorcev, vsaj 1 min podatkov) */
    fun slopePerMin(s: List<Sample>): Double? {
        if (s.size < 6 || s.last().timeMs - s.first().timeMs < 60_000) return null
        return slope(s.map { it.timeMs / 60_000 }, s.map { it.value })
    }

    /** gorivo vozila: vpisano, razen če nasprotuje temu, kar sporoča krmilnik (PID 0x51 ali vrsta motorja iz PID 0x01) */
    fun effectiveFuel(i: HealthInput): FuelType {
        val reported = FuelType.ofPid51(i.value(HealthKeys.FUEL_TYPE)?.roundToInt()).takeIf { it != FuelType.UNKNOWN } ?: i.reportedFuel
        return FuelType.resolve(i.spec?.fuel ?: FuelType.UNKNOWN, reported)
    }

    private fun n(x: Double, d: Int = 0) = formatNumber(x, d, grouping = '.', point = ',')
    private fun e(x: Double, d: Int = 0) = formatNumber(x, d, grouping = ',')

    /** slovenska dvojina in množina: 1 senzor, 2 senzorja, 3–4 senzorje, 5+ senzorjev */
    fun skl(count: Int, one: String, two: String, few: String, many: String): String {
        val w = when (count % 100) { 1 -> one; 2 -> two; 3, 4 -> few; else -> many }
        return "$count $w"
    }
}
