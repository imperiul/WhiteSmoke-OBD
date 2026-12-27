package si.whitesmoke.obd.obd.control

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ev.HvEcu
import si.whitesmoke.obd.platform.hex

/**
 * Upravljanje funkcij vozila (FS-UPR, zahteva lastnika 27. 12. 2026): zaklepanje, prtljažnik, smerniki, luči, hupa, ogledala in
 * nastavitve udobja. EDINI seznam ukazov, ki poleg brisanja napak niso branje. [CommandPolicy][si.whitesmoke.obd.obd.elm.CommandPolicy]
 * jih spusti le z dovolilnico [ControlPermit][si.whitesmoke.obd.obd.elm.ControlPermit] in le na naslovu, pri katerem so tu našteti.
 *
 * Vključeni so le javno objavljeni zapisi (uporabljena so dejstva, brez kopiranja kode):
 *  - Hyundai / Kia, Nissan Leaf, Renault Kangoo Z.E., smart EQ, Chevrolet / Opel: projekt Open Vehicle Monitoring System (MIT),
 *  - Toyota / Lexus: forum PriusChat (Prius Alpha 2011, Prius Plug-in 2014),
 *  - Nissan Almera N18 / Versa (odklepanje): javni zapis prometa dodatne naprave za zaklepanje.
 *
 * NAMENOMA IZPUŠČENO (varnost in zaščita pred krajo): releji vžiga in zagona, zavore in ročna zavora, opozorila za pas, zračne
 * blazine, izklop dnevnih luči, omejitve polnjenja, prijava ključev, odklepanje krmilnikov (27) in kakršno koli programiranje.
 */
class ControlRecipe(
    val ecu: HvEcu,
    /** odpre preizkusni način krmilnika (seja) ali null, če ni potreben; dokler ni potrjen, se ne pošlje nič drugega */
    val open: String?,
    val on: List<String>,
    /** kako dolgo naprava ostane vklopljena, preden sledi [off] */
    val holdMs: Long = 0,
    /** izklop – pošlje se tudi, če uporabnik zapre zaslon */
    val off: List<String> = emptyList(),
    /** vrnitev v običajni način */
    val close: String? = null,
)

/** Enkratno dejanje. [recipes] se poskusijo po vrsti le, dokler krmilnik ne potrdi [ControlRecipe.open]. */
class CarAction(val id: String, val label: L, val recipes: List<ControlRecipe>, val note: L? = null)

/** Trajna nastavitev: natanko en bajt. Pred zapisom se prebere; zapiše se le znana vrednost in le, če je znana tudi trenutna. */
class CarSetting(val id: String, val label: L, val ecu: HvEcu, val open: String, val close: String, val read: String, val write: String, val options: Map<Int, L>) {
    fun command(value: Int) = write + value.hex()
}

enum class ControlFamily(val label: String, val makes: List<String>, val models: L, val actions: List<CarAction>, val settings: List<CarSetting> = emptyList()) {
    TOYOTA("Toyota / Lexus", listOf("toyota", "lexus"),
        L("Potrjeno pri: Prius Alpha 2011, Prius Plug-in 2014. Pri drugih modelih ni potrjeno; en vir navaja, da sta zaklepanje in odklepanje zamenjana.",
            "Reported working on: Prius Alpha 2011, Prius Plug-in 2014. Unconfirmed on other models; one source lists lock and unlock the other way round."),
        ControlLists.toyota),
    HYUNDAI_KIA("Hyundai / Kia / Genesis", listOf("hyundai", "kia", "genesis"),
        L("Zapis za: Kia Soul EV, Kia e-Niro, Hyundai Kona EV, Hyundai Ioniq 5. Pri drugih modelih ni potrjeno.",
            "Documented for: Kia Soul EV, Kia e-Niro, Hyundai Kona EV, Hyundai Ioniq 5. Unconfirmed on other models."),
        ControlLists.hyundaiKia),
    NISSAN("Nissan / Infiniti", listOf("nissan", "infiniti"),
        L("Zapis za: Nissan Leaf do 2017 (vsa dejanja), Almera N18 / Versa (le odklepanje). Pri drugih modelih ni potrjeno.",
            "Documented for: Nissan Leaf up to 2017 (all actions), Almera N18 / Versa (unlock only). Unconfirmed on other models."),
        ControlLists.nissan),
    RENAULT("Renault", listOf("renault"),
        L("Zapis za: Renault Kangoo Z.E. Pri drugih modelih ni potrjeno; pri sorodnem smartu sta zaklepanje in odklepanje zamenjana.",
            "Documented for: Renault Kangoo Z.E. Unconfirmed on other models; on the related smart, lock and unlock are the other way round."),
        ControlLists.renault),
    SMART("smart", listOf("smart"),
        L("Zapis za: smart EQ fortwo / forfour (453).", "Documented for: smart EQ fortwo / forfour (453)."), ControlLists.smart, ControlLists.smartSettings),
    GM("Chevrolet / Opel / Vauxhall / Cadillac / Buick / GMC", listOf("chevrolet", "opel", "vauxhall", "cadillac", "buick", "gmc"),
        L("Zapis za: Chevrolet Volt / Opel Ampera, Chevrolet Bolt / Opel Ampera-e. Pri drugih modelih ni potrjeno.",
            "Documented for: Chevrolet Volt / Opel Ampera, Chevrolet Bolt / Opel Ampera-e. Unconfirmed on other models."),
        ControlLists.gm),
    ;

    companion object {
        fun of(make: String?): ControlFamily? = make?.trim()?.lowercase()?.let { m -> entries.firstOrNull { m in it.makes } }
    }
}

private object ControlLists {
    val LOCK = L("Zakleni vrata", "Lock the doors")
    val UNLOCK = L("Odkleni vrata", "Unlock the doors")
    val BOOT = L("Odpri prtljažnik", "Open the boot")
    val LOCK_NOTE = L("Ključ imejte pri sebi, ne v avtu. Alarm se morda ne vklopi.", "Keep the key with you, not in the car. The alarm may not be armed.")
    val UNLOCK_NOTE = L("Vklopljenega alarma to morda ne izklopi.", "This may not switch off an armed alarm.")
    val BOOT_NOTE = L("Za avtom naj bo dovolj prostora za pokrov.", "Make sure there is room for the lid behind the car.")

    // ---- Toyota / Lexus: krmilnik karoserije 750, podnaslov 40; seja ni potrebna
    private val toyotaBody = HvEcu("750", "758", ext = "40", tester = "40")
    private fun toyota(id: String, label: L, cmd: String, note: L? = null) = CarAction(id, label, listOf(ControlRecipe(toyotaBody, null, listOf(cmd))), note)
    val toyota = listOf(
        toyota("lock", LOCK, "3011008000", LOCK_NOTE),
        toyota("unlock", UNLOCK, "3011004000", UNLOCK_NOTE),
        toyota("unlock_driver", L("Odkleni le vrata voznika", "Unlock the driver door only"), "3011002000", UNLOCK_NOTE),
        toyota("boot", BOOT, "3011000080", BOOT_NOTE),
    )

    // ---- Hyundai / Kia: 770 (pri Soul EV 771), ogledala 7A0; seja 1003, na koncu 1001
    private val igmp = HvEcu("770", "778")
    private val sjb = HvEcu("771", "779")
    private val bcm = HvEcu("7A0", "7A8")
    private fun hk(id: String, label: L, cmd: String, note: L? = null, off: String? = null) =
        CarAction(id, label, listOf(igmp, sjb).map { ControlRecipe(it, "1003", listOf(cmd), if (off != null) 3_000 else 0, listOfNotNull(off), "1001") }, note)
    private fun mirror(id: String, label: L, cmd: String) = CarAction(id, label, listOf(ControlRecipe(bcm, "1003", listOf(cmd), close = "1001")))
    val hyundaiKia = listOf(
        hk("lock", LOCK, "2FBC1003", LOCK_NOTE),
        hk("unlock", UNLOCK, "2FBC1103", UNLOCK_NOTE),
        hk("boot", BOOT, "2FBC0903", BOOT_NOTE),
        hk("left", L("Levi smernik za 3 sekunde", "Left indicator for 3 seconds"), "2FBC1503", off = "2FBC1500"),
        hk("right", L("Desni smernik za 3 sekunde", "Right indicator for 3 seconds"), "2FBC1603", off = "2FBC1600"),
        mirror("mirrors_fold", L("Zloži ogledala", "Fold the mirrors"), "2FB05B03"),
        mirror("mirrors_unfold", L("Razpri ogledala", "Unfold the mirrors"), "2FB05C03"),
    )

    // ---- Nissan: 745, seja 10C0 (Leaf) ali 1003 (novejši)
    private val nissanBody = HvEcu("745", "765")
    private fun leaf(vararg on: String, hold: Long = 0, off: String? = null) = ControlRecipe(nissanBody, "10C0", on.toList(), hold, listOfNotNull(off))
    val nissan = listOf(
        CarAction("lock", LOCK, listOf(leaf("30050001")), LOCK_NOTE),
        CarAction("unlock", UNLOCK, listOf(leaf("30050002"), ControlRecipe(nissanBody, "1003", listOf("2F023F030001"), 500, listOf("2F023F030000"))), UNLOCK_NOTE),
        CarAction("horn", L("Hupa (kratek pisk)", "Horn (one short honk)"), listOf(leaf("30220001"))),
        CarAction("low_beam", L("Kratke luči za 1 sekundo", "Low beam for 1 second"), listOf(leaf("303B2001", hold = 1_000, off = "303B2000"))),
        CarAction("buzzer", L("Brenčač v kabini", "Buzzer in the cabin"), listOf(leaf("30082001", hold = 700, off = "30082000"))),
    )

    // ---- Renault Kangoo Z.E.: 745, seja 10C0. Pozor: pri smartu sta vrednosti drugačni.
    val renault = listOf(
        CarAction("lock", LOCK, listOf(leaf("30010001")), LOCK_NOTE),
        CarAction("unlock", UNLOCK, listOf(leaf("30010002")), UNLOCK_NOTE),
    )

    // ---- smart EQ (453): 745 in 74D, seja 10C0, na koncu 1081
    private val smartFront = HvEcu("74D", "76D")
    private fun eq(id: String, label: L, cmd: String, note: L? = null) = CarAction(id, label, listOf(ControlRecipe(nissanBody, "10C0", listOf(cmd), close = "1081")), note)
    val smart = listOf(
        eq("lock", LOCK, "30010000", LOCK_NOTE),
        eq("unlock", UNLOCK, "30010001", UNLOCK_NOTE),
        eq("boot", BOOT, "300500", BOOT_NOTE),
        eq("indicators", L("Smerniki utripnejo", "Flash the indicators"), "30082002"),
    )
    private val OFF = L("Izklopljeno", "Off")
    private val ON = L("Vklopljeno", "On")
    private fun set(id: String, label: L, ecu: HvEcu, read: String, write: String, on: Int = 0x80) =
        CarSetting(id, label, ecu, "10C0", "1081", read, write, linkedMapOf(0x00 to OFF, on to ON))
    val smartSettings = listOf(
        set("lock_beep", L("Pisk ob zaklepanju z daljincem", "Beep when locking with the remote"), nissanBody, "2114", "3B14"),
        set("remote_boot", L("Odpiranje prtljažnika z daljincem", "Open the boot with the remote"), nissanBody, "2178", "3B78"),
        set("remote_climate", L("Ogrevanje ali hlajenje pred vožnjo z daljincem", "Pre-heating or cooling with the remote"), nissanBody, "2177", "3B77", 0x03),
        set("key_reminder", L("Opomnik na pozabljen ključ", "Key reminder"), nissanBody, "215E", "3B5E"),
        set("rear_wiper", L("Zadnji brisalec ob vzvratni vožnji", "Rear wiper when reversing"), nissanBody, "2158", "3B58"),
        set("auto_light_body", L("Samodejne luči (krmilnik karoserije)", "Automatic headlights (body control unit)"), nissanBody, "221042", "2E1042", 0x01),
        set("auto_light", L("Samodejne luči (prednji modul)", "Automatic headlights (front module)"), smartFront, "220023", "2E0023"),
        set("welcome_light", L("Luči za dobrodošlico in slovo", "Welcome and goodbye lights"), smartFront, "220334", "2E0334"),
        set("auto_wipe", L("Samodejni brisalci", "Automatic wipers"), smartFront, "22033C", "2E033C"),
    )

    // ---- GM: 241/641; 3E odpre upravljanje, AE = naprave. Upravljanje ugasne samo, ko tester umolkne.
    private val gmBody = HvEcu("241", "641")
    private fun gm(id: String, label: L, vararg on: String, note: L? = null, off: String? = null) =
        CarAction(id, label, listOf(ControlRecipe(gmBody, "3E", on.toList(), if (off != null) 3_000 else 0, listOfNotNull(off))), note)
    val gm = listOf(
        gm("lock", LOCK, "AE010101000000", note = LOCK_NOTE),
        gm("unlock", UNLOCK, "AE010404000000", "AE010202000000", note = UNLOCK_NOTE),
        gm("unlock_driver", L("Odkleni le vrata voznika", "Unlock the driver door only"), "AE010404000000", note = UNLOCK_NOTE),
        gm("parking_light", L("Pozicijske luči za 3 sekunde", "Parking lights for 3 seconds"), "AE07FF2FFF2FFF", off = "AE07FF00000000"),
        gm("cabin_light", L("Luč v kabini za 3 sekunde", "Cabin light for 3 seconds"), "AE08017FFF0000", off = "AE080100000000"),
    )
}

object ControlCatalog {
    private val recipes = ControlFamily.entries.flatMap { f -> f.actions.flatMap { it.recipes } }
    private val settings = ControlFamily.entries.flatMap { it.settings }
    private val ecus = (recipes.map { it.ecu } + settings.map { it.ecu }).distinct()

    /** naslov → ukazi, dovoljeni LE z dovolilnico */
    val controls: Map<String, Set<String>> = buildMap<String, MutableSet<String>> {
        for (r in recipes) getOrPut(r.ecu.header) { mutableSetOf() }.let { it += r.on; it += r.off; it += listOfNotNull(r.open, r.close) }
        for (s in settings) getOrPut(s.ecu.header) { mutableSetOf() }.let { it += s.options.keys.map(s::command); it += s.open; it += s.close }
    }

    /** naslov → branje trenutne nastavitve (ne spreminja ničesar) */
    val reads: Map<String, Set<String>> = settings.groupBy { it.ecu.header }.mapValues { (_, l) -> l.map { it.read }.toSet() }

    val receive: Set<String> = ecus.map { it.rx }.toSet()
    val extended: Set<String> = ecus.mapNotNull { it.ext }.toSet()
    val testers: Set<String> = ecus.mapNotNull { it.tester }.toSet()
    val flowHeaders: Set<String> = ecus.filter { it.confirm }.map { it.flowId }.toSet()
}
