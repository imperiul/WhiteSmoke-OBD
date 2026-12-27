package si.whitesmoke.obd.obd.control

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ev.HvEcu

/**
 * BMW / MINI / Rolls-Royce serij F, G in I (FS-UPR-08, -09): okna, strešno okno, ključavnice, luči, brisalci, ogrevanje, instrumentna
 * plošča in osrednji zaslon. Vir dejstev: javna
 * dokumentacija opisov krmilnikov (ediabasx-docs-sgbd) in odprtokodni projekt my-car (zaklepanje potrjeno na BMW serije 6, 2014).
 *
 * Isti ukaz ima v različnih generacijah različne argumente (F10: 1 = odpri, F30: 0 = odpri), zato vsak zapis najprej prebere
 * podatek, ki ga pozna le pravi krmilnik ([ControlRecipe.probe]); če ga ne dobi, se ne pošlje nič. Naprave se ugasnejo same.
 */
internal object BmwControls {
    private fun ecu(a: String) = HvEcu("6F1", "6$a", ext = a, tester = "F1")

    // na 40 je pri starejših (F01, F10) krmilnik ključev, ki 22D298 ne pozna
    private fun fem(vararg on: String) = ControlRecipe(ecu("40"), null, on.toList(), probe = "22D298", retry = "1003")
    private fun jbbf(vararg on: String, hold: Long = 0, off: String? = null) = ControlRecipe(ecu("00"), null, on.toList(), hold, listOfNotNull(off), probe = "22DA87", retry = "1003")
    private fun frm(vararg on: String) = ControlRecipe(ecu("72"), null, on.toList(), probe = "22D324", retry = "1003")
    private fun roof(probe: String, cmd: String) = ControlRecipe(ecu("56"), null, listOf(cmd), probe = probe, retry = "1003")
    private fun climate(cmd: String) = ControlRecipe(ecu("78"), null, listOf(cmd), probe = "22D8CC", retry = "1003")

    // instrumentna plošča: zunanjo temperaturo pošljejo vse tri generacije; osrednji zaslon: seznam funkcij pozna vseh pet
    private fun cluster(on: String, hold: Long = 0, off: String? = null) = ControlRecipe(ecu("60"), null, listOf(on), hold, listOfNotNull(off), probe = "22D112", retry = "1003")
    private fun head(on: String, hold: Long = 0, off: String? = null) = ControlRecipe(ecu("63"), null, listOf(on), hold, listOfNotNull(off), probe = "22D021", retry = "1003")
    private fun screen(id: String, label: L, r: ControlRecipe, note: L? = null) = CarAction(id, label, listOf(r), note, ControlGroup.SCREENS)

    private val OPEN_NOTE = L("Okno ostane odprto, dokler ga ne zaprete.", "The window stays open until you close it.")
    private val CLOSE_NOTE = L("NEVARNOST STISNJENJA: v odprtini ne sme biti rok, glav ali živali. Zaščita pred stisnjenjem morda ne deluje. Glejte okna, dokler se ne zaprejo.",
        "CRUSH HAZARD: keep hands, heads and pets out of the opening. The anti-pinch protection may not work. Watch the glass until it is closed.")

    /** [w] = okno: 40 vsa, 11 voznikovo, 12 sovoznikovo; novejši dobijo položaj v odstotkih, starejši smer in čas (5 s) */
    private fun window(id: String, label: L, w: String, open: Boolean) = CarAction(id, label, listOf(
        fem("3101A17F$w" + if (open) "64" else "00"),
        jbbf("3101A178$w" + (if (open) "01" else "02") + "0032", hold = 5_000, off = "3101A178${w}000000"),
    ), if (open) OPEN_NOTE else CLOSE_NOTE, ControlGroup.WINDOWS)

    /** Obe izvedbi strehe odgovorita na isti podatek (ali je strešno okno vgrajeno); ukaza druge pa krmilnik ne pozna in ga zavrne.
     *  novejši: položaj 0–100 % (100 = zaprto) in lega (1 dvignjeno, 2 pomaknjeno); starejši: 1 pomik, 2 dvig */
    private fun sunroof(id: String, label: L, new: String, old: String, note: L) =
        CarAction(id, label, listOf(roof("22D195", "3101A186A1$new"), roof("22D195", "3101A17A$old")), note, ControlGroup.WINDOWS)

    /** 3 sekunde: novejši štejejo po 10 ms, starejši po 100 ms */
    private fun lamp(id: String, label: L, new: String, old: String) =
        CarAction(id, label, listOf(fem("2ED54200${new}012C"), frm("2ED54200${old}001E")), null, ControlGroup.LIGHTS)

    private fun both(id: String, label: L, new: String, old: String, note: L? = null, group: ControlGroup = ControlGroup.COMFORT) =
        CarAction(id, label, listOf(fem(new), jbbf(old)), note, group)

    private val G_NOTE = L("Le novejši modeli; starejši ukaz zavrnejo.", "Newer models only; older ones refuse the command.")
    private val HUD_NOTE = L("Le če avto ima projekcijski zaslon.", "Only if the car has a head-up display.")
    private val PIXEL_NOTE = L("Tako vidite pokvarjene točke na zaslonu.", "This shows faulty pixels on the display.")
    private val TEST_NOTE = L("Kazalci se premaknejo in lučke zasvetijo. To ni okvara; po 15 sekundah se preizkus ustavi.", "The needles move and the lamps light up. This is not a fault; the test stops after 15 seconds.")

    val actions = listOf(
        both("lock", ControlLists.LOCK, "3101AC5702", "2EDA880001", ControlLists.LOCK_NOTE, ControlGroup.DOORS),
        both("unlock", ControlLists.UNLOCK, "3101AC5701", "2EDA880004", ControlLists.UNLOCK_NOTE, ControlGroup.DOORS),
        both("unlock_driver", ControlLists.UNLOCK_DRIVER, "3101AC5704", "2EDA880005", ControlLists.UNLOCK_NOTE, ControlGroup.DOORS),
        both("boot", L("Odkleni le prtljažnik", "Unlock the boot only"), "3101AC5705", "2EDA880006", ControlLists.BOOT_NOTE, ControlGroup.DOORS),

        window("windows_open", L("Odpri vsa okna", "Open all windows"), "40", true),
        CarAction("windows_vent", L("Vsa okna priprta (10 %)", "All windows slightly open (10%)"), listOf(fem("3101A17F400A")), OPEN_NOTE, ControlGroup.WINDOWS),
        window("windows_close", L("Zapri vsa okna", "Close all windows"), "40", false),
        window("driver_open", L("Odpri voznikovo okno", "Open the driver window"), "11", true),
        window("driver_close", L("Zapri voznikovo okno", "Close the driver window"), "11", false),
        window("passenger_open", L("Odpri sovoznikovo okno", "Open the passenger window"), "12", true),
        window("passenger_close", L("Zapri sovoznikovo okno", "Close the passenger window"), "12", false),
        sunroof("roof_open", L("Odpri strešno okno", "Open the sunroof"), "0002", "0100", OPEN_NOTE),
        sunroof("roof_tilt", L("Dvigni strešno okno", "Tilt the sunroof"), "0001", "0200", OPEN_NOTE),
        sunroof("roof_close", L("Zapri strešno okno", "Close the sunroof"), "6402", "0164", CLOSE_NOTE),
        both("rear_blind", L("Zadnji senčnik gor ali dol", "Rear window blind up or down"), "2ED30A01", "2ED30A01", group = ControlGroup.WINDOWS),

        lamp("hazard", L("Vsi štirje smerniki za 3 sekunde", "Hazard lights for 3 seconds"), "12", "08"),
        lamp("left", ControlLists.LEFT, "06", "06"),
        lamp("right", ControlLists.RIGHT, "07", "07"),
        lamp("parking_light", ControlLists.PARKING, "01", "02"),
        lamp("low_beam", ControlLists.LOW, "03", "01"),
        lamp("high_beam", ControlLists.HIGH, "05", "03"),
        lamp("front_fog", ControlLists.FRONT_FOG, "08", "04"),
        lamp("rear_fog", ControlLists.REAR_FOG, "0E", "0D"),
        lamp("brake_light", ControlLists.BRAKE_LIGHT, "0C", "0A"),
        lamp("reversing_light", L("Vzvratne luči za 3 sekunde", "Reversing lights for 3 seconds"), "0F", "0E"),
        lamp("cabin_light", ControlLists.CABIN, "13", "10"),

        CarAction("ambient_light", L("Ambientna osvetlitev za 3 sekunde", "Ambient lighting for 3 seconds"), listOf(fem("2ED5420014012C")), G_NOTE, ControlGroup.LIGHTS),
        CarAction("search_light", L("Osvetlitev stikal za 3 sekunde", "Switch lighting for 3 seconds"), listOf(fem("2ED5420015012C")), G_NOTE, ControlGroup.LIGHTS),
        CarAction("welcome_light", L("Pozdravna osvetlitev za 3 sekunde", "Welcome light for 3 seconds"), listOf(fem("2ED542001D012C")), G_NOTE, ControlGroup.LIGHTS),
        CarAction("cabin_light_off", L("Notranje luči naj ostanejo ugasnjene", "Keep the interior lights off"), listOf(fem("2ED57C01")),
            L("Luči se ne prižgejo niti ob odpiranju vrat, dokler ne izberete »Notranje luči spet samodejno«.", "The lights stay off even when a door opens, until you choose “Interior lights automatic again”."), ControlGroup.LIGHTS),
        CarAction("cabin_light_auto", L("Notranje luči spet samodejno", "Interior lights automatic again"), listOf(fem("2ED57C00")), null, ControlGroup.LIGHTS),

        screen("cluster_test", L("Samopreizkus instrumentne plošče", "Instrument cluster self-test"), cluster("31010F04", 15_000, "31020F04"), TEST_NOTE),
        screen("hud_on", L("Vklopi projekcijski zaslon (HUD)", "Switch the head-up display on"), cluster("2ED09001"), HUD_NOTE),
        screen("hud_off", L("Izklopi projekcijski zaslon (HUD)", "Switch the head-up display off"), cluster("2ED09000"), HUD_NOTE),
        screen("hud_test", L("Preizkus projekcijskega zaslona (HUD)", "Head-up display test"), cluster("3101A104", 15_000, "3102A104"), HUD_NOTE),
        screen("display_off", L("Zatemni osrednji zaslon", "Turn the central display off"), head("2ED5C200"),
            L("Zatemnjen zaslon ne kaže niti vzvratne kamere. Vrnete ga z »Vklopi osrednji zaslon«.", "While it is off, the display does not show the reversing camera either. Bring it back with “Turn the central display on”.")),
        screen("display_on", L("Vklopi osrednji zaslon", "Turn the central display on"), head("2ED5C901")),
        screen("display_red", L("Preizkus zaslona: rdeča slika (5 s)", "Display test: red picture (5 s)"), head("2ED5C103", 5_000, "2ED5C901"), PIXEL_NOTE),
        screen("display_green", L("Preizkus zaslona: zelena slika (5 s)", "Display test: green picture (5 s)"), head("2ED5C104", 5_000, "2ED5C901"), PIXEL_NOTE),
        screen("display_blue", L("Preizkus zaslona: modra slika (5 s)", "Display test: blue picture (5 s)"), head("2ED5C102", 5_000, "2ED5C901"), PIXEL_NOTE),
        screen("chime", L("Predvajaj opozorilni gong", "Play a warning chime"), head("3101A00002", 3_000, "3101A00000")),
        screen("next_source", L("Naslednji vir zvoka", "Next audio source"), head("3101A00B00")),
        screen("volume_default", L("Vse glasnosti na tovarniško vrednost", "All volumes back to factory level"), head("3101A002"),
            L("Nastavljene glasnosti (radio, navigacija, telefon) se izgubijo.", "Your volume settings (radio, navigation, phone) are lost.")),
        screen("bluetooth_on", L("Vklopi Bluetooth v avtu", "Switch the car's Bluetooth on"), head("3101A04801")),
        screen("bluetooth_off", L("Izklopi Bluetooth v avtu", "Switch the car's Bluetooth off"), head("3101A04800"),
            L("Telefon se odklopi od avta. Seznanjene naprave ostanejo shranjene.", "Your phone disconnects from the car. Paired devices stay saved.")),
        screen("wlan_on", L("Vklopi Wi-Fi v avtu", "Switch the car's Wi-Fi on"), head("2ED0A301")),
        screen("wlan_off", L("Izklopi Wi-Fi v avtu", "Switch the car's Wi-Fi off"), head("2ED0A300"), L("Prekine tudi brezžični CarPlay.", "This also ends wireless CarPlay.")),
        screen("head_fan", L("Ventilator osrednje enote za 10 sekund", "Head unit fan for 10 seconds"), head("3101A03C0A")),
        screen("eject", L("Izvrzi ploščo CD ali DVD", "Eject the CD or DVD"), head("3101A0060004")),

        both("horn", ControlLists.HORN, "2ED2980190", "2ED2980190"),
        CarAction("mirrors_fold", ControlLists.FOLD, listOf(fem("2ED3240001"), frm("2ED3240001")), null, ControlGroup.COMFORT),
        CarAction("mirrors_unfold", ControlLists.UNFOLD, listOf(fem("2ED3240002"), frm("2ED3240002")), null, ControlGroup.COMFORT),
        both("wipers", ControlLists.WIPERS, "2ED35D0103", "2ED35D00010003", ControlLists.WIPER_NOTE),
        both("rear_wiper_run", ControlLists.REAR_WIPER, "2ED35F0103", "2ED35F00010003", ControlLists.WIPER_NOTE),
        both("wipers_service", L("Brisalci v položaj za menjavo metlic", "Wipers to the blade-change position"), "2ED36301", "2ED3630001", ControlLists.WIPER_NOTE),
        both("wipers_park", L("Brisalci nazaj v običajni položaj", "Wipers back to the normal position"), "2ED36300", "2ED3630000", ControlLists.WIPER_NOTE),
        both("steering_heat", L("Ogrevanje volana za 4 minute", "Heated steering wheel for 4 minutes"), "2ED074F0", "2ED074F0"),
        both("seat_heat_driver", L("Ogrevanje voznikovega sedeža za 1 minuto", "Driver seat heating for 1 minute"), "2ED737023C", "2ED73702003C"),
        both("seat_heat_passenger", L("Ogrevanje sovoznikovega sedeža za 1 minuto", "Passenger seat heating for 1 minute"), "2ED72A023C", "2ED72A02003C"),
        both("rear_defrost", L("Ogrevanje zadnjega stekla za 1 minuto", "Rear window heating for 1 minute"), "2ED97001003C", "2ED97001003C"),
        CarAction("parking_heater_on", L("Vklopi dodatni grelnik (testni zagon)", "Start the parking heater (test run)"), listOf(climate("3101A880")),
            L("SMRTNA NEVARNOST: grelnik kuri gorivo in oddaja ogljikov monoksid. Le na prostem, nikoli v garaži. Ne ugasne nujno sam – ugasnite ga z ukazom »Ustavi dodatni grelnik«. Le če ga avto ima.",
                "DANGER TO LIFE: the heater burns fuel and gives off carbon monoxide. Outdoors only, never in a garage. It may not stop by itself – stop it with “Stop the parking heater”. Only if the car has one."), ControlGroup.COMFORT),
        CarAction("parking_heater_off", L("Ustavi dodatni grelnik", "Stop the parking heater"), listOf(climate("3101A11A")), null, ControlGroup.COMFORT),
    )
}
