package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.pid.PidCategory.AIR
import si.whitesmoke.obd.obd.pid.PidCategory.DRIVING
import si.whitesmoke.obd.obd.pid.PidCategory.ELECTRICAL
import si.whitesmoke.obd.obd.pid.PidCategory.EMISSIONS
import si.whitesmoke.obd.obd.pid.PidCategory.ENGINE
import si.whitesmoke.obd.obd.pid.PidCategory.FUEL
import si.whitesmoke.obd.obd.pid.PidCategory.LAMBDA
import si.whitesmoke.obd.obd.pid.PidCategory.STATUS
import si.whitesmoke.obd.obd.pid.PidCategory.TEMPERATURE
import si.whitesmoke.obd.obd.pid.PidCategory.TURBO
import si.whitesmoke.obd.obd.pid.Zone.COLD
import si.whitesmoke.obd.obd.pid.Zone.ELEVATED
import si.whitesmoke.obd.obd.pid.Zone.HIGH
import si.whitesmoke.obd.obd.pid.Zone.LOW
import si.whitesmoke.obd.obd.pid.Zone.NORMAL

/**
 * Razširjeni katalog: preostali standardni parametri Mode 01 po SAE J1979 / ISO 15031-5, ki jih lahko podpira
 * vozilo katere koli znamke (FS-PID-05). Večvrednostni PID-i (npr. 0x70 polnilni tlak A/B, 0x75 temperature
 * turbine, 0x78 temperature izpušnih plinov) imajo v bajtu A bitno masko prisotnih senzorjev; vrednost, katere bit
 * ni postavljen, se ne prikaže (NaN → ni podatka).
 *
 * Katere vrednosti vozilo res pošilja, je odvisno od krmilnika: starejši in bencinski motorji podpirajo manj,
 * novejši dizli (Euro 6) največ. Aplikacija prikaže samo podprte.
 */
internal object PidCatalogExtended {

    private const val INF = Double.POSITIVE_INFINITY
    private const val NAN = Double.NaN
    private fun z(vararg p: Pair<Double, Zone>) = p.map { ZoneLimit(it.first, it.second) }
    private fun u8(d: IntArray, i: Int) = d[i].toDouble()
    private fun u16(d: IntArray, i: Int) = (d[i] * 256 + d[i + 1]).toDouble()
    /** 65535 v večvrednostnih PID pomeni »ni podatka« (npr. hladno tipalo NOx), ne meritve */
    private fun w16(d: IntArray, i: Int) = u16(d, i).let { if (it == 65535.0) INF else it }
    /** razpon 0 pomeni »običajni razpon«, ne vrednosti 0 */
    private fun scale(d: IntArray, i: Int) = if (d[i] == 0) NAN else u8(d, i)
    private fun s16(d: IntArray, i: Int) = (d[i] * 256 + d[i + 1]).let { if (it >= 0x8000) it - 0x10000 else it }.toDouble()
    private fun pct(d: IntArray, i: Int) = d[i] * 100.0 / 255
    private fun trim(d: IntArray, i: Int) = (d[i] - 128) * 100.0 / 128

    /** vrednost samo, če je v bajtu A postavljen bit [n] (senzor obstaja) */
    private inline fun bit(d: IntArray, n: Int, v: () -> Double) = if ((d[0] shr n) and 1 == 1) v() else NAN

    /** kot [bit]; bit n+4 pomeni, da tipalo trenutno nima rezultata (npr. hladen senzor NOx) */
    private inline fun measured(d: IntArray, n: Int, v: () -> Double) = bit(d, n) { if ((d[0] shr (n + 4)) and 1 == 1) Double.POSITIVE_INFINITY else v() }

    private val EGT = z(850.0 to NORMAL, 950.0 to ELEVATED, INF to HIGH)
    private val TURBINE = z(800.0 to NORMAL, 950.0 to ELEVATED, INF to HIGH)
    private val CHARGE_AIR = z(60.0 to NORMAL, 80.0 to ELEVATED, INF to HIGH)
    private val COOLANT = z(60.0 to COLD, 106.0 to NORMAL, 112.0 to ELEVATED, INF to HIGH)
    private val INTAKE = z(55.0 to NORMAL, 70.0 to ELEVATED, INF to HIGH)
    private val TRIM = z(-15.0 to ELEVATED, 15.0 to NORMAL, INF to ELEVATED)

    private fun one(
        pid: Int, name: L, unit: String, desc: L, cat: PidCategory, min: Double, max: Double,
        decimals: Int = 0, bytes: Int = 1, zones: List<ZoneLimit> = emptyList(), decode: (IntArray) -> Double,
    ) = PidDef(pid, name, unit, desc, cat, min, max, decimals, bytes, zones, pid, decode)

    private fun sub(
        pid: Int, idx: Int, name: L, unit: String, desc: L, cat: PidCategory, min: Double, max: Double,
        decimals: Int = 0, bytes: Int = 1, zones: List<ZoneLimit> = emptyList(), decode: (IntArray) -> Double,
    ) = PidDef(PidKeys.sub(pid, idx), name, unit, desc, cat, min, max, decimals, bytes, zones, pid, decode)

    private val positions = listOf("B1 S1", "B1 S2", "B1 S3", "B1 S4", "B2 S1", "B2 S2", "B2 S3", "B2 S4")

    /** Lambda sonde 0x14–0x1B (ozkopasovne), 0x24–0x2B in 0x34–0x3B (širokopasovne). */
    private fun oxygen(): List<PidDef> = positions.flatMapIndexed { i, pos ->
        val narrow = 0x14 + i
        val wideV = 0x24 + i
        val wideI = 0x34 + i
        listOf(
            sub(narrow, 0, L("Lambda sonda $pos – napetost", "O₂ sensor $pos – voltage"), "V",
                L("Napetost ozkopasovne lambda sonde (B = banka valjev, S = položaj; S1 pred katalizatorjem). Pred katalizatorjem hitro niha med 0,1 in 0,9 V, za njim je bolj mirna (~0,6–0,7 V).",
                    "Narrow-band O₂ sensor voltage (B = bank, S = position; S1 before the catalyst). Before the catalyst it switches 0.1–0.9 V; after it stays steadier."),
                LAMBDA, 0.0, 1.275, 3) { u8(it, 0) / 200 },
            sub(narrow, 1, L("Lambda sonda $pos – korekcija goriva", "O₂ sensor $pos – fuel trim"), "%",
                L("Kratkoročna korekcija goriva, povezana s to lambda sondo. Normalno med −10 in +10 %.",
                    "Short-term fuel trim associated with this O₂ sensor. Normally −10 to +10 %."),
                LAMBDA, -100.0, 100.0, 1, bytes = 2, zones = TRIM) { if (it[1] == 0xFF) NAN else trim(it, 1) },
            sub(wideV, 0, L("Širokopasovna lambda $pos – lambda", "Wide-band O₂ $pos – lambda"), "λ",
                L("Izmerjeno razmerje zrak/gorivo (lambda). 1,00 je idealno; pod 1 bogata, nad 1 revna mešanica (dizli pogosto 1,5–4).",
                    "Measured air-fuel equivalence ratio. 1.00 is ideal; below 1 rich, above 1 lean (diesels often 1.5–4)."),
                LAMBDA, 0.0, 2.0, 3, bytes = 2) { u16(it, 0) * 2 / 65536 },
            sub(wideV, 1, L("Širokopasovna lambda $pos – napetost", "Wide-band O₂ $pos – voltage"), "V",
                L("Napetost širokopasovne lambda sonde; uporabna predvsem za primerjavo med sondami.",
                    "Wide-band O₂ sensor voltage; mainly useful for comparing sensors."),
                LAMBDA, 0.0, 8.0, 3, bytes = 4) { u16(it, 2) * 8 / 65536 },
            sub(wideI, 0, L("Širokopasovna lambda $pos (tok) – lambda", "Wide-band O₂ $pos (current) – lambda"), "λ",
                L("Izmerjeno razmerje zrak/gorivo (lambda) sonde, ki meri s tokom. 1,00 je idealno razmerje.",
                    "Measured air-fuel equivalence ratio from a current-type sensor. 1.00 is ideal."),
                LAMBDA, 0.0, 2.0, 3, bytes = 2) { u16(it, 0) * 2 / 65536 },
            sub(wideI, 1, L("Širokopasovna lambda $pos – tok", "Wide-band O₂ $pos – current"), "mA",
                L("Črpalni tok širokopasovne sonde. Okoli 0 mA pri lambda 1, pozitiven pri revni, negativen pri bogati mešanici.",
                    "Pump current of the wide-band sensor: ~0 mA at lambda 1, positive lean, negative rich."),
                LAMBDA, -128.0, 128.0, 2, bytes = 4) { u16(it, 2) / 256 - 128 },
        )
    }

    private fun egt(pid: Int, bank: Int): List<PidDef> = (0..3).map { i ->
        sub(pid, i, L("Temperatura izpušnih plinov B$bank S${i + 1}", "Exhaust gas temperature B$bank S${i + 1}"), "°C",
            L("Temperatura izpušnih plinov (EGT) na tipalu ${i + 1} banke $bank. S1 je najbližje motorju (pred turbino ali katalizatorjem). " +
                "Med vožnjo običajno 300–700 °C, pri polni obremenitvi bencinskega motorja do ~950 °C; dizli praviloma pod ~750 °C.",
                "Exhaust gas temperature (EGT) at sensor ${i + 1}, bank $bank. S1 is closest to the engine. Typically 300–700 °C while driving; petrol at full load up to ~950 °C."),
            EMISSIONS, -40.0, 1200.0, 1, bytes = 3 + 2 * i, zones = EGT) { d -> bit(d, i) { u16(d, 1 + 2 * i) / 10 - 40 } }
    }

    private fun turboTemps(pid: Int, t: String): List<PidDef> = listOf(
        sub(pid, 0, L("Turbo $t – temperatura na vstopu kompresorja", "Turbo $t – compressor inlet temperature"), "°C",
            L("Temperatura zraka pred kompresorjem turbine – približno zunanja temperatura.",
                "Air temperature before the turbo compressor – roughly ambient."),
            TURBO, -40.0, 100.0, bytes = 2) { d -> bit(d, 0) { u8(d, 1) - 40 } },
        sub(pid, 1, L("Turbo $t – temperatura za kompresorjem", "Turbo $t – compressor outlet temperature"), "°C",
            L("Temperatura stisnjenega zraka za kompresorjem, pred hladilnikom polnilnega zraka. Pod obremenitvijo 80–180 °C.",
                "Compressed air temperature after the compressor, before the intercooler. 80–180 °C under load."),
            TURBO, -40.0, 215.0, bytes = 3) { d -> bit(d, 1) { u8(d, 2) - 40 } },
        sub(pid, 2, L("Turbo $t – temperatura na vstopu turbine", "Turbo $t – turbine inlet temperature"), "°C",
            L("Temperatura izpušnih plinov pred turbino. Pod obremenitvijo 500–900 °C; po vožnji pod polno obremenitvijo pustite motor kratko v prostem teku, da se turbina ohladi.",
                "Exhaust temperature before the turbine. 500–900 °C under load; idle briefly after hard driving to let the turbo cool."),
            TURBO, -40.0, 1200.0, 1, bytes = 5, zones = TURBINE) { d -> bit(d, 2) { w16(d, 3) / 10 - 40 } },
        sub(pid, 3, L("Turbo $t – temperatura za turbino", "Turbo $t – turbine outlet temperature"), "°C",
            L("Temperatura izpušnih plinov za turbino; običajno 100–250 °C nižja kot pred njo.",
                "Exhaust temperature after the turbine; usually 100–250 °C lower than before it."),
            TURBO, -40.0, 1200.0, 1, bytes = 7, zones = TURBINE) { d -> bit(d, 3) { w16(d, 5) / 10 - 40 } },
    )

    val all: List<PidDef> = listOf(
        // ------------------------------------------------------------------ gorivo
        one(0x22, L("Tlak goriva (glede na kolektor)", "Fuel rail pressure (relative to vacuum)"), "kPa",
            L("Tlak goriva v razdelilnem vodu glede na podtlak v sesalnem kolektorju. Bencinski motorji z vbrizgom v kolektor: ~250–400 kPa.",
                "Fuel rail pressure relative to manifold vacuum. Port-injected petrol: ~250–400 kPa."),
            FUEL, 0.0, 5200.0, 1, bytes = 2) { u16(it, 0) * 0.079 },
        one(0x2E, L("Odzračevanje rezervoarja (EVAP)", "Commanded evaporative purge"), "%",
            L("Kako zelo krmilnik odpira ventil za odvod hlapov goriva iz posode z aktivnim ogljem v motor.",
                "How far the ECU opens the purge valve that feeds fuel vapour from the charcoal canister into the engine."),
            EMISSIONS, 0.0, 100.0) { pct(it, 0) },
        one(0x32, L("Tlak hlapov goriva (EVAP)", "Evap system vapour pressure"), "Pa",
            L("Tlak v sistemu za zajem hlapov goriva. Blizu 0 Pa; večja odstopanja lahko pomenijo netesen pokrovček posode.",
                "Pressure in the fuel vapour system. Near 0 Pa; larger deviations may mean a loose fuel cap."),
            EMISSIONS, -8192.0, 8192.0, 1, bytes = 2) { s16(it, 0) / 4 },
        one(0x52, L("Delež etanola v gorivu", "Ethanol fuel percentage"), "%",
            L("Delež etanola v gorivu, kot ga oceni krmilnik (vozila Flex-Fuel). Bencin E10 ima do 10 %.",
                "Ethanol share in the fuel as estimated by the ECU (flex-fuel cars). E10 petrol has up to 10 %."),
            FUEL, 0.0, 100.0) { pct(it, 0) },
        one(0x53, L("Absolutni tlak hlapov (EVAP)", "Absolute evap vapour pressure"), "kPa",
            L("Absolutni tlak v sistemu za zajem hlapov goriva; približno enak zračnemu tlaku okolice.",
                "Absolute pressure in the fuel vapour system; close to ambient air pressure."),
            EMISSIONS, 0.0, 330.0, 2, bytes = 2) { u16(it, 0) / 200 },
        one(0x54, L("Tlak hlapov goriva (EVAP, razširjen)", "Evap vapour pressure (wide range)"), "Pa",
            L("Tlak v sistemu za zajem hlapov goriva z večjim razponom. Blizu 0 Pa je normalno.",
                "Fuel vapour system pressure with a wider range. Near 0 Pa is normal."),
            EMISSIONS, -32768.0, 32767.0, bytes = 2) { s16(it, 0) },
        one(0x55, L("Kratkoročna korekcija sekundarne lambde (banka 1)", "Short-term secondary O₂ trim (bank 1)"), "%",
            L("Popravek goriva, ki ga krmilnik dela na podlagi lambda sonde za katalizatorjem. Normalno blizu 0 %.",
                "Fuel correction based on the post-catalyst O₂ sensor. Normally near 0 %."),
            LAMBDA, -100.0, 100.0, 1, zones = TRIM) { trim(it, 0) },
        one(0x56, L("Dolgoročna korekcija sekundarne lambde (banka 1)", "Long-term secondary O₂ trim (bank 1)"), "%",
            L("Naučeni popravek goriva na podlagi lambda sonde za katalizatorjem. Normalno blizu 0 %.",
                "Learned fuel correction based on the post-catalyst O₂ sensor. Normally near 0 %."),
            LAMBDA, -100.0, 100.0, 1, zones = TRIM) { trim(it, 0) },
        one(0x57, L("Kratkoročna korekcija sekundarne lambde (banka 2)", "Short-term secondary O₂ trim (bank 2)"), "%",
            L("Kot pri banki 1, za drugo vrsto valjev (motorji V6/V8).", "As bank 1, for the second cylinder bank (V engines)."),
            LAMBDA, -100.0, 100.0, 1, zones = TRIM) { trim(it, 0) },
        one(0x58, L("Dolgoročna korekcija sekundarne lambde (banka 2)", "Long-term secondary O₂ trim (bank 2)"), "%",
            L("Kot pri banki 1, za drugo vrsto valjev (motorji V6/V8).", "As bank 1, for the second cylinder bank (V engines)."),
            LAMBDA, -100.0, 100.0, 1, zones = TRIM) { trim(it, 0) },
        one(0x59, L("Absolutni tlak goriva v vodu", "Fuel rail absolute pressure"), "kPa",
            L("Absolutni tlak goriva v visokotlačnem vodu. Dizli (common rail) v prostem teku ~25.000–35.000 kPa, pod obremenitvijo do 200.000 kPa (2.000 bar).",
                "Absolute fuel rail pressure. Common-rail diesel idle ~25,000–35,000 kPa, up to 200,000 kPa under load."),
            FUEL, 0.0, 250000.0, bytes = 2) { u16(it, 0) * 10 },
        one(0x5D, L("Trenutek vbrizga goriva", "Fuel injection timing"), "°",
            L("Kot ročične gredi, pri katerem se začne vbrizg goriva (glede na zgornjo mrtvo lego). Negativno = po ZML.",
                "Crank angle at which fuel injection starts, relative to top dead centre. Negative = after TDC."),
            FUEL, -210.0, 302.0, 2, bytes = 2) { u16(it, 0) / 128 - 210 },
        one(0x9D, L("Poraba goriva (masni pretok)", "Engine fuel rate (mass)"), "g/s",
            L("Koliko gramov goriva na sekundo porabi motor. V prostem teku manjših motorjev ~0,1–0,3 g/s.",
                "Grams of fuel per second used by the engine. Small engines at idle ~0.1–0.3 g/s."),
            FUEL, 0.0, 100.0, 2, bytes = 2) { u16(it, 0) / 50 },
        one(0xA2, L("Gorivo na vbrizg", "Cylinder fuel rate"), "mg/takt",
            L("Masa goriva, vbrizgana v valj v enem delovnem taktu. V prostem teku nekaj mg, pod polno obremenitvijo 40–80 mg.",
                "Fuel mass injected per cylinder stroke. A few mg at idle, 40–80 mg at full load."),
            FUEL, 0.0, 2048.0, 1, bytes = 2) { u16(it, 0) / 32 },
        sub(0x6D, 0, L("Zahtevani tlak goriva v vodu", "Commanded fuel rail pressure"), "kPa",
            L("Tlak goriva, ki ga zahteva krmilnik. Primerjajte z dejanskim: večje odstopanje lahko pomeni šibko visokotlačno črpalko.",
                "Fuel rail pressure requested by the ECU. Compare with actual: a large gap can mean a weak high-pressure pump."),
            FUEL, 0.0, 250000.0, bytes = 3) { d -> bit(d, 0) { w16(d, 1) * 10 } },
        sub(0x6D, 1, L("Dejanski tlak goriva v vodu", "Actual fuel rail pressure"), "kPa",
            L("Izmerjeni tlak goriva v visokotlačnem vodu (common rail / neposredni vbrizg).",
                "Measured fuel pressure in the high-pressure rail (common rail / direct injection)."),
            FUEL, 0.0, 250000.0, bytes = 5) { d -> bit(d, 1) { w16(d, 3) * 10 } },
        sub(0x6D, 2, L("Temperatura goriva v vodu", "Fuel rail temperature"), "°C",
            L("Temperatura goriva v visokotlačnem vodu. Običajno 30–80 °C.", "Fuel temperature in the high-pressure rail. Typically 30–80 °C."),
            TEMPERATURE, -40.0, 215.0, bytes = 6) { d -> bit(d, 2) { u8(d, 5) - 40 } },
        sub(0x6E, 0, L("Zahtevani tlak vbrizga", "Commanded injection control pressure"), "kPa",
            L("Zahtevani krmilni tlak vbrizga (predvsem dizli s hidravličnimi šobami).",
                "Commanded injection control pressure (mainly diesels with hydraulic injectors)."),
            FUEL, 0.0, 655350.0, bytes = 3) { d -> bit(d, 0) { w16(d, 1) * 10 } },
        sub(0x6E, 1, L("Dejanski tlak vbrizga", "Injection control pressure"), "kPa",
            L("Izmerjeni krmilni tlak vbrizga (predvsem dizli s hidravličnimi šobami).",
                "Measured injection control pressure (mainly diesels with hydraulic injectors)."),
            FUEL, 0.0, 655350.0, bytes = 5) { d -> bit(d, 1) { w16(d, 3) * 10 } },

        // ------------------------------------------------------------------ zrak, dušilna loputa, pedal
        sub(0x66, 0, L("Pretok zraka (MAF) A", "Mass air flow sensor A"), "g/s",
            L("Masa zraka, ki gre v motor vsako sekundo, izmerjena s tipalom A (natančnejši zapis kot PID 0x10).",
                "Mass of air per second entering the engine, sensor A (higher resolution than PID 0x10)."),
            AIR, 0.0, 2048.0, 2, bytes = 3) { d -> bit(d, 0) { w16(d, 1) / 32 } },
        sub(0x66, 1, L("Pretok zraka (MAF) B", "Mass air flow sensor B"), "g/s",
            L("Masa zraka na sekundo, izmerjena z drugim tipalom (motorji z dvema sesalnima vodoma).",
                "Mass air flow from the second sensor (engines with two intake paths)."),
            AIR, 0.0, 2048.0, 2, bytes = 5) { d -> bit(d, 1) { w16(d, 3) / 32 } },
        one(0x47, L("Absolutni položaj lopute B", "Absolute throttle position B"), "%",
            L("Drugo (rezervno) tipalo položaja dušilne lopute. Mora slediti tipalu A.",
                "Second (redundant) throttle position sensor. Should track sensor A."),
            ENGINE, 0.0, 100.0) { pct(it, 0) },
        one(0x48, L("Absolutni položaj lopute C", "Absolute throttle position C"), "%",
            L("Tretje tipalo položaja dušilne lopute (le pri nekaterih vozilih).", "Third throttle position sensor (some cars only)."),
            ENGINE, 0.0, 100.0) { pct(it, 0) },
        one(0x4A, L("Položaj pedala za plin E", "Accelerator pedal position E"), "%",
            L("Drugo tipalo pedala za plin. Ima drugačno območje kot tipalo D; obe skupaj krmilnik uporablja za preverjanje.",
                "Second accelerator pedal sensor; different range from sensor D, used for cross-checking."),
            DRIVING, 0.0, 100.0) { pct(it, 0) },
        one(0x4B, L("Položaj pedala za plin F", "Accelerator pedal position F"), "%",
            L("Tretje tipalo pedala za plin (le pri nekaterih vozilih).", "Third accelerator pedal sensor (some cars only)."),
            DRIVING, 0.0, 100.0) { pct(it, 0) },
        one(0x8D, L("Absolutni položaj lopute G", "Throttle position G"), "%",
            L("Dodatno tipalo položaja dušilne lopute (le pri nekaterih vozilih).", "Additional throttle position sensor (some cars only)."),
            ENGINE, 0.0, 100.0) { pct(it, 0) },
        sub(0x6A, 0, L("Zahtevana loputa sesalnega zraka (dizel)", "Commanded diesel intake air flow"), "%",
            L("Kako zelo krmilnik zapira loputo sesalnega zraka pri dizlu (npr. za EGR ali mehko ustavitev motorja).",
                "How far the ECU commands the diesel intake air flap (e.g. for EGR or smooth shutdown)."),
            AIR, 0.0, 100.0, bytes = 2) { d -> bit(d, 0) { pct(d, 1) } },
        sub(0x6A, 1, L("Položaj lopute sesalnega zraka (dizel)", "Diesel intake air flow position"), "%",
            L("Dejanski relativni položaj lopute sesalnega zraka pri dizlu.", "Actual relative position of the diesel intake air flap."),
            AIR, 0.0, 100.0, bytes = 3) { d -> bit(d, 1) { pct(d, 2) } },
        sub(0x6C, 0, L("Zahtevana dušilna loputa A", "Commanded throttle actuator A"), "%",
            L("Kako zelo krmilnik odpira elektronsko dušilno loputo A.", "How far the ECU opens electronic throttle A."),
            ENGINE, 0.0, 100.0, bytes = 2) { d -> bit(d, 0) { pct(d, 1) } },
        sub(0x6C, 1, L("Relativni položaj dušilne lopute A", "Relative throttle position A"), "%",
            L("Dejanski položaj dušilne lopute A glede na naučen zaprt položaj.", "Actual throttle A position relative to its learned closed position."),
            ENGINE, 0.0, 100.0, bytes = 3) { d -> bit(d, 1) { pct(d, 2) } },

        // ------------------------------------------------------------------ temperature
        one(0x3F, L("Temperatura katalizatorja (B2 S2)", "Catalyst temperature (B2 S2)"), "°C",
            L("Temperatura za katalizatorjem druge vrste valjev (motorji V6/V8).", "Temperature after the catalyst of the second bank (V engines)."),
            TEMPERATURE, -40.0, 1000.0, 1, bytes = 2, zones = z(300.0 to COLD, 850.0 to NORMAL, 950.0 to ELEVATED, INF to HIGH)) { u16(it, 0) / 10 - 40 },
        sub(0x67, 0, L("Temperatura hladilne tekočine – tipalo 1", "Engine coolant temperature sensor 1"), "°C",
            L("Temperatura hladilne tekočine, izmerjena s prvim tipalom (pri motorjih z več tipali). Ogret motor 85–105 °C.",
                "Coolant temperature from sensor 1 (engines with several sensors). Warm engine 85–105 °C."),
            TEMPERATURE, -40.0, 215.0, bytes = 2, zones = COOLANT) { d -> bit(d, 0) { u8(d, 1) - 40 } },
        sub(0x67, 1, L("Temperatura hladilne tekočine – tipalo 2", "Engine coolant temperature sensor 2"), "°C",
            L("Temperatura hladilne tekočine na drugem mestu (npr. na izstopu iz hladilnika). Razlika do tipala 1 kaže delovanje hladilnika.",
                "Coolant temperature at a second point (e.g. radiator outlet). The difference to sensor 1 shows radiator operation."),
            TEMPERATURE, -40.0, 215.0, bytes = 3, zones = COOLANT) { d -> bit(d, 1) { u8(d, 2) - 40 } },
        sub(0x68, 0, L("Temperatura sesalnega zraka – tipalo 1", "Intake air temperature sensor 1"), "°C",
            L("Temperatura zraka v sesalnem sistemu, prvo tipalo (npr. pred turbino ali v ohišju filtra).",
                "Intake air temperature, sensor 1 (e.g. before the turbo or in the air filter box)."),
            TEMPERATURE, -40.0, 215.0, bytes = 2, zones = INTAKE) { d -> bit(d, 0) { u8(d, 1) - 40 } },
        sub(0x68, 1, L("Temperatura sesalnega zraka – tipalo 2", "Intake air temperature sensor 2"), "°C",
            L("Temperatura zraka v sesalnem sistemu, drugo tipalo (pogosto v sesalnem kolektorju za hladilnikom polnilnega zraka).",
                "Intake air temperature, sensor 2 (often in the manifold after the intercooler)."),
            TEMPERATURE, -40.0, 215.0, bytes = 3, zones = INTAKE) { d -> bit(d, 1) { u8(d, 2) - 40 } },
        sub(0x6B, 0, L("Temperatura EGR", "EGR temperature"), "°C",
            L("Temperatura izpušnih plinov v vodu za povratek (EGR), za hladilnikom EGR. Dizli običajno 100–300 °C.",
                "Temperature in the EGR path after the EGR cooler. Diesels typically 100–300 °C."),
            TEMPERATURE, -40.0, 215.0, bytes = 2) { d -> bit(d, 0) { u8(d, 1) - 40 } },
        one(0x84, L("Temperatura površine kolektorja", "Manifold surface temperature"), "°C",
            L("Temperatura površine sesalnega (ali izpušnega) kolektorja, kot jo poroča krmilnik.",
                "Surface temperature of the manifold as reported by the ECU."),
            TEMPERATURE, -40.0, 215.0) { u8(it, 0) - 40 },

        // ------------------------------------------------------------------ turbo in polnilni tlak
        sub(0x6F, 0, L("Tlak na vstopu kompresorja A", "Turbo compressor inlet pressure A"), "kPa",
            L("Absolutni tlak zraka pred kompresorjem turbine. Malo pod zračnim tlakom; večji padec pomeni zamašen zračni filter.",
                "Absolute air pressure before the turbo compressor. Slightly below ambient; a bigger drop means a clogged air filter."),
            TURBO, 0.0, 255.0, bytes = 2) { d -> bit(d, 0) { u8(d, 1) } },
        sub(0x6F, 1, L("Tlak na vstopu kompresorja B", "Turbo compressor inlet pressure B"), "kPa",
            L("Absolutni tlak zraka pred kompresorjem druge turbine (motorji z dvema turbinama).",
                "Absolute air pressure before the second turbo compressor (twin-turbo engines)."),
            TURBO, 0.0, 255.0, bytes = 3) { d -> bit(d, 1) { u8(d, 2) } },
        sub(0x70, 0, L("Zahtevani polnilni tlak A", "Commanded boost pressure A"), "kPa",
            L("Absolutni polnilni tlak, ki ga zahteva krmilnik. Nadtlak = ta vrednost − zračni tlak (~100 kPa); 100 kPa = 1 bar. " +
                "Če dejanski tlak dolgo ne doseže zahtevanega, lahko pušča cev polnilnega zraka ali je težava s turbino.",
                "Absolute boost pressure requested by the ECU. Boost = this − ambient (~100 kPa); 100 kPa = 1 bar. If actual stays well below, check for leaks."),
            TURBO, 0.0, 400.0, 1, bytes = 3) { d -> bit(d, 0) { w16(d, 1) / 32 } },
        sub(0x70, 1, L("Polnilni tlak A (absolutni)", "Boost pressure A (absolute)"), "kPa",
            L("Izmerjeni absolutni tlak za turbino (pred motorjem). V prostem teku ~100 kPa (brez nadtlaka), pri polnem plinu " +
                "turbo motorjev 180–280 kPa (0,8–1,8 bar nadtlaka).",
                "Measured absolute boost pressure. ~100 kPa at idle (no boost), 180–280 kPa at full throttle on turbo engines (0.8–1.8 bar boost)."),
            TURBO, 0.0, 400.0, 1, bytes = 5) { d -> bit(d, 1) { w16(d, 3) / 32 } },
        sub(0x70, 2, L("Zahtevani polnilni tlak B", "Commanded boost pressure B"), "kPa",
            L("Zahtevani absolutni polnilni tlak druge turbine (motorji z dvema turbinama ali dvostopenjskim polnjenjem).",
                "Commanded absolute boost pressure of the second turbo (twin or two-stage turbo)."),
            TURBO, 0.0, 400.0, 1, bytes = 7) { d -> bit(d, 3) { w16(d, 5) / 32 } },
        sub(0x70, 3, L("Polnilni tlak B (absolutni)", "Boost pressure B (absolute)"), "kPa",
            L("Izmerjeni absolutni polnilni tlak druge turbine.", "Measured absolute boost pressure of the second turbo."),
            TURBO, 0.0, 400.0, 1, bytes = 9) { d -> bit(d, 4) { w16(d, 7) / 32 } },
        sub(0x71, 0, L("Zahtevani položaj lopatic turbine (VGT)", "Commanded VGT position"), "%",
            L("Kako zelo krmilnik zapira lopatice turbine s spremenljivo geometrijo (VGT). Bolj zaprte = hitrejši odziv in več tlaka pri nizkih vrtljajih.",
                "How far the ECU closes the variable-geometry turbo vanes. More closed = faster response and more boost at low rpm."),
            TURBO, 0.0, 100.0, bytes = 2) { d -> bit(d, 0) { pct(d, 1) } },
        sub(0x71, 1, L("Položaj lopatic turbine (VGT)", "VGT position"), "%",
            L("Dejanski položaj lopatic turbine s spremenljivo geometrijo. Če ne sledi zahtevanemu, se lopatice lahko zatikajo (saje).",
                "Actual vane position. If it does not follow the commanded value, the vanes may be sticking (soot)."),
            TURBO, 0.0, 100.0, bytes = 3) { d -> bit(d, 1) { pct(d, 2) } },
        sub(0x72, 0, L("Zahtevani položaj obvodnega ventila (wastegate)", "Commanded wastegate position"), "%",
            L("Kako zelo krmilnik odpira obvodni ventil turbine (wastegate), ki omejuje polnilni tlak.",
                "How far the ECU opens the wastegate, which limits boost pressure."),
            TURBO, 0.0, 100.0, bytes = 2) { d -> bit(d, 0) { pct(d, 1) } },
        sub(0x72, 1, L("Položaj obvodnega ventila (wastegate)", "Wastegate position"), "%",
            L("Dejanski položaj obvodnega ventila turbine.", "Actual wastegate position."),
            TURBO, 0.0, 100.0, bytes = 3) { d -> bit(d, 1) { pct(d, 2) } },
        sub(0x74, 0, L("Vrtljaji turbine A", "Turbocharger A speed"), "RPM",
            L("Hitrost vrtenja turbine. V prostem teku nekaj 10.000 RPM, pod polno obremenitvijo 150.000–250.000 RPM.",
                "Turbo shaft speed. Tens of thousands of rpm at idle, 150,000–250,000 rpm at full load."),
            TURBO, 0.0, 300000.0, bytes = 3) { d -> bit(d, 0) { w16(d, 1) * 10 } },
        sub(0x74, 1, L("Vrtljaji turbine B", "Turbocharger B speed"), "RPM",
            L("Hitrost vrtenja druge turbine (motorji z dvema turbinama).", "Speed of the second turbo (twin-turbo engines)."),
            TURBO, 0.0, 300000.0, bytes = 5) { d -> bit(d, 1) { w16(d, 3) * 10 } },
    ) + turboTemps(0x75, "A") + turboTemps(0x76, "B") + listOf(
        sub(0x77, 0, L("Temperatura polnilnega zraka (za hladilnikom) 1", "Charge air cooler temperature 1"), "°C",
            L("Temperatura stisnjenega zraka za hladilnikom polnilnega zraka (intercooler). Le nekaj stopinj nad zunanjo pomeni dobro hlajenje; nad ~70 °C motor izgublja moč.",
                "Air temperature after the intercooler. A few degrees above ambient means good cooling; above ~70 °C power drops."),
            TURBO, -40.0, 215.0, bytes = 2, zones = CHARGE_AIR) { d -> bit(d, 0) { u8(d, 1) - 40 } },
        sub(0x77, 1, L("Temperatura polnilnega zraka (za hladilnikom) 2", "Charge air cooler temperature 2"), "°C",
            L("Temperatura polnilnega zraka na drugem tipalu (npr. pred hladilnikom ali v drugi veji).",
                "Charge air temperature at a second sensor (e.g. before the intercooler or second branch)."),
            TURBO, -40.0, 215.0, bytes = 3, zones = CHARGE_AIR) { d -> bit(d, 1) { u8(d, 2) - 40 } },
    ) + egt(0x78, 1) + egt(0x79, 2) + listOf(
        // ------------------------------------------------------------------ izpuh, DPF, NOx, AdBlue
        sub(0x73, 0, L("Tlak izpušnih plinov (banka 1)", "Exhaust pressure (bank 1)"), "kPa",
            L("Absolutni tlak v izpušnem sistemu (pred turbino ali filtrom). Visok tlak pri nizki obremenitvi lahko pomeni zamašen filter delcev.",
                "Absolute exhaust pressure (before turbo or filter). High pressure at low load may mean a clogged particulate filter."),
            EMISSIONS, 0.0, 655.0, 1, bytes = 3) { d -> bit(d, 0) { w16(d, 1) * 0.01 } },
        sub(0x73, 1, L("Tlak izpušnih plinov (banka 2)", "Exhaust pressure (bank 2)"), "kPa",
            L("Absolutni tlak v izpušnem sistemu druge vrste valjev.", "Absolute exhaust pressure of the second bank."),
            EMISSIONS, 0.0, 655.0, 1, bytes = 5) { d -> bit(d, 1) { w16(d, 3) * 0.01 } },
        sub(0x7A, 0, L("Diferenčni tlak filtra delcev (DPF)", "DPF differential pressure"), "kPa",
            L("Razlika tlaka pred in za filtrom trdnih delcev – merilo zamašenosti. Prazen filter v prostem teku pod ~1 kPa; " +
                "visoka vrednost pri mirni vožnji pomeni, da je potrebna regeneracija.",
                "Pressure drop across the particulate filter – a measure of soot load. An empty filter shows under ~1 kPa at idle."),
            EMISSIONS, -327.0, 327.0, 2, bytes = 3, zones = z(10.0 to NORMAL, 20.0 to ELEVATED, INF to HIGH)) { d -> bit(d, 0) { s16(d, 1) * 0.01 } },
        sub(0x7A, 1, L("Tlak pred filtrom delcev (DPF)", "DPF inlet pressure"), "kPa",
            L("Tlak izpušnih plinov pred filtrom trdnih delcev.", "Exhaust pressure before the particulate filter."),
            EMISSIONS, 0.0, 655.0, 2, bytes = 5) { d -> bit(d, 1) { w16(d, 3) * 0.01 } },
        sub(0x7A, 2, L("Tlak za filtrom delcev (DPF)", "DPF outlet pressure"), "kPa",
            L("Tlak izpušnih plinov za filtrom trdnih delcev.", "Exhaust pressure after the particulate filter."),
            EMISSIONS, 0.0, 655.0, 2, bytes = 7) { d -> bit(d, 2) { w16(d, 5) * 0.01 } },
        sub(0x7B, 0, L("Diferenčni tlak filtra delcev (banka 2)", "DPF differential pressure (bank 2)"), "kPa",
            L("Razlika tlaka čez filter trdnih delcev druge vrste valjev.", "Pressure drop across the second bank's particulate filter."),
            EMISSIONS, -327.0, 327.0, 2, bytes = 3) { d -> bit(d, 0) { s16(d, 1) * 0.01 } },
        sub(0x7C, 1, L("Temperatura za filtrom delcev (DPF)", "DPF outlet temperature"), "°C",
            L("Temperatura za filtrom trdnih delcev. Med regeneracijo je višja kot pred filtrom (saje izgorevajo).",
                "Temperature after the particulate filter. Higher than inlet during regeneration (soot burning)."),
            EMISSIONS, -40.0, 1000.0, 0, bytes = 5, zones = z(500.0 to NORMAL, 700.0 to ELEVATED, INF to HIGH)) { d -> bit(d, 1) { w16(d, 3) / 10 - 40 } },
        sub(0x83, 0, L("Koncentracija NOx – tipalo 1", "NOx concentration sensor 1"), "ppm",
            L("Količina dušikovih oksidov v izpuhu pred sistemom SCR (AdBlue). Pod obremenitvijo dizla nekaj sto ppm.",
                "Nitrogen oxides in the exhaust before the SCR (AdBlue) system. A few hundred ppm under load on a diesel."),
            EMISSIONS, 0.0, 3000.0, bytes = 3) { d -> measured(d, 0) { w16(d, 1) } },
        sub(0x83, 1, L("Koncentracija NOx – tipalo 2", "NOx concentration sensor 2"), "ppm",
            L("Dušikovi oksidi za sistemom SCR. Pri delujočem AdBlue sistemu bistveno nižje kot na tipalu 1 (pogosto pod 50 ppm).",
                "NOx after the SCR system. With working AdBlue much lower than sensor 1 (often below 50 ppm)."),
            EMISSIONS, 0.0, 3000.0, bytes = 5) { d -> measured(d, 1) { w16(d, 3) } },
        sub(0x85, 0, L("Poraba AdBlue", "Average reagent (AdBlue) consumption"), "L/h",
            L("Povprečna poraba raztopine sečnine (AdBlue) za čiščenje dušikovih oksidov. Običajno nekaj % porabe goriva.",
                "Average urea solution (AdBlue) consumption; usually a few % of fuel use."),
            EMISSIONS, 0.0, 300.0, 3, bytes = 3) { d -> bit(d, 0) { w16(d, 1) * 0.005 } },
        sub(0x85, 2, L("Nivo AdBlue v posodi", "Reagent (AdBlue) tank level"), "%",
            L("Koliko raztopine AdBlue je še v posodi. Ko zmanjka, vozilo po opozorilih ne bo več vžgalo – pravočasno dolijte.",
                "AdBlue left in the tank. When empty, the car will not restart after warnings – refill in time."),
            EMISSIONS, 0.0, 100.0, bytes = 6, zones = z(10.0 to LOW, INF to NORMAL)) { d -> bit(d, 2) { pct(d, 5) } },
        // 0x8B (od 2.1.4): stanje čiščenja filtra delcev; zapis po javnih tabelah SAE J1979 (DashLogic) – preizkusno
        sub(0x8B, 0, L("Regeneracija filtra delcev (DPF)", "DPF regeneration"), "",
            L("1 = filter delcev se prav zdaj čisti (saje izgorevajo pri 550–650 °C), 0 = ne. Med regeneracijo vožnje po možnosti ne " +
                "prekinjajte – pogosto prekinjene regeneracije zamašijo filter.",
                "1 = the particulate filter is cleaning itself right now (soot burns at 550–650 °C), 0 = not. If you can, do not stop " +
                    "the car during regeneration – frequently interrupted regenerations clog the filter."),
            EMISSIONS, 0.0, 1.0, bytes = 2, zones = z(0.5 to NORMAL, INF to ELEVATED)) { d -> bit(d, 0) { (d[1] and 1).toDouble() } },
        sub(0x8B, 1, L("Zapolnjenost filtra delcev (DPF)", "DPF load (regeneration trigger)"), "%",
            L("Kako blizu je naslednja regeneracija, kot jo izračuna krmilnik: 0 % = filter je pravkar očiščen, 100 % = krmilnik " +
                "bo sprožil čiščenje.",
                "How close the next regeneration is, as calculated by the ECU: 0 % = just cleaned, 100 % = the ECU will start cleaning."),
            EMISSIONS, 0.0, 100.0, bytes = 3) { d -> bit(d, 4) { pct(d, 2) } },
        sub(0x8B, 2, L("Povprečna razdalja med regeneracijami", "Average distance between DPF regenerations"), "km",
            L("Koliko kilometrov v povprečju mine med dvema čiščenjema filtra. Pri mestni vožnji na kratke razdalje se krajša.",
                "Average kilometres between two filter cleanings. It gets shorter with short city trips."),
            EMISSIONS, 0.0, 65535.0, bytes = 7) { d -> bit(d, 6) { w16(d, 5) } },
        // 0x65 (od 2.1.4): lučka grelnih svečk pri dizlih
        sub(0x65, 0, L("Lučka grelnih svečk", "Glow plug lamp"), "",
            L("1 = sveti lučka grelnih svečk (dizel se pred vžigom ogreva), 0 = ugasnjena. Počakajte, da ugasne, nato vžgite.",
                "1 = the glow plug lamp is on (the diesel is pre-heating), 0 = off. Wait until it goes out, then start."),
            ENGINE, 0.0, 1.0, bytes = 2) { d -> bit(d, 3) { ((d[1] shr 3) and 1).toDouble() } },
        sub(0x86, 0, L("Trdni delci (PM) – tipalo", "Particulate matter sensor"), "mg/m³",
            L("Koncentracija trdnih delcev za filtrom delcev. Pri brezhibnem filtru blizu 0.",
                "Particle concentration after the particulate filter. Near 0 with an intact filter."),
            EMISSIONS, 0.0, 800.0, 2, bytes = 3) { d -> bit(d, 0) { w16(d, 1) / 80 } },
        one(0x9E, L("Pretok izpušnih plinov", "Engine exhaust flow rate"), "kg/h",
            L("Masa izpušnih plinov na uro. V prostem teku nekaj 10 kg/h, pod polno obremenitvijo več sto kg/h.",
                "Exhaust gas mass per hour. Tens of kg/h at idle, hundreds under full load."),
            EMISSIONS, 0.0, 13000.0, 1, bytes = 2) { u16(it, 0) / 5 },
        one(0x2D, L("Napaka EGR", "EGR error"), "%",
            L("Odstopanje dejanskega odprtja ventila EGR od zahtevanega. Blizu 0 % je normalno.",
                "Deviation of actual EGR valve opening from the commanded value. Near 0 % is normal."),
            EMISSIONS, -100.0, 100.0, 1, zones = TRIM) { u8(it, 0) * 100 / 128 - 100 },
        sub(0x69, 0, L("Zahtevani EGR (A)", "Commanded EGR A"), "%",
            L("Kako zelo krmilnik odpira ventil EGR A (natančnejši zapis kot PID 0x2C).", "Commanded EGR valve A opening (higher resolution than PID 0x2C)."),
            EMISSIONS, 0.0, 100.0, bytes = 2) { d -> bit(d, 0) { pct(d, 1) } },
        sub(0x69, 1, L("Dejanski EGR (A)", "Actual EGR A"), "%",
            L("Dejanski položaj ventila EGR A. Če ne sledi zahtevanemu, je ventil lahko zamašen s sajami.",
                "Actual EGR valve A position. If it does not follow the commanded value, the valve may be clogged with soot."),
            EMISSIONS, 0.0, 100.0, bytes = 3) { d -> bit(d, 1) { pct(d, 2) } },
        sub(0x69, 2, L("Napaka EGR (A)", "EGR A error"), "%",
            L("Odstopanje ventila EGR A od zahtevanega položaja. Blizu 0 % je normalno.", "EGR valve A deviation from the commanded position. Near 0 % is normal."),
            EMISSIONS, -100.0, 100.0, 1, bytes = 4, zones = TRIM) { d -> bit(d, 2) { trim(d, 3) } },

        // ------------------------------------------------------------------ motor, vožnja, stanje
        one(0x8E, L("Navor trenja motorja", "Engine friction torque"), "%",
            L("Navor, ki ga motor porabi za lastno trenje in pomožne naprave, v % referenčnega navora.",
                "Torque the engine loses to friction and accessories, as % of reference torque."),
            ENGINE, -125.0, 130.0) { u8(it, 0) - 125 },
        sub(0xA4, 0, L("Trenutna prestava", "Transmission actual gear"), "",
            L("Prestava, v kateri je menjalnik (le vozila, ki to sporočajo; pogosto samodejni menjalniki). 0 = prosto.",
                "Gear currently engaged (only cars that report it, often automatics). 0 = neutral."),
            DRIVING, 0.0, 15.0, bytes = 2) { d -> bit(d, 0) { (d[1] shr 4).toDouble() } },
        sub(0xA4, 1, L("Prestavno razmerje", "Transmission gear ratio"), "",
            L("Prestavno razmerje trenutne prestave (npr. 3,5 v prvi, 0,7 v najvišji).", "Ratio of the current gear (e.g. 3.5 in first, 0.7 in top gear)."),
            DRIVING, 0.0, 10.0, 3, bytes = 4) { d -> bit(d, 1) { w16(d, 2) / 1000 } },
        one(0x5B, L("Napolnjenost visokonapetostne baterije", "High-voltage battery charge"), "%",
            L("Preostala napolnjenost visokonapetostne baterije hibridnega ali električnega vozila (SAE J1979: »remaining life« pomeni napolnjenost, ne zdravja baterije).",
                "Remaining charge of the high-voltage battery of a hybrid or electric car (SAE J1979 calls it »remaining life«, but it is the charge, not battery health)."),
            ELECTRICAL, 0.0, 100.0, zones = z(15.0 to LOW, INF to NORMAL)) { pct(it, 0) },
        one(0x30, L("Ogrevanja od brisanja napak", "Warm-ups since codes cleared"), "",
            L("Kolikokrat se je motor ogrel od zadnjega brisanja napak. Majhno število pomeni, da so bile napake nedavno izbrisane.",
                "How many warm-up cycles since codes were last cleared. A small number means a recent reset."),
            STATUS, 0.0, 255.0) { u8(it, 0) },
        one(0x4D, L("Čas z lučko napake", "Time run with MIL on"), "min",
            L("Koliko minut je motor deloval, odkar sveti lučka za napako motorja.", "Minutes the engine has run while the check-engine light was on."),
            STATUS, 0.0, 65535.0, bytes = 2, zones = z(0.5 to NORMAL, INF to ELEVATED)) { u16(it, 0) },
        one(0x4E, L("Čas od brisanja napak", "Time since codes cleared"), "min",
            L("Koliko minut je motor deloval od zadnjega brisanja napak.", "Engine run time in minutes since codes were last cleared."),
            STATUS, 0.0, 65535.0, bytes = 2) { u16(it, 0) },
        sub(0x7F, 0, L("Skupni čas delovanja motorja", "Total engine run time"), "h",
            L("Skupno število ur delovanja motorja, kot ga hrani krmilnik (novejša vozila).", "Total engine operating hours stored by the ECU (newer cars)."),
            STATUS, 0.0, 1_200_000.0, 1, bytes = 5) { d ->
            bit(d, 0) { ((d[1].toLong() shl 24) + (d[2] shl 16) + (d[3] shl 8) + d[4]).toDouble() / 3600 }
        },
        // ------------------------------------------------------------------ dodatni standardni PID-i (1.2.0)
        sub(0x03, 0, L("Krmiljenje mešanice (banka 1)", "Fuel system status (bank 1)"), "",
            L("Kako krmilnik vodi mešanico: 1 = odprta zanka (hladen motor), 2 = zaprta zanka z lambda sondo (normalno " +
                "ogret motor), 4 = odprta zanka zaradi obremenitve ali zaviranja z motorjem, 8 = odprta zanka zaradi napake, " +
                "16 = zaprta zanka z napako sonde. Pri ogretem motorju in enakomerni vožnji pričakujemo 2.",
                "How the ECU controls the mixture: 1 = open loop (cold), 2 = closed loop with O₂ sensor (normal when warm), " +
                    "4 = open loop due to load or engine braking, 8 = open loop due to a fault, 16 = closed loop with sensor fault."),
            FUEL, 0.0, 16.0, zones = z(7.5 to NORMAL, INF to ELEVATED)) { u8(it, 0) },
        one(0x1E, L("Pomožni odjem moči (PTO)", "Power take-off (PTO)"), "",
            L("1 = vklopljen pomožni odjem moči (npr. hidravlika na delovnem vozilu), 0 = izklopljen.",
                "1 = power take-off engaged (e.g. hydraulics on a work vehicle), 0 = off."),
            STATUS, 0.0, 1.0) { (it[0] and 1).toDouble() },
        sub(0x4F, 0, L("Največja lambda (razpon)", "Maximum equivalence ratio (scale)"), "",
            L("Največja vrednost lambde, ki jo krmilnik sporoča (merilo za širokopasovne sonde).", "Maximum lambda value the ECU can report (scale for wide-band sensors)."),
            LAMBDA, 0.0, 255.0) { scale(it, 0) },
        sub(0x4F, 1, L("Največja napetost lambda sonde (razpon)", "Maximum O₂ sensor voltage (scale)"), "V",
            L("Merilo za napetost širokopasovnih lambda sond.", "Scale for wide-band O₂ sensor voltage."),
            LAMBDA, 0.0, 255.0, bytes = 2) { scale(it, 1) },
        sub(0x4F, 3, L("Največji tlak v kolektorju (razpon)", "Maximum manifold pressure (scale)"), "kPa",
            L("Največji tlak v sesalnem kolektorju, ki ga zna krmilnik sporočiti (merilo za turbo motorje).",
                "Maximum intake manifold pressure the ECU can report (scale for turbo engines)."),
            AIR, 0.0, 2550.0, bytes = 4) { scale(it, 3) * 10 },
        one(0x50, L("Največji pretok zraka (razpon)", "Maximum MAF (scale)"), "g/s",
            L("Največji pretok zraka, ki ga zna krmilnik sporočiti (merilo merilnika MAF).", "Maximum air flow the ECU can report (MAF scale)."),
            AIR, 0.0, 2550.0) { scale(it, 0) * 10 },
        one(0x51, L("Vrsta goriva (po krmilniku)", "Fuel type (reported by ECU)"), "",
            L("Gorivo, kot ga sporoča krmilnik: 1 bencin, 2 metanol, 3 etanol, 4 dizel, 5 LPG, 6 CNG, 7 propan, 8 elektrika, " +
                "9–16 dvogorivni, 17–22 hibridni, 23 dvogorivni (dizel). Aplikacija ga uporabi, ko gorivo vozila ni vpisano.",
                "Fuel as reported by the ECU: 1 petrol, 2 methanol, 3 ethanol, 4 diesel, 5 LPG, 6 CNG, 7 propane, 8 electric, " +
                    "9–16 bi-fuel, 17–22 hybrid. Used when the vehicle's fuel is not entered."),
            STATUS, 0.0, 30.0) { u8(it, 0) },
        sub(0x64, 0, L("Navor v prostem teku (% referenčnega)", "Engine torque at idle (% of reference)"), "%",
            L("Del referenčnega navora, ki ga motor daje v prostem teku (točka 1 krivulje navora).", "Share of reference torque at idle (torque curve point 1)."),
            ENGINE, -125.0, 130.0) { u8(it, 0) - 125 },
        sub(0x64, 1, L("Navor – točka 2 (% referenčnega)", "Engine torque – point 2 (% of reference)"), "%",
            L("Točka 2 krivulje navora motorja, kot jo hrani krmilnik.", "Point 2 of the engine torque curve as stored by the ECU."),
            ENGINE, -125.0, 130.0, bytes = 2) { u8(it, 1) - 125 },
        sub(0x64, 2, L("Navor – točka 3 (% referenčnega)", "Engine torque – point 3 (% of reference)"), "%",
            L("Točka 3 krivulje navora motorja.", "Point 3 of the engine torque curve."),
            ENGINE, -125.0, 130.0, bytes = 3) { u8(it, 2) - 125 },
    ) + oxygen()
}
