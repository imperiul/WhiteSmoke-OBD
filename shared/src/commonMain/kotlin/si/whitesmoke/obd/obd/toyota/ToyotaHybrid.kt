package si.whitesmoke.obd.obd.toyota

import kotlin.math.abs
import kotlin.math.roundToInt
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.dtc.CodeStyle
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.platform.hex

/**
 * Toyota / Lexus hibrid – napredni podatki (FS-TOY-01, odločitev lastnika 8. 12. 2026): branje iz krmilnika hibridnega
 * sistema in krmilnika visokonapetostne baterije z UDS »ReadDataByIdentifier« (Mode 22) – SAMO BRANJE.
 *
 * Naslovi in identifikatorji so dejstva, ki jih je skupnost razbrala za Corollo Hybrid E210 (2019–2022, platforma
 * TNGA) in sorodne modele; vir za preverjanje: javna zbirka OBDb (Toyota-Corolla-Hybrid). Toyota jih ne objavlja,
 * zato so podatki v aplikaciji označeni kot PREIZKUSNO, dokler jih ne potrdi pravo vozilo.
 *
 * Krmilnik se izbere z ukazom ATSH (naslov) in ATCRA (filter odgovora) – oba spremenita le nastavitev adapterja.
 * Dovoljeni so samo naslovi iz [ToyotaEcu] in samo identifikatorji iz [ToyotaHybridCatalog] (CommandPolicy).
 */
enum class ToyotaEcu(
    val tx: String,
    val rx: String,
    val label: L,
    /** ali je dovoljeno brisanje napak (z dvojno potrditvijo); ne velja za varnostne in visokonapetostne sisteme */
    val clearAllowed: Boolean,
) {
    HYBRID("7D2", "7DA", L("Hibridni sistem", "Hybrid system"), false),
    BATTERY("747", "74F", L("Visokonapetostna baterija", "High-voltage battery"), false),
    BRAKES("7B0", "7B8", L("ABS / VSC (zavore in stabilnost)", "ABS / VSC (brakes and stability)"), true),
    AIRBAG("780", "788", L("Zračne blazine (SRS)", "Airbags (SRS)"), false),
    METER("7C0", "7C8", L("Instrumentna plošča", "Instrument cluster"), true),
    CLIMATE("7C4", "7CC", L("Klimatska naprava", "Air conditioning"), true),
    ;

    companion object {
        fun byTx(tx: String) = entries.firstOrNull { it.tx == tx }
    }
}

/** Identifikatorji (DID) za Mode 22 – zaprt seznam po krmilnikih. */
object ToyotaHybridCatalog {
    // krmilnik hibridnega sistema (7D2)
    const val SOC = 0x1F5B
    const val HV_POWER = 0x1F9A
    const val MOTOR = 0x10A1
    const val REGEN = 0x1069
    const val GEN_INVERTER_T = 0x10A4
    const val MOTOR_INVERTER_T = 0x10A5
    const val BOOST_V = 0x10B0
    const val INVERTER_COOLANT_T = 0x10B2
    const val SOC_WINDOW = 0x106C
    const val BATTERY_FAN = 0x1802

    /** napetosti blokov baterije NiMH (npr. Corolla Hybrid 2019) – vozila brez ločenega krmilnika baterije */
    const val BLOCK_VOLTAGES = 0x1809

    // krmilnik baterije (747); temperature [BATTERY_TEMPS] pri baterijah NiMH pošlje krmilnik hibrida
    const val CELL_VOLTAGES = 0x182E
    const val BATTERY_TEMPS = 0x1814

    /** pogosto brani (vsak krog, ko je zaslon Hibrid odprt) */
    val fastHybrid = listOf(SOC, HV_POWER, MOTOR, REGEN)

    /** le moč baterije in elektromotor – za graf in rekord navora in moči (FS-NAV-04) */
    val powerHybrid = listOf(HV_POWER, MOTOR)

    /** redko brani (približno vsakih 5 s) */
    val slowHybrid = listOf(GEN_INVERTER_T, MOTOR_INVERTER_T, BOOST_V, INVERTER_COOLANT_T, SOC_WINDOW, BATTERY_FAN, BLOCK_VOLTAGES, BATTERY_TEMPS)
    val slowBattery = listOf(CELL_VOLTAGES, BATTERY_TEMPS)

    /**
     * Zajem za razvijalca: poleg znanih še območje 0x1800–0x183F na obeh krmilnikih (podatki baterije), da se iz
     * zajema na pravem vozilu ugotovi, kje vozilo pošilja napetosti blokov (npr. baterija NiMH). Samo branje.
     */
    val probeRange = 0x1800..0x183F

    /** vse dovoljene kombinacije krmilnik → identifikatorji (CommandPolicy) */
    val allowed: Map<ToyotaEcu, Set<Int>> = mapOf(
        ToyotaEcu.HYBRID to (fastHybrid + slowHybrid + probeRange).toSet(),
        ToyotaEcu.BATTERY to (slowBattery + probeRange).toSet(),
    )

    fun command(did: Int) = "22" + did.hex(4)
}

/** Trenutni podatki hibridnega sistema; null = vozilo podatka (še) ni poslalo. */
data class HybridData(
    /** napolnjenost baterije (%) */
    val soc: Double? = null,
    val hvVoltage: Double? = null,
    /** tok baterije (A): pozitiven = praznjenje (baterija poganja), negativen = polnjenje */
    val hvCurrent: Double? = null,
    val motorRpm: Double? = null,
    val motorTorque: Double? = null,
    val regenRequest: Double? = null,
    val regen: Double? = null,
    val genInverterT: Double? = null,
    val motorInverterT: Double? = null,
    val inverterCoolantT: Double? = null,
    val voltageBeforeBoost: Double? = null,
    val voltageAfterBoost: Double? = null,
    val socMin: Double? = null,
    val socMax: Double? = null,
    val fanPercent: Double? = null,
    val cells: List<Double> = emptyList(),
    val batteryTemps: List<Double> = emptyList(),
    /** napetosti blokov baterije NiMH (V), kot jih pošlje vozilo; bloki so lahko različno veliki, glej [blockUnits] */
    val blocks: List<Double> = emptyList(),
    /** ocena zdravja iz razlik med celicami ali bloki ([CellBalance]); null = še premalo meritev */
    val balance: CellBalance.Result? = null,
    /** ocena notranje upornosti baterije (mΩ), glej [BatteryResistance]; null = še premalo podatkov */
    val resistanceMilliOhm: Double? = null,
    // --- druge znamke (FS-EV): vrednosti, ki jih Toyota ne pošilja ali jih pošilja drugače ---
    /** napolnjenost, kot jo kaže armaturna plošča (proizvajalec skrije rezervo na obeh koncih) */
    val socDisplay: Double? = null,
    /** zdravje baterije SOH (%): koliko prvotne kapacitete je ostalo */
    val soh: Double? = null,
    val energyKwh: Double? = null,
    val capacityAh: Double? = null,
    val cellMax: Double? = null,
    val cellMin: Double? = null,
    val tempMax: Double? = null,
    val tempMin: Double? = null,
    val tempAvg: Double? = null,
    val motorT: Double? = null,
    /** generator (MG1) – pošljejo ga starejši hibridi Toyota / Lexus */
    val genRpm: Double? = null,
    val genTorque: Double? = null,
    val genT: Double? = null,
    /** pretvornik, ki zviša napetost baterije za elektromotor */
    val converterT: Double? = null,
    /** notranja upornost posameznih blokov (mΩ), kot jo izračuna krmilnik v vozilu */
    val blockResistance: List<Double> = emptyList(),
    /** celice, ki pridejo z več ukazi: blok → napetosti */
    val cellBlocks: Map<Int, List<Double>> = emptyMap(),
    /** oznaka zapisa, ki je odgovoril ([si.whitesmoke.obd.obd.ev.HvVariant.id]); null = Toyota */
    val variant: String? = null,
    /** preizkušeni so bili vsi znani zapisi in nobeden ni vrnil podatkov */
    val noResponse: Boolean = false,
    /** identifikatorji, ki jih krmilnik zavrne ali ne pozna (ne berejo se več) */
    val unsupported: Set<Int> = emptySet(),
    /** ali je odgovoril vsaj en krmilnik */
    val responding: Boolean = false,
) {
    /** moč baterije v kW: pozitivna = baterija daje, negativna = baterija se polni */
    val powerKw: Double? get() = if (hvVoltage != null && hvCurrent != null) hvVoltage * hvCurrent / 1000 else null

    /**
     * Mehanska moč elektromotorja v kW (vrtljaji × navor; isti odgovor, zato sta sočasna): pozitivna = poganja,
     * negativna = zavira in polni. Ni enaka moči baterije, ker elektriko za motor daje tudi generator.
     */
    val motorKw: Double? get() = if (motorRpm != null && motorTorque != null) motorRpm * motorTorque / 9549.3 else null

    /** napetosti, primerne za primerjavo med seboj: celice ali bloki NiMH, preračunani na enako velikost */
    val comparable: List<Double> get() = if (cells.size >= 4) cells else blockUnits

    /** napolnjenost za prikaz: kot na armaturni plošči, če jo vozilo pošlje */
    val socShown: Double? get() = socDisplay ?: soc

    /** vozilo na napredne poizvedbe ne odgovarja */
    val silent: Boolean get() = !responding && (noResponse || unsupported.isNotEmpty())

    /** razlika med najmočnejšo in najšibkejšo celico (V) ali null */
    val cellSpread: Double? get() = if (cells.size >= 4) cells.max() - cells.min()
        else if (cellMax != null && cellMin != null && cellMax >= cellMin) cellMax - cellMin else null

    /**
     * Napetosti blokov, preračunane na enako število celic: nekateri bloki so dvojni (dva modula več), zato jih pred
     * primerjavo delimo. Prazno, če razmerja med bloki niso cela števila (potem zapis ni pravi).
     */
    val blockUnits: List<Double> get() {
        if (blocks.size < 4) return emptyList()
        val unit = blocks.min()
        val parts = blocks.map { (it / unit).roundToInt() }
        if (blocks.indices.any { parts[it] > 3 || abs(blocks[it] / unit - parts[it]) > 0.2 * parts[it] }) return emptyList()
        return blocks.mapIndexed { i, v -> v / parts[i] }
    }

    /** območje napolnjenosti, ki ga sistem uporablja; pri nekaterih vozilih isti podatek pomeni nekaj drugega (preozko) */
    val socWindow: Pair<Double, Double>? get() =
        if (socMin != null && socMax != null && socMax - socMin >= 20) socMin to socMax else null

    /** najvišja in najnižja temperatura baterije, iz tipal ali iz povzetka krmilnika */
    val hottest: Double? get() = listOfNotNull(batteryTemps.maxOrNull(), tempMax).maxOrNull() ?: tempAvg
    val coldest: Double? get() = listOfNotNull(batteryTemps.minOrNull(), tempMin).minOrNull() ?: tempAvg

    fun withCells(block: Int, v: List<Double>): HybridData {
        val m = if (v.isEmpty()) cellBlocks - block else cellBlocks + (block to v)
        return copy(cellBlocks = m, cells = m.keys.sorted().flatMap { m.getValue(it) })
    }
}

/** Razbiranje odgovorov Mode 22 (podatkovni bajti brez »62 DID«). */
object ToyotaHybridDecoder {

    private fun u16(b: IntArray, i: Int): Int? = if (i + 1 < b.size) (b[i] shl 8) or b[i + 1] else null
    private fun s16(b: IntArray, i: Int): Int? = u16(b, i)?.let { if (it >= 0x8000) it - 0x10000 else it }
    private fun u8(b: IntArray, i: Int): Int? = b.getOrNull(i)

    /** Vrednosti enega odgovora vpiše v [d]. */
    fun apply(d: HybridData, did: Int, b: IntArray): HybridData = when (did) {
        ToyotaHybridCatalog.SOC -> u8(b, 0)?.let { d.copy(soc = it * 100.0 / 255) } ?: d
        ToyotaHybridCatalog.HV_POWER -> d.copy(
            hvVoltage = u16(b, 2)?.let { it * 156.25 / 10_000 } ?: d.hvVoltage,
            hvCurrent = s16(b, 4)?.let { it / 10.0 } ?: d.hvCurrent,
        )
        ToyotaHybridCatalog.MOTOR -> d.copy(
            motorRpm = u16(b, 0)?.let { (it - 32_768).toDouble() } ?: d.motorRpm,
            motorTorque = u16(b, 6)?.let { it / 8.0 - 4_096 } ?: d.motorTorque,
        )
        ToyotaHybridCatalog.REGEN -> d.copy(
            regenRequest = u16(b, 0)?.let { it / 8.0 - 4_096 } ?: d.regenRequest,
            regen = u16(b, 2)?.let { it / 8.0 - 4_096 } ?: d.regen,
        )
        ToyotaHybridCatalog.GEN_INVERTER_T -> u8(b, 0)?.let { d.copy(genInverterT = it - 40.0) } ?: d
        ToyotaHybridCatalog.MOTOR_INVERTER_T -> u8(b, 0)?.let { d.copy(motorInverterT = it - 40.0) } ?: d
        ToyotaHybridCatalog.INVERTER_COOLANT_T -> u8(b, 0)?.let { d.copy(inverterCoolantT = it - 40.0) } ?: d
        ToyotaHybridCatalog.BOOST_V -> d.copy(
            voltageBeforeBoost = u16(b, 0)?.let { it / 2.0 } ?: d.voltageBeforeBoost,
            voltageAfterBoost = u16(b, 2)?.let { it / 2.0 } ?: d.voltageAfterBoost,
        )
        ToyotaHybridCatalog.SOC_WINDOW -> d.copy(
            socMax = u8(b, 1)?.let { it / 2.0 } ?: d.socMax,
            socMin = u8(b, 2)?.let { it / 2.0 } ?: d.socMin,
        )
        ToyotaHybridCatalog.BATTERY_FAN -> u8(b, 2)?.let { d.copy(fanPercent = it / 2.0) } ?: d
        ToyotaHybridCatalog.CELL_VOLTAGES -> d.copy(cells = cells(b))
        ToyotaHybridCatalog.BATTERY_TEMPS -> temps(b).let { if (it.isEmpty()) d else d.copy(batteryTemps = it) }
        ToyotaHybridCatalog.BLOCK_VOLTAGES -> d.copy(blocks = blocks(b, d.hvVoltage))
        else -> d
    }

    /** Napetosti celic: po 2 bajta × 5/65535 V; 0 in FFFF (ni celice) se izpustita. */
    fun cells(b: IntArray): List<Double> = (0 until b.size / 2).mapNotNull { i ->
        val raw = u16(b, i * 2) ?: return@mapNotNull null
        if (raw == 0 || raw == 0xFFFF) null else raw * 5.0 / 65_535
    }.filter { it in 0.5..4.9 }

    /**
     * Napetosti blokov NiMH: po 2 bajta × 80/65535 V. Zapis ni uradno objavljen, zato velja le, če se vsota blokov
     * ujema z napetostjo celotne baterije [pack] (prebrana tik pred tem) – sicer raje nič kot napačna ocena.
     */
    fun blocks(b: IntArray, pack: Double?): List<Double> {
        val v = (0 until b.size / 2).map { (u16(b, it * 2) ?: 0) * 80.0 / 65_535 }.dropLastWhile { it < 1 || it > 79.9 }
        if (pack == null || v.size !in 4..40 || v.any { it !in 5.0..60.0 }) return emptyList()
        return if (abs(v.sum() - pack) <= pack * 0.12) v else emptyList()
    }

    /** Temperature baterije: po 2 bajta, raw/256 − 50 °C; 0 in FFFF se izpustita. */
    fun temps(b: IntArray): List<Double> = (0 until b.size / 2).mapNotNull { i ->
        val raw = u16(b, i * 2) ?: return@mapNotNull null
        if (raw == 0 || raw == 0xFFFF) null else raw * 19_531.0 / 5_000_000 - 50
    }.filter { it in -40.0..90.0 }

    /**
     * Iz bajtov odgovora (brez glav) poišče »62 DID« in vrne podatke za njim; null, če odgovora ni.
     * Za zavrnitev (7F 22 NRC) vrne prazno polje in NRC v [negative].
     */
    fun payload(bytes: IntArray, did: Int): IntArray? {
        val hi = (did shr 8) and 0xFF
        val lo = did and 0xFF
        for (i in 0 until bytes.size - 2) {
            if (bytes[i] == 0x62 && bytes[i + 1] == hi && bytes[i + 2] == lo) return bytes.copyOfRange(i + 3, bytes.size)
        }
        return null
    }

    /** NRC iz negativnega odgovora »7F <service> NRC« ali null. */
    fun negative(bytes: IntArray, service: Int): Int? {
        for (i in 0 until bytes.size - 2) if (bytes[i] == 0x7F && bytes[i + 1] == service) return bytes[i + 2]
        return null
    }

    /** bit 0 = test ravnokar ni uspel, 2 = čakajoča, 3 = potrjena napaka (ISO 14229-1) – ista maska kot v ukazu 19020D */
    private const val FAULT_STATUS = 0x0D

    /**
     * Kode napak iz UDS odgovora 59 02 <maska> (zapisi po 4 bajte: 3 bajti koda + stanje). Nekateri krmilniki masko prezrejo
     * in pošljejo vse znane kode; tiste, ki po stanju niso napaka (npr. »test še ni opravljen«), se izpustijo.
     */
    fun udsCodes(bytes: IntArray, style: CodeStyle = CodeStyle.SAE): List<String>? {
        var i = -1
        for (k in 0 until bytes.size - 1) if (bytes[k] == 0x59 && bytes[k + 1] == 0x02) { i = k; break }
        if (i < 0) return null
        val out = mutableListOf<String>()
        var p = i + 3
        while (p + 3 < bytes.size) {
            val a = bytes[p]; val b = bytes[p + 1]; val ft = bytes[p + 2]
            if ((a != 0 || b != 0 || style != CodeStyle.SAE && ft != 0) && bytes[p + 3] and FAULT_STATUS != 0) out += style.code(a, b, ft)
            p += 4
        }
        return out.distinct()
    }

    /** Kode iz starejšega odgovora 53 (KWP) ali 43 (OBD): pari bajtov po števcu ali brez njega. */
    fun legacyCodes(bytes: IntArray, responseByte: Int): List<String>? {
        val i = bytes.indexOf(responseByte)
        if (i < 0) return null
        var rest = bytes.copyOfRange(i + 1, bytes.size)
        // CAN zapis ima za glavo število kod
        if (rest.size % 2 == 1) rest = rest.copyOfRange(1, rest.size)
        return rest.toList().chunked(2).filter { it.size == 2 && (it[0] != 0 || it[1] != 0) }
            .map { DtcDecoder.code(it[0], it[1]) }.distinct()
    }
}

/** Ocena stanja hibridnega sistema (FS-TOY-03) – le informativno, iz trenutnih vrednosti. */
object HybridHealth {

    enum class Level { OK, WARN, DANGER, INFO }

    data class Finding(val level: Level, val title: L, val text: L)

    /** razlika napetosti celic: do 0,05 V odlično, do 0,15 V opazuj, nad tem šibka celica */
    const val CELL_SPREAD_OK = 0.05
    const val CELL_SPREAD_WARN = 0.15

    /** razlika med bloki NiMH (12 celic): do 0,3 V dobro, nad 1 V hibridni sistem običajno že javi napako */
    const val BLOCK_SPREAD_OK = 0.3
    const val BLOCK_SPREAD_WARN = 1.0

    /** meja zdravja baterije, pod katero večina garancij prizna zamenjavo ali popravilo */
    const val SOH_WARRANTY = 70.0
    const val SOH_GOOD = 85.0

    /** izkustvene temperaturne meje (°C): od kod naprej opozorimo; besedilo razlage est_findings jih navaja */
    const val BATTERY_WARM_HYBRID = 50.0
    const val BATTERY_WARM_EV = 45.0
    const val INVERTER_WARM = 65.0

    fun assess(d: HybridData, electric: Boolean = false): List<Finding> {
        val out = mutableListOf<Finding>()
        d.soh?.let { h ->
            val s = fmt(h, 0)
            out += when {
                h >= SOH_GOOD -> Finding(Level.OK, L("Baterija je zdrava ($s %)", "The battery is healthy ($s %)"),
                    L("Ohranila je približno $s % prvotne kapacitete. Nekaj odstotkov izgube v prvih letih je običajnih, potem se staranje upočasni.",
                        "It has kept about $s % of its original capacity. Losing a few percent in the first years is normal; ageing then slows down."))
                h >= SOH_WARRANTY -> Finding(Level.INFO, L("Baterija je delno obrabljena ($s %)", "The battery is partly worn ($s %)"),
                    L("Ohranila je približno $s % prvotne kapacitete, zato je tudi doseg približno toliko krajši. Baterijo varuje polnjenje do 80 % in manj hitrega polnjenja.",
                        "It has kept about $s % of its original capacity, so the range is shorter by about as much. Charging to 80 % and less fast charging protect it."))
                else -> Finding(Level.WARN, L("Baterija je močno obrabljena ($s %)", "The battery is heavily worn ($s %)"),
                    L("Ohranila je le približno $s % prvotne kapacitete. Večina proizvajalcev jamči 70 % do 8 let ali 160.000 km – če garancija še velja, obiščite pooblaščen servis.",
                        "It has kept only about $s % of its original capacity. Most makers guarantee 70 % for 8 years or 160,000 km – if the warranty is still valid, visit an authorised workshop."))
            }
        }
        val cellSpread = d.cellSpread
        // če je znan tok, celice oceni [CellBalance] iz več meritev – ena sama ne zadošča za sodbo
        val single = d.hvCurrent == null
        if (cellSpread != null && single) {
            val spread = cellSpread
            val weakest = if (d.cells.size >= 4) (d.cells.indexOf(d.cells.min()) + 1).toString() else "–"
            val shop = if (electric) L("servisu za električna vozila", "an EV workshop") else L("servisu za hibride", "a hybrid workshop")
            val s = fmt(spread * 1000, 0)
            out += when {
                spread <= CELL_SPREAD_OK -> Finding(Level.OK, L("Celice baterije so izenačene", "Battery cells are balanced"),
                    L("Razlika med najmočnejšo in najšibkejšo celico je $s mV – baterija je v dobrem stanju.",
                        "The difference between the strongest and the weakest cell is $s mV – the battery is in good shape."))
                spread <= CELL_SPREAD_WARN -> Finding(Level.WARN, L("Celice baterije niso povsem izenačene", "Battery cells are slightly unbalanced"),
                    L("Razlika je $s mV (najšibkejša celica št. $weakest). Pri močnem pospeševanju je razlika večja; izmerite jo v mirovanju in spremljajte.",
                        "The difference is $s mV (weakest cell no. $weakest). It grows under hard acceleration; measure it at rest and keep an eye on it."))
                else -> Finding(Level.DANGER, L("Šibka celica baterije", "Weak battery cell"),
                    L("Razlika je $s mV (najšibkejša celica št. $weakest). To lahko pomeni staranje baterije – priporočamo pregled v ${shop.sl}.",
                        "The difference is $s mV (weakest cell no. $weakest). This can mean the battery is ageing – a check at ${shop.en} is recommended."))
            }
        }
        val units = d.blockUnits
        if (cellSpread == null && units.isNotEmpty() && single) {
            val spread = units.max() - units.min()
            val s = fmt(spread, 2); val weakest = units.indexOf(units.min()) + 1
            out += when {
                spread <= BLOCK_SPREAD_OK -> Finding(Level.OK, L("Bloki baterije so izenačeni", "Battery blocks are balanced"),
                    L("Razlika med najmočnejšim in najšibkejšim blokom je ${s.replace('.', ',')} V – v tem trenutku ni znakov šibkega bloka.",
                        "The difference between the strongest and the weakest block is $s V – no sign of a weak block right now."))
                spread <= BLOCK_SPREAD_WARN -> Finding(Level.WARN, L("Bloki baterije niso povsem izenačeni", "Battery blocks are slightly unbalanced"),
                    L("Razlika je ${s.replace('.', ',')} V (najšibkejši blok št. $weakest). Med pospeševanjem je razlika večja; preverite jo v mirovanju in spremljajte.",
                        "The difference is $s V (weakest block no. $weakest). It grows under acceleration; check it at rest and keep an eye on it."))
                else -> Finding(Level.DANGER, L("Šibek blok baterije", "Weak battery block"),
                    L("Razlika je ${s.replace('.', ',')} V (najšibkejši blok št. $weakest). Če se ponavlja tudi v mirovanju, priporočamo pregled v servisu za hibride.",
                        "The difference is $s V (weakest block no. $weakest). If it repeats at rest, a check at a hybrid workshop is recommended."))
            }
        }
        val hottest = d.hottest; val coldest = d.coldest
        if (hottest != null && coldest != null && electric) {
            val max = hottest; val spread = hottest - coldest
            when {
                max >= 55 -> out += Finding(Level.DANGER, L("Baterija je zelo vroča", "The battery is very hot"),
                    L("${fmt(max, 0)} °C. Ustavite, pustite, da se ohladi, in zaenkrat ne polnite hitro. Če se ponavlja, naj servis preveri hlajenje baterije.",
                        "${fmt(max, 0)} °C. Stop, let it cool down and avoid fast charging for now. If it keeps happening, have the battery cooling checked."))
                max >= BATTERY_WARM_EV || spread >= 10 -> out += Finding(Level.WARN, L("Temperatura baterije", "Battery temperature"),
                    L("Najvišja ${fmt(max, 0)} °C, razlika v bateriji ${fmt(spread, 0)} °C. Po hitrem polnjenju ali hitri vožnji je to običajno; sicer preverite hlajenje baterije.",
                        "Highest ${fmt(max, 0)} °C, difference inside the battery ${fmt(spread, 0)} °C. Normal after fast charging or fast driving; otherwise check the battery cooling."))
                max < 10 -> out += Finding(Level.INFO, L("Baterija je hladna", "The battery is cold"),
                    L("${fmt(max, 0)} °C. Doseg, rekuperacija in hitro polnjenje so zato manjši. Pomaga predgretje baterije ali nekaj kilometrov vožnje pred polnjenjem.",
                        "${fmt(max, 0)} °C. Range, regeneration and fast charging are reduced. Preconditioning or a few kilometres of driving before charging help."))
                else -> out += Finding(Level.OK, L("Temperatura baterije je v redu", "Battery temperature is fine"),
                    L("${fmt(max, 0)} °C. Najbolje se počuti med 15 in 35 °C.", "${fmt(max, 0)} °C. It feels best between 15 and 35 °C."))
            }
        } else if (hottest != null && coldest != null) {
            val spread = hottest - coldest
            val max = hottest
            when {
                max >= 60 -> out += Finding(Level.DANGER, L("Baterija je zelo vroča", "The battery is very hot"),
                    L("Najvišja temperatura baterije je ${fmt(max, 0)} °C. Preverite, ali je ventilator za hlajenje baterije čist in prost.",
                        "The highest battery temperature is ${fmt(max, 0)} °C. Check that the battery cooling fan and its intake are clean and free."))
                max >= BATTERY_WARM_HYBRID || spread >= 8 -> out += Finding(Level.WARN, L("Temperatura baterije", "Battery temperature"),
                    L("Najvišja ${fmt(max, 0)} °C, razlika med tipali ${fmt(spread, 0)} °C. Zamašen dovod zraka za hlajenje (običajno ob zadnjem sedežu) baterijo pregreva.",
                        "Highest ${fmt(max, 0)} °C, difference between sensors ${fmt(spread, 0)} °C. A blocked cooling air intake (usually by the rear seat) overheats the battery."))
                else -> out += Finding(Level.OK, L("Temperatura baterije je v redu", "Battery temperature is fine"),
                    L("Najvišja ${fmt(max, 0)} °C, razlika med tipali ${fmt(spread, 0)} °C.",
                        "Highest ${fmt(max, 0)} °C, difference between sensors ${fmt(spread, 0)} °C."))
            }
        }
        val inv = listOfNotNull(d.motorInverterT, d.genInverterT, d.inverterCoolantT).maxOrNull()
        if (inv != null) out += when {
            inv >= 80 -> Finding(Level.DANGER, L("Pretvornik je zelo vroč", "The inverter is very hot"),
                L("${fmt(inv, 0)} °C. Preverite hladilno tekočino pretvornika in njeno črpalko.",
                    "${fmt(inv, 0)} °C. Check the inverter coolant and its pump."))
            inv >= INVERTER_WARM -> Finding(Level.WARN, L("Pretvornik je topel", "The inverter is warm"),
                L("${fmt(inv, 0)} °C – pri dolgem vzponu ali vročini je to običajno, sicer preverite hlajenje.",
                    "${fmt(inv, 0)} °C – normal on a long climb or in hot weather, otherwise check the cooling."))
            else -> Finding(Level.OK, L("Pretvornik je hladen", "The inverter is cool"),
                L("${fmt(inv, 0)} °C.", "${fmt(inv, 0)} °C."))
        }
        if (electric) d.socShown?.let { soc ->
            if (soc <= 10) out += Finding(Level.WARN, L("Baterija je skoraj prazna", "The battery is almost empty"),
                L("${fmt(soc, 0)} %. Čim prej napolnite; dolgo stanje pri nizki napolnjenosti bateriji škodi.",
                    "${fmt(soc, 0)} %. Charge soon; standing for long at a low charge harms the battery."))
            else if (soc > 90) out += Finding(Level.INFO, L("Baterija je skoraj polna", "The battery is almost full"),
                L("${fmt(soc, 0)} %. Za vsakdanjo rabo večina proizvajalcev priporoča polnjenje do 80 % (baterije LFP do 100 % vsaj enkrat na teden).",
                    "${fmt(soc, 0)} %. For daily use most makers recommend charging to 80 % (LFP batteries to 100 % at least once a week)."))
        }
        if (!electric) d.soc?.let { soc ->
            if (soc < 35 || soc > 85) out += Finding(Level.INFO, L("Napolnjenost baterije", "Battery charge"),
                L("${fmt(soc, 0)} %. Sistem baterijo običajno drži med 40 in 80 %; kratkotrajno odstopanje je normalno.",
                    "${fmt(soc, 0)} %. The system normally keeps the battery between 40 and 80 %; a short deviation is normal."))
        }
        return out
    }

    private fun fmt(v: Double, decimals: Int) = si.whitesmoke.obd.platform.formatNumber(v, decimals)
}

/** Kaj hibridni sklop trenutno počne (za dinamično sliko pretoka energije). */
enum class HybridMode { STOPPED, EV, ENGINE, ENGINE_AND_MOTOR, REGEN, CHARGING }

object HybridFlow {
    /** toliko moči baterija oddaja le med speljevanjem (klima in gretje porabita manj) – hitrost se bere redkeje */
    private const val PULLING_KW = 10.0

    /** Način iz toka baterije, obratov motorja in hitrosti. */
    fun mode(d: HybridData, engineRpm: Double?, speedKmh: Double?): HybridMode {
        val power = d.powerKw ?: 0.0
        val engineOn = (engineRpm ?: 0.0) > 400
        val moving = (speedKmh ?: 0.0) > 1 || (d.motorRpm ?: 0.0) > 50 || power > PULLING_KW
        return when {
            !moving && !engineOn -> HybridMode.STOPPED
            power < -1 && !engineOn -> HybridMode.REGEN
            power < -1 && engineOn -> if (moving && abs(d.regen ?: 0.0) > 0.5) HybridMode.REGEN else HybridMode.CHARGING
            engineOn && power > 1 -> HybridMode.ENGINE_AND_MOTOR
            engineOn -> HybridMode.ENGINE
            else -> HybridMode.EV
        }
    }

    /**
     * Električno vozilo: brez motorja z notranjim izgorevanjem. CHARGING = polni se med stanjem (priključen kabel),
     * REGEN = polni se med vožnjo.
     */
    fun electric(d: HybridData, speedKmh: Double?): HybridMode {
        val power = d.powerKw ?: 0.0
        val moving = (speedKmh ?: 0.0) > 1 || abs(d.motorRpm ?: 0.0) > 50 || power > PULLING_KW
        return when {
            power < -1 -> if (moving) HybridMode.REGEN else HybridMode.CHARGING
            moving -> HybridMode.EV
            else -> HybridMode.STOPPED
        }
    }
}
