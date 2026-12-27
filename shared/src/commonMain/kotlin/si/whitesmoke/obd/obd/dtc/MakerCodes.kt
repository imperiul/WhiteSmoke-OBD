package si.whitesmoke.obd.obd.dtc

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.pid.DtcDecoder
import si.whitesmoke.obd.platform.hex

/**
 * Zapis kod v odgovoru UDS (FS-DTC-13). Standard dovoli, da proizvajalec v tri bajte zapiše svojo številko namesto kode SAE. Kdor jo
 * prebere kot kodo SAE, dobi izmišljeno napako (VW: ABS 00 20 10 ni P0020, ampak notranja številka 8208).
 */
enum class CodeStyle {
    SAE,
    /** Skupina VW: kode C, B in U so po SAE (B10AE 29 = 9481769), nižje vrednosti so notranje številke krmilnika (19206 v motorju je P0401). */
    VAG,
    /** BMW / MINI: šest šestnajstiških znakov, kot jih kaže njihova servisna oprema */
    BMW;

    fun code(a: Int, b: Int, c: Int): String = when {
        this == VAG && a < 0x40 -> VAG_PREFIX + ((a shl 16) or (b shl 8) or c)
        // zadnji bajt pri U ni vrsta okvare, ampak zaporedna številka sporočila (izpisi: U1111 00 = 13701376, 13701392 …)
        this == VAG && a >= 0xC0 -> DtcDecoder.code(a, b)
        this == BMW -> BMW_PREFIX + a.hex() + b.hex() + c.hex()
        else -> DtcDecoder.code(a, b) + if (c != 0) "-" + c.hex() else ""
    }

    companion object {
        const val VAG_PREFIX = "VAG "
        const val BMW_PREFIX = "BMW "
        fun of(f: ModuleFamily?): CodeStyle = when (f) { ModuleFamily.VAG -> VAG; ModuleFamily.BMW -> BMW; else -> SAE }
        fun isInternal(code: String) = code.startsWith(VAG_PREFIX) || code.startsWith(BMW_PREFIX)
    }
}

/** Notranje številke in kode skupine VW, katerih pomen je potrjen v javno objavljenih izpisih diagnostike VCDS. */
internal object MakerCodes {
    private val NONE = L("", "")

    fun internal(code: String): DtcInfo {
        val n = code.substringAfter(' ')
        val vag = code.startsWith(CodeStyle.VAG_PREFIX)
        return DtcInfo(code,
            L("Notranja številka napake proizvajalca: $n", "The maker's internal fault number: $n"),
            L("Ta krmilnik napak ne zapisuje s standardnimi kodami, ampak z lastnimi številkami. Pomen je odvisen od krmilnika in ni javno objavljen, zato ga aplikacija ne ugiba.",
                "This control unit does not use standard codes but the maker's own numbers. The meaning depends on the control unit and is not published, so the app does not guess."),
            if (vag) L("Pomen pokaže diagnostika za skupino VW (npr. VCDS ali ODIS): poiščite isti krmilnik in številko $n. Koda P v razdelku motorja je standardna in ima razlago.",
                "Diagnostics for the VW group (e.g. VCDS or ODIS) show the meaning: look for the same control unit and number $n. A P code in the engine section is standard and is explained.")
            else L("Pomen pokaže diagnostika za BMW (npr. ISTA): poiščite številko $n.", "Diagnostics for BMW (e.g. ISTA) show the meaning: look for number $n."),
            DtcSeverity.MEDIUM, detailed = false, source = DtcSource.INTERNAL)
    }

    private fun e(code: String, title: L, causes: L, fixes: L, sev: DtcSeverity = DtcSeverity.MEDIUM) = code to DtcInfo(code, title, causes, fixes, sev, detailed = true, source = DtcSource.MAKE)

    private val otherUnit = L("napaka je običajno v drugem krmilniku ali v napajanju, ne v tistem, ki je kodo zapisal", "the fault is usually in another control unit or in the supply, not in the unit that stored the code")
    private val otherFix = L("Najprej odpravite napake v drugih krmilnikih in preverite akumulator, nato kode izbrišite in preverite, ali se vrne.",
        "First repair the faults in other control units and check the battery, then clear the codes and see whether it returns.")

    val vag: Map<String, DtcInfo> = mapOf(
        e("P190E", L("Črpalka hladilne tekočine za hlajenje polnilnega zraka – napajalna napetost", "Coolant pump for charge air cooler – supply voltage"),
            L("slab ali oksidiran vtič, poškodovana žica, varovalka ali rele, okvarjena električna črpalka", "a bad or corroded connector, damaged wire, fuse or relay, a faulty electric pump"),
            L("Servis naj najprej izmeri napajanje in maso na vtiču črpalke ter preveri varovalko in rele; črpalko zamenja šele, če je napajanje v redu. Do popravila se izogibajte polni obremenitvi.",
                "Have a workshop first measure supply and ground at the pump connector and check the fuse and relay; replace the pump only if the supply is fine. Avoid full load until repaired.")),
        e("P190D", L("Črpalka hladilne tekočine za hlajenje polnilnega zraka – mehanska napaka", "Coolant pump for charge air cooler – mechanical malfunction"),
            L("zataknjena ali obrabljena črpalka, zrak ali umazanija v hladilnem krogu", "a stuck or worn pump, air or dirt in the cooling circuit"),
            L("Preverite nivo hladilne tekočine; servis naj odzrači krog in preveri črpalko.", "Check the coolant level; have a workshop bleed the circuit and check the pump.")),
        e("B10AE", L("Tipalo visokega tlaka klimatske naprave", "Air conditioning high pressure sensor"),
            L("okvarjeno tipalo, slab vtič ali žica, lahko tudi premalo hladilnega sredstva", "a faulty sensor, bad connector or wire, possibly too little refrigerant"),
            L("Klima morda ne hladi; na vožnjo ne vpliva. Servis naj preveri vtič, tipalo in tlak v sistemu.", "The air conditioning may not cool; driving is not affected. Have a workshop check the connector, the sensor and the system pressure."), DtcSeverity.LOW),
        e("B10A9", L("Krmiljenje kompresorja klimatske naprave – tokokrog", "Control circuit for the A/C compressor"),
            L("slab vtič, žica ali krmilni ventil kompresorja", "a bad connector, wire or compressor control valve"),
            L("Klima morda ne hladi; na vožnjo ne vpliva. Servis naj preveri vtič in ventil kompresorja.", "The air conditioning may not cool; driving is not affected. Have a workshop check the compressor connector and valve."), DtcSeverity.LOW),
        e("B10AB", L("Tlak hladilnega sredstva klimatske naprave", "Air conditioning refrigerant pressure"),
            L("premalo hladilnega sredstva zaradi puščanja ali okvarjeno tipalo tlaka", "too little refrigerant because of a leak, or a faulty pressure sensor"),
            L("Servis klime naj preveri tesnost in količino hladilnega sredstva.", "Have an air conditioning workshop check for leaks and the refrigerant quantity."), DtcSeverity.LOW),
        e("U1111", L("Omejeno delovanje, ker manjkajo sporočila drugega krmilnika", "Function restricted due to missing messages from another control unit"), otherUnit, otherFix),
        e("U1113", L("Omejeno delovanje zaradi napake v drugem krmilniku", "Function restricted due to a fault in another control unit"), otherUnit, otherFix),
        e("U1121", L("Podatkovno vodilo – manjkajoče sporočilo", "Data bus – missing message"), otherUnit, otherFix),
        e("U1123", L("Podatkovno vodilo – prejeto sporočilo o napaki", "Data bus – received error message"), otherUnit, otherFix),
        e("U1011", L("Prenizka napajalna napetost", "Supply voltage too low"),
            L("izpraznjen ali iztrošen akumulator, slab stik, zagon z napajalnimi kabli", "a discharged or worn battery, a poor contact, a jump start"),
            L("Preizkusite akumulator in polnjenje, nato kodo izbrišite.", "Test the battery and charging, then clear the code.")),
        e("U1013", L("Krmilnik ni nastavljen (kodiran)", "Control unit not coded"),
            L("krmilnik je bil zamenjan ali je izgubil nastavitve", "the unit was replaced or lost its settings"),
            L("Nastavitev opravi servis z opremo za skupino VW.", "A workshop with VW group equipment does the coding.")),
    )
}
