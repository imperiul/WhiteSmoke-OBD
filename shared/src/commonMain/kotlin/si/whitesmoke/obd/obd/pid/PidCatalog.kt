package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.pid.PidCategory.AIR
import si.whitesmoke.obd.obd.pid.PidCategory.DRIVING
import si.whitesmoke.obd.obd.pid.PidCategory.ELECTRICAL
import si.whitesmoke.obd.obd.pid.PidCategory.EMISSIONS
import si.whitesmoke.obd.obd.pid.PidCategory.ENGINE
import si.whitesmoke.obd.obd.pid.PidCategory.FUEL
import si.whitesmoke.obd.obd.pid.PidCategory.STATUS
import si.whitesmoke.obd.obd.pid.PidCategory.TEMPERATURE
import si.whitesmoke.obd.obd.pid.Zone.COLD
import si.whitesmoke.obd.obd.pid.Zone.ELEVATED
import si.whitesmoke.obd.obd.pid.Zone.HIGH
import si.whitesmoke.obd.obd.pid.Zone.LOW
import si.whitesmoke.obd.obd.pid.Zone.NORMAL

private const val INF = Double.POSITIVE_INFINITY
private fun a(d: IntArray) = d[0].toDouble()
private fun ab(d: IntArray) = (d[0] * 256 + d[1]).toDouble()
private fun bc(d: IntArray) = (d[1] * 256 + d[2]).toDouble()
private fun z(vararg p: Pair<Double, Zone>) = p.map { ZoneLimit(it.first, it.second) }

/**
 * Katalog parametrov Mode 01 po SAE J1979 / ISO 15031-5 (FS-PID-01 … -03): formule, enote, razponi,
 * poljudni opisi v slovenščini (in angleščini). Vrednosti "običajno" so okvirne za osebna vozila.
 */
object PidCatalog {

    private val base: List<PidDef> = listOf(
        PidDef(
            PidKeys.MONITOR_STATUS, L("Število shranjenih napak (MIL)", "Stored trouble codes (MIL)"), "",
            L(
                "Koliko diagnostičnih napak je trenutno shranjenih v krmilniku. 0 pomeni, da ni zabeleženih napak. " +
                    "Če je število večje od 0, napake preberete na zaslonu Diagnoza → Napake.",
                "How many diagnostic trouble codes are stored. 0 means none. Read them on the Connection screen (read only).",
            ),
            STATUS, 0.0, 20.0, zones = z(0.5 to NORMAL, INF to ELEVATED),
        ) { (it[0] and 0x7F).toDouble() },
        PidDef(
            0x04, L("Obremenitev motorja", "Calculated engine load"), "%",
            L(
                "Koliko svoje trenutne zmogljivosti motor uporablja. V prostem teku običajno 15–35 %, pri enakomerni " +
                    "vožnji 20–60 %, pri polnem plinu blizu 100 %.",
                "How much of its current capacity the engine uses. Idle 15–35 %, cruising 20–60 %, full throttle near 100 %.",
            ),
            ENGINE, 0.0, 100.0, zones = z(85.0 to NORMAL, INF to ELEVATED),
        ) { a(it) * 100 / 255 },
        PidDef(
            0x05, L("Temperatura hladilne tekočine", "Engine coolant temperature"), "°C",
            L(
                "Temperatura motorja. Hladen motor ima temperaturo okolice; ogret motor je običajno pri 85–105 °C. " +
                    "Dokler je motor hladen, ga ne obremenjujte z visokimi vrtljaji. Nad ~110 °C je motor pregret.",
                "Engine temperature. A warm engine runs at about 85–105 °C. Avoid high revs while cold. Above ~110 °C means overheating.",
            ),
            TEMPERATURE, -40.0, 130.0, zones = z(60.0 to COLD, 106.0 to NORMAL, 112.0 to ELEVATED, INF to HIGH),
        ) { a(it) - 40 },
        PidDef(
            0x06, L("Kratkoročna korekcija goriva (banka 1)", "Short-term fuel trim (bank 1)"), "%",
            L(
                "Sprotni popravek količine goriva, ki ga krmilnik dela na podlagi lambda sonde. Normalno niha med " +
                    "−10 in +10 %. Pozitivna vrednost: krmilnik dodaja gorivo (mešanica je bila prerevna).",
                "Instant fuel correction based on the oxygen sensor. Normally between −10 and +10 %. Positive: ECU adds fuel.",
            ),
            FUEL, -25.0, 25.0, 1, zones = z(-15.0 to ELEVATED, 15.0 to NORMAL, INF to ELEVATED),
        ) { (a(it) - 128) * 100 / 128 },
        PidDef(
            0x07, L("Dolgoročna korekcija goriva (banka 1)", "Long-term fuel trim (bank 1)"), "%",
            L(
                "Naučeni dolgoročni popravek goriva. Zdrav motor ima vrednost med −8 in +8 %. Trajno nad +10 % lahko " +
                    "pomeni puščanje zraka ali šibko črpalko, pod −10 % pa prebogato mešanico.",
                "Learned long-term fuel correction. Healthy: −8 to +8 %. Above +10 % may indicate an air leak; below −10 % rich mixture.",
            ),
            FUEL, -25.0, 25.0, 1, zones = z(-10.0 to ELEVATED, 10.0 to NORMAL, INF to ELEVATED),
        ) { (a(it) - 128) * 100 / 128 },
        PidDef(
            0x08, L("Kratkoročna korekcija goriva (banka 2)", "Short-term fuel trim (bank 2)"), "%",
            L("Enako kot banka 1, za drugo vrsto valjev (motorji V6/V8).", "Same as bank 1, for the second cylinder bank (V engines)."),
            FUEL, -25.0, 25.0, 1, zones = z(-15.0 to ELEVATED, 15.0 to NORMAL, INF to ELEVATED),
        ) { (a(it) - 128) * 100 / 128 },
        PidDef(
            0x09, L("Dolgoročna korekcija goriva (banka 2)", "Long-term fuel trim (bank 2)"), "%",
            L("Enako kot banka 1, za drugo vrsto valjev (motorji V6/V8).", "Same as bank 1, for the second cylinder bank (V engines)."),
            FUEL, -25.0, 25.0, 1, zones = z(-10.0 to ELEVATED, 10.0 to NORMAL, INF to ELEVATED),
        ) { (a(it) - 128) * 100 / 128 },
        PidDef(
            0x0A, L("Tlak goriva", "Fuel pressure"), "kPa",
            L("Tlak v dovodu goriva (nadtlak). Pri bencinskih motorjih z vbrizgom v sesalni kolektor okoli 250–400 kPa.",
                "Fuel feed gauge pressure. Port-injected petrol engines: about 250–400 kPa."),
            FUEL, 0.0, 765.0,
        ) { a(it) * 3 },
        PidDef(
            0x0B, L("Tlak v sesalnem kolektorju", "Intake manifold pressure"), "kPa",
            L(
                "Absolutni tlak zraka v sesalnem kolektorju. Bencinski motor v prostem teku ima podtlak (25–40 kPa), " +
                    "pri polnem plinu blizu zračnega tlaka (~100 kPa). Pri turbo motorjih vrednost nad ~100 kPa pomeni polnilni tlak.",
                "Absolute intake pressure. Petrol idle 25–40 kPa (vacuum), full throttle ~100 kPa; above that on turbo engines means boost.",
            ),
            AIR, 0.0, 255.0,
        ) { a(it) },
        PidDef(
            PidKeys.RPM, L("Vrtljaji motorja", "Engine speed"), "RPM",
            L(
                "Število obratov ročične gredi na minuto. Prosti tek ogretega motorja je običajno 700–900 RPM " +
                    "(hladen nekoliko višje), med mirno vožnjo 1.500–2.500 RPM.",
                "Crankshaft revolutions per minute. Warm idle 700–900 RPM, relaxed driving 1,500–2,500 RPM.",
            ),
            ENGINE, 0.0, 7000.0, bytes = 2, zones = z(4500.0 to NORMAL, 6000.0 to ELEVATED, INF to HIGH),
        ) { ab(it) / 4 },
        PidDef(
            PidKeys.SPEED, L("Hitrost vozila", "Vehicle speed"), "km/h",
            L(
                "Hitrost, kot jo izmeri vozilo (iz koles ali menjalnika). Lahko se nekoliko razlikuje od merilnika " +
                    "na armaturi in od GPS. Uporablja se tudi za meritve pospeškov in zavorne poti.",
                "Speed measured by the car. May differ slightly from the dashboard and GPS. Used for performance measurements.",
            ),
            DRIVING, 0.0, 220.0,
        ) { a(it) },
        PidDef(
            0x0E, L("Predvžig", "Timing advance"), "°",
            L("Kot vžiga pred zgornjo mrtvo lego valja 1. V prostem teku običajno 5–15°, med vožnjo do ~35°.",
                "Ignition angle before top dead centre. Idle typically 5–15°, up to ~35° while driving."),
            ENGINE, -20.0, 50.0, 1,
        ) { a(it) / 2 - 64 },
        PidDef(
            0x0F, L("Temperatura sesalnega zraka", "Intake air temperature"), "°C",
            L(
                "Temperatura zraka, ki vstopa v motor. Običajno nekaj stopinj nad zunanjo temperaturo; v mestni " +
                    "gneči ali pri turbo motorjih višja. Hladnejši zrak pomeni nekoliko več moči.",
                "Temperature of air entering the engine; usually a few degrees above ambient, higher in traffic or with turbo.",
            ),
            TEMPERATURE, -40.0, 100.0, zones = z(55.0 to NORMAL, 70.0 to ELEVATED, INF to HIGH),
        ) { a(it) - 40 },
        PidDef(
            0x10, L("Pretok zraka (MAF)", "Mass air flow (MAF)"), "g/s",
            L(
                "Masa zraka, ki gre v motor vsako sekundo. V prostem teku manjših motorjev 2–5 g/s, pri polnem plinu " +
                    "lahko čez 100 g/s. Groba ocena trenutne moči bencinskega motorja pri polnem plinu: g/s × 1,25 ≈ KM.",
                "Mass of air entering the engine per second. Idle 2–5 g/s, full throttle can exceed 100 g/s.",
            ),
            AIR, 0.0, 250.0, 1, bytes = 2,
        ) { ab(it) / 100 },
        PidDef(
            0x11, L("Položaj dušilne lopute", "Throttle position"), "%",
            L("Kako odprta je dušilna loputa. V prostem teku nekaj %, pri polnem plinu blizu 80–100 %. Dizelski motorji je pogosto nimajo.",
                "How open the throttle plate is. A few % at idle, 80–100 % at full throttle. Often absent on diesels."),
            ENGINE, 0.0, 100.0,
        ) { a(it) * 100 / 255 },
        PidDef(
            0x1F, L("Čas od zagona motorja", "Run time since engine start"), "s",
            L("Koliko sekund motor teče od zadnjega zagona.", "Seconds since the engine was started."),
            STATUS, 0.0, 7200.0, bytes = 2,
        ) { ab(it) },
        PidDef(
            0x21, L("Prevoženo z lučko napake", "Distance with MIL on"), "km",
            L("Razdalja, prevožena odkar sveti lučka za napako motorja. 0 pomeni, da lučka ne sveti.",
                "Distance travelled since the check-engine light came on. 0 means it is off."),
            STATUS, 0.0, 65535.0, bytes = 2, zones = z(0.5 to NORMAL, INF to ELEVATED),
        ) { ab(it) },
        PidDef(
            0x23, L("Tlak goriva v skupnem vodu", "Fuel rail pressure"), "kPa",
            L(
                "Tlak goriva v visokotlačnem vodu. Pri dizlih (common rail) v prostem teku ~25.000–35.000 kPa, pod " +
                    "obremenitvijo lahko čez 150.000 kPa (1.500 bar). Pri bencinskih motorjih z neposrednim vbrizgom nižje.",
                "High-pressure fuel rail pressure. Common-rail diesel idle ~25,000–35,000 kPa, under load above 150,000 kPa.",
            ),
            FUEL, 0.0, 200000.0, bytes = 2,
        ) { ab(it) * 10 },
        PidDef(
            0x2C, L("Zahtevano odpiranje EGR", "Commanded EGR"), "%",
            L("Koliko krmilnik odpira ventil za povratek izpušnih plinov (EGR). Pri mirni vožnji pogosto 20–60 %, pri polnem plinu 0 %.",
                "How far the ECU opens the EGR valve. Often 20–60 % when cruising, 0 % at full throttle."),
            EMISSIONS, 0.0, 100.0,
        ) { a(it) * 100 / 255 },
        PidDef(
            0x2F, L("Nivo goriva v posodi", "Fuel tank level"), "%",
            L("Koliko goriva je v posodi glede na polno posodo. Med vožnjo zaradi pljuskanja niha za nekaj %.",
                "Fuel level as a share of a full tank. Fluctuates a few % while driving."),
            FUEL, 0.0, 100.0, zones = z(10.0 to LOW, INF to NORMAL),
        ) { a(it) * 100 / 255 },
        PidDef(
            0x31, L("Prevoženo od brisanja napak", "Distance since codes cleared"), "km",
            L("Razdalja od zadnjega brisanja napak (serviser, druga naprava ali ta aplikacija).",
                "Distance since trouble codes were last cleared (by a workshop, another tool or this app)."),
            STATUS, 0.0, 65535.0, bytes = 2,
        ) { ab(it) },
        PidDef(
            0x33, L("Zračni tlak okolice", "Barometric pressure"), "kPa",
            L("Zunanji zračni tlak. Ob morju okoli 101 kPa, na 1.000 m okoli 90 kPa.", "Ambient air pressure: ~101 kPa at sea level, ~90 kPa at 1,000 m."),
            AIR, 50.0, 110.0,
        ) { a(it) },
        PidDef(
            0x3C, L("Temperatura katalizatorja (B1 S1)", "Catalyst temperature (B1 S1)"), "°C",
            L(
                "Temperatura katalizatorja pred njim. Katalizator začne dobro delovati nad ~300 °C; med vožnjo je " +
                    "običajno 400–800 °C. Trajno nad ~900 °C lahko katalizator poškoduje.",
                "Catalyst temperature. Works well above ~300 °C, typically 400–800 °C; prolonged >900 °C can damage it.",
            ),
            TEMPERATURE, -40.0, 1000.0, 1, bytes = 2, zones = z(300.0 to COLD, 850.0 to NORMAL, 950.0 to ELEVATED, INF to HIGH),
        ) { ab(it) / 10 - 40 },
        PidDef(
            0x3D, L("Temperatura katalizatorja (B2 S1)", "Catalyst temperature (B2 S1)"), "°C",
            L("Kot zgoraj, za drugo vrsto valjev.", "As above, for the second bank."),
            TEMPERATURE, -40.0, 1000.0, 1, bytes = 2, zones = z(300.0 to COLD, 850.0 to NORMAL, 950.0 to ELEVATED, INF to HIGH),
        ) { ab(it) / 10 - 40 },
        PidDef(
            0x3E, L("Temperatura katalizatorja (B1 S2)", "Catalyst temperature (B1 S2)"), "°C",
            L("Temperatura za katalizatorjem (ali DPF pri nekaterih dizlih).", "Temperature after the catalyst (or DPF on some diesels)."),
            TEMPERATURE, -40.0, 1000.0, 1, bytes = 2, zones = z(300.0 to COLD, 850.0 to NORMAL, 950.0 to ELEVATED, INF to HIGH),
        ) { ab(it) / 10 - 40 },
        PidDef(
            0x42, L("Napetost krmilnika", "Control module voltage"), "V",
            L(
                "Napetost, ki jo vidi krmilnik motorja. Pri delujočem motorju 13,5–14,7 V (alternator polni), pri " +
                    "ugasnjenem 12,2–12,8 V. Pod 12 V z ugasnjenim motorjem je akumulator prazen ali iztrošen.",
                "Voltage at the engine ECU. Engine running 13.5–14.7 V, engine off 12.2–12.8 V. Below 12 V: weak battery.",
            ),
            ELECTRICAL, 8.0, 16.0, 2, bytes = 2, zones = z(12.0 to LOW, 15.0 to NORMAL, INF to HIGH),
        ) { ab(it) / 1000 },
        PidDef(
            0x43, L("Absolutna obremenitev", "Absolute load value"), "%",
            L("Polnjenje valjev glede na največje pri zračnem tlaku. Pri turbo motorjih lahko preseže 100 %.",
                "Cylinder fill relative to max at atmospheric pressure. Turbo engines can exceed 100 %."),
            ENGINE, 0.0, 250.0, bytes = 2,
        ) { ab(it) * 100 / 255 },
        PidDef(
            0x44, L("Zahtevano razmerje zrak/gorivo (lambda)", "Commanded air-fuel ratio (lambda)"), "λ",
            L("Lambda, ki jo zahteva krmilnik. 1,00 je idealno (stehiometrično) razmerje; manj kot 1 je bogata mešanica (npr. pri polnem plinu).",
                "Lambda requested by the ECU. 1.00 is stoichiometric; below 1 is rich (e.g. full throttle)."),
            FUEL, 0.5, 2.0, 3, bytes = 2,
        ) { ab(it) * 2 / 65536 },
        PidDef(
            0x45, L("Relativni položaj lopute", "Relative throttle position"), "%",
            L("Položaj dušilne lopute glede na naučen položaj zaprte lopute.", "Throttle position relative to the learned closed position."),
            ENGINE, 0.0, 100.0,
        ) { a(it) * 100 / 255 },
        PidDef(
            0x46, L("Zunanja temperatura", "Ambient air temperature"), "°C",
            L("Temperatura zunanjega zraka, kot jo izmeri vozilo.", "Outside air temperature measured by the car."),
            TEMPERATURE, -40.0, 60.0,
        ) { a(it) - 40 },
        PidDef(
            0x49, L("Položaj pedala za plin", "Accelerator pedal position"), "%",
            L(
                "Kako globoko je pritisnjen pedal za plin (senzor D). Zaradi zgradbe senzorja spuščen pedal pogosto " +
                    "kaže 10–20 %, do konca pritisnjen pa 75–90 %.",
                "How far the accelerator pedal is pressed (sensor D). Released often reads 10–20 %, fully pressed 75–90 %.",
            ),
            DRIVING, 0.0, 100.0,
        ) { a(it) * 100 / 255 },
        PidDef(
            0x4C, L("Zahtevano odpiranje lopute", "Commanded throttle actuator"), "%",
            L("Kako zelo krmilnik odpira elektronsko dušilno loputo.", "How far the ECU opens the electronic throttle."),
            ENGINE, 0.0, 100.0,
        ) { a(it) * 100 / 255 },
        PidDef(
            0x5A, L("Relativni položaj pedala", "Relative accelerator pedal"), "%",
            L("Položaj pedala za plin glede na naučeno najnižjo lego (0 % = spuščen).", "Pedal position relative to its learned rest position (0 % = released)."),
            DRIVING, 0.0, 100.0,
        ) { a(it) * 100 / 255 },
        PidDef(
            0x5C, L("Temperatura motornega olja", "Engine oil temperature"), "°C",
            L(
                "Temperatura olja. Olje se ogreva počasneje kot hladilna tekočina; dokler je pod ~70 °C, se izogibajte " +
                    "visokim vrtljajem. Običajno 90–120 °C.",
                "Oil temperature; warms up slower than coolant. Avoid high revs below ~70 °C. Typically 90–120 °C.",
            ),
            TEMPERATURE, -40.0, 160.0, zones = z(70.0 to COLD, 125.0 to NORMAL, 135.0 to ELEVATED, INF to HIGH),
        ) { a(it) - 40 },
        PidDef(
            0x5E, L("Trenutna poraba goriva", "Engine fuel rate"), "L/h",
            L("Koliko litrov goriva na uro motor trenutno porablja. V prostem teku običajno 0,5–1,2 L/h.",
                "Current fuel consumption in litres per hour. Idle typically 0.5–1.2 L/h."),
            FUEL, 0.0, 60.0, 1, bytes = 2,
        ) { ab(it) / 20 },
        PidDef(
            0x61, L("Zahtevani navor (voznik)", "Driver demand torque"), "%",
            L("Navor, ki ga zahteva voznik s pedalom, v odstotkih referenčnega navora.", "Torque requested by the driver, as % of reference torque."),
            ENGINE, -125.0, 130.0,
        ) { a(it) - 125 },
        PidDef(
            0x62, L("Dejanski navor motorja", "Actual engine torque"), "%",
            L("Navor, ki ga motor dejansko daje, v odstotkih referenčnega navora.", "Torque actually produced, as % of reference torque."),
            ENGINE, -125.0, 130.0,
        ) { a(it) - 125 },
        PidDef(
            0x63, L("Referenčni navor motorja", "Engine reference torque"), "Nm",
            L("Najvišji navor motorja, na katerega se nanašata zgornja odstotka.", "Engine reference torque (basis for the % values)."),
            ENGINE, 0.0, 1000.0, bytes = 2,
        ) { ab(it) },
        PidDef(
            0x7C, L("Temperatura filtra trdnih delcev (DPF)", "Diesel particulate filter temperature"), "°C",
            L(
                "Temperatura pred filtrom trdnih delcev pri dizlih. Med običajno vožnjo 200–450 °C, med samodejnim " +
                    "čiščenjem (regeneracijo) 550–650 °C. Regeneracije ne prekinjajte pogosto s kratkimi vožnjami.",
                "Temperature at the diesel particulate filter. Normal 200–450 °C, 550–650 °C during regeneration.",
            ),
            EMISSIONS, -40.0, 800.0, 0, bytes = 3, zones = z(500.0 to NORMAL, 700.0 to ELEVATED, INF to HIGH),
        ) { if (it[0] and 1 == 0) Double.NaN else bc(it) / 10 - 40 },
        PidDef(
            0x87, L("Tlak v sesalnem kolektorju (razširjen)", "Intake manifold pressure (extended)"), "kPa",
            L("Absolutni tlak v kolektorju z večjo ločljivostjo – pri turbo dizlih pokaže polnilni tlak (nad ~100 kPa).",
                "High-resolution absolute manifold pressure; on turbo diesels shows boost (above ~100 kPa)."),
            AIR, 0.0, 350.0, 1, bytes = 3,
        ) { if (it[0] and 1 == 0) Double.NaN else bc(it) / 32 },
        PidDef(
            0xA6, L("Števec prevoženih kilometrov", "Odometer"), "km",
            L("Skupno prevoženi kilometri, kot jih hrani krmilnik (le novejša vozila).", "Total distance stored by the ECU (newer cars only)."),
            DRIVING, 0.0, 999999.0, 1, bytes = 4,
        ) { ((it[0].toLong() shl 24) + (it[1] shl 16) + (it[2] shl 8) + it[3]).toDouble() / 10 },
        PidDef(
            PidKeys.ADAPTER_VOLTAGE, L("Napetost akumulatorja", "Battery voltage"), "V",
            L(
                "Napetost na priključku OBD, ki jo izmeri adapter (ukaz ATRV). Ugasnjen motor: zdrav akumulator " +
                    "12,4–12,8 V. Delujoč motor: 13,5–14,7 V. Kloni lahko odstopajo za ±0,2 V.",
                "Voltage at the OBD port measured by the adapter (ATRV). Engine off 12.4–12.8 V; running 13.5–14.7 V.",
            ),
            ELECTRICAL, 8.0, 16.0, 1, zones = z(12.2 to LOW, 15.0 to NORMAL, INF to HIGH),
        ) { it[0] / 100.0 },
    )

    /** lokacija telefona (FS-GPS-01): vrednosti nastavlja GpsSource, se ne dekodirajo iz odgovora vozila */
    private val gps = listOf(
        PidDef(PidKeys.GPS_SPEED, L("Hitrost po GPS", "GPS speed"), "km/h",
            L("Hitrost, ki jo izmeri GPS telefona – za primerjavo s števcem vozila (ta navadno kaže nekaj več). Podatek se ne shranjuje.",
                "Speed measured by the phone GPS – compare it with the vehicle speed (the speedometer usually reads a bit higher). Not stored."),
            PidCategory.GPS, 0.0, 250.0) { 0.0 },
        PidDef(PidKeys.GPS_ALT, L("Nadmorska višina", "Altitude"), "m",
            L("Višina nad morjem po GPS telefona (natančnost ±10–30 m). Podatek se ne shranjuje.",
                "Altitude above sea level from the phone GPS (±10–30 m). Not stored."),
            PidCategory.GPS, -100.0, 3000.0) { 0.0 },
        PidDef(PidKeys.GPS_LAT, L("Zemljepisna širina", "Latitude"), "°",
            L("Trenutna lokacija (širina) po GPS telefona. Prikaže se samo v živo, nikoli se ne shrani ali pošlje.",
                "Current location (latitude) from the phone GPS. Shown live only, never stored or sent."),
            PidCategory.GPS, -90.0, 90.0, 5) { 0.0 },
        PidDef(PidKeys.GPS_LON, L("Zemljepisna dolžina", "Longitude"), "°",
            L("Trenutna lokacija (dolžina) po GPS telefona. Prikaže se samo v živo, nikoli se ne shrani ali pošlje.",
                "Current location (longitude) from the phone GPS. Shown live only, never stored or sent."),
            PidCategory.GPS, -180.0, 180.0, 5) { 0.0 },
        PidDef(PidKeys.GPS_BEARING, L("Smer vožnje", "Heading"), "°",
            L("Smer gibanja po GPS: 0° sever, 90° vzhod, 180° jug, 270° zahod. Le med vožnjo.",
                "Direction of travel from GPS: 0° north, 90° east, 180° south, 270° west. Only while moving."),
            PidCategory.GPS, 0.0, 360.0) { 0.0 },
        PidDef(PidKeys.GPS_ACC, L("Natančnost GPS", "GPS accuracy"), "m",
            L("Ocena napake lokacije. Pod 10 m je dobro; v predorih in garažah je signal slab.",
                "Estimated location error. Below 10 m is good; tunnels and garages give a poor signal."),
            PidCategory.GPS, 0.0, 100.0, zones = listOf(ZoneLimit(10.0, Zone.NORMAL), ZoneLimit(30.0, Zone.ELEVATED), ZoneLimit(Double.POSITIVE_INFINITY, Zone.HIGH))) { 0.0 },
    )

    /**
     * Izračunano v aplikaciji (FS-NAV-01): navor in moč motorja iz PID 62/63 (+8E) in vrtljajev. [PidDef.pid] = 0x62,
     * da se ob prikazu bere dejanski navor; ostale (vrtljaji, referenčni navor, trenje) doda ObdManager.
     */
    private val derived = listOf(
        PidDef(PidKeys.ENGINE_TORQUE, L("Navor motorja (izračun)", "Engine torque (calculated)"), "Nm",
            L("Navor, ki ga motor ta trenutek daje: odstotek dejanskega navora (PID 62), zmanjšan za trenje (PID 8E, če ga " +
                "vozilo pošlje), krat referenčni navor (PID 63). Negativen pri zaviranju z motorjem.",
                "Torque the engine is producing right now: actual torque percent (PID 62), minus friction (PID 8E if sent), " +
                    "times the reference torque (PID 63). Negative when engine braking."),
            ENGINE, -300.0, 1500.0, pid = PidKeys.ACTUAL_TORQUE) { 0.0 },
        PidDef(PidKeys.ENGINE_POWER, L("Moč motorja (izračun)", "Engine power (calculated)"), "kW",
            L("Moč, ki jo motor ta trenutek daje: navor × vrtljaji / 9549,3. To je moč na ročični gredi; na kolesih je " +
                "nekoliko manjša. 1 kW = 1,36 KM.",
                "Power the engine is producing right now: torque × rpm / 9549.3. This is crankshaft power; slightly less reaches " +
                    "the wheels. 1 kW = 1.36 hp."),
            ENGINE, -100.0, 600.0, pid = PidKeys.ACTUAL_TORQUE) { 0.0 },
    )

    /** osnovni katalog + preostali standardni parametri (turbo, izpuh, DPF, NOx, lambda sonde …) */
    val all: List<PidDef> = base + PidCatalogExtended.all + derived + gps

    private val byKey = all.associateBy { it.key }
    private val byPid = all.filter { it.isVehiclePid && !PidKeys.isDerived(it.key) }.groupBy { it.pid }

    /** izračunana vrednost potrebuje dejanski in referenčni navor ter (za moč) vrtljaje */
    private fun derivedOk(key: Int, supported: Set<Int>) = PidKeys.ACTUAL_TORQUE in supported && PidKeys.REFERENCE_TORQUE in supported &&
        (key != PidKeys.ENGINE_POWER || PidKeys.RPM_PID in supported)

    operator fun get(key: Int): PidDef? = byKey[key]

    /** vse vrednosti, ki jih vrne en odgovor na PID (večvrednostni PID-i imajo več vnosov) */
    fun forPid(pid: Int): List<PidDef> = byPid[pid].orEmpty()

    /** Ključi, ki jih aplikacija zna prikazati, med podprtimi v vozilu (+ ATRV, ki ga podpira vsak adapter, in GPS telefona). */
    /** Ali vozilo to vrednost pošilja; [supported] prazno = še ni znano, zato se ne skriva nič. */
    fun available(key: Int, supported: Set<Int>, unavailable: Set<Int>): Boolean =
        key !in unavailable && (supported.isEmpty() || key == PidKeys.ADAPTER_VOLTAGE || PidKeys.isGps(key) ||
            (if (PidKeys.isDerived(key)) derivedOk(key, supported) && PidKeys.ACTUAL_TORQUE !in unavailable && PidKeys.REFERENCE_TORQUE !in unavailable
            else PidCatalog[key]?.pid in supported))

    fun displayable(supported: Set<Int>): List<PidDef> =
        all.filter { if (PidKeys.isDerived(it.key)) derivedOk(it.key, supported) else !it.isVehiclePid || it.pid in supported }
}
