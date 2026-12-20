package si.whitesmoke.obd.obd.modules

import si.whitesmoke.obd.i18n.L

/**
 * Napake vseh krmilnikov za različne znamke (FS-MOD-01, zahteva lastnika 20. 12. 2026): SAMO BRANJE z UDS
 * »ReadDTCInformation« (19 02 0D) na zaprtem seznamu naslovov; na naslovih standarda OBD (7E0–7E7) še Mode 03.
 * Brisanje, kodiranje in prilagoditve na teh krmilnikih niso dovoljeni.
 *
 * Naslovi 7E0–7E7 so določeni s standardom ISO 15765-4. Naslovi krmilnikov posameznih znamk so dejstva, ki jih
 * uporabljajo diagnostična orodja in javne zbirke (npr. OBDb, iz katere izhajajo že naslovi v BodyCatalog in
 * HvCatalog); proizvajalci jih ne objavljajo, zato je prikaz označen kot PREIZKUSNO. Krmilnik, ki se ne odzove, se
 * ne prikaže (FS-UI-15).
 *
 * [DiagModule.msPossible]: pri Fordu in Mazdi je krmilnik pri nekaterih letnikih na drugem vodilu (MS-CAN, priključka
 * 3 in 11), ki ga dosežejo le adapterji s čipom STN (npr. OBDLink MX+, ukaz STP53 – priročnik OBDLink FRPM). Poceni
 * klon ga ne doseže; aplikacija tedaj to pove in prikaže, kar dobi na glavnem vodilu.
 */
enum class ModuleKind(val label: L) {
    ENGINE(L("Motor", "Engine")),
    GEARBOX(L("Menjalnik", "Gearbox")),
    OBD_OTHER(L("Krmilnik OBD", "OBD control unit")),
    BRAKES(L("ABS / ESP (zavore in stabilnost)", "ABS / ESP (brakes and stability)")),
    AIRBAG(L("Zračne blazine (SRS)", "Airbags (SRS)")),
    STEERING(L("Servo volan", "Power steering")),
    CLUSTER(L("Instrumentna plošča", "Instrument cluster")),
    BODY(L("Elektronika karoserije", "Body electronics")),
    CLIMATE(L("Klimatska naprava", "Air conditioning")),
    GATEWAY(L("Prehod med vodili (gateway)", "Gateway")),
    DOOR_DRIVER(L("Vrata voznika", "Driver door")),
    DOOR_PASSENGER(L("Vrata sovoznika", "Passenger door")),
    AUDIO(L("Radio in zvok", "Audio")),
}

/** Vodilo, po katerem je bil krmilnik prebran. */
enum class ModuleBus { HS, MS }

data class DiagModule(
    val tx: String,
    val rx: String,
    val kind: ModuleKind,
    /** krmilnik je lahko tudi na vodilu MS-CAN (Ford, Mazda) */
    val msPossible: Boolean = false,
    val bus: ModuleBus = ModuleBus.HS,
) {
    /** naslov standarda OBD (7E0–7E7): tu je dovoljen tudi Mode 03 */
    val obd: Boolean get() = tx in ModuleCatalog.obdTx

    val label: L get() = if (kind == ModuleKind.OBD_OTHER) L("${kind.label.sl} $tx", "${kind.label.en} $tx") else kind.label
}

enum class ModuleFamily(val makes: List<String>, val modules: List<DiagModule>) {
    VAG(
        listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra"),
        listOf(
            DiagModule("710", "77A", ModuleKind.GATEWAY),
            DiagModule("713", "77D", ModuleKind.BRAKES),
            DiagModule("715", "77F", ModuleKind.AIRBAG),
            DiagModule("712", "77C", ModuleKind.STEERING),
            DiagModule("714", "77E", ModuleKind.CLUSTER),
            DiagModule("70E", "778", ModuleKind.BODY),
            DiagModule("746", "7B0", ModuleKind.CLIMATE),
        ),
    ),
    HYUNDAI_KIA(
        listOf("hyundai", "kia", "genesis"),
        listOf(
            DiagModule("7D1", "7D9", ModuleKind.BRAKES),
            DiagModule("7D2", "7DA", ModuleKind.AIRBAG),
            DiagModule("7C6", "7CE", ModuleKind.CLUSTER),
            DiagModule("7A0", "7A8", ModuleKind.BODY),
            DiagModule("7B3", "7BB", ModuleKind.CLIMATE),
        ),
    ),
    FORD_MAZDA(
        listOf("ford", "mazda", "lincoln"),
        listOf(
            DiagModule("760", "768", ModuleKind.BRAKES),
            DiagModule("737", "73F", ModuleKind.AIRBAG),
            DiagModule("730", "738", ModuleKind.STEERING),
            DiagModule("716", "71E", ModuleKind.GATEWAY),
            DiagModule("720", "728", ModuleKind.CLUSTER, msPossible = true),
            DiagModule("726", "72E", ModuleKind.BODY, msPossible = true),
            DiagModule("733", "73B", ModuleKind.CLIMATE, msPossible = true),
            DiagModule("727", "72F", ModuleKind.AUDIO, msPossible = true),
            DiagModule("740", "748", ModuleKind.DOOR_DRIVER, msPossible = true),
            DiagModule("741", "749", ModuleKind.DOOR_PASSENGER, msPossible = true),
        ),
    ),
    RENAULT(
        listOf("renault", "dacia"),
        listOf(
            DiagModule("740", "760", ModuleKind.BRAKES),
            DiagModule("752", "772", ModuleKind.AIRBAG),
            DiagModule("743", "763", ModuleKind.CLUSTER),
            DiagModule("745", "765", ModuleKind.BODY),
            DiagModule("744", "764", ModuleKind.CLIMATE),
        ),
    ),
    ;

    /** ali ima znamka krmilnike, ki so lahko na vodilu MS-CAN */
    val usesMsCan: Boolean get() = modules.any { it.msPossible }

    companion object {
        fun of(make: String?): ModuleFamily? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.replace('ë', 'e')?.ifEmpty { null } ?: return null
            return entries.firstOrNull { m in it.makes } ?: entries.firstOrNull { f -> f.makes.any { it.length > 3 && m.startsWith(it) } }
        }
    }
}

object ModuleCatalog {
    /** ISO 15765-4: fizični naslovi krmilnikov OBD na 11-bitnem CAN (odgovor = naslov + 8) */
    val obdTx = (0x7E0..0x7E7).map { it.toString(16).uppercase() }.toSet()

    val obd: List<DiagModule> = (0x7E0..0x7E7).map {
        val kind = when (it) { 0x7E0 -> ModuleKind.ENGINE; 0x7E1 -> ModuleKind.GEARBOX; else -> ModuleKind.OBD_OTHER }
        DiagModule(it.toString(16).uppercase(), (it + 8).toString(16).uppercase(), kind)
    }

    /** krmilniki za znamko [family] (Toyota / Lexus imata svoj seznam – ToyotaEcu) */
    fun forFamily(family: ModuleFamily?): List<DiagModule> = obd + family?.modules.orEmpty()

    private val all: List<DiagModule> = obd + ModuleFamily.entries.flatMap { it.modules }

    /** vsi dovoljeni naslovi (CommandPolicy) */
    val headers: Set<String> = all.map { it.tx }.toSet()
    val receive: Set<String> = all.map { it.rx }.toSet()

    /** branje napak (UDS); na naslovih OBD še Mode 03 */
    const val READ_UDS = "19020D"
    const val READ_OBD = "03"

    /** izbira vodila MS-CAN (ISO 15765, 11 bitov, 125 kbit/s) na adapterjih s čipom STN; vrnitev z ATSP6/8 */
    const val MS_CAN = "STP53"

    /** Ali je [command] dovoljen na naslovu [header] iz tega kataloga. */
    fun allows(header: String, command: String): Boolean =
        header in headers && (command == READ_UDS || (command == READ_OBD && header in obdTx))
}
