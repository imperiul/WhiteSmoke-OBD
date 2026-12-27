package si.whitesmoke.obd.obd.control

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ev.HvEcu

/**
 * Nastavitev v kodirnem zapisu krmilnika (FS-UPR-07): zapis je dolg več bajtov, spremeni pa se samo [mask] v bajtu [index].
 * Celoten zapis se prej prebere, zato vse drugo ostane natanko tako, kot je bilo.
 */
class CarCoding(
    val id: String, val label: L, val ecu: HvEcu,
    /** številke delov (F187), za katere je zapis objavljen */
    val parts: Regex,
    val index: Int, val mask: Int, val options: Map<Int, L>,
    val note: L? = null,
) {
    fun value(record: IntArray): Int? = record.getOrNull(index)?.let { it and mask }?.takeIf { it in options }
    fun changed(record: IntArray, value: Int): IntArray = record.copyOf().also { it[index] = (it[index] and mask.inv() and 0xFF) or value }
}

/**
 * Javno objavljene nastavitve skupine VW (uporabljena so le dejstva: krmilnik, bajt, bit): vwcoding.ru (Kanaduchi/vwcoding), m9/vcds-kb, forum T6 (Transporter), clusterleg (BSD-2, tudi postopek zapisa).
 *
 * NAMENOMA IZPUŠČENO: opozorilo za pas, dnevne luči, zavore in ESC, volan, tempomat in asistenti, tlak v pnevmatikah, alarm, zračne blazine
 * ter vse, kar zahteva odklepanje krmilnika (27) – tudi število utripov smernikov pri VW (prilagoditev z varnostno prijavo). Fordovo število utripov
 * (as-built 724-01-01) prav tako ne: preslikava v ukaz ni potrjena, zapis pa je v krmilniku volanskega droga.
 */
object CodingCatalog {
    /** kodirni zapis krmilnika */
    const val DID = "0600"
    private val OFF = L("Izklopljeno", "Off")
    private val ON = L("Vklopljeno", "On")
    private val cluster = HvEcu("714", "77E")
    private val climate = HvEcu("746", "7B0")
    private val body = HvEcu("70E", "778")
    private val radio = HvEcu("773", "7DD")

    /** platformi MQB in PQ26; Golf 8, Octavia 4 (5E3) in električni ID zapis zaščitijo in jih tu ni */
    private const val MQB = "(5G[0-9A-Z]|5E[01]|5F[0-9A]|5NA|5TA|510|3G[0-9]|3V[0-9]|2G[0-9A]|17A|565|57A|654|575|6F[0-9]|2Q0|6C0|6V0|5JA)"
    private val mqbCluster = Regex("^${MQB}920.*")
    private val sweepCluster = Regex("^${MQB}920(?!79[01]D).*")
    private val rapidCluster = Regex("^5JA9207.*")
    private val audiCockpit = Regex("^8V0920890.*")
    private val mqbClimate = Regex("^${MQB.replace("(", "(5Q0|3Q0|5HB|")}907044.*")
    private val mqbBody = Regex("^(5Q0|5QE|3Q0)937.*")
    private val t6Body = Regex("^7E0937.*")

    /** infotainment pred letom 2020 (MIB, MIB2); novejši (MIB3) zapis zaščitijo */
    private val mibRadio = Regex("^(5JA|5Q0|3Q0)035.*")
    private val rapidRadio = Regex("^5JA035.*")
    private val pq26Body = Regex("^(5JA|6C0|6V0)937.*")

    private fun bit(id: String, label: L, ecu: HvEcu, parts: Regex, index: Int, bit: Int, note: L? = null) =
        CarCoding(id, label, ecu, parts, index, 1 shl bit, linkedMapOf(0 to OFF, (1 shl bit) to ON), note)

    private fun same(s: String) = L(s, s)

    val vag = listOf(
        bit("vw_sweep", L("Kazalci ob vklopu kontakta enkrat zanihajo", "Needle sweep when the ignition is switched on"), cluster, sweepCluster, 1, 0),
        bit("vw_lap", L("Merilnik časa kroga v instrumentni plošči", "Lap timer in the instrument cluster"), cluster, mqbCluster, 1, 3),
        bit("vw_refuel", L("Prikaz, koliko goriva gre še v rezervoar", "Show how much fuel still fits in the tank"), cluster, mqbCluster, 10, 4),
        bit("vw_key", L("Opomnik »odstranite ključ«", "“Remove key” reminder"), cluster, rapidCluster, 1, 4),
        bit("vw_clock", L("12-urni prikaz ure", "12-hour clock"), cluster, rapidCluster, 6, 7),
        bit("audi_lap", L("Merilnik časa kroga v instrumentni plošči", "Lap timer in the instrument cluster"), cluster, audiCockpit, 1, 3),
        bit("audi_g", L("Prikaz pospeška (G)", "Acceleration display (G)"), cluster, audiCockpit, 10, 2),
        bit("audi_power", L("Prikaz moči in navora", "Power and torque display"), cluster, audiCockpit, 15, 4),
        bit("vw_fan", L("Prikaz hitrosti ventilatorja tudi v načinu AUTO", "Show the fan speed in AUTO mode"), climate, mqbClimate, 11, 6),
        bit("vw_recirc", L("Klima si zapomni notranje kroženje zraka", "Climate control remembers air recirculation"), climate, Regex("^5JA907044.*"), 3, 1),
        bit("vw_recirc_manual", L("Ročna klima si zapomni notranje kroženje zraka", "Manual A/C remembers air recirculation"), climate, Regex("^5JA820045.*"), 4, 4),
        bit("vw_mirror_heat", L("Ogrevanje ogledal skupaj z zadnjim steklom", "Heat the mirrors together with the rear window"), body, mqbBody, 15, 3,
            L("Pri Tiguanu po navedbi vira ne deluje.", "According to the source it does not work on the Tiguan.")),
        bit("vw_one_door", L("Daljinec najprej odklene le voznikova vrata", "The remote unlocks only the driver door first"), body, mqbBody, 0, 0),
        CarCoding("vw_beep", L("Zvočna potrditev zaklepanja in odklepanja", "Sound when locking and unlocking"), body, pq26Body, 5, 0x15, linkedMapOf(0 to OFF, 0x15 to ON)),
        bit("vw_am", L("Radio: skrij področje AM (srednji val)", "Radio: hide the AM band"), radio, mibRadio, 14, 1),
        CarCoding("skoda_start", L("Začetna slika infotainmenta", "Infotainment start screen"), radio, rapidRadio, 18, 0xFF, linkedMapOf(0 to L("Običajna", "Standard"),
            1 to same("RS"), 2 to same("Scout"), 3 to same("Laurin & Klement"), 4 to same("GreenLine"), 7 to same("Monte Carlo"), 8 to same("Sportline")),
            L("Sliko pokaže le, če jo ima radio shranjeno.", "The picture appears only if the radio has it stored.")),
        bit("t6_auto_lock", L("Samodejno zaklepanje med vožnjo", "Lock automatically while driving"), body, t6Body, 0, 4),
        bit("t6_auto_unlock", L("Samodejno odklepanje ob izvleku ključa", "Unlock automatically when the key is removed"), body, t6Body, 0, 3),
        bit("t6_leaving", L("Luči ob odklepanju (Leaving Home)", "Lights when unlocking (Leaving Home)"), body, t6Body, 10, 1),
        bit("t6_coming", L("Luči po zaklepanju (Coming Home)", "Lights after locking (Coming Home)"), body, t6Body, 10, 2),
        bit("t6_tear_wipe", L("Dodaten zamah brisalcev po pranju stekla", "Extra wipe after washing the windscreen"), body, t6Body, 14, 4),
    )

    /** naslov → branje, potrebno za kodiranje (ne spreminja ničesar) */
    val reads: Map<String, Set<String>> = vag.associate { it.ecu.header to setOf("22$DID", "22F187", "22F1A5") }
    val receive: Set<String> = vag.map { it.ecu.rx }.toSet()
    val flowHeaders: Set<String> = vag.filter { it.ecu.confirm }.map { it.ecu.flowId }.toSet()

    /** nastavitev adapterja: s katerega naslova krmilnik potrdi dolgo sporočilo (priročnik OBDLink FRPM, STCFCPA) */
    val pairs: Set<String> = vag.filter { it.ecu.confirm }.map { pair(it.ecu) }.toSet()
    fun pair(e: HvEcu) = "STCFCPA${e.header},${e.rx}"

    /** Neodvisna kontrola tik pred pošiljanjem: zapis sme od prebranega odstopati samo v eni znani nastavitvi z znano vrednostjo. */
    fun writes(header: String, old: IntArray, new: IntArray): Boolean = old.size == new.size && vag.any { c ->
        c.ecu.header == header && c.index < old.size && c.value(old) != null && c.value(new) != null &&
            old.indices.all { i -> old[i] == new[i] || (i == c.index && (old[i] xor new[i]) and c.mask.inv() == 0) }
    }
}
