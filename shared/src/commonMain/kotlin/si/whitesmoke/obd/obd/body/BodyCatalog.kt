package si.whitesmoke.obd.obd.body

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvEcu

/**
 * Stanje naprav v vozilu (FS-NAP-01, zahteva lastnika 14. 12. 2026): luči, vrata, zaklepanje, pasovi, ogrevanje in
 * klima za različne znamke. SAMO BRANJE (Mode 21 / 22) z zaprtega seznama – aplikacija naprav ne vklaplja.
 *
 * Standardni OBD2 teh podatkov ne pozna; vsaka znamka jih hrani v svojih krmilnikih in jih ne objavlja. Naslovi,
 * identifikatorji in pomen bitov so dejstva, ki jih je razbrala skupnost; vir za preverjanje je javna zbirka OBDb
 * (github.com/OBDb) – uporabljena so le dejstva, datoteke niso prepisane. Zato je vse označeno kot PREIZKUSNO, stanja,
 * ki jih ne razumemo, pa se ne prikažejo. Znamke z drugačnim naslavljanjem (BMW / MINI) ali brez znanih zapisov niso vključene.
 */
enum class BodyGroup(val label: L) {
    LIGHTS(L("Luči", "Lights")),
    DOORS(L("Vrata in zaklepanje", "Doors and locking")),
    SAFETY(L("Ročna zavora in pasovi", "Parking brake and seat belts")),
    HEATING(L("Ogrevanje sedežev, volana in stekel", "Seat, steering wheel and window heating")),
    CLIMATE(L("Klima in prezračevanje", "Climate and ventilation")),
    WIPERS(L("Brisalci", "Wipers")),
}

/** Kako se vrednost prikaže; prvih pet je stanj (1 = vklopljeno / odprto / zaklenjeno / zategnjena / pripet). */
enum class BodyKind { SWITCH, OPEN, LOCK, BRAKE, BELT, TEMP, PERCENT, LEVEL;
    val state: Boolean get() = ordinal <= BELT.ordinal
}

/** [blink] = luč utripa: stanje se po zadnji zaznani svetlobi zadrži, sicer bi se prikaz prižigal in ugašal naključno. */
enum class BodyItem(val group: BodyGroup, val label: L, val kind: BodyKind, val blink: Boolean = false) {
    PARKING_LIGHT(BodyGroup.LIGHTS, L("Pozicijske luči", "Parking lights"), BodyKind.SWITCH),
    LOW_BEAM(BodyGroup.LIGHTS, L("Kratke luči", "Low beam"), BodyKind.SWITCH),
    HIGH_BEAM(BodyGroup.LIGHTS, L("Dolge luči", "High beam"), BodyKind.SWITCH),
    LEFT_SIGNAL(BodyGroup.LIGHTS, L("Levi smernik", "Left indicator"), BodyKind.SWITCH, true),
    RIGHT_SIGNAL(BodyGroup.LIGHTS, L("Desni smernik", "Right indicator"), BodyKind.SWITCH, true),
    HAZARD(BodyGroup.LIGHTS, L("Varnostne utripalke", "Hazard lights"), BodyKind.SWITCH, true),
    BRAKE_LIGHT(BodyGroup.LIGHTS, L("Zavorne luči", "Brake lights"), BodyKind.SWITCH),
    REVERSE_LIGHT(BodyGroup.LIGHTS, L("Vzvratna luč", "Reverse light"), BodyKind.SWITCH),
    FRONT_FOG(BodyGroup.LIGHTS, L("Prednje meglenke", "Front fog lights"), BodyKind.SWITCH),
    REAR_FOG(BodyGroup.LIGHTS, L("Zadnja meglenka", "Rear fog light"), BodyKind.SWITCH),

    LOCKED(BodyGroup.DOORS, L("Centralno zaklepanje", "Central locking"), BodyKind.LOCK),
    DOOR_DRIVER(BodyGroup.DOORS, L("Vrata voznika", "Driver door"), BodyKind.OPEN),
    DOOR_PASSENGER(BodyGroup.DOORS, L("Vrata sovoznika", "Passenger door"), BodyKind.OPEN),
    DOOR_FRONT_LEFT(BodyGroup.DOORS, L("Vrata spredaj levo", "Front left door"), BodyKind.OPEN),
    DOOR_FRONT_RIGHT(BodyGroup.DOORS, L("Vrata spredaj desno", "Front right door"), BodyKind.OPEN),
    DOOR_REAR_LEFT(BodyGroup.DOORS, L("Vrata zadaj levo", "Rear left door"), BodyKind.OPEN),
    DOOR_REAR_RIGHT(BodyGroup.DOORS, L("Vrata zadaj desno", "Rear right door"), BodyKind.OPEN),
    TRUNK(BodyGroup.DOORS, L("Prtljažnik", "Boot"), BodyKind.OPEN),
    HOOD(BodyGroup.DOORS, L("Pokrov motorja", "Bonnet"), BodyKind.OPEN),
    REAR_WINDOW(BodyGroup.DOORS, L("Zadnje steklo", "Rear window"), BodyKind.OPEN),

    PARKING_BRAKE(BodyGroup.SAFETY, L("Ročna zavora", "Parking brake"), BodyKind.BRAKE),
    BELT_DRIVER(BodyGroup.SAFETY, L("Pas voznika", "Driver seat belt"), BodyKind.BELT),
    BELT_PASSENGER(BodyGroup.SAFETY, L("Pas sovoznika", "Passenger seat belt"), BodyKind.BELT),
    BELT_REAR_LEFT(BodyGroup.SAFETY, L("Pas zadaj levo", "Rear left seat belt"), BodyKind.BELT),
    BELT_REAR_MIDDLE(BodyGroup.SAFETY, L("Pas zadaj sredina", "Rear middle seat belt"), BodyKind.BELT),
    BELT_REAR_RIGHT(BodyGroup.SAFETY, L("Pas zadaj desno", "Rear right seat belt"), BodyKind.BELT),

    WHEEL_HEAT(BodyGroup.HEATING, L("Ogrevanje volana", "Heated steering wheel"), BodyKind.SWITCH),
    REAR_SCREEN_HEAT(BodyGroup.HEATING, L("Ogrevanje zadnjega stekla", "Heated rear window"), BodyKind.SWITCH),
    SEAT_LEFT(BodyGroup.HEATING, L("Grelnik levega sedeža", "Left seat heater"), BodyKind.TEMP),
    SEAT_RIGHT(BodyGroup.HEATING, L("Grelnik desnega sedeža", "Right seat heater"), BodyKind.TEMP),
    // teh dveh ne pošilja (znano) nobena znamka; na zaslonu sta na seznamu »vozilo ne pošlje«
    WINDSCREEN_HEAT(BodyGroup.HEATING, L("Ogrevanje vetrobranskega stekla", "Heated windscreen"), BodyKind.SWITCH),
    MIRROR_HEAT(BodyGroup.HEATING, L("Ogrevanje ogledal", "Heated mirrors"), BodyKind.SWITCH),

    AC(BodyGroup.CLIMATE, L("Klima", "Air conditioning"), BodyKind.SWITCH),
    SET_TEMP(BodyGroup.CLIMATE, L("Nastavljena temperatura", "Set temperature"), BodyKind.TEMP),
    CABIN_TEMP(BodyGroup.CLIMATE, L("Temperatura v kabini", "Cabin temperature"), BodyKind.TEMP),
    OUTSIDE_TEMP(BodyGroup.CLIMATE, L("Zunanja temperatura", "Outside temperature"), BodyKind.TEMP),
    BLOWER(BodyGroup.CLIMATE, L("Ventilator kabine", "Cabin fan"), BodyKind.PERCENT),
    BLOWER_LEVEL(BodyGroup.CLIMATE, L("Stopnja ventilatorja", "Fan level"), BodyKind.LEVEL),
    RECIRCULATION(BodyGroup.CLIMATE, L("Loputa kroženja zraka", "Recirculation flap"), BodyKind.PERCENT),

    REAR_WIPER(BodyGroup.WIPERS, L("Zadnji brisalec", "Rear wiper"), BodyKind.SWITCH),
}

/**
 * Ena vrednost v odgovoru; [bit] in [len] štejeta od prvega podatkovnega bajta. Stanje velja samo pri znanih
 * vrednostih [on] in [off]; merjena količina = surovo × [mul] + [add]. [size] = dolžina podatkov, pri kateri zapis velja.
 */
class BodyField(
    val item: BodyItem, val bit: Int, val len: Int, val on: IntRange = 1..1, val off: IntRange = 0..0,
    val mul: Double = 1.0, val add: Double = 0.0, val signed: Boolean = false, val size: IntRange = 0..4095,
) {
    /** vrednost (pri stanjih 1 ali 0) ali null, če je ne razumemo oziroma ni smiselna */
    fun value(b: IntArray): Double? {
        if (b.size !in size) return null
        val r = HvDecoder.raw(b, bit, len, signed) ?: return null
        if (item.kind.state) return if (r in on.first..on.last) 1.0 else if (r in off.first..off.last) 0.0 else null
        return (r * mul + add).takeIf {
            it in when {
                item == BodyItem.SET_TEMP -> 14.0..35.0
                item.kind == BodyKind.TEMP -> -39.0..80.0
                item.kind == BodyKind.PERCENT -> 0.0..100.0
                else -> 0.0..40.0
            }
        }
    }
}

/** [fast] = stanja (vsak krog), sicer temperature in podobno (redko). */
class BodyCommand(val ecu: HvEcu, val cmd: String, val fast: Boolean, val fields: List<BodyField>)

/** Znamka ali skupina znamk z enakimi krmilniki. Ukaz, na katerega vozilo ne odgovori, se po nekaj poskusih opusti. */
enum class BodyFamily(val label: String, val makes: List<String>, val commands: List<BodyCommand>) {
    HYUNDAI_KIA("Hyundai / Kia / Genesis", listOf("hyundai", "kia", "genesis"), BodyCommands.hyundaiKia),
    VW("Volkswagen / Audi / Škoda / SEAT / Cupra / Porsche", listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra", "porsche"), BodyCommands.vw),
    STELLANTIS("Peugeot / Citroën / DS / Opel", listOf("peugeot", "citroen", "ds", "opel", "vauxhall"), BodyCommands.psa),
    FIAT("Fiat / Jeep / Alfa Romeo / Lancia", listOf("fiat", "jeep", "alfa romeo", "lancia"), BodyCommands.psa + BodyCommands.alfa),
    RENAULT("Renault / Dacia", listOf("renault", "dacia"), BodyCommands.renault),
    FORD("Ford", listOf("ford"), BodyCommands.ford),
    TOYOTA("Toyota / Lexus", listOf("toyota", "lexus"), BodyCommands.toyota),
    NISSAN("Nissan / Infiniti", listOf("nissan", "infiniti"), BodyCommands.nissan),
    MAZDA("Mazda", listOf("mazda"), BodyCommands.fordDoors + BodyCommands.beams + BodyCommands.volvoClimate),
    VOLVO("Volvo / Polestar", listOf("volvo", "polestar"), BodyCommands.volvo),
    MITSUBISHI("Mitsubishi", listOf("mitsubishi"), BodyCommands.mitsubishi),
    MG("MG", listOf("mg", "saic"), BodyCommands.mg),
    JLR("Jaguar / Land Rover", listOf("jaguar", "land rover"), BodyCommands.jlr),
    SUBARU("Subaru", listOf("subaru"), BodyCommands.subaru),
    SUZUKI("Suzuki", listOf("suzuki"), BodyCommands.toyotaBrakes),
    CHEVROLET("Chevrolet", listOf("chevrolet"), BodyCommands.chevrolet),
    SMART("smart", listOf("smart"), BodyCommands.smart),
    ;

    /** kaj bi vozilo te znamke lahko poslalo */
    val items: Set<BodyItem> get() = commands.flatMap { it.fields }.map { it.item }.toSet()

    companion object {
        fun of(make: String?): BodyFamily? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.replace('ë', 'e')?.ifEmpty { null } ?: return null
            return entries.firstOrNull { m in it.makes } ?: entries.firstOrNull { f -> f.makes.any { it.length > 3 && m.startsWith(it) } }
        }
    }
}

private object BodyCommands {
    private fun s(i: BodyItem, bit: Int, len: Int = 1, on: IntRange = 1..1, off: IntRange = 0..0, size: IntRange = 0..4095) = BodyField(i, bit, len, on, off, size = size)
    private fun m(i: BodyItem, bit: Int, len: Int, mul: Double = 1.0, add: Double = 0.0, signed: Boolean = false) = BodyField(i, bit, len, mul = mul, add = add, signed = signed)
    private fun fast(e: HvEcu, cmd: String, vararg f: BodyField) = BodyCommand(e, cmd, true, f.toList())
    private fun slow(e: HvEcu, cmd: String, vararg f: BodyField) = BodyCommand(e, cmd, false, f.toList())
    private val any = 1..255

    // -------------------------------------------------------------------------------- Hyundai / Kia / Genesis
    private val hkBody = HvEcu("770", "778")
    val hyundaiKia = listOf(
        fast(hkBody, "22BC09", s(BodyItem.HIGH_BEAM, 55), s(BodyItem.LOW_BEAM, 63)),
        fast(hkBody, "22BC08", s(BodyItem.RIGHT_SIGNAL, 37), s(BodyItem.LEFT_SIGNAL, 38)),
        fast(hkBody, "22BC03",
            s(BodyItem.TRUNK, 32), s(BodyItem.DOOR_FRONT_LEFT, 34), s(BodyItem.DOOR_FRONT_RIGHT, 35), s(BodyItem.PARKING_BRAKE, 36),
            s(BodyItem.DOOR_REAR_RIGHT, 37), s(BodyItem.DOOR_REAR_LEFT, 39), s(BodyItem.BELT_PASSENGER, 45), s(BodyItem.BELT_DRIVER, 46)),
        fast(hkBody, "22BC04", s(BodyItem.LOCKED, 36), s(BodyItem.BELT_REAR_MIDDLE, 52), s(BodyItem.BELT_REAR_LEFT, 53), s(BodyItem.BELT_REAR_RIGHT, 54)),
        fast(hkBody, "22BC07", s(BodyItem.REAR_SCREEN_HEAT, 47)),
        fast(HvEcu("7A0", "7A8"), "22B00C", s(BodyItem.WHEEL_HEAT, 34)),
        slow(HvEcu("7B3", "7BB"), "220100", m(BodyItem.CABIN_TEMP, 40, 8, 0.5, -40.0), m(BodyItem.OUTSIDE_TEMP, 48, 8, 0.5, -40.0)),
    )

    // ------------------------------------------------------------------------- VW skupina: le klimatska naprava
    private val vwClimate = HvEcu("746", "7B0", flow = true)
    val vw = listOf(
        // zapis temperature je /10 ali (redko) /256; velja tisti, ki da smiselno vrednost
        slow(vwClimate, "222613", m(BodyItem.CABIN_TEMP, 0, 16, 0.1, signed = true), m(BodyItem.CABIN_TEMP, 0, 16, 1.0 / 256, signed = true)),
        slow(vwClimate, "22260A", m(BodyItem.OUTSIDE_TEMP, 0, 8, 0.5, -50.0)),
        slow(vwClimate, "22261E", m(BodyItem.RECIRCULATION, 16, 8, 0.5)),
    )

    // --------------------------------------------------------------------------- Peugeot / Citroën / DS / Opel
    private val psaBody = HvEcu("752", "652", flow = true)
    private fun belt(i: BodyItem) = s(i, 0, 8, on = 2..2, off = 1..1)
    val psa = listOf(
        fast(psaBody, "22DBB1", s(BodyItem.LOW_BEAM, 7)), fast(psaBody, "22DBB0", s(BodyItem.HIGH_BEAM, 7)),
        fast(psaBody, "22DB08", s(BodyItem.LEFT_SIGNAL, 7)), fast(psaBody, "22DB09", s(BodyItem.RIGHT_SIGNAL, 7)),
        fast(psaBody, "22DB07", s(BodyItem.HAZARD, 7)), fast(psaBody, "22DB0C", s(BodyItem.BRAKE_LIGHT, 7)),
        fast(psaBody, "22DB0B", s(BodyItem.REVERSE_LIGHT, 7)), fast(psaBody, "22DB9F", s(BodyItem.REAR_FOG, 7)),
        fast(psaBody, "22DAFB", s(BodyItem.DOOR_DRIVER, 7), s(BodyItem.DOOR_PASSENGER, 15), s(BodyItem.DOOR_REAR_LEFT, 23),
            s(BodyItem.DOOR_REAR_RIGHT, 31), s(BodyItem.REAR_WINDOW, 39), s(BodyItem.TRUNK, 47)),
        fast(psaBody, "22DAFF", s(BodyItem.LOCKED, 8, 8, on = 1..1, off = 3..3)),
        slow(psaBody, "22DB51", belt(BodyItem.BELT_DRIVER)), slow(psaBody, "22DB83", belt(BodyItem.BELT_PASSENGER)),
        slow(psaBody, "22DB86", belt(BodyItem.BELT_REAR_LEFT)), slow(psaBody, "22DB85", belt(BodyItem.BELT_REAR_MIDDLE)),
        slow(psaBody, "22DB84", belt(BodyItem.BELT_REAR_RIGHT)),
        slow(HvEcu("763", "4E3", flow = true), "22032D", s(BodyItem.REAR_WIPER, 12, 4, on = 1..4)),
    )
    val alfa = listOf(
        fast(HvEcu("DAC7F1", "18DAF1C7", "18"), "220302", s(BodyItem.DOOR_REAR_RIGHT, 3), s(BodyItem.DOOR_REAR_LEFT, 4),
            s(BodyItem.DOOR_PASSENGER, 5), s(BodyItem.DOOR_DRIVER, 6), s(BodyItem.TRUNK, 7)),
    )

    // ----------------------------------------------------------------------------------------- Renault / Dacia
    private val rnBody = HvEcu("745", "765", flow = true)
    private val rnClimate = HvEcu("744", "764", flow = true)
    val renault = listOf(
        fast(rnBody, "2110",
            s(BodyItem.HAZARD, 1), s(BodyItem.RIGHT_SIGNAL, 2), s(BodyItem.LEFT_SIGNAL, 3), s(BodyItem.DOOR_DRIVER, 6), s(BodyItem.DOOR_PASSENGER, 7),
            s(BodyItem.DOOR_REAR_RIGHT, 8), s(BodyItem.DOOR_REAR_LEFT, 9), s(BodyItem.TRUNK, 10), s(BodyItem.REAR_WIPER, 51),
            s(BodyItem.FRONT_FOG, 77), s(BodyItem.REAR_FOG, 78)),
        fast(rnBody, "224186", s(BodyItem.LOW_BEAM, 7)), fast(rnBody, "228004", s(BodyItem.LOCKED, 7)),
        fast(rnBody, "226026", s(BodyItem.DOOR_FRONT_LEFT, 7)), fast(rnBody, "226027", s(BodyItem.DOOR_FRONT_RIGHT, 7)),
        fast(rnBody, "2261B2", s(BodyItem.DOOR_REAR_LEFT, 7)), fast(rnBody, "2261B3", s(BodyItem.DOOR_REAR_RIGHT, 7)),
        fast(rnBody, "22609B", s(BodyItem.TRUNK, 7)),
        fast(HvEcu("740", "760", flow = true), "224B27", s(BodyItem.PARKING_BRAKE, 0, 8)),
        slow(rnClimate, "2121", m(BodyItem.BLOWER, 144, 8)),
        slow(rnClimate, "224009", m(BodyItem.CABIN_TEMP, 0, 16, 0.1, -40.0)),
    )

    // ------------------------------------------------------------------------------------ Ford, Mazda in Volvo
    private val fordBody = HvEcu("726", "72E")
    val fordDoors = listOf(
        fast(fordBody, "22C150", s(BodyItem.TRUNK, 11), s(BodyItem.DOOR_REAR_RIGHT, 12), s(BodyItem.DOOR_REAR_LEFT, 13),
            s(BodyItem.DOOR_DRIVER, 16), s(BodyItem.DOOR_PASSENGER, 17)),
        fast(fordBody, "22C154", s(BodyItem.HOOD, 0)),
        fast(fordBody, "22C259", s(BodyItem.LOCKED, 0, 8, on = 2..2)),
    )
    /** isti ukaz: kratek odgovor pove le dolge luči, daljši pa kratke, dolge in pozicijske vsako v svojem bajtu */
    val beams = listOf(
        fast(fordBody, "227151", s(BodyItem.HIGH_BEAM, 0, 16, on = 1..65_535, size = 2..2), s(BodyItem.LOW_BEAM, 0, 8, on = any, size = 3..64),
            s(BodyItem.HIGH_BEAM, 8, 8, on = any, size = 3..64), s(BodyItem.PARKING_LIGHT, 16, 8, on = any, size = 3..64)),
    )
    private val fordBrakes = HvEcu("760", "768")
    val ford = beams + fordDoors + listOf(
        fast(fordBrakes, "222B00", s(BodyItem.PARKING_BRAKE, 0)),
        slow(fordBrakes, "22DD05", m(BodyItem.OUTSIDE_TEMP, 0, 8, 1.0, -40.0)),
    )
    private val volvoCcm = HvEcu("733", "73B")
    val volvoClimate = listOf(
        slow(volvoCcm, "229A21", m(BodyItem.SEAT_LEFT, 0, 8)), slow(volvoCcm, "229A22", m(BodyItem.SEAT_RIGHT, 0, 8)),
        slow(volvoCcm, "22D950", m(BodyItem.BLOWER, 0, 16, 1.0 / 64)),
    )
    val volvo = beams + listOf(
        fast(fordBody, "22C259", s(BodyItem.LOCKED, 0, 8, on = 2..2)),
        fast(fordBrakes, "222B00", s(BodyItem.BRAKE_LIGHT, 0)),
    ) + volvoClimate

    // ------------------------------------------------------------------------------------------ Toyota / Lexus
    private val toyotaAbs = HvEcu("7B0", "7B8")
    private val toyotaClimate = HvEcu("7C4", "7CC")
    val toyotaBrakes = listOf(fast(toyotaAbs, "211F", s(BodyItem.BRAKE_LIGHT, 0), s(BodyItem.PARKING_BRAKE, 1)))
    private val toyotaClimateNew = listOf(
        slow(toyotaClimate, "221001", m(BodyItem.CABIN_TEMP, 0, 16, 0.01, signed = true)),
        slow(toyotaClimate, "221002", m(BodyItem.OUTSIDE_TEMP, 0, 16, 0.01, signed = true)),
        slow(toyotaClimate, "222801", m(BodyItem.BLOWER_LEVEL, 0, 8)),
    )
    val toyota = toyotaBrakes + listOf(
        slow(toyotaClimate, "2121", m(BodyItem.CABIN_TEMP, 0, 8, 0.25, -6.5)),
        slow(toyotaClimate, "2129", m(BodyItem.SET_TEMP, 0, 8)),
        slow(toyotaClimate, "213C", m(BodyItem.BLOWER_LEVEL, 0, 8)),
    ) + toyotaClimateNew

    // ------------------------------------------------------------------------------------------- druge znamke
    private val niClimate = HvEcu("744", "764", flow = true)
    val nissan = listOf(
        fast(HvEcu("707", "727", flow = true), "220103", s(BodyItem.RIGHT_SIGNAL, 0), s(BodyItem.LEFT_SIGNAL, 1)),
        fast(HvEcu("75C", "77C", flow = true), "2101", s(BodyItem.LOW_BEAM, 56)),
        slow(niClimate, "2110", m(BodyItem.OUTSIDE_TEMP, 0, 8, 1.0, -40.0), m(BodyItem.CABIN_TEMP, 8, 8, 1.0, -40.0), s(BodyItem.AC, 80)),
    )
    private val mitsuClimate = HvEcu("688", "511", flow = true)
    val mitsubishi = listOf(
        fast(mitsuClimate, "2123", s(BodyItem.AC, 6)),
        slow(mitsuClimate, "2110", m(BodyItem.CABIN_TEMP, 0, 8, 0.25, -16.0)),
    )
    private val mgVcu = HvEcu("7E3", "7EB")
    val mg = listOf(
        fast(HvEcu("740", "748"), "22D117", s(BodyItem.LOW_BEAM, 0)),
        fast(mgVcu, "22D112", s(BodyItem.TRUNK, 2), s(BodyItem.HOOD, 3), s(BodyItem.DOOR_REAR_RIGHT, 4), s(BodyItem.DOOR_REAR_LEFT, 5),
            s(BodyItem.DOOR_PASSENGER, 6), s(BodyItem.DOOR_DRIVER, 7)),
        fast(mgVcu, "22BA40", s(BodyItem.PARKING_BRAKE, 0, 8)),
    )
    val jlr = listOf(
        slow(HvEcu("733", "73B"), "22DD04", m(BodyItem.CABIN_TEMP, 0, 8, 1.0, -40.0)),
        slow(HvEcu("7E4", "7EC"), "22DD04", m(BodyItem.CABIN_TEMP, 0, 8, 1.0, -40.0)),
    )
    val subaru = listOf(fast(HvEcu("7A2", "7AA"), "221230", s(BodyItem.BRAKE_LIGHT, 0, 8))) + toyotaClimateNew
    val chevrolet = listOf(slow(HvEcu("7E4", "7EC"), "22451E", m(BodyItem.BLOWER, 0, 8, 100.0 / 255)))
    val smart = listOf(
        fast(HvEcu("745", "765", flow = true), "2125", s(BodyItem.LOCKED, 0, 8)),
        slow(HvEcu("7E4", "7EC"), "2234CB", m(BodyItem.BLOWER, 0, 8, 2.0)),
    )
}

/** Zaprt seznam za CommandPolicy. */
object BodyCatalog {
    private val commands = BodyFamily.entries.flatMap { it.commands }
    val allowed: Map<String, Set<String>> = commands.groupBy { it.ecu.header }.mapValues { (_, c) -> c.map { it.cmd }.toSet() }
    val receive: Set<String> = commands.map { it.ecu.rx }.toSet()
    val flowHeaders: Set<String> = commands.filter { it.ecu.confirm }.map { it.ecu.flowId }.toSet()
    val priorities: Set<String> = commands.mapNotNull { it.ecu.priority }.toSet()
}
