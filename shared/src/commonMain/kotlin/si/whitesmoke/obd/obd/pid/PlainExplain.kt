package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.i18n.L

/**
 * Poljudne razlage za gumb »i« (FS-SEN-04, zahteva lastnika 7. 12. 2026): kaj meritev pomeni v preprostih besedah
 * (za najpogostejše senzorje) in zakaj je skupina pomembna. Tehnični opis ostane v [PidDef.description].
 */
object PlainExplain {

    /** »V preprostih besedah« – samo za pogoste senzorje; za ostale se uporabi opis iz kataloga. */
    fun plain(key: Int): L? = when (key) {
        0x04 -> L("Kako močno se motor trudi glede na to, kar zmore. 20 % = lahka vožnja, 100 % = poln plin.",
            "How hard the engine is working compared with what it can do. 20 % = light driving, 100 % = full throttle.")
        0x05 -> L("Kako topel je motor. Hladen motor (pod ~70 °C) porabi več in se hitreje obrablja – takrat ga ne obremenjujte. Ogret je pri 85–105 °C.",
            "How warm the engine is. A cold engine (below ~70 °C) uses more fuel and wears faster – go easy. Warm is 85–105 °C.")
        0x06, 0x08 -> L("Sprotni popravek goriva: krmilnik vsak trenutek doda (+) ali odvzame (−) nekaj goriva, da je mešanica prava. Niha je normalno.",
            "Live fuel correction: the ECU adds (+) or removes (−) a little fuel every moment to keep the mixture right. Fluctuating is normal.")
        0x07, 0x09 -> L("Naučeni popravek goriva, ki si ga krmilnik zapomni. Blizu 0 je idealno; trajno več kot ±10 % pomeni, da nekaj ni v redu (npr. puščanje zraka).",
            "The fuel correction the ECU has learned. Near 0 is ideal; more than ±10 % for long means something is off (e.g. an air leak).")
        0x0B -> L("Koliko zraka »pritiska« v motor. Pri turbo motorju vrednost nad ~100 kPa pomeni, da turbina polni.",
            "How much air pressure there is in the intake. On turbo engines above ~100 kPa means the turbo is boosting.")
        0x0C -> L("Kako hitro se vrti motor (obrati na minuto). V prostem teku običajno 650–900; previsoki obrati obremenjujejo motor.",
            "How fast the engine turns (revolutions per minute). Idle is usually 650–900; very high revs stress the engine.")
        0x0D -> L("Hitrost, kot jo izmeri avto (na kolesih). Lahko se malo razlikuje od merilnika v armaturi ali GPS.",
            "Speed as measured by the car (at the wheels). May differ slightly from the dashboard or GPS.")
        0x0E -> L("Kdaj svečka vžge gorivo. Krmilnik ga sam prilagaja; nizke ali negativne vrednosti med pospeševanjem lahko pomenijo klenkanje (slabo gorivo).",
            "When the spark plug fires. The ECU adjusts it; low or negative values under load can mean knock (poor fuel).")
        0x0F -> L("Temperatura zraka, ki ga motor vsesava. Hladnejši zrak = malo več moči; zelo vroč zrak (npr. v gneči) zmanjša moč.",
            "Temperature of the air going into the engine. Cooler air = a bit more power; very hot air (e.g. in traffic) reduces power.")
        0x10 -> L("Koliko zraka (v gramih na sekundo) gre v motor. Več zraka = več goriva = več moči. Umazan senzor kaže premalo.",
            "How much air (grams per second) goes into the engine. More air = more fuel = more power. A dirty sensor reads too low.")
        0x11 -> L("Koliko je odprta loputa za zrak (plin). 0 % = noga z gasa, 100 % = do konca.",
            "How far the throttle is open. 0 % = foot off, 100 % = fully pressed.")
        0x1F -> L("Koliko časa motor teče od zadnjega zagona.", "How long the engine has been running since it was started.")
        0x21 -> L("Koliko kilometrov ste prevozili s prižgano lučko napake motorja. Več kot 0 = napako čim prej preverite.",
            "How far you have driven with the engine warning light on. More than 0 = have it checked soon.")
        0x2F -> L("Koliko goriva je še v rezervoarju (v odstotkih).", "How much fuel is left in the tank (percent).")
        0x33 -> L("Zračni tlak okolice. Na morju ~101 kPa, v hribih manj – motor ima zato tam malo manj moči.",
            "Outside air pressure. ~101 kPa at sea level, less in the mountains – engines have a bit less power there.")
        0x3C, 0x3E -> L("Kako vroč je katalizator (čistilec izpušnih plinov). Deluje šele, ko je vroč (nad ~300 °C).",
            "How hot the catalytic converter is. It only cleans the exhaust once hot (above ~300 °C).")
        0x42 -> L("Napetost elektrike v avtu, kot jo vidi krmilnik. Z vžganim motorjem 13,5–14,8 V, sicer ~12,4–12,7 V.",
            "The car's electrical voltage as seen by the ECU. Engine running 13.5–14.8 V, otherwise ~12.4–12.7 V.")
        0x46 -> L("Zunanja temperatura, kot jo izmeri avto.", "Outside temperature as measured by the car.")
        0x5C -> L("Kako topel je motorno olje. Olje dobro maže šele, ko je ogreto (~90 °C) – do takrat ne vozite na visokih obratih.",
            "How warm the engine oil is. Oil protects best when warm (~90 °C) – avoid high revs until then.")
        0x5E -> L("Koliko goriva motor ta trenutek porabi (litrov na uro).", "How much fuel the engine is using right now (litres per hour).")
        PidKeys.ADAPTER_VOLTAGE -> L("Napetost akumulatorja na vtičnici OBD. Ugasnjen motor: 12,4–12,7 V = poln; pod 12,2 V = šibak. Vžgan motor: 13,5–14,8 V = alternator polni.",
            "Battery voltage at the OBD socket. Engine off: 12.4–12.7 V = full; below 12.2 V = weak. Engine on: 13.5–14.8 V = alternator charging.")
        else -> null
    }

    /** Zakaj je skupina pomembna – kratek odgovor na »čemu mi to služi«. */
    fun why(c: PidCategory): L = when (c) {
        PidCategory.ENGINE -> L("Pokaže, kako motor dela – obremenitev, obrati in vžig. Pomaga razumeti porabo in zmogljivost.",
            "Shows how the engine is working – load, revs and ignition. Helps understand consumption and performance.")
        PidCategory.TEMPERATURE -> L("Temperature povedo, ali je motor ogret in ali se kje kaj pregreva. Pregrevanje je ena najdražjih okvar.",
            "Temperatures tell whether the engine is warm and whether anything overheats. Overheating is one of the most expensive failures.")
        PidCategory.TURBO -> L("Turbo daje motorju dodatno moč. Prenizek tlak pomeni manj moči (puščanje cevi, okvara), previsok lahko škodi motorju.",
            "The turbo gives extra power. Too little boost means less power (leaking hose, fault); too much can harm the engine.")
        PidCategory.AIR -> L("Motor potrebuje pravo količino zraka. Napake tu (umazan filter, puščanje) povečajo porabo in zmanjšajo moč.",
            "The engine needs the right amount of air. Problems here (dirty filter, leaks) raise consumption and reduce power.")
        PidCategory.FUEL -> L("Pokaže, kako krmilnik odmerja gorivo. Veliki popravki zgodaj opozorijo na puščanje zraka, šibko črpalko ali brizgalke.",
            "Shows how the ECU meters fuel. Large corrections are an early warning of air leaks, a weak pump or injectors.")
        PidCategory.EMISSIONS -> L("Izpušni sistem (katalizator, filter delcev, AdBlue) čisti izpuh. Okvare so drage in vplivajo na tehnični pregled.",
            "The exhaust system (catalyst, particulate filter, AdBlue) cleans the exhaust. Faults are costly and affect inspections.")
        PidCategory.DRIVING -> L("Podatki o vožnji – hitrost, plin, čas in razdalja.", "Driving data – speed, throttle, time and distance.")
        PidCategory.ELECTRICAL -> L("Elektrika napaja vse sisteme. Šibak akumulator ali alternator je pogost vzrok, da avto ne vžge.",
            "Electricity powers every system. A weak battery or alternator is a common reason a car won't start.")
        PidCategory.LAMBDA -> L("Lambda sonde merijo kisik v izpuhu, da krmilnik nastavi pravo mešanico. Počasna sonda poveča porabo.",
            "Oxygen sensors measure oxygen in the exhaust so the ECU can set the right mixture. A slow sensor raises consumption.")
        PidCategory.STATUS -> L("Stanje sistemov krmilnika – npr. ali je prižgana lučka napake in koliko je napak.",
            "Status of the ECU's systems – e.g. whether the warning light is on and how many faults there are.")
        PidCategory.GPS -> L("Lokacija in hitrost iz telefona – neodvisno od avta. Nič se ne shrani.",
            "Location and speed from the phone – independent of the car. Nothing is stored.")
    }
}
