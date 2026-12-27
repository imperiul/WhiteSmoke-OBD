package si.whitesmoke.obd.obd.dtc

import si.whitesmoke.obd.i18n.L

/**
 * Splošna razlaga za VSE kode (FS-DTC-11, zahteva lastnika 27. 12. 2026): iz pomena kode razbere sistem v avtu in vrsto
 * napake ter iz tega sestavi vzroke, nasvet, nujnost in varnostno opozorilo. Pravila gledajo besede v angleškem pomenu;
 * vrstni red je pomemben (najprej varnostni sistemi). Besedila so splošna in tako tudi označena (DtcInfo.general).
 */
internal object DtcAdvice {

    /** [danger] = opozorilo, ki je pri tem sistemu vedno vidno; [part] = kaj se najprej pregleda. */
    class Sys(val words: Regex, val name: L, val sev: DtcSeverity, val part: L, val danger: L? = null)

    /** Vrsta napake: [name] za naslov, [cause] za vzroke. */
    class Kind(val words: Regex, val name: L, val cause: L)

    private fun r(s: String) = Regex(s, RegexOption.IGNORE_CASE)
    private val H = DtcSeverity.HIGH
    private val M = DtcSeverity.MEDIUM
    private val LO = DtcSeverity.LOW

    val BRAKES = L("ZAVORE: ta napaka lahko zmanjša moč zaviranja ali izklopi ABS in ESP. Če sveti rdeča lučka zavor, je pedal mehak ali nenavadno trd ali se slišijo novi zvoki, NE vozite in pokličite pomoč. Sicer vozite previdno, z večjo razdaljo, in zavore čim prej preglejte na servisu.",
        "BRAKES: this fault can reduce braking power or switch off ABS and stability control. If the red brake lamp is on, the pedal is soft or unusually hard, or you hear new noises, do NOT drive and call for help. Otherwise drive carefully, keep a longer distance and have the brakes checked as soon as possible.")
    val ABS = L("ZAVORE: ABS in nadzor stabilnosti (ESP/VSC) sta lahko izklopljena. Običajno zaviranje deluje, na mokri ali spolzki cesti pa lahko kolesa zablokirajo. Vozite previdno in napako kmalu odpravite.",
        "BRAKES: ABS and stability control may be switched off. Normal braking works, but the wheels can lock on a wet or slippery road. Drive carefully and have it repaired soon.")
    val AIRBAG = L("ZRAČNE BLAZINE: ob trčenju se morda ne sprožijo ali se sprožijo nepravilno. Vtičev in delov zračnih blazin se ne dotikajte sami – to sme le usposobljen servis.",
        "AIRBAGS: they may not deploy, or may deploy incorrectly, in a crash. Do not touch airbag connectors or parts yourself – only a trained workshop may do this.")
    val STEERING = L("VOLAN: servo pomoč lahko odpove, volan postane zelo trd, še posebej pri nizki hitrosti. Če se volan obrača neobičajno, ustavite na varnem.",
        "STEERING: power assistance may fail and the wheel can become very heavy, especially at low speed. If the steering feels unusual, stop somewhere safe.")
    val HV = L("VISOKA NAPETOST: delov z oranžnimi kabli se nikoli ne dotikajte. Vozilo se lahko ustavi ali ne vžge; popravilo sme opraviti le servis, usposobljen za visokonapetostne sisteme.",
        "HIGH VOLTAGE: never touch parts with orange cables. The vehicle may stop or not start; only a workshop trained for high-voltage systems may repair it.")
    val THROTTLE = L("PLIN: motor lahko nenadoma izgubi moč ali se slabo odziva na stopalko. Izogibajte se prehitevanju in avtocesti, dokler napaka ni odpravljena.",
        "ACCELERATOR: the engine may suddenly lose power or respond poorly to the pedal. Avoid overtaking and motorways until it is repaired.")
    val OIL = L("OLJE: če sveti rdeča lučka tlaka olja, motor TAKOJ ugasnite – brez tlaka olja se uniči v nekaj minutah.",
        "OIL: if the red oil pressure lamp is on, switch the engine off IMMEDIATELY – without oil pressure it is destroyed within minutes.")
    val HEAT = L("PREGREVANJE: spremljajte temperaturo motorja. Če zraste nad običajno, ustavite in ugasnite motor; pokrova hladilnika na vročem motorju ne odpirajte.",
        "OVERHEATING: watch the engine temperature. If it rises above normal, stop and switch off; never open the coolant cap on a hot engine.")
    val FUEL = L("GORIVO: če zavohate gorivo ali vidite puščanje, motorja ne vžigajte – nevarnost požara.",
        "FUEL: if you smell fuel or see a leak, do not start the engine – risk of fire.")
    val CHASSIS = L("Koda je iz sistema, ki vpliva na zavore, stabilnost ali volan. Dokler vzrok ni znan, vozite previdno; če sveti rdeča lučka zavor ali volana, ne vozite.",
        "The code comes from a system that affects brakes, stability or steering. Until the cause is known drive carefully; if a red brake or steering lamp is on, do not drive.")
    val MISFIRE = L("Če lučka motorja UTRIPA, takoj popustite plin: nezgorelo gorivo pregreje in uniči katalizator.",
        "If the engine lamp FLASHES, ease off immediately: unburnt fuel overheats and destroys the catalyst.")
    val DOORS = L("Preverite, ali se vrata in pokrovi res zaprejo in zaklenejo.", "Check that doors and lids really close and lock.")

    private val wires = L("vtič in žice", "connector and wiring")

    val systems = listOf(
        Sys(r("air ?bag|deployment|squib|pretensioner|restraint|occupant|impact sensor|crash|collision detect|seat ?belt|side curtain|frontal stage|rollover"), L("Zračne blazine in varnostni pasovi", "Airbags and seat belts"), H, L("servis zračnih blazin z ustrezno opremo", "an airbag workshop with the right equipment"), AIRBAG),
        Sys(r("brake (hydraulic|booster|fluid|pressure|accumulator|main relay|control|actuator|linear|motor|master|power|supply|system)|hydraulic brake|pump motor.*(abs|brake)|abs (pump|hydraulic|control|power|motor|inlet|outlet|main|valve|isolation)|wheel cylinder|regenerative brak|parking brake|front (left|right) brake|skid control|service brake|park brake (actuator|motor|valve)|brakes\\)|anti-?lock.*(pump|valve|motor)|inlet (valve|control)|outlet (valve|control)|tcs control channel"), L("Zavore", "Brakes"), H, L("raven zavorne tekočine, zavorne obloge in puščanje", "brake fluid level, brake pads and leaks"), BRAKES),
        Sys(r("wheel speed|speed wheel|accelerometer|yaw|lateral acceleration|longitudinal acceleration|stability|traction|anti-?lock|\\babs\\b|brake (pedal|switch|light)|deceleration sensor|bank angle|acceleration sensor|brake"), L("ABS in nadzor stabilnosti", "ABS and stability control"), M, L("tipala na kolesih, njihove vtiče in žice", "the wheel sensors, their connectors and wiring"), ABS),
        Sys(r("(?<!audio )steering(?! wheel (switch|heat|audio|control switch))"), L("Volan", "Steering"), H, L("napetost akumulatorja, varovalko in vtič servo volana", "battery voltage, the fuse and the power steering connector"), STEERING),
        Sys(r("hybrid|high.voltage|\\bhv\\b|drive motor|inverter|\\bmg[12]\\b|traction battery|isolation (fault|sensor|voltage)|battery (pack|charger|charging|energy|heater|cell|block|voltage sense|coolant)|\\bev\\b|contactor|generator (phase|position|torque|temperature|control module|inverter)|dc.?dc|14 volt power|proximity detection|charg(ing|er) (port|inlet|connector|station|system)|regenerative"), L("Hibridni / električni pogon", "Hybrid / electric drive"), H, L("napetost akumulatorja 12 V in hladilno tekočino inverterja", "12 V battery voltage and inverter coolant"), HV),
        Sys(r("oil pressure"), L("Tlak olja", "Oil pressure"), H, L("raven olja in tipalo tlaka", "oil level and the pressure sensor"), OIL),
        Sys(r("engine (over[ -]?temp|overheat|coolant (over|level))|coolant (over|level|temperature too)|cooling fan|fan (control|speed|\\d)|water pump|coolant pump|thermostat|coolant"), L("Hlajenje motorja", "Engine cooling"), M, L("raven hladilne tekočine, ventilator in termostat", "coolant level, the fan and the thermostat"), HEAT),
        Sys(r("throttle|accelerator|pedal position|forced (limited power|engine shutdown|idle)|driver demand"), L("Stopalka za plin in dušilna loputa", "Accelerator pedal and throttle"), H, L("dušilno loputo, stopalko ter njune vtiče", "the throttle body, the pedal and their connectors"), THROTTLE),
        Sys(r("misfire|ignition (coil|system|timing)|spark|combustion|knock|ion sense"), L("Vžig in zgorevanje", "Ignition and combustion"), H, L("svečke, tuljave in njihove vtiče (pri dizlu šobe)", "spark plugs, coils and their connectors (injectors on a diesel)"), MISFIRE),
        Sys(r("reductant|\\bscr\\b|\\bnox\\b|\\burea\\b|\\bdef\\b|aftertreatment"), L("AdBlue in sistem SCR", "AdBlue and SCR system"), M, L("količino in kakovost AdBlue – po izteku števca nekateri dizli ne vžgejo več", "AdBlue level and quality – some diesels will not start once the countdown ends")),
        Sys(r("injector|fuel pulse|water in fuel|\\bfuel(ing)?\\b.*(quantity|shut.?off)|underfuel|\\bcng\\b|injection|fuel rail|fuel pressure|fuel pump|rail pressure|fuel volume|fuel metering|fuel quantity|fuel delivery"), L("Dovod goriva", "Fuel supply"), H, L("filter goriva, tlak goriva in vtiče šob", "the fuel filter, fuel pressure and injector connectors"), FUEL),
        Sys(r("camshaft|crankshaft|cmp|ckp|timing|variable valve|rocker|valve (lift|timing)|cam(shaft)? profile|vtec|vvt"), L("Krmiljenje ventilov in gredi", "Valve timing and shafts"), H, L("raven in stanje olja, krmilno verigo ali jermen, tipala gredi", "oil level and condition, the timing chain or belt, shaft sensors")),
        Sys(r("fuel (trim|system)|too lean|too rich|\\blean\\b|\\brich\\b|mixture|air.?fuel|\\bo2\\b|oxygen sensor|a/f sensor|lambda"), L("Mešanica in lambda sonda", "Mixture and oxygen sensor"), M, L("puščanje zraka, lambda sondo in izpuh", "air leaks, the oxygen sensor and the exhaust")),
        Sys(r("turbo|supercharg|boost|wastegate|charge air|intercooler"), L("Turbina in polnilni zrak", "Turbo and charge air"), M, L("cevi polnilnega zraka, podtlak in krmiljenje turbine", "charge air hoses, vacuum and turbo control")),
        Sys(r("particulate|\\bdpf\\b|soot"), L("Filter delcev", "Particulate filter"), M, L("zasedenost filtra in razmere za regeneracijo (daljša vožnja)", "filter load and regeneration conditions (a longer drive)")),
        Sys(r("catalyst|exhaust|\\begr\\b|secondary air|air pump|\\bsai\\b"), L("Izpuh in emisije", "Exhaust and emissions"), M, L("puščanje izpuha, ventil EGR in katalizator", "exhaust leaks, the EGR valve and the catalyst")),
        Sys(r("evap|evaporative|purge|canister|fuel (tank|cap|level|filler)|vapor"), L("Hlapi in posoda za gorivo", "Fuel vapour and tank"), LO, L("pokrov rezervoarja in cevi za hlape", "the fuel cap and vapour hoses"), FUEL),
        Sys(r("mass (or volume )?air|\\bmaf\\b|\\bmap\\b|manifold|intake|barometric|baro\\b|air flow|air filter|vacuum"), L("Dovod zraka", "Air intake"), M, L("zračni filter, cevi in tipala zraka", "the air filter, hoses and air sensors")),
        Sys(r("glow"), L("Grelne svečke", "Glow plugs"), M, L("grelne svečke in njihov krmilnik", "the glow plugs and their control unit")),
        Sys(r("transmission|gear|clutch|shift|torque converter|\\btcc\\b|\\btcm\\b|\\ba/t\\b|input/turbine|output shaft|friction element|governor|kickdown|intermediate shaft|pressure control solenoid|solenoid [a-z]\\b|park/?neutral|transfer case|differential|driveline|\\b4wd|\\bawd|transaxle|neutral"), L("Menjalnik in prenos moči", "Gearbox and drivetrain"), H, L("raven in stanje olja menjalnika ter vtiče", "gearbox oil level and condition, and connectors")),
        Sys(r("lost comm|invalid data|communication|\\bcan\\b|\\blin\\b|\\bbus\\b|network|gateway|flexray|software incompat|serial data"), L("Povezava med krmilniki", "Control unit communication"), M, L("napetost akumulatorja, varovalke ter vtič in napajanje omenjenega krmilnika", "battery voltage, fuses, and the connector and supply of the named control unit")),
        Sys(r("immobili|theft|transponder|key (code|not|in)|\\bpats\\b|security|start enable|anti.?theft"), L("Blokada vžiga in ključ", "Immobiliser and key"), M, L("drug ključ in baterijo v ključu – avto morda ne bo vžgal", "another key and the key battery – the car may not start")),
        Sys(r("starter|crank(ing)? (request|circuit)|ignition switch|start (button|switch|stop)|run/start"), L("Zagon motorja", "Engine starting"), M, L("akumulator, zaganjalnik in kontaktno stikalo", "the battery, starter and ignition switch")),
        Sys(r("alternator|generator|charging system|system voltage|battery|supply voltage|power (supply|relay)|reference voltage|voltage (regulator|low|high)"), L("Električno napajanje", "Electrical supply"), M, L("akumulator, alternator, priključke in maso", "the battery, alternator, terminals and ground")),
        Sys(r("\\btire|\\btyre|tpms"), L("Tlak v pnevmatikah", "Tyre pressure"), M, L("tlak v pnevmatikah in tipala v kolesih", "tyre pressures and the wheel sensors")),
        Sys(r("suspension|ride control|height sensor|ride height|damper|air spring|leveling"), L("Vzmetenje", "Suspension"), M, L("višino vozila, kompresor in tipala višine", "vehicle height, the compressor and height sensors")),
        Sys(r("cruise|speed control|distance|radar|lidar|driving support|driver assist|lane|object recognition|front camera|blind spot|parking assist|sensor cleaning|camera"), L("Pomoč vozniku", "Driver assistance"), M, L("čistočo in poravnavo kamer ter radarja; na pomoč vozniku se ne zanašajte", "that cameras and radar are clean and aligned; do not rely on driver assistance")),
        Sys(r("a/?c\\b|air condition|refrigerant|evaporator|blower|hvac|climate|heater core|blend|air mix|damper servo|solar sensor|sunload|ambient|cabin|recirc|\\bheater\\b|defrost|servo motor|\\bvent\\b"), L("Klima in ogrevanje", "Climate and heating"), LO, L("hladilno sredstvo, filter kabine in vtiče", "refrigerant, the cabin filter and connectors")),
        Sys(r("headlamp|autolamp|illuminated|headlight|\\blamp|light|\\bdrl\\b|beam|indicator|illumination|turn signal|hazard"), L("Luči", "Lights"), M, L("žarnice ali diode, varovalko in vtič", "bulbs or LEDs, the fuse and the connector")),
        Sys(r("door|keyless|window|lock|latch|sunroof|sliding roof|tailgate|liftgate|decklid|trunk|hood|convertible"), L("Vrata, stekla in zaklepanje", "Doors, windows and locks"), LO, L("ključavnico, stikalo in žice v pregibu vrat", "the latch, switch and the wires in the door hinge"), DOORS),
        Sys(r("wiper|washer|rain sensor"), L("Brisalci in pralnik", "Wipers and washer"), M, L("varovalko, motor brisalcev in vtič", "the fuse, wiper motor and connector")),
        Sys(r("seat|mirror|memory (switch|module|button)|lumbar|recline"), L("Sedeži in ogledala", "Seats and mirrors"), LO, wires),
        Sys(r("audio|radio|speaker|antenna|\\bgps\\b|navigation|bluetooth|telephone|telematic|emergency call|microphone|display|\\bcd\\b|satellite|horn"), L("Zvok, navigacija in klic v sili", "Audio, navigation and emergency call"), LO, wires),
        Sys(r("speedometer|odometer|instrument|cluster|gauge|chime|warning lamp|tachometer"), L("Instrumentna plošča", "Instrument cluster"), LO, wires),
        Sys(r("aerodynamic|grille|shutter|spoiler"), L("Žaluzije in aktivna aerodinamika", "Shutters and active aerodynamics"), LO, L("žaluzije pred hladilnikom: umazanija, led in poškodbe", "the shutters in front of the radiator: dirt, ice and damage")),
        Sys(r("vehicle speed|\\bvss\\b"), L("Tipalo hitrosti vozila", "Vehicle speed sensor"), M, L("tipalo hitrosti in vtič", "the speed sensor and its connector")),
        Sys(r("engine oil|\\boil\\b|crankcase|\\bpcv\\b"), L("Motorno olje", "Engine oil"), M, L("raven in starost olja ter odzračevanje motorja", "oil level and age, and crankcase ventilation"), OIL),
        Sys(r("control module|\\becm\\b|\\bpcm\\b|\\becu\\b|processor|\\bram\\b|\\brom\\b|eeprom|kam\\b|internal|control unit|checksum|calibration|programm"), L("Krmilnik", "Control unit"), H, L("napajanje in maso krmilnika, šele nato krmilnik sam", "the control unit supply and ground first, then the unit itself")),
        Sys(r("engine|cylinder|idle|\\brpm\\b|power|torque|piston|compression"), L("Motor", "Engine"), M, L("ostale kode in vrednosti motorja", "the other codes and engine readings")),
    )

    val kinds = listOf(
        Kind(r("lost comm|no communication|communication stopped|missing message|no response"), L("ni povezave", "no communication"), L("krmilnik brez napajanja, slab vtič, prekinjena podatkovna žica ali prazen akumulator", "control unit without supply, bad connector, broken data wire or a flat battery")),
        Kind(r("invalid data|incompatib|not programmed|calibration|learning|zero point|initiali[sz]ation"), L("neveljavni podatki ali manjkajoča nastavitev", "invalid data or missing calibration"), L("napaka v drugem krmilniku, odklopljen akumulator ali neopravljeno učenje po popravilu", "a fault in another control unit, a disconnected battery or calibration not done after a repair")),
        Kind(r("short(ed)? to (ground|gnd)"), L("kratek stik na maso", "short to ground"), L("poškodovana izolacija žice, voda v vtiču ali okvarjen del", "damaged wire insulation, water in the connector or a faulty part")),
        Kind(r("short(ed)? to (batt|b\\+|power|positive|plus|voltage)"), L("kratek stik na napajanje", "short to supply"), L("poškodovana izolacija žice, voda v vtiču ali okvarjen del", "damaged wire insulation, water in the connector or a faulty part")),
        Kind(r("open or short|open/short|open short"), L("prekinitev ali kratek stik", "open or short circuit"), L("prekinjena ali poškodovana žica, slab vtič, okvarjen del", "broken or damaged wire, bad connector, faulty part")),
        Kind(r("open circuit|circuit.?/?open|\\bopen\\b(?! limit)"), L("prekinjen tokokrog", "open circuit"), L("prekinjena žica, izpadel ali oksidiran vtič, pregorela varovalka, okvarjen del", "broken wire, loose or corroded connector, blown fuse, faulty part")),
        Kind(r("stuck"), L("zataknjeno", "stuck"), L("umazan ali mehansko zataknjen del, obrabljen pogon", "dirty or mechanically stuck part, worn actuator")),
        Kind(r("leak"), L("puščanje", "leak"), L("netesna cev, tesnilo ali spoj", "leaking hose, seal or joint")),
        Kind(r("intermittent|erratic"), L("občasna motnja", "intermittent"), L("slab stik v vtiču, zlomljena žica, ki se premika, ali del v okvari", "poor contact in a connector, a broken wire that moves or a failing part")),
        Kind(r("temperature too high|over ?temp|overheat|too hot"), L("previsoka temperatura", "temperature too high"), L("slabo hlajenje, preobremenitev ali okvarjeno tipalo", "poor cooling, overload or a faulty sensor")),
        Kind(r("too high|\\bhigh\\b|above|exceed|over(speed|voltage|current|boost|pressure)?\\b"), L("previsok signal ali vrednost", "signal or value too high"), L("okvarjeno tipalo, prekinjena masa, kratek stik ali res previsoka vrednost", "faulty sensor, broken ground, short circuit or a value that really is too high")),
        Kind(r("too low|\\blow\\b|below|insufficient|under(boost|voltage)?\\b|weak"), L("prenizek signal ali vrednost", "signal or value too low"), L("okvarjeno tipalo, kratek stik na maso, slabo napajanje ali res prenizka vrednost", "faulty sensor, short to ground, poor supply or a value that really is too low")),
        Kind(r("correlation|disagree|mismatch|plausib|incorrect"), L("vrednosti se ne ujemajo", "readings do not agree"), L("eno od tipal kaže narobe ali del ni v pravem položaju", "one of the sensors is wrong or a part is not in the right position")),
        Kind(r("no signal|no activity|missing"), L("ni signala", "no signal"), L("okvarjeno tipalo, umazan ali odmaknjen senzor, prekinjena žica", "faulty sensor, dirty or displaced sensor, broken wire")),
        Kind(r("performance|range|rationality|slow|efficiency|response"), L("ne deluje, kot bi moralo", "does not work as expected"), L("obrabljen, umazan ali netočen del, puščanje ali slab stik", "worn, dirty or inaccurate part, a leak or poor contact")),
        Kind(r("circuit|electrical|voltage|signal|sensor|relay|solenoid"), L("tokokrog", "circuit"), L("okvarjen del, poškodovana žica, slab vtič ali varovalka", "faulty part, damaged wire, bad connector or fuse")),
    )

    private val anyCause = L("okvarjen del, slab vtič ali žica; natančen vzrok pokaže meritev na servisu", "a faulty part, bad connector or wire; a workshop measurement shows the exact cause")

    private val networkUnit = r("(anti-?lock|\\babs\\b|brake|stability|steering|restraint|air ?bag)")

    fun system(title: String, letter: Char): Sys? {
        // izgubljena povezava: prizadet je imenovani krmilnik, okvara pa je v povezavi – opozorilo ostane pri varnostnih
        if (letter == 'U') return systems.first { it.name.en == "Control unit communication" }
        return systems.firstOrNull { it.words.containsMatchIn(title) }
    }

    fun kind(title: String): Kind? = kinds.firstOrNull { it.words.containsMatchIn(title) }

    private val tooCold = r("insufficient coolant|below (thermostat|diagnostic|regulat)|cold start engine coolant temperature")

    fun dangerOf(code: String, title: String): L? = danger(title, code[0], system(title, code[0]))

    private fun danger(title: String, letter: Char, sys: Sys?): L? = when {
        sys == null && letter == 'C' -> CHASSIS
        // premrzel motor (termostat) ni pregrevanje
        sys?.danger === HEAT && tooCold.containsMatchIn(title) -> null
        letter != 'U' -> sys?.danger
        !networkUnit.containsMatchIn(title) -> null
        r("restraint|air ?bag").containsMatchIn(title) -> AIRBAG
        r("steering").containsMatchIn(title) -> STEERING
        else -> ABS
    }

    /** Ob preizkusnem načinu in učenju ničelne točke ni okvara – nujnost je nižja. */
    private val minor = r("test mode|zero point|initiali[sz]ation|learning not|not learned|calibration (not|incomplete)|gps signal|lamp circuit|indicator")

    fun info(code: String, title: String, source: DtcSource): DtcInfo {
        val s = system(title, code[0]); val k = kind(title)
        val danger = danger(title, code[0], s)
        val sev = when {
            minor.containsMatchIn(title) -> if (danger != null) M else LO
            s != null && s.sev == H && r("intermittent|sensor|switch").containsMatchIn(title) && danger !== HV && danger !== AIRBAG && danger !== THROTTLE && danger !== BRAKES -> M
            danger === ABS && code[0] == 'U' -> M
            else -> s?.sev ?: M
        }
        val head = listOfNotNull(s?.name?.sl, k?.name?.sl).joinToString(" – ").ifEmpty { null }
        val part = s?.part ?: wires
        return DtcInfo(
            code, L((head?.let { "$it: " } ?: "") + title, title),
            k?.cause ?: anyCause,
            L("Najprej preverite: ${part.sl}. Nato naj servis izmeri del, ki ga koda imenuje – menjava brez meritve je pogosto zaman.",
                "Check first: ${part.en}. Then have a workshop measure the part named by the code – replacing it without measuring is often in vain."),
            sev, detailed = false, danger = danger, source = source,
        )
    }

    /** Koda brez javno znanega pomena: kar pove že njena zgradba (črka = del vozila), z opozorilom tam, kjer gre za varnost. */
    fun unknown(code: String): DtcInfo {
        val mfr = code.getOrNull(1) == '1' || code.getOrNull(1) == '2' || code.getOrNull(1) == '3'
        val (area, danger) = when (code.firstOrNull()) {
            'C' -> L("Podvozje: zavore, ABS, nadzor stabilnosti, volan ali vzmetenje", "Chassis: brakes, ABS, stability control, steering or suspension") to
                CHASSIS
            'B' -> L("Karoserija: zračne blazine, klima, vrata, luči ali udobje", "Body: airbags, climate, doors, lights or comfort") to null
            'U' -> L("Povezava med krmilniki", "Communication between control units") to null
            else -> L("Pogon: motor, menjalnik ali hibridni sistem", "Powertrain: engine, gearbox or hybrid system") to null
        }
        return DtcInfo(code,
            if (mfr) L("Koda proizvajalca vozila – ${area.sl.lowercase()}", "Manufacturer-specific code – ${area.en.lowercase()}") else L("Koda brez javno objavljenega pomena – ${area.sl.lowercase()}", "Code without a published meaning – ${area.en.lowercase()}"),
            L("Za to kodo in znamko ni javno objavljenega pomena, zato ga aplikacija ne ugiba. " + if (mfr) "Pomen določi proizvajalec in se med znamkami razlikuje." else "",
                "There is no published meaning for this code and make, so the app does not guess. " + if (mfr) "The meaning is defined by the manufacturer and differs between brands." else ""),
            L("Uporabite gumb »Poišči na spletu« (dodajte znamko in model vozila) ali vprašajte servis.",
                "Use »Search the web« (add your make and model) or ask a workshop."),
            if (code.firstOrNull() == 'C') H else M, detailed = false, danger = danger, source = DtcSource.NONE)
    }

    /** Pripona UDS (npr. C1214-62): vrsta okvare po standardu SAE J2012 / ISO 15031-6. */
    fun failureType(suffix: String?): L? = suffix?.uppercase()?.let { TYPES[it] }

    private val TYPES: Map<String, L> = """
01 splošna električna napaka|general electrical failure
02 splošna napaka signala|general signal failure
03 napaka signala PWM|PWM signal failure
04 notranja napaka sistema|system internal failure
05 napaka programiranja|system programming failure
06 napaka, ugotovljena z izračunom|algorithm based failure
07 mehanska napaka|mechanical failure
08 napaka sporočila na vodilu|bus signal or message failure
09 okvara sestavnega dela|component failure
11 kratek stik na maso|circuit short to ground
12 kratek stik na napajanje|circuit short to battery
13 prekinjen tokokrog|circuit open
14 prekinitev ali kratek stik na maso|circuit short to ground or open
15 prekinitev ali kratek stik na napajanje|circuit short to battery or open
16 napetost pod mejo|circuit voltage below threshold
17 napetost nad mejo|circuit voltage above threshold
18 tok pod mejo|circuit current below threshold
19 tok nad mejo|circuit current above threshold
1A upornost pod mejo|circuit resistance below threshold
1B upornost nad mejo|circuit resistance above threshold
1C napetost zunaj območja|circuit voltage out of range
1D tok zunaj območja|circuit current out of range
1E upornost zunaj območja|circuit resistance out of range
1F občasna prekinitev|circuit intermittent
21 amplituda signala premajhna|signal amplitude too small
22 amplituda signala prevelika|signal amplitude too large
23 signal ostaja nizek|signal stuck low
24 signal ostaja visok|signal stuck high
25 napačna oblika signala|signal shape or waveform failure
26 signal se spreminja prepočasi|signal rate of change below threshold
27 signal se spreminja prehitro|signal rate of change above threshold
28 ničelna točka zunaj območja|signal bias level out of range
29 neveljaven signal|signal invalid
2A signal obtičal v območju|signal stuck in range
2F nemiren signal|signal erratic
31 ni signala|no signal
36 frekvenca prenizka|signal frequency too low
37 frekvenca previsoka|signal frequency too high
38 napačna frekvenca|signal frequency incorrect
39 premalo impulzov|too few pulses
3A preveč impulzov|too many pulses
41 napaka kontrolne vsote|checksum failure
42 napaka pomnilnika|memory failure
44 napaka podatkovnega pomnilnika|data memory failure
45 napaka programskega pomnilnika|program memory failure
46 napaka pomnilnika nastavitev|calibration memory failure
47 napaka nadzornega vezja|watchdog failure
48 napaka nadzorne programske opreme|supervision software failure
49 notranja okvara elektronike|internal electronic failure
4A vgrajen napačen del|incorrect component installed
4B previsoka temperatura|over temperature
51 ni programirano|not programmed
52 ni aktivirano|not activated
53 izklopljeno|deactivated
54 manjka kalibracija|missing calibration
55 ni nastavljeno|not configured
56 napačna nastavitev|invalid configuration
57 neustrezna programska oprema|incompatible software
61 napaka izračuna signala|signal calculation failure
62 signala se ne ujemata|signal compare failure
63 zaščitni izklop|circuit protection time-out
64 neverjeten signal|signal plausibility failure
65 premalo sprememb signala|too few signal transitions
66 preveč sprememb signala|too many signal transitions
67 napačen signal po dogodku|signal incorrect after event
68 podatek o dogodku|event information
71 pogon obstal|actuator stuck
72 pogon obstal odprt|actuator stuck open
73 pogon obstal zaprt|actuator stuck closed
74 pogon drsi|actuator slipping
75 zasilni položaj ni dosegljiv|emergency position not reachable
76 napačen položaj vgradnje|wrong mounting position
77 zahtevani položaj ni dosegljiv|commanded position not reachable
78 napačna poravnava|alignment or adjustment incorrect
79 okvara mehanske povezave|mechanical linkage failure
7A puščanje tekočine|fluid leak or seal failure
7B nizka raven tekočine|low fluid level
81 neveljavni podatki|invalid serial data received
82 napačno zaporedje sporočil|sequence counter incorrect
83 napačna zaščita podatkov|signal protection incorrect
84 signal pod dovoljenim|signal below allowable range
85 signal nad dovoljenim|signal above allowable range
86 neveljaven signal|signal invalid
87 sporočilo ni prispelo|missing message
88 vodilo izklopljeno|bus off
91 zunaj tolerance|parametric failure
92 nepravilno delovanje|incorrect operation
93 ne deluje|no operation
94 nepričakovano delovanje|unexpected operation
95 napačno sestavljeno|incorrect assembly
96 notranja okvara dela|component internal failure
97 delovanje ovirano|operation obstructed or blocked
98 previsoka temperatura|component over temperature
99 meja učenja presežena|learning limit exceeded
""".trim().lines().associate { l -> l.substring(0, 2) to L(l.substring(3).substringBefore('|'), l.substringAfter('|')) }
}
