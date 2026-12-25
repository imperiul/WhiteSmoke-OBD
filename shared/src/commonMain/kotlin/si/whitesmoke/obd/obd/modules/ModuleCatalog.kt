package si.whitesmoke.obd.obd.modules

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.ev.HvEcu
import si.whitesmoke.obd.obd.ev.HvFamily
import si.whitesmoke.obd.obd.toyota.ToyotaEcu

/**
 * Napake vseh krmilnikov za vse znamke (FS-MOD-01, zahtevi lastnika 20. in 25. 12. 2026): SAMO BRANJE z UDS
 * »ReadDTCInformation« (19 02 0D) na zaprtem seznamu naslovov; na naslovih standarda OBD še Mode 03.
 * Brisanje, kodiranje in prilagoditve na teh krmilnikih niso dovoljeni.
 *
 * Naslovi standarda ISO 15765-4: 7E0–7E7 (11 bitov) in 18DAxxF1 (29 bitov). Naslovi posameznih znamk so dejstva iz javnih
 * virov: opendbc (licenca MIT, naslovi, potrjeni na pravih vozilih) ter naslovi, ki jih že uporabljajo CarCatalog,
 * BodyCatalog in HvCatalog (OBDb). Ime krmilnika je zapisano le, kjer je potrjeno; vsi drugi se prikažejo z naslovom
 * (»Krmilnik 7A5«) – nič ugibanja. Prikaz je označen kot PREIZKUSNO; krmilnik, ki se ne odzove, se ne prikaže (FS-UI-15).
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
    MULTIMEDIA(L("Multimedija in povezljivost", "Multimedia and connectivity")),
    PARKING(L("Pomoč pri parkiranju", "Parking assistance")),
    CAMERA(L("Sprednja kamera", "Front camera")),
    RADAR(L("Sprednji radar", "Front radar")),
    CORNER_RADAR(L("Bočni radar", "Corner radar")),
    ASSIST(L("Asistenčni sistemi", "Driver assistance")),
    SHIFTER(L("Izbirnik prestav", "Gear selector")),
    BRAKE_BOOSTER(L("Električni ojačevalnik zavor", "Electric brake booster")),
    HUD(L("Projekcijski zaslon", "Head-up display")),
    HYBRID(L("Hibridni sistem", "Hybrid system")),
    HV_BATTERY(L("Visokonapetostna baterija", "High-voltage battery")),
    /** naslov je znan, ime ne */
    UNKNOWN(L("Krmilnik", "Control unit")),
}

/** Vodilo, po katerem je bil krmilnik prebran. */
enum class ModuleBus { HS, MS }

data class DiagModule(
    val ecu: HvEcu,
    val kind: ModuleKind,
    /** krmilnik je lahko tudi na vodilu MS-CAN (Ford, Mazda) */
    val msPossible: Boolean = false,
    val bus: ModuleBus = ModuleBus.HS,
) {
    val tx: String get() = ecu.header
    val rx: String get() = ecu.rx
    /** naslov, kot ga pozna mehanik: 7E0, 6F1/12, DA28F1 */
    val address: String get() = ecu.header + (ecu.ext?.let { "/$it" } ?: "")

    /** naslov standarda OBD: tu je dovoljen tudi Mode 03 */
    val obd: Boolean get() = ecu.ext == null && tx in ModuleCatalog.obdTx

    val label: L get() = if (kind == ModuleKind.OBD_OTHER || kind == ModuleKind.UNKNOWN) L("${kind.label.sl} $address", "${kind.label.en} $address") else kind.label
    /** ime z naslovom – za poročilo, kjer sta lahko dva krmilnika iste vrste */
    val title: L get() = if (kind == ModuleKind.OBD_OTHER || kind == ModuleKind.UNKNOWN) label else L("${label.sl} ($address)", "${label.en} ($address)")
}

/**
 * [named] = krmilniki s potrjenim imenom: »naslov/odgovor VRSTA«, »~« = lahko na MS-CAN, »odgovor//razširjeni« pri razširjenem
 * naslovu. Ostale naslove znamke dodajo katalogi podatkov ([modules]).
 */
enum class ModuleFamily(val makes: List<String>, named: String) {
    VAG(
        listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra", "porsche", "bentley", "lamborghini"),
        "710/77A GATEWAY, 713/77D BRAKES, 715/77F AIRBAG, 712/77C STEERING, 714/77E CLUSTER, 70E/778 BODY, 746/7B0 CLIMATE, " +
            "757/7C1 RADAR, 74F/7B9 CAMERA, 7E5/7ED HV_BATTERY, FC007B/17FE007B HV_BATTERY",
    ),
    HYUNDAI_KIA(
        listOf("hyundai", "kia", "genesis"),
        "7D1/7D9 BRAKES, 7D2/7DA AIRBAG, 7D4/7DC STEERING, 7C6/7CE CLUSTER, 7A0/7A8 BODY, 7B3/7BB CLIMATE, 7C4/7CC CAMERA, 7D0/7D8 RADAR, " +
            "7B7/7BF CORNER_RADAR, 730/738 ASSIST, 7B1/7B9 PARKING, 7E4/7EC HV_BATTERY",
    ),
    FORD_MAZDA(
        listOf("ford", "mazda", "lincoln"),
        "760/768 BRAKES, 737/73F AIRBAG, 730/738 STEERING, 716/71E GATEWAY, 706/70E CAMERA, 764/76C RADAR, 732/73A SHIFTER, 720/728 CLUSTER ~, " +
            "726/72E BODY ~, 733/73B CLIMATE ~, 727/72F AUDIO ~, 7D0/7D8 MULTIMEDIA ~, 736/73E PARKING ~, 740/748 DOOR_DRIVER ~, 741/749 DOOR_PASSENGER ~, 7E4/7EC HV_BATTERY",
    ),
    RENAULT(
        listOf("renault", "dacia", "alpine"),
        "740/760 BRAKES, 752/772 AIRBAG, 743/763 CLUSTER, 745/765 BODY, 744/764 CLIMATE, DADBF1/18DAF1DB HV_BATTERY, 79B/7BB HV_BATTERY",
    ),
    FCA(
        listOf("fiat", "jeep", "alfa romeo", "abarth", "lancia", "chrysler", "dodge", "ram", "maserati"),
        "747/4C7 BRAKES, 744/4C4 AIRBAG, 75A/4DA STEERING, 761/4E1 STEERING, 742/4C2 CLUSTER, 753/4D3 RADAR, 7E2/7EA HYBRID, " +
            "DA10F1/18DAF110 ENGINE, DA18F1/18DAF118 GEARBOX, DA28F1/18DAF128 BRAKES, DA30F1/18DAF130 STEERING, DA60F1/18DAF160 CLUSTER, DAC0F1/18DAF1C0 AIRBAG, DA44F1/18DAF144 HV_BATTERY",
    ),
    HONDA(
        listOf("honda", "acura"),
        "DA10F1/18DAF110 ENGINE, DA1EF1/18DAF11E GEARBOX, DA0BF1/18DAF10B SHIFTER, DA28F1/18DAF128 BRAKES, DA2BF1/18DAF12B BRAKE_BOOSTER, DA30F1/18DAF130 STEERING, " +
            "DA53F1/18DAF153 AIRBAG, DA60F1/18DAF160 CLUSTER, DA61F1/18DAF161 HUD, DAB0F1/18DAF1B0 RADAR, DAB5F1/18DAF1B5 CAMERA, DAEFF1/18DAF1EF GATEWAY, DA01F1/18DAF101 HV_BATTERY",
    ),
    NISSAN(
        listOf("nissan", "infiniti", "datsun"),
        "740/760 BRAKES, 742/762 STEERING, 743/763 CLUSTER, 707/727 CAMERA, 744/764 CLIMATE, 79B/7BB HV_BATTERY, DADBF1/18DAF1DB HV_BATTERY, DAD0F1/18DAF1D0 GATEWAY",
    ),
    SUBARU(
        listOf("subaru"),
        "7B0/7B8 BRAKES, 746/74E STEERING, 787/78F CAMERA, 7A2/7AA ENGINE, 7A3/7AB GEARBOX, 7C4/7CC CLIMATE",
    ),
    /** poleg krmilnikov iz ToyotaEcu, ki imajo svoj razdelek */
    TOYOTA(
        listOf("toyota", "lexus", "daihatsu", "scion"),
        "700/708 ENGINE, 701/709 GEARBOX, 7A1/7A9 STEERING, 7D1/7D9 BRAKES, 791/799 ASSIST, 750/758//0F RADAR, 750/758//6D CAMERA",
    ),
    PSA(
        listOf("peugeot", "citroen", "ds", "opel", "vauxhall"),
        "6AD/68D BRAKES, 6A8/688 ENGINE, 6A9/689 GEARBOX, 752/652 BODY, 6B4/694 HV_BATTERY",
    ),
    BMW(
        listOf("bmw", "mini", "rolls-royce"),
        "6F1/612//12 ENGINE, 6F1/618//18 GEARBOX, 6F1/629//29 BRAKES, 6F1/640//40 BODY, 6F1/660//60 CLUSTER",
    ),
    VOLVO(
        listOf("volvo", "polestar"),
        "760/768 BRAKES, 720/728 CLUSTER, 726/72E BODY, 730/738 STEERING, 733/73B CLIMATE, D01635/1EC6AE80 HV_BATTERY",
    ),
    MERCEDES(listOf("mercedes-benz", "mercedes"), ""),
    JLR(listOf("jaguar", "land rover"), ""),
    MITSUBISHI(listOf("mitsubishi"), "688/511 CLIMATE, 761/762 HV_BATTERY"),
    SUZUKI(listOf("suzuki", "maruti"), ""),
    GM(listOf("chevrolet", "cadillac", "buick", "gmc", "pontiac", "holden"), "7E4/7EC HV_BATTERY"),
    MG(listOf("mg", "saic"), "7E5/7ED HV_BATTERY, 781/789 HV_BATTERY"),
    HAVAL(listOf("haval", "gwm", "great wall"), ""),
    BYD(listOf("byd"), "7E7/7EF HV_BATTERY"),
    CHANGAN(listOf("changan"), ""),
    AIWAYS(listOf("aiways"), ""),
    SMART(listOf("smart"), ""),
    TESLA(listOf("tesla"), "730/738 STEERING"),
    RIVIAN(listOf("rivian"), "733/773 STEERING"),
    ;

    /** vsi znani krmilniki znamke: najprej poimenovani, nato (z naslovom namesto imena) vsi iz katalogov podatkov */
    val modules: List<DiagModule> by lazy {
        val fromCatalogs = catalogEcus().associateBy { it.header to it.ext }
        val known = named.split(',').map { it.trim() }.filter { it.isNotEmpty() }.map { d ->
            val p = d.split(' ')
            val a = p[0].split('/')
            val ext = a.getOrNull(3)
            // če naslov pozna že katalog podatkov, velja njegov zapis (prednost, potrditev okvirov)
            val ecu = fromCatalogs[a[0] to ext] ?: HvEcu(a[0], a[1], flow = !usualReply(a[0], a[1]), ext = ext, tester = ext)
            DiagModule(ecu, ModuleKind.valueOf(p[1]), msPossible = p.getOrNull(2) == "~")
        }
        val names = known.map { it.ecu.header to it.ecu.ext }.toSet()
        val own = if (name == "TOYOTA") ToyotaEcu.entries.map { it.tx }.toSet() else emptySet()
        (known + fromCatalogs.filterKeys { it !in names }.values.sortedBy { it.header + it.ext.orEmpty() }.map { e -> DiagModule(e, ModuleKind.UNKNOWN) })
            .filter { it.tx !in own }
    }

    private fun catalogEcus(): List<HvEcu> = makes.flatMap { m ->
        CarFamily.of(m)?.commands.orEmpty().map { it.ecu } + BodyFamily.of(m)?.commands.orEmpty().map { it.ecu } +
            HvFamily.of(m)?.let { it.electric + it.hybrid }.orEmpty().flatMap { it.commands }.mapNotNull { it.ecu }
    }.distinct()

    /** ali ima znamka krmilnike, ki so lahko na vodilu MS-CAN */
    val usesMsCan: Boolean get() = modules.any { it.msPossible }

    companion object {
        /** naslov odgovora po običajnem pravilu (+8 oziroma 18DAF1xx): adapter sam potrdi večokvirni odgovor */
        private fun usualReply(tx: String, rx: String) =
            if (tx.length == 6) rx == "18DAF1" + tx.substring(2, 4) else rx.toInt(16) == tx.toInt(16) + 8

        fun of(make: String?): ModuleFamily? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.replace('ë', 'e')?.ifEmpty { null } ?: return null
            return entries.firstOrNull { m in it.makes } ?: entries.firstOrNull { f -> f.makes.any { it.length > 3 && m.startsWith(it) } }
        }
    }
}

object ModuleCatalog {
    private fun hex(v: Int) = v.toString(16).uppercase()

    /** ISO 15765-4: fizični naslovi krmilnikov OBD na 11-bitnem CAN (odgovor = naslov + 8) */
    val obd: List<DiagModule> = (0x7E0..0x7E7).map {
        val kind = when (it) { 0x7E0 -> ModuleKind.ENGINE; 0x7E1 -> ModuleKind.GEARBOX; else -> ModuleKind.OBD_OTHER }
        DiagModule(HvEcu(hex(it), hex(it + 8)), kind)
    }

    /** isto na 29-bitnem CAN (Honda, Fiat, nekateri Renault, Volvo …) */
    val obd29: List<DiagModule> = listOf(
        DiagModule(HvEcu("DA10F1", "18DAF110"), ModuleKind.ENGINE),
        DiagModule(HvEcu("DA18F1", "18DAF118"), ModuleKind.GEARBOX),
    )

    val obdTx: Set<String> = (obd + obd29).map { it.tx }.toSet()

    private fun key(m: DiagModule) = m.ecu.header to m.ecu.ext

    /** krmilniki za znamko [family]; [wide] = vozilo uporablja 29-bitne naslove. Ime znamke ima prednost pred splošnim. */
    fun forFamily(family: ModuleFamily?, wide: Boolean = false): List<DiagModule> {
        val own = family?.modules.orEmpty()
        val byKey = own.associateBy(::key)
        val base = (if (wide) obd29 else obd).map { g -> byKey[key(g)]?.takeIf { it.kind != ModuleKind.UNKNOWN } ?: g }
        return (base + own).distinctBy(::key)
    }

    /**
     * Razširjeno iskanje: vsi znani naslovi drugih znamk, ki sodijo v diagnostično območje (7xx oziroma DAxxF1). Naslovi
     * zunaj njega se drugim znamkam ne pošiljajo, ker bi bili tam lahko navadna sporočila med krmilniki. Imena drugih znamk
     * ne veljajo, zato je prikazan le naslov.
     */
    fun others(family: ModuleFamily?, wide: Boolean): List<DiagModule> {
        val own = forFamily(family, wide).map { it.tx }.toSet() + (if (family == ModuleFamily.TOYOTA) ToyotaEcu.entries.map { it.tx } else emptyList())
        return ModuleFamily.entries.flatMap { it.modules }
            .filter { it.ecu.ext == null && it.ecu.priority in listOf(null, "18") && it.tx !in own }
            .filter { if (wide) it.tx.length == 6 && it.tx.startsWith("DA") && it.tx.endsWith("F1") else it.tx.length == 3 && it.tx.startsWith("7") }
            .distinctBy { it.tx to it.rx }.sortedBy { it.tx }
            .map { DiagModule(it.ecu, ModuleKind.UNKNOWN) }
    }

    private val all: List<DiagModule> by lazy { obd + obd29 + ModuleFamily.entries.flatMap { it.modules } }

    /** vsi dovoljeni naslovi (CommandPolicy) */
    val headers: Set<String> by lazy { all.map { it.tx }.toSet() }
    val receive: Set<String> by lazy { all.map { it.rx }.toSet() }
    val flowHeaders: Set<String> by lazy { all.filter { it.ecu.confirm }.map { it.ecu.flowId }.toSet() }
    val extended: Set<String> by lazy { all.mapNotNull { it.ecu.ext }.toSet() }
    val testers: Set<String> by lazy { all.mapNotNull { it.ecu.tester }.toSet() }

    /** Naslovi, ki so pri Fordu in Mazdi lahko na MS-CAN – tudi za podatke, ne le za napake (FS-MOD-04). */
    val msHeaders: Set<String> by lazy { ModuleFamily.FORD_MAZDA.modules.filter { it.msPossible }.map { it.tx }.toSet() }

    /** branje napak (UDS); na naslovih OBD še Mode 03 */
    const val READ_UDS = "19020D"
    const val READ_OBD = "03"

    /** izbira vodila MS-CAN (ISO 15765, 11 bitov, 125 kbit/s) na adapterjih s čipom STN; vrnitev z ATSP6/8 */
    const val MS_CAN = "STP53"

    /** Ali je [command] dovoljen na naslovu [header] iz tega kataloga. */
    fun allows(header: String, command: String): Boolean =
        header in headers && (command == READ_UDS || (command == READ_OBD && header in obdTx))
}
