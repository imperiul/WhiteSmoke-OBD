package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.i18n.L

/** »Kdaj« ukrepati in »kako« ravnati za najpogostejše senzorje (FS-SEN-06) – okvirno, ne podatek proizvajalca. */
data class SensorCare(val whenToAct: L, val how: L) {
    companion object {
        fun of(key: Int): SensorCare? = when (key) {
            0x5C -> SensorCare(
                L("Pod 50 °C je olje hladno. Nad 130 °C zmanjšajte hitrost in obrate.", "Below 50 °C the oil is cold. Above 130 °C slow down and lower the revs."),
                L("Prvih 10–15 minut vozite umirjeno, brez polnega plina. Nivo olja preverjajte redno.", "Drive gently for the first 10–15 minutes, no full throttle. Check the oil level regularly."))
            PidKeys.COOLANT -> SensorCare(
                L("Nad 105 °C bodite pozorni, nad 112 °C varno ustavite in ugasnite motor.", "Above 105 °C pay attention; above 112 °C stop safely and switch the engine off."),
                L("Posode ne odpirajte, dokler je motor vroč. Če se motor ne ogreje, je pogosto kriv termostat.", "Never open the reservoir while hot. If the engine never warms up, the thermostat is a common cause."))
            PidKeys.ADAPTER_VOLTAGE, 0x42 -> SensorCare(
                L("Ugasnjen motor pod 12,2 V: akumulator je šibak. Delujoč motor pod 13,2 V: polnjenje je šibko.", "Engine off below 12.2 V: weak battery. Engine running below 13.2 V: weak charging."),
                L("Izmerite zjutraj pred zagonom. Kratke vožnje akumulator praznijo – občasno ga polnite.", "Measure in the morning before starting. Short trips drain the battery – charge it now and then."))
            PidKeys.RPM -> SensorCare(
                L("Dokler je olje hladno, ostanite pod približno 2.500 vrt/min (dizel 2.000).", "While the oil is cold stay below about 2,500 rpm (diesel 2,000)."),
                L("Za nizko porabo prestavite prej; rdečemu polju se izogibajte.", "Shift up early for low consumption; avoid the red zone."))
            0x2F -> SensorCare(
                L("Pod približno 12 % je čas za točenje.", "Below about 12 % it is time to refuel."),
                L("Vrednost med vožnjo niha, ker gorivo v posodi pljuska – glejte povprečje.", "The value moves while driving because the fuel sloshes – look at the average."))
            0x5B -> SensorCare(
                L("Hibrid običajno dela med 40 in 80 %. To ni napaka – sistem tako varuje baterijo.", "A hybrid normally works between 40 and 80 %. That is not a fault – it protects the battery."),
                L("Blago zaviranje polni baterijo bolje kot močno. Rešetke hladilnika baterije ne zakrivajte.", "Gentle braking recharges better than hard braking. Keep the battery cooling vent clear."))
            0x0F -> SensorCare(
                L("Če je med vožnjo več kot 35 °C nad zunanjo temperaturo, preverite dovod zraka.", "If it is more than 35 °C above outside temperature while driving, check the air intake."),
                L("Po stanju v gneči je višja vrednost običajna in med vožnjo pade.", "After standing in traffic a higher value is normal and drops once you drive."))
            PidKeys.sub(0x70, 1), 0x0B -> SensorCare(
                L("Če je pri polnem plinu občutno nižji kot včasih, lahko pušča cev ali slabi turbina.", "If it is clearly lower than before at full throttle, a hose may leak or the turbo is weakening."),
                L("Primerjajte ga v isti prestavi in pri istih obratih, z ogretim motorjem.", "Compare in the same gear at the same revs, with a warm engine."))
            0x06, 0x07, 0x08, 0x09 -> SensorCare(
                L("Trajno nad ±10 % je vredno pregleda, nad ±20 % čim prej.", "Constantly above ±10 % is worth a check, above ±20 % soon."),
                L("Glejte ga pri ogretem motorju v prostem teku in pri mirni vožnji.", "Look at it with a warm engine, at idle and at steady speed."))
            PidKeys.ENGINE_LOAD -> SensorCare(
                L("Visoka vrednost pri hladnem motorju ga po nepotrebnem obremenjuje.", "A high value on a cold engine puts needless strain on it."),
                L("Za varčno vožnjo pospešujte enakomerno in vozite v višji prestavi.", "To save fuel accelerate smoothly and use a higher gear."))
            PidKeys.sub(0x78, 0), PidKeys.sub(0x78, 1), 0x3C -> SensorCare(
                L("Nad približno 850 °C zmanjšajte obremenitev.", "Above about 850 °C reduce the load."),
                L("Po hitri vožnji pustite motor minuto teči v prostem teku, da se turbina ohladi.", "After fast driving let the engine idle for a minute so the turbo cools down."))
            else -> null
        }
    }
}
