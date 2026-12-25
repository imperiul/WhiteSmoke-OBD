package si.whitesmoke.obd.obd.car

import kotlin.math.abs
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.platform.fixed

/** Sklepi iz podatkov več krmilnikov (FS-KRM-04 do -06). Čista logika, brez branja. */
object CarChecks {
    /** standardni števec kilometrov OBD */
    const val ODOMETER_PID = 0xA6

    /** števci krmilnikov in standardni števec OBD skupaj */
    fun all(d: CarData, standardKm: Double?): List<Odometer> =
        listOfNotNull(standardKm?.takeIf { it > 0 }?.let { Odometer(L("Standardni podatek OBD", "Standard OBD value"), it, 0.1) }) + d.odometers

    enum class Mileage { NONE, ONE, MATCH, DIFFERENT, UNITS }

    /** [referenceKm] = stanje, ki mu pritrdi največ števcev; [differenceKm] = največji odmik. */
    data class MileageResult(val state: Mileage, val referenceKm: Double? = null, val differenceKm: Double = 0.0)

    /**
     * Primerja števce. Krmilniki ne zapisujejo vsi hkrati, zato je dovoljen odmik 100 km ali 0,5 %. Razmerje 1,609 pomeni, da
     * en krmilnik verjetno šteje v miljah – to ni znak spremenjenega števca.
     */
    fun mileage(l: List<Odometer>): MileageResult {
        if (l.isEmpty()) return MileageResult(Mileage.NONE)
        val ref = l.maxWith(compareBy({ o -> l.count { same(it, o) } }, { it.km }))
        if (l.size == 1) return MileageResult(Mileage.ONE, ref.km)
        val off = l.filter { !same(it, ref) }
        val diff = l.maxOf { abs(it.km - ref.km) }
        return when {
            off.isEmpty() -> MileageResult(Mileage.MATCH, ref.km, diff)
            off.all { miles(it.km, ref.km) } -> MileageResult(Mileage.UNITS, ref.km, diff)
            else -> MileageResult(Mileage.DIFFERENT, ref.km, diff)
        }
    }

    private fun same(a: Odometer, b: Odometer) = abs(a.km - b.km) <= maxOf(100.0, 0.005 * maxOf(a.km, b.km), 3 * maxOf(a.stepKm, b.stepKm))
    private fun miles(a: Double, b: Double) = minOf(a, b) > 0 && abs(maxOf(a, b) / minOf(a, b) - 1.609344) < 0.012

    /** povprečna hitrost vsega življenja vozila (izračun): kilometri / ure motorja */
    fun averageSpeed(km: Double?, hours: Double?): Double? = if (km == null || hours == null || hours < 20) null else (km / hours).takeIf { it in 1.0..200.0 }

    /** Kolesa, ki imajo občutno prenizek tlak glede na predpisanega ali na drugo kolo iste osi. */
    fun lowTyres(v: Map<CarItem, Double>): List<CarItem> = CarItem.PRESSURES.filterIndexed { i, w ->
        val p = v[w] ?: return@filterIndexed false
        val set = v[SET[i]]
        val mate = v[CarItem.PRESSURES[i xor 1]]
        p < MIN_BAR || (set != null && p < set - DROP_BAR) || (mate != null && p < mate - DROP_BAR)
    }

    private val SET = listOf(CarItem.TPS_FL, CarItem.TPS_FR, CarItem.TPS_RL, CarItem.TPS_RR)
    const val AUX_LOW = 50.0
    const val OIL_LOW = 10.0
    private const val MIN_BAR = 1.6
    private const val DROP_BAR = 0.35

    fun insights(d: CarData?, standardKm: Double? = null): List<Insight> {
        if (d == null) return emptyList()
        val out = mutableListOf<Insight>()
        val all = all(d, standardKm)
        val m = mileage(all)
        if (m.state == Mileage.DIFFERENT) {
            val sl = all.joinToString(", ") { it.source.sl + " " + it.km.fixed(0) + " km" }
            val en = all.joinToString(", ") { it.source.en + " " + it.km.fixed(0) + " km" }
            out += Insight("car-mileage", Severity.WARN, InsightKind.NOW,
                L("Števci kilometrov se ne ujemajo", "Odometer readings do not match"),
                L("Krmilniki hranijo različno število kilometrov: $sl.", "The control units store different distances: $en."),
                L("Vzrok je lahko zamenjan krmilnik ali plošča s števcem, lahko pa tudi spremenjeno stanje kilometrov. Preverite servisno zgodovino.",
                    "The cause may be a replaced control unit or instrument cluster, but also a changed mileage. Check the service history."))
        }
        val low = lowTyres(d.values)
        if (low.isNotEmpty()) {
            fun list(f: (L) -> String) = low.joinToString(", ") { f(it.label).lowercase() + " " + d.values.getValue(it).fixed(1) + " bar" }
            val rear = d.sideUnsure && low.any { it == CarItem.TP_RL || it == CarItem.TP_RR }
            out += Insight("car-tyres", Severity.WARN, InsightKind.NOW, L("Nizek tlak v pnevmatiki", "Low tyre pressure"),
                L("Tipalo kaže: ${list { it.sl }}." + if (rear) " Pri zadnjih kolesih strani nista zanesljivi." else "",
                    "The sensor shows: ${list { it.en }}." + if (rear) " For the rear wheels the side is not certain." else ""),
                L("Ustavite na varnem mestu in izmerite tlak z merilnikom. Predpisani tlak je na nalepki pri vratih voznika.",
                    "Stop in a safe place and measure the pressure with a gauge. The correct pressure is on the sticker at the driver's door."))
        }
        d.values[CarItem.AUX_SOC]?.takeIf { it < AUX_LOW }?.let {
            out += Insight("car-aux", Severity.WARN, InsightKind.NOW, L("Akumulator 12 V je slabo napolnjen", "The 12 V battery charge is low"),
                L("Avto sporoča napolnjenost ${it.fixed(0)} %.", "The car reports a charge of ${it.fixed(0)} %."),
                L("Opravite daljšo vožnjo ali akumulator napolnite s polnilnikom. Če se ponavlja, naj ga preveri servis.",
                    "Take a longer drive or use a battery charger. If it happens again, have the battery tested."))
        }
        d.values[CarItem.OIL_LIFE]?.takeIf { it <= OIL_LOW }?.let {
            out += Insight("car-oil", Severity.WARN, InsightKind.NOW, L("Olje je skoraj izrabljeno", "Oil life is almost used up"),
                L("Avto sporoča še ${it.fixed(0)} % življenjske dobe olja.", "The car reports ${it.fixed(0)} % oil life remaining."), L("Načrtujte menjavo olja.", "Plan an oil change."))
        }
        return out
    }
}
