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
 *  - Nissan Almera N18 / Versa (odklepanje): javni zapis prometa dodatne naprave za zaklepanje,
 *  - Nissan Qashqai J10 (nissan-qashqai-can-info), Leaf ZE1 (predstavitev Black Hat Asia 2025), Hyundai Ioniq (canair, MIT),
 *  - BMW / MINI: glej [BmwControls].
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
    /** branje, ki ga pozna le pravi krmilnik; dokler ne odgovori, se ne pošlje nič */
    val probe: String? = null,
    /** seja, v kateri se ukaz ponovi, če ga krmilnik v običajni ne sprejme (NRC 7E, 7F) */
    val retry: String? = null,
)

/** Skupina gumbov na zaslonu. */
enum class ControlGroup { DOORS, WINDOWS, LIGHTS, SCREENS, COMFORT, SEATS }

/** Enkratno dejanje. [recipes] se poskusijo po vrsti le, dokler avto ni sprejel še nobenega ukaza. */
class CarAction(val id: String, val label: L, val recipes: List<ControlRecipe>, val note: L? = null, val group: ControlGroup = ControlGroup.DOORS)

/** Trajna nastavitev: natanko en bajt. Pred zapisom se prebere; zapiše se le znana vrednost in le, če je znana tudi trenutna. */
class CarSetting(val id: String, val label: L, val ecu: HvEcu, val open: String, val close: String, val read: String, val write: String, val options: Map<Int, L>) {
    fun command(value: Int) = write + value.hex()
}

enum class ControlFamily(val label: String, val makes: List<String>, val models: L, val actions: List<CarAction>, val settings: List<CarSetting> = emptyList(), val codings: List<CarCoding> = emptyList()) {
    TOYOTA("Toyota / Lexus", listOf("toyota", "lexus"),
        L("Prijavljeno, da deluje: Prius Alpha 2011, Prius Plug-in 2014. Iste ukaze za zaklepanje in odklepanje uporabljata odprtokodna projekta za novejše modele (dragonpilot, FrogPilot). Ukazi za okna, luči in zagon javno niso znani.",
            "Reported working on: Prius Alpha 2011, Prius Plug-in 2014. Two open-source projects for newer models (dragonpilot, FrogPilot) use the same lock and unlock commands. Commands for windows, lights and starting are not publicly known."),
        ControlLists.toyota),
    HYUNDAI_KIA("Hyundai / Kia / Genesis", listOf("hyundai", "kia", "genesis"),
        L("Zapis za: Hyundai Ioniq (največ dejanj), Kia Soul EV, Kia e-Niro, Hyundai Kona EV, Hyundai Ioniq 5. Pri drugih modelih ni potrjeno.",
            "Documented for: Hyundai Ioniq (most actions), Kia Soul EV, Kia e-Niro, Hyundai Kona EV, Hyundai Ioniq 5. Unconfirmed on other models."),
        ControlLists.hyundaiKia),
    NISSAN("Nissan / Infiniti", listOf("nissan", "infiniti"),
        L("Zapis za: Nissan Qashqai J10 2013 (največ dejanj), Leaf do 2017 in od 2018, 370Z, Almera N18 / Versa (le odklepanje). Pri drugih modelih ni potrjeno.",
            "Documented for: Nissan Qashqai J10 2013 (most actions), Leaf up to 2017 and from 2018, 370Z, Almera N18 / Versa (unlock only). Unconfirmed on other models."),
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
    VAG("Volkswagen / Audi / Škoda / SEAT / Cupra", listOf("volkswagen", "vw", "audi", "škoda", "skoda", "seat", "cupra"),
        L("Nastavitve so objavljene za: VW, Škoda in SEAT na platformah MQB in PQ26 (pribl. 2012–2020), Audi A3 8V z digitalno ploščo, Transporter T6. Pokažejo se le, če se ujema številka dela v krmilniku. Novejši avti (Golf 8, Octavia 4, ID) spremembe zaščitijo.",
            "Settings are published for: VW, Škoda and SEAT on the MQB and PQ26 platforms (about 2012–2020), Audi A3 8V with the digital cluster, Transporter T6. They appear only if the part number in the control unit matches. Newer cars (Golf 8, Octavia 4, ID) protect these changes."),
        emptyList(), codings = CodingCatalog.vag),
    BMW("BMW / MINI / Rolls-Royce", listOf("bmw", "mini", "rolls-royce"),
        L("Zapis za serije F, G in I (pribl. od 2009) ter MINI od 2014. Zaklepanje je potrjeno na BMW serije 6 (2014), drugo iz javne dokumentacije krmilnikov. Luči in pri starejših tudi okna potrebujejo adapter s čipom STN. Serija E ni podprta; najnovejši avti ukaze lahko zavrnejo.",
            "Documented for the F, G and I series (from about 2009) and MINI from 2014. Locking is confirmed on a 6 Series (2014), the rest comes from public control unit documentation. Lights, and windows on older cars, need an adapter with an STN chip. The E series is not supported; the newest cars may refuse the commands."),
        BmwControls.actions),
    ;

    companion object {
        fun of(make: String?): ControlFamily? = make?.trim()?.lowercase()?.let { m -> entries.firstOrNull { m in it.makes } }
    }
}

internal object ControlLists {
    val LOCK = L("Zakleni vrata", "Lock the doors")
    val UNLOCK = L("Odkleni vrata", "Unlock the doors")
    val BOOT = L("Odpri prtljažnik", "Open the boot")
    val UNLOCK_DRIVER = L("Odkleni le vrata voznika", "Unlock the driver door only")
    val LEFT = L("Levi smernik za 3 sekunde", "Left indicator for 3 seconds")
    val RIGHT = L("Desni smernik za 3 sekunde", "Right indicator for 3 seconds")
    val PARKING = L("Pozicijske luči za 3 sekunde", "Parking lights for 3 seconds")
    val LOW = L("Kratke luči za 3 sekunde", "Low beam for 3 seconds")
    val HIGH = L("Dolge luči za 3 sekunde", "High beam for 3 seconds")
    val FRONT_FOG = L("Prednje meglenke za 3 sekunde", "Front fog lights for 3 seconds")
    val REAR_FOG = L("Zadnja meglenka za 3 sekunde", "Rear fog light for 3 seconds")
    val BRAKE_LIGHT = L("Zavorne luči za 3 sekunde (preverjanje žarnic)", "Brake lights for 3 seconds (bulb check)")
    val CABIN = L("Luč v kabini za 3 sekunde", "Cabin light for 3 seconds")
    val HORN = L("Hupa (kratek pisk)", "Horn (one short honk)")
    val FOLD = L("Zloži ogledala", "Fold the mirrors")
    val UNFOLD = L("Razpri ogledala", "Unfold the mirrors")
    val WIPERS = L("Brisalci za 3 sekunde", "Wipers for 3 seconds")
    val REAR_WIPER = L("Zadnji brisalec za nekaj sekund", "Rear wiper for a few seconds")
    val WIPER_NOTE = L("Brisalci se premaknejo: roke stran, steklo naj ne bo zamrznjeno.", "The wipers will move: keep hands away, and do not use it on a frozen windscreen.")
    val SEAT_NOTE = L("Sedež se premakne: za njim in pod njim ne sme biti nikogar.", "The seat will move: nobody may be behind or under it.")
    val LOCK_NOTE = L("Ključ imejte pri sebi, ne v avtu. Alarm se morda ne vklopi.", "Keep the key with you, not in the car. The alarm may not be armed.")
    val UNLOCK_NOTE = L("Vklopljenega alarma to morda ne izklopi.", "This may not switch off an armed alarm.")
    val BOOT_NOTE = L("Za avtom naj bo dovolj prostora za pokrov.", "Make sure there is room for the lid behind the car.")

    // ---- Toyota / Lexus: krmilnik karoserije 750, podnaslov 40; seja ni potrebna
    private val toyotaBody = HvEcu("750", "758", ext = "40", tester = "40")
    private fun toyota(id: String, label: L, cmd: String, note: L? = null) = CarAction(id, label, listOf(ControlRecipe(toyotaBody, null, listOf(cmd))), note)
    val toyota = listOf(
        toyota("lock", LOCK, "3011008000", LOCK_NOTE),
        toyota("unlock", UNLOCK, "3011004000", UNLOCK_NOTE),
        toyota("unlock_driver", UNLOCK_DRIVER, "3011002000", UNLOCK_NOTE),
        toyota("boot", BOOT, "3011000080", BOOT_NOTE),
    )

    // ---- Hyundai / Kia: 770 (pri Soul EV 771), ogledala 7A0; seja 1003, na koncu 1001
    private val igmp = HvEcu("770", "778")
    private val sjb = HvEcu("771", "779")
    private val bcm = HvEcu("7A0", "7A8")
    private fun hk(id: String, label: L, cmd: String, note: L? = null, off: String? = null) =
        CarAction(id, label, listOf(igmp, sjb).map { ControlRecipe(it, "1003", listOf(cmd), if (off != null) 3_000 else 0, listOfNotNull(off), "1001") }, note, if (off != null) ControlGroup.LIGHTS else ControlGroup.DOORS)
    private fun mirror(id: String, label: L, cmd: String) = CarAction(id, label, listOf(ControlRecipe(bcm, "1003", listOf(cmd), close = "1001")), null, ControlGroup.COMFORT)
    private val seat = HvEcu("7A3", "7AB")
    private val sound = HvEcu("736", "73E")
    private val meter = HvEcu("7C6", "7CE")
    /** naprava [did] (en ali več) na [e] vklopljena [ms], nato izklopljena */
    private fun timed(e: HvEcu, id: String, label: L, group: ControlGroup, vararg did: String, ms: Long = 3_000, note: L? = null) =
        CarAction(id, label, listOf(ControlRecipe(e, "1003", did.map { "2F${it}03" }, ms, did.map { "2F${it}00" }, "1001")), note, group)
    private fun seatMove(id: String, label: L, did: String) = timed(seat, id, label, ControlGroup.SEATS, did, ms = 1_000, note = SEAT_NOTE)
    val hyundaiKia = listOf(
        hk("lock", LOCK, "2FBC1003", LOCK_NOTE),
        hk("unlock", UNLOCK, "2FBC1103", UNLOCK_NOTE),
        hk("boot", BOOT, "2FBC0903", BOOT_NOTE),
        hk("left", LEFT, "2FBC1503", off = "2FBC1500"),
        hk("right", RIGHT, "2FBC1603", off = "2FBC1600"),
        timed(igmp, "parking_light", PARKING, ControlGroup.LIGHTS, "BC04"),
        timed(igmp, "low_beam", LOW, ControlGroup.LIGHTS, "BC01"),
        timed(igmp, "high_beam", HIGH, ControlGroup.LIGHTS, "BC02"),
        timed(igmp, "front_fog", FRONT_FOG, ControlGroup.LIGHTS, "BC03"),
        timed(igmp, "rear_fog", REAR_FOG, ControlGroup.LIGHTS, "BC08"),
        timed(igmp, "brake_light", BRAKE_LIGHT, ControlGroup.LIGHTS, "BC2B", "BC2C", "BC2D"),
        timed(bcm, "cabin_light", CABIN, ControlGroup.LIGHTS, "B019"),
        timed(bcm, "puddle_light", L("Luči ob vratih za 3 sekunde", "Puddle lights for 3 seconds"), ControlGroup.LIGHTS, "B025"),
        timed(igmp, "boot_light", L("Luč v prtljažniku za 3 sekunde", "Boot light for 3 seconds"), ControlGroup.LIGHTS, "BC1C"),
        timed(igmp, "horn", L("Hupa alarma (zelo glasna, kratko)", "Alarm horn (very loud, short)"), ControlGroup.COMFORT, "BC07", ms = 300),
        CarAction("sound", L("Zvok za pešce (električni in hibridi)", "Pedestrian sound (electric and hybrid)"), listOf(ControlRecipe(sound, "1003", listOf("2FF011030001"), 5_000, listOf("2FF01100"), "1001")), null, ControlGroup.COMFORT),
        timed(meter, "cluster_lamps", L("Vse lučke instrumentne plošče za 5 sekund", "All instrument cluster lamps for 5 seconds"), ControlGroup.SCREENS, "B001", ms = 5_000,
            note = L("Zasvetijo vse opozorilne lučke. To ni okvara: tako vidite, ali katera ne dela.", "All warning lamps light up. This is not a fault: it shows whether one of them has failed.")),
        mirror("mirrors_fold", FOLD, "2FB05B03"),
        mirror("mirrors_unfold", UNFOLD, "2FB05C03"),
        timed(bcm, "wipers", WIPERS, ControlGroup.COMFORT, "B008", note = WIPER_NOTE),
        timed(igmp, "rear_defrost", L("Ogrevanje zadnjega stekla za 10 sekund", "Rear window heating for 10 seconds"), ControlGroup.COMFORT, "BC0C", ms = 10_000),
        seatMove("seat_forward", L("Voznikov sedež naprej (1 s)", "Driver seat forward (1 s)"), "B401"),
        seatMove("seat_back", L("Voznikov sedež nazaj (1 s)", "Driver seat back (1 s)"), "B402"),
        seatMove("seat_upright", L("Naslonjalo pokonci (1 s)", "Backrest upright (1 s)"), "B403"),
        seatMove("seat_recline", L("Naslonjalo nazaj (1 s)", "Backrest back (1 s)"), "B404"),
        seatMove("seat_front_up", L("Sedež spredaj višje (1 s)", "Seat front up (1 s)"), "B405"),
        seatMove("seat_front_down", L("Sedež spredaj nižje (1 s)", "Seat front down (1 s)"), "B406"),
        seatMove("seat_rear_up", L("Sedež zadaj višje (1 s)", "Seat rear up (1 s)"), "B407"),
        seatMove("seat_rear_down", L("Sedež zadaj nižje (1 s)", "Seat rear down (1 s)"), "B408"),
    )

    // ---- Nissan: 745, seja 10C0 (Leaf) ali 1003 (novejši)
    private val nissanBody = HvEcu("745", "765")
    private fun leaf(vararg on: String, hold: Long = 0, off: String? = null) = ControlRecipe(nissanBody, "10C0", on.toList(), hold, listOfNotNull(off))
    // tretji bajt: 00 = enkratno, 20 = za 5 sekund, nato naprava sama ugasne. Krmilnik, ki 05 ne pozna, pozna 07.
    private fun five(id: String, label: L, group: ControlGroup, cmd: String, note: L? = null) = CarAction(id, label, listOf(leaf(cmd)), note, group)
    val nissan = listOf(
        CarAction("lock", LOCK, listOf(leaf("30050001"), leaf("30070001")), LOCK_NOTE),
        CarAction("unlock", UNLOCK, listOf(leaf("30050002"), leaf("30070002"), ControlRecipe(nissanBody, "1003", listOf("2F023F030001"), 500, listOf("2F023F030000"))), UNLOCK_NOTE),
        CarAction("unlock_driver", UNLOCK_DRIVER, listOf(leaf("30070003")), UNLOCK_NOTE),
        CarAction("boot", BOOT, listOf(leaf("30260001")), BOOT_NOTE),
        five("left", L("Levi smernik za 5 sekund", "Left indicator for 5 seconds"), ControlGroup.LIGHTS, "304C2002"),
        five("right", L("Desni smernik za 5 sekund", "Right indicator for 5 seconds"), ControlGroup.LIGHTS, "304C2001"),
        five("parking_light", L("Pozicijske luči za 5 sekund", "Parking lights for 5 seconds"), ControlGroup.LIGHTS, "303A2001"),
        five("high_beam", L("Dolge luči za 5 sekund", "High beam for 5 seconds"), ControlGroup.LIGHTS, "303B2002"),
        five("front_fog", L("Prednje meglenke za 5 sekund", "Front fog lights for 5 seconds"), ControlGroup.LIGHTS, "303D2001"),
        five("rear_fog", L("Zadnja meglenka za 5 sekund", "Rear fog light for 5 seconds"), ControlGroup.LIGHTS, "303E2001"),
        five("cabin_light", L("Luč v kabini za 5 sekund", "Cabin light for 5 seconds"), ControlGroup.LIGHTS, "30172001"),
        CarAction("horn", HORN, listOf(leaf("30220001"), ControlRecipe(HvEcu("74D", "76D"), "10C0", listOf("30050001"))), null, ControlGroup.COMFORT),
        five("mirrors_fold", FOLD, ControlGroup.COMFORT, "30690001"),
        five("mirrors_unfold", UNFOLD, ControlGroup.COMFORT, "30690002"),
        five("wipers", L("Brisalci: en zamah", "Wipers: one wipe"), ControlGroup.COMFORT, "30452003", WIPER_NOTE),
        five("rear_wiper_run", REAR_WIPER, ControlGroup.COMFORT, "30482001", WIPER_NOTE),
        five("rear_defrost", L("Ogrevanje zadnjega stekla za 5 sekund", "Rear window heating for 5 seconds"), ControlGroup.COMFORT, "300B2001"),
        CarAction("low_beam", L("Kratke luči za 1 sekundo", "Low beam for 1 second"), listOf(leaf("303B2001", hold = 1_000, off = "303B2000")), null, ControlGroup.LIGHTS),
        CarAction("buzzer", L("Brenčač v kabini", "Buzzer in the cabin"), listOf(leaf("30082001", hold = 700, off = "30082000")), null, ControlGroup.COMFORT),
    )

    // ---- Renault Kangoo Z.E.: 745, seja 10C0. Pozor: pri smartu sta vrednosti drugačni.
    val renault = listOf(
        CarAction("lock", LOCK, listOf(leaf("30010001")), LOCK_NOTE),
        CarAction("unlock", UNLOCK, listOf(leaf("30010002")), UNLOCK_NOTE),
    )

    // ---- smart EQ (453): 745 in 74D, seja 10C0, na koncu 1081
    private val smartFront = HvEcu("74D", "76D")
    private fun eq(id: String, label: L, cmd: String, note: L? = null) = CarAction(id, label, listOf(ControlRecipe(nissanBody, "10C0", listOf(cmd), close = "1081")), note, if (id == "indicators") ControlGroup.LIGHTS else ControlGroup.DOORS)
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
        CarAction(id, label, listOf(ControlRecipe(gmBody, "3E", on.toList(), if (off != null) 3_000 else 0, listOfNotNull(off))), note, if (off != null) ControlGroup.LIGHTS else ControlGroup.DOORS)
    val gm = listOf(
        gm("lock", LOCK, "AE010101000000", note = LOCK_NOTE),
        gm("unlock", UNLOCK, "AE010404000000", "AE010202000000", note = UNLOCK_NOTE),
        gm("unlock_driver", UNLOCK_DRIVER, "AE010404000000", note = UNLOCK_NOTE),
        gm("parking_light", PARKING, "AE07FF2FFF2FFF", off = "AE07FF00000000"),
        gm("cabin_light", CABIN, "AE08017FFF0000", off = "AE080100000000"),
    )
}

object ControlCatalog {
    private val recipes = ControlFamily.entries.flatMap { f -> f.actions.flatMap { it.recipes } }
    private val settings = ControlFamily.entries.flatMap { it.settings }
    private val ecus = (recipes.map { it.ecu } + settings.map { it.ecu }).distinct()

    /** Isti naslov ATSH ima pri BMW in Toyoti več krmilnikov, ki jih loči razširjeni naslov (ATCEA): »6F1/40« je drug kot »6F1/72«. */
    fun key(header: String, ext: String?) = if (ext == null) header else "$header/$ext"
    private val HvEcu.key get() = key(header, ext)

    /** krmilnik ([key]) → ukazi, dovoljeni LE z dovolilnico */
    val controls: Map<String, Set<String>> = buildMap<String, MutableSet<String>> {
        for (r in recipes) getOrPut(r.ecu.key) { mutableSetOf() }.let { it += r.on; it += r.off; it += listOfNotNull(r.open, r.close); if (r.retry != null) it += listOf(r.retry, "1001") }
        for (s in settings) getOrPut(s.ecu.key) { mutableSetOf() }.let { it += s.options.keys.map(s::command); it += s.open; it += s.close }
    }

    /** krmilnik ([key]) → branje trenutne nastavitve ali prepoznava krmilnika (ne spreminja ničesar) */
    val reads: Map<String, Set<String>> = (settings.map { it.ecu.key to it.read } + recipes.mapNotNull { r -> r.probe?.let { r.ecu.key to it } })
        .groupBy({ it.first }, { it.second }).mapValues { it.value.toSet() }

    val headers: Set<String> = ecus.map { it.header }.toSet()

    /** ali je sporočilo predolgo za en okvir (razširjeni naslov vzame en bajt) */
    fun long(e: HvEcu, cmd: String) = cmd.length / 2 > if (e.ext == null) 7 else 6
    fun pair(e: HvEcu) = "STCFCPA${e.header}${e.ext.orEmpty()},${e.rx}${e.tester.orEmpty()}"
    /** par naslovov za pošiljanje dolgih sporočil (nastavitev adapterja STN) */
    val pairs: Set<String> = recipes.filter { r -> (r.on + r.off).any { long(r.ecu, it) } }.map { pair(it.ecu) }.toSet()

    val receive: Set<String> = ecus.map { it.rx }.toSet()
    val extended: Set<String> = ecus.mapNotNull { it.ext }.toSet()
    val testers: Set<String> = ecus.mapNotNull { it.tester }.toSet()
    val flowHeaders: Set<String> = ecus.filter { it.confirm }.map { it.flowId }.toSet()
}
