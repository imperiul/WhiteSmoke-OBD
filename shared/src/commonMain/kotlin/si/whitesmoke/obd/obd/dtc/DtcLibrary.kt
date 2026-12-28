package si.whitesmoke.obd.obd.dtc

import si.whitesmoke.obd.i18n.L

/** Kako nujno je ukrepati (vedno skupaj z barvo, ikono in besedilom – GR-UX-02). */
enum class DtcSeverity(val label: L) {
    LOW(L("ni nujno – preverite ob priložnosti", "not urgent – check when convenient")),
    MEDIUM(L("preverite kmalu", "check soon")),
    HIGH(L("resno – ne obremenjujte vozila, obiščite servis", "serious – avoid load, visit a workshop")),
}

/** Razlaga ene kode (FS-DTC-02). Besedila so splošna in informativna – niso diagnoza. */
data class DtcInfo(
    val code: String,
    val title: L,
    val causes: L,
    val fixes: L,
    val severity: DtcSeverity,
    /** true: podroben vnos iz knjižnice; false: splošna razlaga iz pomena ali zgradbe kode */
    val detailed: Boolean,
    /** varnostno opozorilo (zavore, zračne blazine, volan, visoka napetost …) – vedno vidno, FS-DTC-11 */
    val danger: L? = null,
    /** od kod je pomen kode – uporabnik mora vedeti, koliko mu gre zaupati */
    val source: DtcSource = DtcSource.DETAILED,
    /** pripona UDS (C1214-62): vrsta okvare po standardu */
    val failure: L? = null,
)

enum class DtcSource(val label: L?) {
    DETAILED(null),
    STANDARD(L("Pomen po standardu; vzroki in nasvet so splošni", "Meaning from the standard; causes and advice are general")),
    MAKE(L("Pomen za to znamko iz javnih virov; vzroki in nasvet so splošni", "Meaning for this make from public sources; causes and advice are general")),
    RELATED(L("Nepreverjeno: pomen je s seznama sorodne znamke in je lahko pri vašem avtu drugačen", "Unconfirmed: the meaning is from the list of a related make and may differ on your car")),
    INTERNAL(L("Notranja številka, ne standardna koda – pomen ni javno objavljen", "Internal number, not a standard code – no published meaning")),
    UNCONFIRMED(L("Nepreverjeno: pomen za to znamko je iz javne zbirke, ki je ne potrjuje drug vir", "Unconfirmed: the meaning for this make is from a public collection that no other source confirms")),
    NONE(L("Pomen ni javno objavljen", "No published meaning")),
}

/**
 * Vgrajena knjižnica razlag standardnih (SAE J2012) kod napak – deluje brez interneta (odločitev lastnika
 * 6. 12. 2026). Za kode proizvajalcev in redke kode vrne splošno razlago iz zgradbe kode in priporoči iskanje na
 * spletu z gumbom »Poišči na spletu«.
 */
object DtcLibrary {

    private class E(val sev: DtcSeverity, val title: L, val causes: L, val fixes: L, val danger: L? = null)

    private val L_ = DtcSeverity.LOW
    private val M_ = DtcSeverity.MEDIUM
    private val H_ = DtcSeverity.HIGH

    private val lean = E(M_, L("", ""),
        L("puščanje zraka (sesalne cevi, tesnila, cev za podtlak), umazan merilnik zraka (MAF), zamašen filter goriva ali šibka črpalka, zamašene šobe, netesnost izpuha pred lambda sondo",
            "vacuum/air leak (intake hoses, gaskets, vacuum line), dirty MAF sensor, clogged fuel filter or weak pump, clogged injectors, exhaust leak before the O₂ sensor"),
        L("preglejte sesalne cevi in tesnila (sikanje v prostem teku), očistite MAF s posebnim čistilom, preverite tlak goriva; na servisu test dima za puščanje",
            "inspect intake hoses and gaskets (hissing at idle), clean the MAF with dedicated cleaner, check fuel pressure; a workshop smoke test finds leaks"))
    private val rich = E(M_, L("", ""),
        L("pušča ali kaplja šoba, previsok tlak goriva, zamašen zračni filter, okvarjen MAF ali lambda sonda, ventil za odzračevanje (EVAP) obstal odprt",
            "leaking injector, too high fuel pressure, clogged air filter, faulty MAF or O₂ sensor, EVAP purge valve stuck open"),
        L("zamenjajte zračni filter, preverite MAF in lambda sondo, preverite šobe in regulator tlaka goriva na servisu",
            "replace the air filter, check MAF and O₂ sensor, have injectors and the fuel pressure regulator checked"))
    private val timing = E(H_, L("", ""),
        L("raztegnjena krmilna veriga ali jermen, napenjalnik, ventil ali nastavljalnik odmične gredi, premalo olja, tipalo gredi", "stretched timing chain or belt, tensioner, camshaft adjuster or its valve, low oil, a shaft sensor"),
        L("preverite nivo olja in tipala; ob ropotu pri hladnem zagonu čim manj vozite in dajte preveriti verigo", "check the oil level and the sensors; if it rattles at a cold start, drive as little as possible and have the chain checked"))
    private val idle = E(L_, L("", ""),
        L("umazana dušilna loputa, puščanje zraka, slab vtič lopute", "dirty throttle body, an air leak, a bad throttle connector"),
        L("očistite dušilno loputo in preverite sesalne cevi; po čiščenju je lahko potrebna prilagoditev lopute", "clean the throttle body and check the intake hoses; a throttle adaptation may be needed afterwards"))
    private val oilSensor = E(M_, L("", ""),
        L("okvarjeno tipalo ali vtič, lahko pa tudi resnično napačen tlak olja", "a faulty sensor or connector, but possibly a really wrong oil pressure"),
        L("takoj preverite nivo olja; servis naj tlak potrdi z merilnikom", "check the oil level at once; have a workshop confirm the pressure with a gauge"))
    private val supply5v = E(M_, L("", ""),
        L("eno od tipal ali njegov kabel ima kratek stik in potegne navzdol napajanje ostalih", "one sensor or its wire is shorted and pulls down the supply of the others"),
        L("izklapljajte tipala enega za drugim, dokler se napajanje ne vrne; preverite tudi maso", "unplug the sensors one by one until the supply returns; check the ground too"))
    private val vgt = E(M_, L("", ""),
        L("zataknjene lopatice turbine (saje), okvarjen nastavljalnik ali njegov vtič", "turbine vanes stuck by soot, a faulty actuator or its connector"),
        L("preverite vtič in premik nastavljalnika; lopatice je pogosto mogoče očistiti", "check the actuator connector and movement; the vanes can often be cleaned"))
    private val catalyst = E(L_, L("", ""),
        L("iztrošen katalizator, okvarjena lambda sonda za katalizatorjem, netesnost izpuha, pretekle napake vžiga ali prebogata mešanica, ki so katalizator poškodovale",
            "worn catalytic converter, faulty downstream O₂ sensor, exhaust leak, past misfires or rich running that damaged the catalyst"),
        L("najprej izključite netesnost izpuha in okvaro lambda sonde (cenejše), odpravite morebitne napake vžiga; šele nato menjava katalizatorja",
            "first rule out exhaust leaks and the O₂ sensor (cheaper), fix any misfires; only then replace the catalyst"))
    private val evapLeak = E(L_, L("", ""),
        L("najpogosteje slabo zaprt ali obrabljen pokrovček rezervoarja; razpokane cevi sistema za hlape, ventil za odzračevanje ali odušnik",
            "most often a loose or worn fuel cap; cracked vapour hoses, purge or vent valve"),
        L("pokrovček zaprite do klika ali ga zamenjajte; napaka izgine po nekaj vožnjah, če je bil vzrok pokrovček. Sicer test dima na servisu.",
            "tighten the cap until it clicks or replace it; the code clears after a few drives if that was the cause. Otherwise a workshop smoke test."))
    private val misfire = E(H_, L("", ""),
        L("iztrošene vžigalne svečke, okvarjena vžigalna tuljava, zamašena ali puščajoča šoba, puščanje zraka, nizka kompresija (ventili, tesnilo glave)",
            "worn spark plugs, faulty ignition coil, clogged or leaking injector, air leak, low compression (valves, head gasket)"),
        L("če lučka UTRIPA, takoj zmanjšajte obremenitev – nezgorelo gorivo uničuje katalizator. Preverite svečke in tuljave (zamenjava tuljave med valji pokaže, ali napaka sledi tuljavi), nato šobe in kompresijo.",
            "if the light FLASHES, reduce load immediately – unburnt fuel destroys the catalyst. Check plugs and coils (swapping a coil between cylinders shows whether the fault follows it), then injectors and compression."))
    private val dpfSoot = E(M_, L("", ""),
        L("veliko kratkih voženj, zato se filter delcev ne očisti (regeneracija se prekinja); okvarjeno tipalo diferenčnega tlaka ali njegove cevke; težave z vbrizgom ali EGR, ki povečajo saje",
            "many short trips so the particulate filter never finishes regenerating; faulty differential pressure sensor or its hoses; injection or EGR faults that increase soot"),
        L("kjer je dovoljeno in varno, vozite 20–30 minut po avtocesti nad ~2.500 RPM, da se filter samodejno očisti. Če lučka ostane, je potrebna prisilna regeneracija na servisu. Filtra ne odstranjujte (nezakonito).",
            "where legal and safe, drive 20–30 minutes on a motorway above ~2,500 rpm so the filter can clean itself. If the light stays on, a workshop forced regeneration is needed. Never remove the filter (illegal)."))
    private val egrLow = E(M_, L("", ""),
        L("ventil EGR ali kanali zamašeni s sajami, ventil obstal, okvarjeno tipalo položaja ali podtlačna cev",
            "EGR valve or passages clogged with soot, stuck valve, faulty position sensor or vacuum line"),
        L("očiščenje ali zamenjava ventila EGR na servisu; pri dizlih pogosto skupaj s čiščenjem sesalnega kolektorja",
            "workshop cleaning or replacement of the EGR valve; on diesels often together with intake manifold cleaning"))
    private val glow = E(L_, L("", ""),
        L("pregorela grelna svečka, okvarjen rele ali krmilnik grelnih svečk, slab kontakt",
            "burnt-out glow plug, faulty glow plug relay or control unit, poor connection"),
        L("pozimi je zagon lahko težji in motor v začetku kadi bel dim. Izmerite upornost svečk in jih zamenjajte (praviloma vse hkrati).",
            "cold starts may be harder with white smoke at first. Measure plug resistance and replace them (usually all at once)."))

    private val entries: Map<String, E> = mapOf(
        "P0011" to E(M_, L("Odmična gred (banka 1) preveč zgodaj – sistem spremenljivih krmilnih časov", "Camshaft timing over-advanced (bank 1)"),
            L("prenizek nivo ali staro olje, okvarjen elektromagnetni ventil za krmilne čase (VVT), raztegnjena krmilna veriga",
                "low or old oil, faulty variable valve timing solenoid, stretched timing chain"),
            L("preverite nivo olja in ga zamenjajte, če je staro; nato preverite ventil VVT in krmilno verigo", "check and change the oil; then check the VVT solenoid and timing chain")),
        "P0016" to E(H_, L("Neusklajenost ročične in odmične gredi (banka 1)", "Crankshaft / camshaft position correlation (bank 1)"),
            L("raztegnjena ali preskočena krmilna veriga/jermen, okvarjeno tipalo ročične ali odmične gredi, ventil VVT",
                "stretched or jumped timing chain/belt, faulty crank or cam sensor, VVT solenoid"),
            L("ne vozite z velikimi vrtljaji – preskočen jermen lahko poškoduje motor. Na servisu preverite krmilne čase.", "avoid high revs – a jumped belt can damage the engine. Have the timing checked.")),
        "P0045" to E(M_, L("Tokokrog ventila za krmiljenje polnilnega tlaka", "Turbo boost control solenoid circuit"),
            L("okvarjen elektromagnetni ventil turbine, prekinjena žica ali slab vtič", "faulty boost control solenoid, broken wire or bad connector"),
            L("preverite vtič in žice ventila; meritev upornosti ventila na servisu", "check the connector and wiring; have the solenoid resistance measured")),
        "P0008" to E(H_, L("Položaj gredi motorja (banka 1) – neusklajeno", "Engine position system performance (bank 1)"), timing.causes, timing.fixes),
        "P0017" to E(H_, L("Neusklajenost ročične in izpušne odmične gredi (banka 1)", "Crankshaft / exhaust camshaft correlation (bank 1)"), timing.causes, timing.fixes),
        "P0018" to E(H_, L("Neusklajenost ročične in odmične gredi (banka 2)", "Crankshaft / camshaft position correlation (bank 2)"), timing.causes, timing.fixes),
        "P0019" to E(H_, L("Neusklajenost ročične in izpušne odmične gredi (banka 2)", "Crankshaft / exhaust camshaft correlation (bank 2)"), timing.causes, timing.fixes),
        "P0093" to E(H_, L("Zaznano večje puščanje v sistemu goriva", "Fuel system leak detected – large leak"),
            L("netesen vod ali spoj goriva, šoba, ki pušča ali preveč goriva vrača v povratni vod, odprt omejevalnik tlaka, šibka visokotlačna črpalka", "leaking fuel line or joint, an injector that leaks or returns too much fuel, an open pressure limiter, a weak high-pressure pump"),
            L("če vonjate gorivo, motorja ne zaganjajte. Servis preveri tesnost, naredi test povratnega goriva (leak-off) in izmeri tlak v vodu.", "if you smell fuel, do not start the engine. A workshop checks for leaks, does a leak-off test and measures the rail pressure.")),
        "P0200" to E(H_, L("Tokokrog šob za gorivo", "Injector circuit"),
            L("prekinjen kabel ali slab vtič šob, okvarjen krmilnik šob, šoba s kratkim stikom", "broken wiring or bad injector connector, faulty injector driver, a shorted injector"),
            L("preverite vtiče in kable šob, nato upornost šob in krmilnik šob", "check injector connectors and wiring, then injector resistance and the injector driver")),
        "P0217" to E(H_, L("Motor se pregreva", "Engine overheating"),
            L("premalo hladilne tekočine, ventilator, termostat, vodna črpalka", "low coolant, cooling fan, thermostat, water pump"),
            L("na varnem ustavite in počakajte, da se motor ohladi; nivo preverite šele, ko je hladen", "stop safely and let the engine cool down; check the level only when it is cold")),
        "P0313" to E(M_, L("Izpadi vžiga ob skoraj prazni posodi", "Misfire detected with low fuel"),
            L("v rezervoarju je bilo malo goriva, črpalka je zajela zrak", "the tank was almost empty and the pump drew air"),
            L("dotočite gorivo; če se koda vrne pri polni posodi, preverite vžig in tlak goriva", "refuel; if the code returns with fuel in the tank, check ignition and fuel pressure")),
        "P0506" to E(L_, L("Prosti tek je prenizek", "Idle speed lower than expected"), idle.causes, idle.fixes),
        "P0507" to E(L_, L("Prosti tek je previsok", "Idle speed higher than expected"), idle.causes, idle.fixes),
        "P0521" to E(M_, L("Tipalo tlaka olja – vrednost izven pričakovanega", "Engine oil pressure sensor range / performance"), oilSensor.causes, oilSensor.fixes),
        "P0522" to E(M_, L("Tipalo tlaka olja – prenizek signal", "Engine oil pressure sensor low voltage"), oilSensor.causes, oilSensor.fixes),
        "P0523" to E(M_, L("Tipalo tlaka olja – previsok signal", "Engine oil pressure sensor high voltage"), oilSensor.causes, oilSensor.fixes),
        "P0524" to E(H_, L("Prenizek tlak motornega olja", "Engine oil pressure too low"),
            L("premalo olja, iztrošena oljna črpalka, zamašeno sito, obrabljeni ležaji", "low oil level, worn oil pump, clogged strainer, worn bearings"),
            L("USTAVITE motor in preverite nivo olja; pred nadaljnjo vožnjo naj servis izmeri tlak", "STOP the engine and check the oil level; have a workshop measure the pressure before driving on")),
        "P0641" to E(M_, L("Napajanje tipal 5 V (tokokrog A)", "Sensor reference voltage A circuit"), supply5v.causes, supply5v.fixes),
        "P0651" to E(M_, L("Napajanje tipal 5 V (tokokrog B)", "Sensor reference voltage B circuit"), supply5v.causes, supply5v.fixes),
        "P0697" to E(M_, L("Napajanje tipal 5 V (tokokrog C)", "Sensor reference voltage C circuit"), supply5v.causes, supply5v.fixes),
        "P2111" to E(M_, L("Dušilna loputa obstala odprta", "Throttle actuator control – stuck open"), idle.causes, idle.fixes),
        "P2112" to E(M_, L("Dušilna loputa obstala zaprta", "Throttle actuator control – stuck closed"), idle.causes, idle.fixes),
        "P2562" to E(M_, L("Tipalo položaja krmiljenja turbine – tokokrog", "Turbo boost control position sensor circuit"), vgt.causes, vgt.fixes),
        "P2563" to E(M_, L("Položaj krmiljenja turbine izven pričakovanega", "Turbo boost control position range / performance"), vgt.causes, vgt.fixes),
        "P0A80" to E(H_, L("Visokonapetostna baterija – potrebna menjava ali popravilo", "Hybrid battery pack – replace"),
            L("iztrošeni bloki baterije, zaprašen ventilator baterije, oksidirani spoji", "worn battery blocks, a dusty battery fan, corroded connections"),
            L("očistite dovod zraka baterije in preverite, kateri blok odstopa (zaslon Hibridni sistem); baterije ne odpirajte sami", "clean the battery air intake and see which block deviates (Hybrid system screen); never open the battery yourself")),
        "P0A93" to E(H_, L("Hlajenje pretvornika hibridnega sistema", "Inverter cooling system performance"),
            L("okvarjena električna črpalka ali premalo hladilne tekočine pretvornika", "faulty electric coolant pump or low inverter coolant"),
            L("ne vozite naprej; preverite nivo in črpalko, preden se pretvornik poškoduje", "do not drive on; check the level and the pump before the inverter is damaged")),
        "U0401" to E(M_, L("Neveljavni podatki krmilnika motorja", "Invalid data received from the engine control unit"),
            L("krmilnik motorja ima svojo napako, zato drugi sistemi (npr. ESP) njegovih podatkov ne uporabijo", "the engine control unit has its own fault, so other systems (e.g. ESP) do not use its data"),
            L("najprej odpravite napako motorja, nato izbrišite napake", "repair the engine fault first, then clear the codes")),
        "P0087" to E(H_, L("Prenizek tlak goriva v razdelilnem vodu", "Fuel rail / system pressure too low"),
            L("zamašen filter goriva, šibka nizkotlačna ali visokotlačna črpalka, okvarjen regulator, puščanje, prazen rezervoar", "clogged fuel filter, weak low- or high-pressure pump, faulty regulator, leak, empty tank"),
            L("pri dizlih najprej zamenjajte filter goriva; nato meritev tlaka na servisu. Motor lahko preide v zasilni način.", "on diesels replace the fuel filter first; then a pressure test. The engine may enter limp mode.")),
        "P0088" to E(M_, L("Previsok tlak goriva v razdelilnem vodu", "Fuel rail / system pressure too high"),
            L("okvarjen regulator ali ventil za krmiljenje tlaka, tipalo tlaka goriva", "faulty pressure regulator or control valve, fuel pressure sensor"),
            L("preverite tipalo in regulator tlaka na servisu", "have the sensor and pressure regulator checked")),
        "P0101" to E(M_, L("Merilnik pretoka zraka (MAF) – vrednost izven pričakovanega", "Mass air flow (MAF) range / performance"),
            L("umazan merilnik MAF, puščanje zraka za merilnikom, zamašen zračni filter, okvarjen MAF", "dirty MAF, air leak after the MAF, clogged air filter, faulty MAF"),
            L("zamenjajte zračni filter, MAF očistite s posebnim čistilom (ne dotikajte se žičke), preverite cevi", "replace the air filter, clean the MAF with dedicated cleaner (don't touch the wire), check hoses")),
        "P0102" to E(M_, L("Merilnik pretoka zraka (MAF) – prenizek signal", "MAF circuit low input"),
            L("odklopljen vtič, prekinjena žica, okvarjen MAF", "unplugged connector, broken wire, faulty MAF"),
            L("preverite vtič in žice, nato MAF", "check connector and wiring, then the MAF")),
        "P0113" to E(L_, L("Tipalo temperature sesalnega zraka – previsok signal", "Intake air temperature sensor high input"),
            L("odklopljeno tipalo, prekinjena žica, okvarjeno tipalo", "disconnected sensor, broken wire, faulty sensor"),
            L("preverite vtič tipala (pogosto v ohišju zračnega filtra ali v MAF)", "check the sensor connector (often in the air box or MAF)")),
        "P0117" to E(M_, L("Tipalo temperature hladilne tekočine – prenizek signal", "Coolant temperature sensor low input"),
            L("kratek stik v žici ali okvarjeno tipalo", "short circuit in wiring or faulty sensor"),
            L("preverite vtič in tipalo; ventilator hladilnika lahko deluje ves čas", "check connector and sensor; the radiator fan may run constantly")),
        "P0118" to E(M_, L("Tipalo temperature hladilne tekočine – previsok signal", "Coolant temperature sensor high input"),
            L("odklopljeno tipalo, prekinjena žica, okvarjeno tipalo", "disconnected sensor, broken wire, faulty sensor"),
            L("preverite vtič in tipalo; dokler napaka obstaja, spremljajte temperaturo motorja", "check connector and sensor; watch engine temperature meanwhile")),
        "P0121" to E(M_, L("Tipalo položaja dušilne lopute/pedala – vrednost izven pričakovanega", "Throttle/pedal position sensor range / performance"),
            L("obrabljeno tipalo, umazana dušilna loputa, slab kontakt", "worn sensor, dirty throttle body, poor contact"),
            L("očistite dušilno loputo, preverite vtič; po potrebi zamenjava in učenje lopute na servisu", "clean the throttle body, check the connector; replacement and relearn at a workshop if needed")),
        "P0128" to E(L_, L("Motor se ne ogreje dovolj (termostat)", "Coolant below thermostat regulating temperature"),
            L("termostat obstal odprt, okvarjeno tipalo temperature, zelo nizka zunanja temperatura", "thermostat stuck open, faulty temperature sensor, very cold weather"),
            L("zamenjajte termostat; ogrevanje kabine je slabše, poraba višja", "replace the thermostat; cabin heating is weaker and consumption higher")),
        "P0130" to E(L_, L("Lambda sonda (banka 1, tipalo 1) – tokokrog", "O₂ sensor circuit (bank 1, sensor 1)"),
            L("okvarjena lambda sonda, poškodovane žice, netesnost izpuha", "faulty O₂ sensor, damaged wiring, exhaust leak"),
            L("preverite žice in vtič, nato zamenjajte sondo", "check wiring and connector, then replace the sensor")),
        "P0133" to E(L_, L("Lambda sonda (banka 1, tipalo 1) – počasen odziv", "O₂ sensor slow response (bank 1, sensor 1)"),
            L("postarana ali umazana lambda sonda, netesnost izpuha", "aged or contaminated O₂ sensor, exhaust leak"),
            L("zamenjava lambda sonde pred katalizatorjem", "replace the upstream O₂ sensor")),
        "P0135" to E(L_, L("Grelec lambda sonde (banka 1, tipalo 1)", "O₂ sensor heater circuit (bank 1, sensor 1)"),
            L("pregorel grelec v sondi, varovalka, poškodovane žice", "burnt-out heater in the sensor, fuse, damaged wiring"),
            L("preverite varovalko in vtič, nato zamenjajte sondo", "check the fuse and connector, then replace the sensor")),
        "P0141" to E(L_, L("Grelec lambda sonde (banka 1, tipalo 2)", "O₂ sensor heater circuit (bank 1, sensor 2)"),
            L("pregorel grelec v sondi za katalizatorjem, varovalka, žice", "burnt-out heater in the downstream sensor, fuse, wiring"),
            L("preverite varovalko in vtič, nato zamenjajte sondo za katalizatorjem", "check the fuse and connector, then replace the downstream sensor")),
        "P0171" to lean.copy(L("Prerevna mešanica (banka 1)", "System too lean (bank 1)")),
        "P0174" to lean.copy(L("Prerevna mešanica (banka 2)", "System too lean (bank 2)")),
        "P0172" to rich.copy(L("Prebogata mešanica (banka 1)", "System too rich (bank 1)")),
        "P0175" to rich.copy(L("Prebogata mešanica (banka 2)", "System too rich (bank 2)")),
        "P0193" to E(M_, L("Tipalo tlaka goriva – previsok signal", "Fuel rail pressure sensor high input"),
            L("okvarjeno tipalo tlaka goriva, žice ali vtič", "faulty fuel rail pressure sensor, wiring or connector"),
            L("preverite vtič, nato tipalo na servisu", "check the connector, then the sensor")),
        "P0234" to E(H_, L("Previsok polnilni tlak turbine (overboost)", "Turbocharger overboost"),
            L("lopatice turbine (VGT) ali obvodni ventil (wastegate) obstali, okvarjen ventil za krmiljenje tlaka, zamašena podtlačna cevka, okvarjeno tipalo tlaka",
                "stuck turbo vanes (VGT) or wastegate, faulty boost control solenoid, blocked vacuum line, faulty boost sensor"),
            L("ne vozite s polnim plinom (nevarnost za motor in turbino). Preverite podtlačne cevi in aktuator turbine na servisu.", "avoid full throttle (risk to engine and turbo). Have vacuum lines and the turbo actuator checked.")),
        "P0299" to E(M_, L("Prenizek polnilni tlak turbine (underboost)", "Turbocharger underboost"),
            L("puščanje cevi polnilnega zraka ali hladilnika (intercooler), lopatice turbine/obvodni ventil obstali, obrabljena turbina, okvarjeno tipalo tlaka, zamašen filter delcev",
                "leaking charge air hose or intercooler, stuck vanes/wastegate, worn turbo, faulty boost sensor, clogged particulate filter"),
            L("preverite objemke in cevi polnilnega zraka (olje na ceveh kaže puščanje), nato aktuator turbine. V živo spremljajte »Zahtevani« in »Dejanski polnilni tlak«.",
                "check charge air hoses and clamps (oily hoses show leaks), then the turbo actuator. Compare »Commanded« and »Actual boost pressure« live.")),
        "P0300" to misfire.copy(L("Naključno izpuščanje vžigov (več valjev)", "Random / multiple cylinder misfire")),
        "P0325" to E(M_, L("Tipalo detonacij (banka 1)", "Knock sensor circuit (bank 1)"),
            L("okvarjeno tipalo, slab vtič, premalo privito tipalo", "faulty sensor, bad connector, loose sensor"),
            L("preverite vtič in tipalo; motor ima lahko zmanjšano moč", "check connector and sensor; the engine may have reduced power")),
        "P0335" to E(H_, L("Tipalo položaja ročične gredi", "Crankshaft position sensor circuit"),
            L("okvarjeno tipalo, poškodovane žice, poškodovan zobati obroč", "faulty sensor, damaged wiring, damaged reluctor ring"),
            L("motor lahko med vožnjo ugasne ali ne vžge – čim prej na servis", "the engine may stall or not start – visit a workshop soon")),
        "P0340" to E(M_, L("Tipalo položaja odmične gredi", "Camshaft position sensor circuit"),
            L("okvarjeno tipalo, žice, težave s krmilnimi časi", "faulty sensor, wiring, timing problems"),
            L("preverite vtič in tipalo; zagon je lahko daljši", "check connector and sensor; starting may take longer")),
        "P0380" to glow.copy(L("Grelne svečke – tokokrog (dizel)", "Glow plug / heater circuit (diesel)")),
        "P0401" to egrLow.copy(L("Premajhen pretok EGR", "EGR flow insufficient")),
        "P0400" to egrLow.copy(L("Pretok EGR – napaka", "EGR flow malfunction")),
        "P0402" to E(M_, L("Prevelik pretok EGR", "EGR flow excessive"),
            L("ventil EGR obstal odprt (saje), okvarjeno tipalo položaja", "EGR valve stuck open (soot), faulty position sensor"),
            L("čiščenje ali zamenjava ventila EGR; motor lahko neenakomerno teče v prostem teku", "clean or replace the EGR valve; idle may be rough")),
        "P0403" to E(M_, L("Ventil EGR – tokokrog", "EGR control circuit"),
            L("okvarjen ventil EGR, žice ali vtič", "faulty EGR valve, wiring or connector"),
            L("preverite vtič in ventil EGR", "check the connector and EGR valve")),
        "P0420" to catalyst.copy(L("Učinkovitost katalizatorja pod mejo (banka 1)", "Catalyst efficiency below threshold (bank 1)")),
        "P0430" to catalyst.copy(L("Učinkovitost katalizatorja pod mejo (banka 2)", "Catalyst efficiency below threshold (bank 2)")),
        "P0440" to evapLeak.copy(L("Sistem za hlape goriva (EVAP) – napaka", "Evaporative emission system malfunction")),
        "P0442" to evapLeak.copy(L("Sistem za hlape goriva – majhno puščanje", "EVAP system small leak")),
        "P0455" to evapLeak.copy(L("Sistem za hlape goriva – veliko puščanje", "EVAP system large leak")),
        "P0456" to evapLeak.copy(L("Sistem za hlape goriva – zelo majhno puščanje", "EVAP system very small leak")),
        "P0441" to E(L_, L("Sistem za hlape goriva – nepravilen pretok odzračevanja", "EVAP incorrect purge flow"),
            L("ventil za odzračevanje obstal, razpokane cevi", "stuck purge valve, cracked hoses"),
            L("preverite ventil za odzračevanje in cevi", "check the purge valve and hoses")),
        "P0443" to E(L_, L("Ventil za odzračevanje (EVAP) – tokokrog", "EVAP purge valve circuit"),
            L("okvarjen ventil, žice ali vtič", "faulty valve, wiring or connector"),
            L("preverite vtič in ventil", "check the connector and valve")),
        "P0480" to E(M_, L("Ventilator hladilnika – tokokrog", "Cooling fan relay circuit"),
            L("okvarjen rele ali ventilator, varovalka, žice", "faulty relay or fan, fuse, wiring"),
            L("spremljajte temperaturo motorja (nevarnost pregretja v gneči); preverite varovalko in rele", "watch engine temperature (overheating risk in traffic); check fuse and relay")),
        "P0500" to E(M_, L("Tipalo hitrosti vozila", "Vehicle speed sensor"),
            L("okvarjeno tipalo, žice; vpliva lahko na merilnik hitrosti in menjalnik", "faulty sensor, wiring; may affect speedometer and gearbox"),
            L("preverite tipalo in vtič; meritve pospeškov so do popravila nezanesljive", "check sensor and connector; performance measurements are unreliable until fixed")),
        "P0505" to E(L_, L("Krmiljenje prostega teka", "Idle air control system"),
            L("umazana dušilna loputa ali ventil prostega teka, puščanje zraka", "dirty throttle body or idle valve, air leak"),
            L("očistite dušilno loputo; po potrebi učenje prostega teka na servisu", "clean the throttle body; idle relearn at a workshop if needed")),
        "P0562" to E(M_, L("Prenizka napetost sistema", "System voltage low"),
            L("šibek akumulator, alternator ne polni, slabi priključki ali masa", "weak battery, alternator not charging, poor terminals or ground"),
            L("preverite napetost (z delujočim motorjem 13,5–14,7 V), očistite priključke, preizkusite akumulator in alternator", "check voltage (13.5–14.7 V with engine running), clean terminals, test battery and alternator")),
        "P0563" to E(M_, L("Previsoka napetost sistema", "System voltage high"),
            L("okvarjen regulator napetosti alternatorja", "faulty alternator voltage regulator"),
            L("preverite polnjenje na servisu – previsoka napetost škodi elektroniki", "have charging checked – overvoltage harms electronics")),
        "P0601" to E(H_, L("Notranja napaka krmilnika motorja (pomnilnik)", "Control module internal memory error"),
            L("napaka v krmilniku, nizka napetost med programiranjem", "control unit fault, low voltage during programming"),
            L("obiščite servis; preden menjate krmilnik, preverite napajanje in maso", "visit a workshop; check power and ground before replacing the unit")),
        "P0606" to E(H_, L("Napaka procesorja krmilnika motorja", "Control module processor fault"),
            L("okvara krmilnika, napajanje, masa", "control unit failure, power supply, ground"),
            L("obiščite servis", "visit a workshop")),
        "P0670" to glow.copy(L("Krmilnik grelnih svečk – tokokrog", "Glow plug control module circuit")),
        "P0700" to E(M_, L("Napaka v sistemu menjalnika", "Transmission control system malfunction"),
            L("krmilnik menjalnika je zaznal napako – podrobnost je zapisana v krmilniku menjalnika", "the transmission controller detected a fault – details are stored in the gearbox ECU"),
            L("na servisu preberite kode krmilnika menjalnika; preverite nivo olja v menjalniku", "have the gearbox ECU codes read; check transmission fluid level")),
        "P0715" to E(M_, L("Tipalo vhodne hitrosti menjalnika", "Transmission input speed sensor"),
            L("okvarjeno tipalo, žice", "faulty sensor, wiring"),
            L("menjalnik lahko preklaplja grobo ali ostane v zasilni prestavi – servis", "shifting may be harsh or stuck in limp gear – workshop")),
        "P0730" to E(M_, L("Nepravilno prestavno razmerje", "Incorrect gear ratio"),
            L("nizek nivo ali staro olje v menjalniku, drsenje sklopk, ventili", "low or old transmission fluid, slipping clutches, valves"),
            L("preverite olje v menjalniku; servis menjalnika", "check transmission fluid; gearbox service")),
        "P2002" to dpfSoot.copy(L("Učinkovitost filtra delcev (DPF) pod mejo", "Particulate filter efficiency below threshold")),
        "P2463" to dpfSoot.copy(L("Filter delcev (DPF) – preveč nabranih saj", "Particulate filter soot accumulation")),
        "P242F" to E(M_, L("Filter delcev (DPF) – zamašen s pepelom", "Particulate filter restriction – ash accumulation"),
            L("pepel iz olja se v filtru nabira skozi leta in ga regeneracija ne odstrani; neustrezno motorno olje", "oil ash builds up over years and regeneration cannot remove it; unsuitable engine oil"),
            L("čiščenje ali zamenjava filtra na servisu; uporabljajte olje z nizko vsebnostjo pepela (oznaka »low SAPS«)", "workshop cleaning or replacement of the filter; use low-ash (»low SAPS«) oil")),
        "P2015" to E(M_, L("Lopute v sesalnem kolektorju – položaj", "Intake manifold runner position sensor / switch"),
            L("obrabljene ali zlomljene lopute (vrtinčne lopute), aktuator, tipalo", "worn or broken runner (swirl) flaps, actuator, sensor"),
            L("servis – zlomljena loputa lahko pade v motor", "workshop – a broken flap can fall into the engine")),
        "P2263" to E(M_, L("Delovanje sistema polnjenja turbine", "Turbo / supercharger boost system performance"),
            L("puščanje polnilnega zraka, aktuator turbine, tipalo tlaka, obrabljena turbina", "charge air leak, turbo actuator, boost sensor, worn turbo"),
            L("enako kot pri P0299: preverite cevi, nato turbino", "as for P0299: check hoses, then the turbo")),
        "P20EE" to E(M_, L("Učinkovitost katalizatorja SCR (NOx) pod mejo", "SCR NOx catalyst efficiency below threshold"),
            L("slaba ali stara raztopina AdBlue, okvarjeno tipalo NOx, šoba za AdBlue, katalizator SCR", "poor or old AdBlue, faulty NOx sensor, AdBlue injector, SCR catalyst"),
            L("dolijte svež AdBlue iz zaprte embalaže; preverite tipalo NOx in šobo na servisu. Ob nadaljevanju vozilo lahko omeji zagone.", "top up fresh AdBlue from a sealed container; have the NOx sensor and dosing injector checked. The car may limit restarts if ignored.")),
        "P2BAD" to E(M_, L("Prekoračene emisije NOx", "NOx exceedance – root cause unknown"),
            L("sistem AdBlue (SCR), EGR ali tipala NOx ne delujejo pravilno", "AdBlue (SCR), EGR or NOx sensors not working correctly"),
            L("servis; spremljajte opozorila o AdBlue in omejitvi zagonov", "workshop; watch for AdBlue and restart-limit warnings")),
        "U0100" to E(H_, L("Izgubljena komunikacija s krmilnikom motorja", "Lost communication with engine control module"),
            L("napajanje ali masa krmilnika, poškodovano omrežje CAN, slab akumulator", "control module power or ground, damaged CAN network, weak battery"),
            L("preverite akumulator in varovalke; servis", "check battery and fuses; workshop")),
        "U0121" to E(M_, L("Izgubljena komunikacija s krmilnikom ABS", "Lost communication with ABS module"),
            L("napajanje krmilnika ABS, omrežje CAN, vtič", "ABS module power, CAN network, connector"),
            L("ABS in ESP morda ne delujeta – vozite previdno in obiščite servis", "ABS and ESP may not work – drive carefully and visit a workshop")),
    )

    private fun E.copy(title: L) = E(sev, title, causes, fixes)

    /** izpadi pri dizlu: ni svečk in tuljav – vzrok so šobe, kompresija, grelne svečke */
    private val dieselMisfire = E(H_, L("", ""),
        L("šoba tega valja izven tolerance ali pušča (najpogosteje), nizka kompresija, okvarjena grelna svečka (ob hladnem motorju), zrak v gorivu",
            "the injector of this cylinder is out of tolerance or leaking (most common), low compression, a faulty glow plug (when cold), air in the fuel"),
        L("servis preveri korekcijske vrednosti šob in naredi test povratnega goriva (leak-off); slabo šobo zamenja in kodira v krmilnik. Ne vozite dolgo s to napako – nezgorelo gorivo redči olje.",
            "a workshop checks the injector correction values and does a leak-off (back-flow) test, then replaces the faulty injector and codes it into the ECU. Do not drive long with this fault – unburnt fuel dilutes the oil."))

    private fun booster(title: L, causes: L) = E(H_, title, causes,
        L("naj servis z diagnostično opremo izmeri tlak in delovanje črpalke; pogosto se menja sklop ojačevalnika zavor. Vprašajte pooblaščeni servis, ali za vaš VIN obstaja servisna akcija ali podaljšana garancija. Napake ne le brišite.",
            "have a workshop with diagnostic equipment measure the pressure and the pump; often the brake booster assembly is replaced. Ask a dealer whether there is a service campaign or extended warranty for your VIN. Do not just clear the code."), DtcAdvice.BRAKES)

    /** kode, katerih pomen določi proizvajalec (C1xxx …): le za znamke, pri katerih je pomen javno znan */
    private val toyota: Map<String, E> = mapOf(
        "C1214" to E(H_, L("Napaka hidravličnega krmiljenja zavor (Toyota/Lexus)", "Hydraulic brake control system malfunction (Toyota/Lexus)"),
            L("puščanje zavorne tekočine, zelo obrabljene obloge ali diski, okvarjen sklop ojačevalnika zavor z glavnim valjem (pri hibridih je to zavorni aktuator)",
                "brake fluid leak, badly worn pads or discs, a faulty brake booster with master cylinder (on hybrids this is the brake actuator)"),
            L("takoj preverite raven zavorne tekočine in rdečo lučko zavor; servis pregleda puščanje, obloge in tlak v ojačevalniku. Pri hibridih Toyota/Lexus vprašajte pooblaščeni servis, ali za vaš VIN obstaja servisna akcija za ojačevalnik zavor. Napake ne le brišite.",
                "check the brake fluid level and the red brake lamp right away; a workshop checks for leaks, the pads and the booster pressure. On Toyota/Lexus hybrids ask a dealer whether there is a service campaign for the brake booster for your VIN. Do not just clear the code."), DtcAdvice.BRAKES),
        "C1252" to booster(L("Črpalka ojačevalnika zavor dela nenavadno dolgo (Toyota/Lexus)", "Brake booster pump runs abnormally long (Toyota/Lexus)"),
            L("ojačevalnik ne zadrži tlaka (notranje puščanje), obrabljena črpalka ali prenizka napetost akumulatorja", "the booster does not hold pressure (internal leak), a worn pump or low battery voltage")),
        "C1253" to booster(L("Rele ali motor črpalke ojačevalnika zavor (Toyota/Lexus)", "Brake booster pump motor or its relay (Toyota/Lexus)"),
            L("prekinitev ali kratek stik v tokokrogu motorja črpalke, okvarjen rele ali okvarjen sklop ojačevalnika zavor s krmilnikom", "open or short in the pump motor circuit, a faulty relay or a faulty brake booster assembly with its control unit")),
        "C1256" to booster(L("Prenizek tlak v tlačni posodi zavor (Toyota/Lexus)", "Brake accumulator pressure low (Toyota/Lexus)"),
            L("puščanje v ojačevalniku zavor, okvarjena črpalka ali tlačna posoda, puščanje zavorne tekočine", "a leak in the brake booster, a faulty pump or accumulator, a brake fluid leak")),
        "C1391" to booster(L("Tlačna posoda zavor izgublja tlak (Toyota/Lexus)", "Brake accumulator leak (Toyota/Lexus)"),
            L("notranje puščanje v sklopu ojačevalnika zavor", "internal leak in the brake booster assembly")),
        "C1202" to E(H_, L("Nizka raven zavorne tekočine (Toyota/Lexus)", "Brake fluid level low (Toyota/Lexus)"),
            L("obrabljene zavorne obloge, puščanje ali okvarjeno stikalo ravni", "worn brake pads, a leak or a faulty level switch"),
            L("preverite raven zavorne tekočine; če pada, avta ne vozite, dokler servis ne najde puščanja", "check the brake fluid level; if it keeps dropping, do not drive until a workshop finds the leak"), DtcAdvice.BRAKES),
        "P1238" to E(H_, L("Okvara šobe (Toyota/Lexus dizel)", "Injector malfunction (Toyota/Lexus diesel)"),
            L("obrati med valji preveč nihajo: šoba izven tolerance ali slaba kompresija valja; skupaj s P0093 šoba pušča, skupaj s P0200 je kriv električni del",
                "the engine speed differs too much between cylinders: an injector out of tolerance or poor compression; with P0093 the injector leaks, with P0200 the electrical part is at fault"),
            L("servis primerja popravke šob, naredi test povratnega goriva (leak-off) in izmeri kompresijo; zamenja se le šoba, ki odstopa",
                "a workshop compares the injector corrections, does a leak-off test and measures compression; only the injector that deviates is replaced")),
        "C1259" to E(M_, L("Napaka hibridnega sistema – javi krmilnik zavor (Toyota/Lexus)", "Hybrid system fault reported by the brake unit (Toyota/Lexus)"),
            L("okvara je v hibridnem sistemu ali bateriji, ne v zavorah", "the fault is in the hybrid system or battery, not in the brakes"),
            L("preberite in odpravite napako hibridnega sistema, nato izbrišite napake", "read and repair the hybrid system fault, then clear the codes")),
        "C1310" to E(M_, L("Napaka hibridnega sistema – javi krmilnik zavor (Toyota/Lexus)", "Hybrid system fault reported by the brake unit (Toyota/Lexus)"),
            L("okvara je v hibridnem sistemu ali bateriji, ne v zavorah", "the fault is in the hybrid system or battery, not in the brakes"),
            L("preberite in odpravite napako hibridnega sistema, nato izbrišite napake", "read and repair the hybrid system fault, then clear the codes")),
        "C1201" to E(M_, L("Napaka sistema motorja (Toyota/Lexus)", "Engine control system malfunction (Toyota/Lexus)"),
            L("krmilnik motorja ima shranjeno napako; zato se izklopita VSC in TRC in prižgejo lučke VSC (pri nekaterih modelih tudi ABS). Zavore niso okvarjene.",
                "the engine control unit has a stored fault, so VSC and TRC switch off and the VSC lights (on some models also ABS) come on. The brakes are not faulty."),
            L("najprej preberite in odpravite napako motorja; nato izbrišite napake – C1201 izgine skupaj z njo",
                "read and repair the engine fault first, then clear the codes – C1201 goes away with it")),
        "C1203" to E(M_, L("Napaka komunikacije s krmilnikom motorja (Toyota/Lexus)", "Engine control unit communication fault (Toyota/Lexus)"),
            L("krmilnik zavor ne dobi pravilnih podatkov od krmilnika motorja: napačna nastavitev po menjavi krmilnika, slab vtič ali napaka motorja",
                "the brake control unit does not get correct data from the engine control unit: wrong setup after a module change, a bad connector or an engine fault"),
            L("preberite napake motorja; če jih ni, servis preveri povezavo in nastavitev krmilnikov", "read the engine codes; if there are none, a workshop checks the wiring and module setup")),
        "B1421" to E(L_, L("Tipalo sončnega sevanja (Toyota/Lexus)", "Solar sensor circuit (Toyota/Lexus)"),
            L("tipalo na armaturni plošči pod vetrobranskim steklom: pokrito, umazano ali prekinjen vodnik; pogosto se zapiše v temi ali garaži",
                "the sensor on the dashboard under the windscreen: covered, dirty or a broken wire; often stored in the dark or in a garage"),
            L("običajno ni okvara – napako izbrišite in preverite na dnevni svetlobi; klima lahko nekoliko slabše uravnava temperaturo",
                "usually not a fault – clear it and check in daylight; the climate control may regulate slightly worse")),
        "C1241" to E(L_, L("Prenizka napetost napajanja (Toyota/Lexus)", "Low battery positive voltage (Toyota/Lexus)"),
            L("krmilnik ABS/VSC je zaznal prenizko napetost: slab akumulator, alternator ne polni, zagon s kabli ali menjava akumulatorja",
                "the ABS/VSC unit saw too low a voltage: weak battery, alternator not charging, a jump start or a battery change"),
            L("preverite polnjenje (13,5–14,7 V pri delujočem motorju); če je v redu, napako izbrišite", "check charging (13.5–14.7 V with the engine running); if it is fine, clear the code")),
    )

    /**
     * Razlaga katere koli kode: podroben vnos, vzorec (npr. P0301 = valj 1), pomen iz vgrajene zbirke s splošnim nasvetom ali –
     * če pomen ni javno znan – razlaga iz zgradbe kode. Pomena druge znamke nikoli ne pokaže kot svojega (FS-DTC-11).
     */
    fun explain(code: String, make: String? = null, diesel: Boolean = false): DtcInfo {
        if (CodeStyle.isInternal(code)) return MakerCodes.internal(code)
        val c = code.uppercase().substringBefore('-')
        val f = DtcAdvice.failureType(code.substringAfter('-', "").ifEmpty { null })
        return base(c, make, diesel).let { if (f == null) it else it.copy(failure = f) }
    }

    private fun base(c: String, make: String?, diesel: Boolean): DtcInfo {
        val group = Group.of(make)
        if (group?.first == "VAG") MakerCodes.vag[c]?.let { return it.copy(source = if (group.second) DtcSource.MAKE else DtcSource.RELATED) }
        entries[c]?.let { return DtcInfo(c, it.title, it.causes, it.fixes, it.sev, true, it.danger ?: DtcAdvice.dangerOf(c, it.title.en)) }
        if (group?.first == "TOYOTA") toyota[c]?.let { return DtcInfo(c, it.title, it.causes, it.fixes, it.sev, true, it.danger) }
        pattern(c, diesel)?.let { return it.copy(danger = DtcAdvice.dangerOf(c, it.title.en)) }
        if (group != null) meaning(group.first, c)?.let { return DtcAdvice.info(c, it, if (group.second) DtcSource.MAKE else DtcSource.RELATED) }
        meaning("GENERIC", c)?.let { return DtcAdvice.info(c, it, DtcSource.STANDARD) }
        if (group?.first == "VAG") meaning("VAG_MORE", c)?.let { return DtcAdvice.info(c, it, DtcSource.UNCONFIRMED) }
        // zbirka brez navedene znamke uporablja Fordov zapis: drugod pomen ne velja
        if (group?.first == "FORD") meaning("MIXED", c)?.let { return DtcAdvice.info(c, it, DtcSource.RELATED) }
        val u = DtcAdvice.unknown(c)
        if (make != null) return u
        // znamka ni znana: pokaži, kaj koda pomeni pri posameznih
        val by = DtcTables.groups.keys.filter { it != "GENERIC" && it != "MIXED" && it != "VAG_MORE" }.mapNotNull { g -> meaning(g, c)?.let { "${Group.label(g)}: $it" } }
        return if (by.isEmpty()) u else u.copy(causes = L("Pomen je odvisen od znamke – vpišite jo pod Meni → Vozila in povezava. " + by.joinToString("; "), "The meaning depends on the make – enter it under Menu → Vehicles and connection. " + by.joinToString("; ")))
    }

    /** Skupina znamk v zbirki; second = false, če je zbirka od sorodne znamke in pomen ni preverjen. */
    private object Group {
        private val own = mapOf(
            "FORD" to listOf("ford", "lincoln", "mercury"), "GM" to listOf("chevrolet", "gm", "gmc", "cadillac", "buick", "pontiac", "saturn", "oldsmobile", "hummer", "geo"),
            "VAG" to listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra"), "BMW" to listOf("bmw"), "MAZDA" to listOf("mazda"), "JAGUAR" to listOf("jaguar"),
            "CHRYSLER" to listOf("chrysler", "dodge", "jeep", "ram", "plymouth"), "HONDA" to listOf("honda", "acura"), "SUBARU" to listOf("subaru"), "HK" to listOf("kia"),
            "NISSAN" to listOf("nissan", "infiniti", "datsun"), "TOYOTA" to listOf("toyota", "lexus", "scion"), "MITSUBISHI" to listOf("mitsubishi"),
            "MERCEDES" to listOf("mercedes-benz", "mercedes"), "SUZUKI" to listOf("suzuki", "maruti"),
        )
        private val related = mapOf("GM" to listOf("opel", "vauxhall", "holden", "daewoo"), "JAGUAR" to listOf("land rover"), "HK" to listOf("hyundai", "genesis"), "BMW" to listOf("mini", "rolls-royce"),
            "TOYOTA" to listOf("daihatsu"), "MERCEDES" to listOf("smart"), "VAG" to listOf("porsche", "bentley", "lamborghini"))
        private val labels = mapOf("HK" to "Kia", "VAG" to "Volkswagen / Audi / Škoda / SEAT", "TOYOTA" to "Toyota / Lexus", "BMW" to "BMW")

        fun of(make: String?): Pair<String, Boolean>? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.ifEmpty { null } ?: return null
            own.entries.firstOrNull { m in it.value }?.let { return it.key to true }
            return related.entries.firstOrNull { m in it.value }?.let { it.key to false }
        }
        fun label(g: String) = labels[g] ?: g.lowercase().replaceFirstChar { it.uppercase() }
    }

    /** Poišče kodo v zbirki; kosi so urejeni, zato se pregleda le pravi. */
    internal fun meaning(group: String, code: String): String? {
        if (code.length != 5) return null
        val part = DtcTables.groups[group]?.lastOrNull { it.substring(0, 5) <= code } ?: return null
        val at = if (part.startsWith("$code ")) 0 else part.indexOf("\n$code ").let { if (it < 0) return null else it + 1 }
        return part.substring(at + 6, part.indexOf('\n', at).let { if (it < 0) part.length else it })
    }

    private fun pattern(c: String, diesel: Boolean = false): DtcInfo? {
        if (c.length != 5) return null
        val n = c.substring(3).toIntOrNull() ?: return null
        return when {
            c.startsWith("P03") && c[3] == '0' && n in 1..12 -> {
                val t = L("Izpuščanje vžigov v valju $n", "Cylinder $n misfire detected")
                val m = if (diesel) dieselMisfire else misfire
                DtcInfo(c, t, m.causes, m.fixes, m.sev, true)
            }
            c.startsWith("P02") && c[3] == '0' && n in 1..12 -> DtcInfo(c,
                L("Šoba za gorivo valja $n – tokokrog", "Injector circuit – cylinder $n"),
                L("okvarjena šoba, prekinjena žica ali slab vtič šobe", "faulty injector, broken wire or bad injector connector"),
                L("preverite vtič in žice šobe; motor lahko trese in izpušča vžige", "check the injector connector and wiring; the engine may shake and misfire"),
                DtcSeverity.HIGH, true)
            // P0261 … P0284: po tri kode na valj (prenizek tok, previsok tok, prispevek valja)
            c.startsWith("P0") && (c.substring(1).toIntOrNull() ?: 0) in 261..284 -> {
                val k = c.substring(1).toInt() - 261; val cyl = k / 3 + 1
                if (k % 3 == 2) DtcInfo(c, L("Prispevek valja $cyl odstopa", "Cylinder $cyl contribution / balance"),
                    L("valj $cyl dela slabše ali močneje od drugih: šoba izven tolerance, slaba kompresija" + (if (diesel) "" else ", vžig"), "cylinder $cyl works weaker or stronger than the others: injector out of tolerance, poor compression" + (if (diesel) "" else ", ignition")),
                    L("primerjava popravkov šob in test kompresije na servisu", "have a workshop compare injector corrections and measure compression"), DtcSeverity.HIGH, true)
                else DtcInfo(c, L("Šoba valja $cyl – ${if (k % 3 == 0) "prenizek" else "previsok"} signal", "Injector circuit cylinder $cyl – ${if (k % 3 == 0) "low" else "high"}"),
                    L("okvarjena šoba, prekinjena žica ali slab vtič šobe", "faulty injector, broken wire or bad injector connector"),
                    L("preverite vtič in žice šobe, nato upornost šobe", "check the injector connector and wiring, then the injector resistance"), DtcSeverity.HIGH, true)
            }
            c.startsWith("P067") && c[4] in '1'..'8' -> {
                val cyl = c[4] - '0'
                DtcInfo(c, L("Grelna svečka valja $cyl – tokokrog", "Glow plug circuit – cylinder $cyl"), glow.causes, glow.fixes, glow.sev, true)
            }
            else -> null
        }
    }

    /** Iskalni niz za brskalnik: koda + (proizvajalec) + ključne besede v jeziku aplikacije. */
    fun searchQuery(code: String, make: String?, slovenian: Boolean): String =
        listOfNotNull("OBD2", code, make).joinToString(" ") + if (slovenian) " pomen vzrok rešitev" else " meaning causes fix"
}
