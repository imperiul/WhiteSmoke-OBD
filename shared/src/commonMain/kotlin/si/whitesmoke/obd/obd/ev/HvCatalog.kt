package si.whitesmoke.obd.obd.ev

import si.whitesmoke.obd.i18n.L

/**
 * Električna in hibridna vozila različnih znamk (FS-EV-01, zahteva lastnika 12. 12. 2026): zaprt seznam krmilnikov in
 * ukazov BRANJA (Mode 21, 22 in trije standardni PID-i Mode 01). Nič se ne zapisuje, briše ali nastavlja.
 *
 * Naslovi, identifikatorji in zapis vrednosti so dejstva, ki jih zbira skupnost; vir za preverjanje je javna zbirka
 * OBDb (github.com/OBDb) – uporabljena so le dejstva, datoteke niso prepisane. Proizvajalci jih ne objavljajo, zato so
 * podatki v aplikaciji označeni kot PREIZKUSNO. Toyota / Lexus ima svoj katalog ([si.whitesmoke.obd.obd.toyota]).
 *
 * [CommandPolicy][si.whitesmoke.obd.obd.elm.CommandPolicy] dovoli le [HvCatalog.allowed] na natanko teh naslovih.
 */
enum class HvKey { SOC, SOC_DISPLAY, VOLT, AMP, RPM, MOTOR_T, INVERTER_T, TEMP_MAX, TEMP_MIN, TEMP_AVG, TEMP, SOH, KWH, AH, CELL_MAX, CELL_MIN,
    /** Toyotini starejši hibridi: navor, generator (MG1), inverter, dvig napetosti, območje polnjenja, ventilator, upornost blokov (mΩ) */
    TORQUE, GEN_RPM, GEN_TORQUE, GEN_T, GEN_INVERTER_T, COOLANT_T, CONVERTER_T, V_BOOST, SOC_MAX, SOC_MIN, FAN, BLOCK_R }

/**
 * Krmilnik: [header] gre v ATSH (3 znaki = 11-bitni naslov, 6 = 29-bitni brez prednosti), [priority] v ATCP (prvih
 * 5 bitov 29-bitnega naslova), [rx] v ATCRA. [flow] = odgovor iz več okvirov potrebuje izrecno potrditev (ATFC…),
 * ker naslov odgovora ni po običajnem pravilu (poslani + 8). [ext] = razširjeni naslov (prvi bajt sporočila, ATCEA) in
 * [tester] = naslov testerja v odgovoru (ATTA) – BMW in Toyotin krmilnik karoserije.
 */
data class HvEcu(
    val header: String, val rx: String, val priority: String? = null, val flow: Boolean = false,
    val ext: String? = null, val tester: String? = null,
) {
    val extended: Boolean get() = header.length == 6

    /** naslov v ukazu ATFCSH: pri 29 bitih zahteva ELM327 celih osem znakov (s prednostjo), sicer ga zavrne */
    val flowId: String get() = if (extended) (priority ?: "18") + header else header

    /**
     * Ali mora adapter dobiti naslov za potrditev večokvirnega odgovora. Sam jo pošlje le na običajni par naslovov (odgovor
     * = naslov + 8 oziroma 18DAF1xx); pri ostalih (npr. 710 → 77A, 17FC0076 → 17FE0076) bi krmilnik poslal le prvi okvir.
     */
    val confirm: Boolean get() = flow || if (extended) rx != "18DAF1" + header.substring(2, 4) else rx.toInt(16) != header.toInt(16) + 8
}

/**
 * Ena vrednost v odgovoru: [bit] in [len] štejeta od prvega podatkovnega bajta (za »62 DID« oz. »61 LID«),
 * vrednost = surovo × [mul] + [add]; [little] = najprej nižji bajt. [size] = dovoljena dolžina podatkov (isti ukaz ima pri različnih letnikih drug zapis).
 */
data class HvField(
    val key: HvKey, val bit: Int, val len: Int, val mul: Double = 1.0, val add: Double = 0.0, val signed: Boolean = false,
    val size: IntRange = 0..4095, val little: Boolean = false,
)

/** Zaporedne napetosti celic: [block] določa vrstni red, kadar pridejo z več ukazi. */
data class HvCells(val block: Int, val bit: Int, val len: Int, val count: Int, val mul: Double,
    /** bloki baterije NiMH (več celic skupaj), ne posamezne celice */
    val blocks: Boolean = false)

/** [fast] = bere se vsak krog, sicer redko. [ecu] null = privzeti naslov OBD (standardni PID-i). */
class HvCommand(val ecu: HvEcu?, val cmd: String, val fast: Boolean, val fields: List<HvField> = emptyList(), val cells: HvCells? = null)

/** Različica zapisa; pri znamki se ob povezavi preizkusijo po vrsti, obvelja prva, ki vrne smiselno vrednost. */
class HvVariant(
    val id: String,
    /** modeli, pri katerih je zapis znan (za prikaz uporabniku) */
    val models: String,
    val commands: List<HvCommand>,
    /** +1 = pozitiven tok pomeni praznjenje; −1 = obratno. Napačen predznak popravi [CurrentSign]. */
    val ampSign: Int = 1,
    val rearMotor: Boolean = false,
) {
    val fast get() = commands.filter { it.fast }
    val slow get() = commands.filter { !it.fast }
}

object HvCatalog {

    private fun f(key: HvKey, bit: Int, len: Int, mul: Double = 1.0, add: Double = 0.0, signed: Boolean = false, size: IntRange = 0..4095) =
        HvField(key, bit, len, mul, add, signed, size)
    private fun fast(e: HvEcu?, cmd: String, vararg fs: HvField) = HvCommand(e, cmd, true, fs.toList())
    private fun slow(e: HvEcu?, cmd: String, vararg fs: HvField) = HvCommand(e, cmd, false, fs.toList())
    private fun cells(e: HvEcu, cmd: String, block: Int, bit: Int, len: Int, count: Int, mul: Double, vararg fs: HvField) =
        HvCommand(e, cmd, false, fs.toList(), HvCells(block, bit, len, count, mul))

    // ---------------------------------------------------------------------------------- Hyundai / Kia / Genesis
    private val hkBms = HvEcu("7E4", "7EC")
    private val hkMotor = HvEcu("7E3", "7EB") // le starejši hibridi
    private val hkMain = arrayOf(
        f(HvKey.SOC, 32, 8, 0.5), f(HvKey.AMP, 80, 16, 0.1, signed = true), f(HvKey.VOLT, 96, 16, 0.1),
        f(HvKey.TEMP_MAX, 112, 8, signed = true), f(HvKey.TEMP_MIN, 120, 8, signed = true),
        f(HvKey.TEMP, 128, 8, signed = true), f(HvKey.TEMP, 136, 8, signed = true),
        f(HvKey.TEMP, 144, 8, signed = true), f(HvKey.TEMP, 152, 8, signed = true),
        f(HvKey.CELL_MAX, 184, 8, 0.02), f(HvKey.CELL_MIN, 200, 8, 0.02),
        f(HvKey.RPM, 424, 16, signed = true), f(HvKey.RPM, 440, 16, signed = true),
    )

    val hyundaiKia = HvVariant("HK-E", "Kona, Niro EV, Soul EV, IONIQ 5 / 6, EV6, EV9", listOf(
        fast(hkBms, "220101", *hkMain),
        cells(hkBms, "220102", 0, 32, 8, 32, 0.02), cells(hkBms, "220103", 1, 32, 8, 32, 0.02), cells(hkBms, "220104", 2, 32, 8, 32, 0.02),
        slow(hkBms, "220105", f(HvKey.SOH, 200, 16, 0.1), f(HvKey.SOC_DISPLAY, 248, 8, 0.5)),
        cells(hkBms, "22010A", 3, 32, 8, 32, 0.02), cells(hkBms, "22010B", 4, 32, 8, 32, 0.02), cells(hkBms, "22010C", 5, 32, 8, 32, 0.02),
    ))

    /** starejši zapis (KWP, Mode 21): hibridi in prvi električni */
    val hyundaiKiaOld = HvVariant("HK-H", "Ioniq, Niro, Tucson / Sportage Hybrid, Optima", listOf(
        fast(hkBms, "2101", *hkMain.filter { it.key != HvKey.TEMP && it.key != HvKey.RPM }.toTypedArray()),
        fast(hkMotor, "2102", f(HvKey.RPM, 32, 16, signed = true)),
        cells(hkBms, "2102", 0, 32, 8, 32, 0.02), cells(hkBms, "2103", 1, 32, 8, 32, 0.02), cells(hkBms, "2104", 2, 32, 8, 32, 0.02),
        slow(hkBms, "2105", f(HvKey.SOH, 280, 16, 0.1), f(HvKey.SOC_DISPLAY, 304, 8, 0.5)),
    ))

    // --------------------------------------------------------------------------------------------- VW skupina
    private val mebBms = HvEcu("FC007B", "17FE007B", "17")
    private val mebDrive = HvEcu("FC0076", "17FE0076", "17")
    val vwMeb = HvVariant("VW-MEB", "ID.3 / 4 / 5 / 7 / Buzz, Enyaq, Elroq, Born, Q4 e-tron", listOf(
        fast(mebBms, "22028C", f(HvKey.SOC_DISPLAY, 0, 8, 20.4 / 46, -6.4)),
        fast(mebBms, "221E3B", f(HvKey.VOLT, 0, 16, 0.25)),
        fast(mebBms, "221E3E", f(HvKey.AMP, 0, 32, 0.01, -1500.0)),
        fast(mebDrive, "223DF8", f(HvKey.RPM, 0, 16, 0.5, signed = true)),
        slow(mebBms, "221E33", f(HvKey.CELL_MAX, 0, 16, 1.0 / 4096)), slow(mebBms, "221E34", f(HvKey.CELL_MIN, 0, 16, 1.0 / 4096)),
        slow(mebBms, "221E0E", f(HvKey.TEMP_MAX, 0, 16, 1.0 / 64, signed = true)), slow(mebBms, "221E0F", f(HvKey.TEMP_MIN, 0, 16, 1.0 / 64, signed = true)),
        slow(mebBms, "222A0B", f(HvKey.TEMP_AVG, 0, 8, 0.5, -40.0)),
    ), ampSign = -1, rearMotor = true)

    private val mqbBms = HvEcu("7E5", "7ED")
    private val mqbGateway = HvEcu("710", "77A")
    val vwMqb = HvVariant("VW-MQB", "e-Golf, e-up! / Citigo / Mii, GTE / iV (PHEV)", listOf(
        fast(mqbBms, "22028C", f(HvKey.SOC, 0, 8, 100.0 / 255)),
        fast(mqbBms, "221E3B", f(HvKey.VOLT, 0, 16, 0.25)),
        fast(mqbBms, "221E3D", f(HvKey.AMP, 0, 16, -0.25, 512.0)),
        slow(mqbBms, "221E33", f(HvKey.CELL_MAX, 0, 16, 1.0 / 4096)), slow(mqbBms, "221E34", f(HvKey.CELL_MIN, 0, 16, 1.0 / 4096)),
        slow(mqbBms, "221E0E", f(HvKey.TEMP_MAX, 0, 16, 1.0 / 64, signed = true)), slow(mqbBms, "221E0F", f(HvKey.TEMP_MIN, 0, 16, 1.0 / 64, signed = true)),
        slow(mqbGateway, "222AB8", f(HvKey.KWH, 16, 16, 0.025)),
    ))

    // ------------------------------------------------------------------------------------------------- Nissan
    private val leafBms = HvEcu("79B", "7BB", flow = true)
    val leaf = HvVariant("NI-LEAF", "Leaf, e-NV200", listOf(
        fast(leafBms, "2101",
            f(HvKey.AMP, 0, 32, 1.0 / 1024, signed = true), f(HvKey.VOLT, 144, 16, 0.01),
            f(HvKey.SOC, 232, 24, 1.0 / 10_000, size = 32..45), f(HvKey.AH, 264, 24, 1.0 / 10_000, size = 36..45),
            f(HvKey.SOC, 248, 24, 1.0 / 8190, -17.0, size = 46..4095), f(HvKey.AH, 280, 24, 1.0 / 10_000, size = 46..4095)),
        cells(leafBms, "2102", 0, 0, 16, 96, 0.001),
        slow(leafBms, "2104", f(HvKey.TEMP, 16, 8, signed = true), f(HvKey.TEMP, 40, 8, signed = true), f(HvKey.TEMP, 88, 8, signed = true)),
        slow(leafBms, "2161", f(HvKey.SOH, 16, 16, 0.01)),
    ))

    // ------------------------------------------------------------------- Renault / Dacia / Nissan Ariya (29-bitno)
    private val rnBms = HvEcu("DADBF1", "18DAF1DB", "18")
    private val rnMain = HvEcu("DADAF1", "18DAF1DA", "18")
    val renaultNew = HvVariant("RN-29", "ZOE (2019→), Megane / Scenic E-Tech, Spring, Ariya", listOf(
        fast(rnBms, "229002", f(HvKey.SOC, 0, 16, 0.01)),
        fast(rnBms, "229001", f(HvKey.SOC_DISPLAY, 0, 16, 0.01)),
        fast(rnBms, "229005", f(HvKey.VOLT, 0, 16, 0.1)),
        fast(rnMain, "2220FE", f(HvKey.VOLT, 0, 16, 0.1)),
        fast(rnBms, "22925D", f(HvKey.AMP, 0, 16, -1.0 / 32, 1020.0)),
        slow(rnBms, "229003", f(HvKey.SOH, 0, 16, 0.01)),
        slow(rnBms, "229012", f(HvKey.TEMP_AVG, 0, 16, 1.0 / 16, -40.0)),
        slow(rnBms, "229007", f(HvKey.CELL_MAX, 0, 16, 1.0 / 1024)), slow(rnBms, "229009", f(HvKey.CELL_MIN, 0, 16, 1.0 / 1024)),
        slow(rnBms, "229013", f(HvKey.TEMP_MIN, 0, 16, 1.0 / 16, -40.0)), slow(rnBms, "229014", f(HvKey.TEMP_MAX, 0, 16, 1.0 / 16, -40.0)),
    ))

    private val zoeMain = HvEcu("7E4", "7EC")
    private val zoeBms = HvEcu("79B", "7BB", flow = true)
    val zoeOld = HvVariant("RN-11", "ZOE (→2019), Kangoo Z.E.", listOf(
        fast(zoeMain, "223203", f(HvKey.VOLT, 0, 16, 0.5)),
        fast(zoeMain, "223204", f(HvKey.AMP, 0, 16, 0.25, -8192.0)),
        fast(zoeMain, "222002", f(HvKey.SOC, 0, 16, 0.02)),
        cells(zoeBms, "2141", 0, 0, 16, 62, 0.001), cells(zoeBms, "2142", 1, 0, 16, 34, 0.001),
    ), ampSign = -1)

    /** hibrid e-POWER (Qashqai, X-Trail): baterija na istem naslovu, drugi identifikatorji */
    val nissanEPower = HvVariant("NI-EP", "Qashqai / X-Trail e-POWER", listOf(
        fast(rnBms, "22CF05", f(HvKey.VOLT, 0, 16, 0.01)),
        fast(rnBms, "22CF08", f(HvKey.AMP, 0, 16, 0.05, -1600.0)),
        slow(rnBms, "22CF06", f(HvKey.CELL_MAX, 0, 16, 0.001)), slow(rnBms, "22CF07", f(HvKey.CELL_MIN, 0, 16, 0.001)),
        fast(rnMain, "221254", f(HvKey.RPM, 0, 16, signed = true)),
        fast(null, "015B", f(HvKey.SOC, 0, 8, 100.0 / 255)),
    ))

    // ----------------------------------------------------------------------------------------------------- MG
    private fun mg(id: String, models: String, e: HvEcu, rear: Boolean) = HvVariant(id, models, listOf(
        fast(e, "22B046", f(HvKey.SOC, 0, 16, 0.1)),
        fast(e, "22B042", f(HvKey.VOLT, 0, 16, 0.25)),
        fast(e, "22B043", f(HvKey.AMP, 0, 16, 0.025, -1000.0)),
        slow(e, "22B056", f(HvKey.TEMP_AVG, 0, 8, 0.5, -40.0)),
        slow(e, "22B058", f(HvKey.CELL_MAX, 0, 16, 0.001)), slow(e, "22B059", f(HvKey.CELL_MIN, 0, 16, 0.001)),
        slow(e, "22B061", f(HvKey.SOH, 0, 16, 0.01)),
        fast(HvEcu("7E3", "7EB"), "22B402", f(HvKey.RPM, 0, 16, 1.0, -32_767.0)),
        slow(HvEcu("7E3", "7EB"), "22B405", f(HvKey.MOTOR_T, 0, 8, 1.0, -40.0)),
    ), rearMotor = rear)
    val mgNew = mg("MG-2", "MG4, MG5, ZS EV (2021→)", HvEcu("7E5", "7ED"), false)
    val mgOld = mg("MG-1", "ZS EV (→2021)", HvEcu("781", "789"), false)

    // --------------------------------------------------------------------- Stellantis (Peugeot, Citroën, DS, Opel)
    private val psaBms = HvEcu("6B4", "694", flow = true)
    val stellantis = HvVariant("ST-CMP", "e-208, e-2008, ë-C4, DS 3, Corsa, Mokka", listOf(
        fast(psaBms, "22D410", f(HvKey.SOC, 0, 16, 1.0 / 512)),
        fast(psaBms, "22D815", f(HvKey.VOLT, 0, 16, 1.0 / 16)),
        fast(psaBms, "22D816", f(HvKey.AMP, 0, 32, 1.0 / 64, -1200.0)),
        slow(psaBms, "22D860", f(HvKey.SOH, 8, 16, 1.0 / 16)),
        slow(psaBms, "22D865", f(HvKey.KWH, 0, 16, 1.0 / 64)),
        slow(psaBms, "22D86F", f(HvKey.CELL_MIN, 0, 16, 0.001)), slow(psaBms, "22D870", f(HvKey.CELL_MAX, 0, 16, 0.001)),
        slow(psaBms, "22D817", f(HvKey.TEMP_MAX, 0, 8, 1.0, -40.0)), slow(psaBms, "22D87D", f(HvKey.TEMP_MIN, 0, 8, 1.0, -40.0)),
    ))

    private val fiatBms = HvEcu("DA44F1", "18DAF144", "18")
    val fiat500e = HvVariant("ST-500E", "Fiat 500e (2020→)", listOf(
        fast(fiatBms, "22A010", f(HvKey.SOC, 24, 8, 20.0 / 51)),
        fast(fiatBms, "22A011", f(HvKey.VOLT, 0, 16, 0.1)),
        fast(fiatBms, "22A00A", f(HvKey.AMP, 0, 16, 0.05, -1638.4)),
        slow(fiatBms, "22A009", f(HvKey.CELL_MAX, 16, 16, 0.001), f(HvKey.CELL_MIN, 32, 16, 0.001),
            f(HvKey.TEMP_MAX, 64, 16, 1.0, -32_768.0), f(HvKey.TEMP_MIN, 80, 16, 1.0, -32_768.0)),
        slow(fiatBms, "22A029", f(HvKey.SOH, 0, 16, 1.0 / 655.35)),
    ))

    // --------------------------------------------------------------------------------------------------- Ford
    private val fordBms = HvEcu("7E4", "7EC")
    private val fordMotor = HvEcu("7E6", "7EE")
    private fun ford(id: String, models: String, amp: HvCommand) = HvVariant(id, models, listOf(
        fast(fordBms, "224801", f(HvKey.SOC, 0, 16, 1.0 / 500)),
        fast(fordBms, "22480D", f(HvKey.VOLT, 0, 16, 0.01)),
        amp,
        fast(fordMotor, "221E2C", f(HvKey.RPM, 0, 16, signed = true)),
        slow(fordBms, "224845", f(HvKey.SOC_DISPLAY, 0, 8, 0.5)),
        slow(fordBms, "224800", f(HvKey.TEMP_AVG, 0, 8, 1.0, -50.0)),
        slow(fordBms, "224848", f(HvKey.KWH, 0, 16, 1.0 / 500)),
        slow(fordBms, "22490C", f(HvKey.SOH, 0, 8, 0.5)),
    ))
    val fordEv = ford("FO-E", "Mustang Mach-E", fast(fordBms, "2248F9", f(HvKey.AMP, 0, 16, 0.1, signed = true)))
    val fordHybrid = ford("FO-H", "Kuga, Mondeo, C-Max (HEV, PHEV)", fast(fordBms, "22480B", f(HvKey.AMP, 0, 16, 0.02, signed = true)))

    // -------------------------------------------------------------------------------------- Chevrolet / Ampera-e
    private val gmBms = HvEcu("7E4", "7EC")
    val bolt = HvVariant("GM-BEV2", "Bolt EV / EUV, Ampera-e", listOf(
        fast(gmBms, "2243AF", f(HvKey.SOC, 0, 16, 100.0 / 65_535)),
        fast(gmBms, "22432D", f(HvKey.VOLT, 0, 16, 0.52)),
        fast(HvEcu("7E7", "7EF"), "2240D4", f(HvKey.AMP, 0, 16, 0.05, signed = true)),
        slow(gmBms, "228334", f(HvKey.SOC_DISPLAY, 0, 8, 100.0 / 255)),
        slow(gmBms, "224329", f(HvKey.CELL_MIN, 0, 16, 0.0006)), slow(gmBms, "22432B", f(HvKey.CELL_MAX, 0, 16, 0.0006)),
        slow(gmBms, "224349", f(HvKey.TEMP_MAX, 0, 8, 1.0, -40.0)), slow(gmBms, "22434A", f(HvKey.TEMP_MIN, 0, 8, 1.0, -40.0)),
    ))

    // ------------------------------------------------------------------------------------------- BYD, Volvo …
    private val bydBms = HvEcu("7E7", "7EF")
    val byd = HvVariant("BYD", "Atto 3, Dolphin, Seal, Seal U", listOf(
        fast(bydBms, "220005", f(HvKey.SOC, 0, 8)),
        fast(bydBms, "220008", HvField(HvKey.VOLT, 0, 16, little = true)),
        fast(bydBms, "220009", HvField(HvKey.AMP, 0, 16, 0.1, -500.0, little = true)),
        slow(bydBms, "220032", f(HvKey.TEMP_AVG, 0, 8, 1.0, -40.0)),
    ))

    private val volvoBms = HvEcu("D01635", "1EC6AE80", "1D")
    val volvo = HvVariant("VO-CMA", "XC40 / EX40, C40, Polestar 2", listOf(
        fast(volvoBms, "224801", f(HvKey.SOC, 0, 16, 1.0 / 500)),
        fast(volvoBms, "224803", f(HvKey.VOLT, 0, 16)),
        fast(volvoBms, "224802", f(HvKey.AMP, 0, 16, 0.1, signed = true)),
        slow(volvoBms, "22496D", f(HvKey.SOH, 0, 32, 0.01)),
        slow(volvoBms, "22491B", f(HvKey.TEMP_AVG, 0, 16, 0.01, -50.0)),
        slow(volvoBms, "224945", f(HvKey.TEMP_MAX, 8, 16, 0.01, -50.0)),
    ))

    private val mbBms = HvEcu("7E5", "7ED")
    val mercedes = HvVariant("MB-EQ", "EQA, EQB, EQC", listOf(
        fast(mbBms, "226050", f(HvKey.SOC, 0, 16, 0.01)),
        fast(mbBms, "226075", f(HvKey.VOLT, 0, 16, 0.025)),
        fast(mbBms, "226053", f(HvKey.AMP, 0, 16, 0.1, signed = true)),
    ))

    // -------------------------------------------------------------------------------------- hibridi drugih znamk
    private val hondaHv = HvEcu("DA01F1", "18DAF101", "18")
    val honda = HvVariant("HO-EHEV", "CR-V, Accord, Civic, HR-V, Jazz e:HEV", listOf(
        fast(hondaHv, "22202A", f(HvKey.SOC, 400, 8), f(HvKey.AMP, 456, 16, 0.02, signed = true), f(HvKey.VOLT, 488, 16, 0.05)),
    ))

    private val outlanderBms = HvEcu("761", "762", flow = true)
    val outlander = HvVariant("MI-PHEV", "Outlander PHEV, Eclipse Cross PHEV", listOf(
        fast(null, "015B", f(HvKey.SOC, 0, 8, 100.0 / 255)),
        slow(outlanderBms, "2101", f(HvKey.CELL_MAX, 16, 16, 0.001), f(HvKey.CELL_MIN, 40, 16, 0.001)),
    ))

    // --------------------------------------------------------------------------------- Toyota / Lexus do leta 2018
    private val tyHybrid = HvEcu("7E2", "7EA")

    /**
     * Hibridi Toyota / Lexus pred platformo TNGA (tretja generacija, približno 2010–2018): krmilnik hibrida je na naslovu
     * 7E2 in odgovarja na Mode 21, novejši pa na 7D2 z Mode 22 (ugotovljeno 27. 12. 2026 na Lexusu CT 200h 2011).
     * Baterija NiMH pošlje napetost in notranjo upornost vsakega bloka.
     */
    val toyotaOlder = HvVariant("TY-21", "Lexus CT 200h, ES 300h; Toyota Prius (2010–2015), Prius v / Prius+, Avalon Hybrid, RAV4 Hybrid", listOf(
        fast(tyHybrid, "2174", f(HvKey.VOLT, 40, 16, 0.5), f(HvKey.V_BOOST, 56, 16, 0.5), f(HvKey.CONVERTER_T, 0, 8, 1.0, -40.0)),
        fast(tyHybrid, "2198", f(HvKey.AMP, 0, 16, 0.01, -327.68), f(HvKey.SOC_MAX, 48, 8, 0.5), f(HvKey.SOC_MIN, 56, 8, 0.5)),
        fast(tyHybrid, "2162", f(HvKey.MOTOR_T, 0, 8, 1.0, -40.0), f(HvKey.RPM, 24, 16, 1.0, -32768.0)),
        fast(tyHybrid, "2168", f(HvKey.TORQUE, 0, 16, 0.125, -4096.0)),
        fast(null, "015B", f(HvKey.SOC, 0, 8, 100.0 / 255)),
        slow(tyHybrid, "2161", f(HvKey.GEN_T, 0, 8, 1.0, -40.0), f(HvKey.GEN_RPM, 24, 16, 1.0, -32768.0)),
        slow(tyHybrid, "2167", f(HvKey.GEN_TORQUE, 0, 16, 0.125, -4096.0)),
        slow(tyHybrid, "2170", f(HvKey.GEN_INVERTER_T, 0, 8, 1.0, -40.0)),
        slow(tyHybrid, "2171", f(HvKey.INVERTER_T, 0, 8, 1.0, -40.0)),
        slow(tyHybrid, "2175", f(HvKey.COOLANT_T, 24, 8, 1.0, -40.0)),
        HvCommand(tyHybrid, "2181", false, cells = HvCells(0, 0, 16, 20, 80.0 / 65535, blocks = true)),
        slow(tyHybrid, "2187", f(HvKey.TEMP, 16, 16, 255.9 / 65535, -50.0), f(HvKey.TEMP, 32, 16, 255.9 / 65535, -50.0), f(HvKey.TEMP, 48, 16, 255.9 / 65535, -50.0)),
        slow(tyHybrid, "218E", f(HvKey.FAN, 0, 8, 0.5)),
        slow(tyHybrid, "2195", *Array(20) { f(HvKey.BLOCK_R, it * 8, 8) }),
    ))

    /** Osnovni podatki za vsako znamko: standardni PID-i napolnjenosti, napetosti / toka in zdravja baterije. */
    val generic = HvVariant("STD", "OBD2", listOf(
        fast(null, "015B", f(HvKey.SOC, 0, 8, 100.0 / 255)),
        fast(null, "019A", f(HvKey.VOLT, 16, 16, 1.0 / 64), f(HvKey.AMP, 32, 16, 0.1, signed = true)),
        slow(null, "01B2", f(HvKey.SOH, 0, 8, 100.0 / 255)),
    ))

    val all = listOf(hyundaiKia, hyundaiKiaOld, vwMeb, vwMqb, leaf, renaultNew, zoeOld, nissanEPower, mgNew, mgOld, stellantis, fiat500e,
        fordEv, fordHybrid, bolt, byd, volvo, mercedes, honda, outlander, toyotaOlder, generic)

    private val addressed = all.flatMap { it.commands }.filter { it.ecu != null }

    /** dovoljeni ukazi po naslovu (ATSH) – CommandPolicy */
    val allowed: Map<String, Set<String>> = addressed.groupBy { it.ecu!!.header }.mapValues { (_, c) -> c.map { it.cmd }.toSet() }
    val receive: Set<String> = addressed.map { it.ecu!!.rx }.toSet()
    val flowHeaders: Set<String> = addressed.mapNotNull { it.ecu!!.takeIf { e -> e.confirm }?.flowId }.toSet()
    val priorities: Set<String> = addressed.mapNotNull { it.ecu!!.priority }.toSet()
}

/** Znamka oziroma skupina: samodejno po VIN ali profilu vozila, sicer jo izbere uporabnik. */
enum class HvFamily(val label: L, val makes: List<String>, val electric: List<HvVariant>, val hybrid: List<HvVariant>) {
    TOYOTA(L("Toyota / Lexus (hibrid)", "Toyota / Lexus (hybrid)"), listOf("toyota", "lexus"), emptyList(), listOf(HvCatalog.toyotaOlder)),
    HYUNDAI_KIA(same("Hyundai / Kia / Genesis"), listOf("hyundai", "kia", "genesis"),
        listOf(HvCatalog.hyundaiKia, HvCatalog.hyundaiKiaOld), listOf(HvCatalog.hyundaiKia, HvCatalog.hyundaiKiaOld)),
    VW(same("Volkswagen / Audi / Škoda / SEAT / Cupra"), listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra"),
        listOf(HvCatalog.vwMeb, HvCatalog.vwMqb), listOf(HvCatalog.vwMqb)),
    NISSAN(same("Nissan"), listOf("nissan"), listOf(HvCatalog.leaf, HvCatalog.renaultNew), listOf(HvCatalog.nissanEPower)),
    RENAULT(same("Renault / Dacia"), listOf("renault", "dacia"), listOf(HvCatalog.renaultNew, HvCatalog.zoeOld), emptyList()),
    MG(same("MG"), listOf("mg", "saic"), listOf(HvCatalog.mgNew, HvCatalog.mgOld), listOf(HvCatalog.mgNew)),
    STELLANTIS(same("Peugeot / Citroën / DS / Opel / Fiat"), listOf("peugeot", "citroen", "ds", "opel", "vauxhall", "fiat", "jeep", "alfa romeo"),
        listOf(HvCatalog.stellantis, HvCatalog.fiat500e, HvCatalog.bolt), listOf(HvCatalog.stellantis)),
    FORD(same("Ford"), listOf("ford"), listOf(HvCatalog.fordEv), listOf(HvCatalog.fordHybrid)),
    CHEVROLET(same("Chevrolet"), listOf("chevrolet"), listOf(HvCatalog.bolt), emptyList()),
    BYD(same("BYD"), listOf("byd"), listOf(HvCatalog.byd), listOf(HvCatalog.byd)),
    VOLVO(same("Volvo / Polestar"), listOf("volvo", "polestar"), listOf(HvCatalog.volvo), emptyList()),
    MERCEDES(same("Mercedes-Benz"), listOf("mercedes", "mercedes-benz"), listOf(HvCatalog.mercedes), emptyList()),
    HONDA(same("Honda"), listOf("honda"), emptyList(), listOf(HvCatalog.honda)),
    MITSUBISHI(same("Mitsubishi"), listOf("mitsubishi"), emptyList(), listOf(HvCatalog.outlander)),
    OTHER(L("Druga znamka – osnovni podatki", "Other make – basic data"), emptyList(), emptyList(), emptyList()),
    ;

    /** različice za preizkus ob povezavi; na koncu vedno standardni PID-i */
    fun variants(electricCar: Boolean): List<HvVariant> =
        if (this == TOYOTA) hybrid else (if (electricCar) electric else hybrid) + HvCatalog.generic

    /** ali za ta pogon obstaja razbran zapis znamke (sicer le osnovni podatki) */
    fun knows(electricCar: Boolean): Boolean = if (electricCar) electric.isNotEmpty() else this == TOYOTA || hybrid.isNotEmpty()

    companion object {
        fun of(make: String?): HvFamily? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.replace('ë', 'e')?.ifEmpty { null } ?: return null
            return entries.firstOrNull { m in it.makes } ?: entries.firstOrNull { f -> f.makes.any { it.length > 3 && m.startsWith(it) } }
        }
    }
}

private fun same(s: String) = L(s, s)
