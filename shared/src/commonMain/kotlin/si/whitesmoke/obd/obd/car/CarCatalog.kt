package si.whitesmoke.obd.obd.car

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvEcu

/**
 * Podatki, ki jih avto hrani v več krmilnikih (FS-KRM, zahteva lastnika 24. in 25. 12. 2026): števci kilometrov, tlak v
 * pnevmatikah, akumulator 12 V, olje, filter delcev, menjalnik, motor in hitrost koles – za vse znamke z javno znanim
 * zapisom. SAMO BRANJE (Mode 21 / 22) z zaprtega seznama [CarCatalogData]. Vse je označeno kot PREIZKUSNO.
 */
enum class CarGroup(val label: L) {
    MILEAGE(L("Kilometri", "Mileage")),
    TYRES(L("Pnevmatike", "Tyres")),
    AUX(L("Akumulator 12 V", "12 V battery")),
    OIL(L("Olje in servis", "Oil and service")),
    DPF(L("Filter delcev", "Particulate filter")),
    ENGINE(L("Motor", "Engine")),
    INTAKE(L("Zrak in turbo", "Air and turbo")),
    EXHAUST(L("Izpuh", "Exhaust")),
    GEARBOX(L("Menjalnik in sklopka", "Gearbox and clutch")),
    HYBRID(L("Hibridni / električni pogon", "Hybrid / electric drive")),
    CHASSIS(L("Volan, zavore, vožnja", "Steering, brakes, motion")),
    CLIMATE(L("Klima in temperature", "Climate and temperatures")),
    WHEELS(L("Hitrost koles", "Wheel speeds")),
}

/** [once] = vrednost se med vožnjo ne spreminja opazno, zato se na povezavo prebere enkrat; [fast] = vsak krog, dokler je zaslon odprt. */
enum class CarItem(
    val group: CarGroup, val label: L, val unit: String, val decimals: Int, val limits: ClosedFloatingPointRange<Double>,
    val fast: Boolean = false, val once: Boolean = false,
) {
    ODO(CarGroup.MILEAGE, L("Števec kilometrov", "Odometer"), "km", 0, 10.0..1_999_999.0, once = true),
    /** števec v enoti, ki jo pove prvi bajt (1 = km, 2 = milje) – Toyota */
    ODO_U(CarGroup.MILEAGE, L("Števec kilometrov", "Odometer"), "km", 0, 10.0..1_999_999.0, once = true),
    HOURS(CarGroup.MILEAGE, L("Ure delovanja motorja", "Engine hours"), "h", 0, 1.0..65_000.0, once = true),
    BAT_KM(CarGroup.MILEAGE, L("Prevoženo od odklopa akumulatorja", "Distance since battery was disconnected"), "km", 0, 0.0..65_534.0, once = true),

    TP_FL(CarGroup.TYRES, L("Spredaj levo", "Front left"), "bar", 1, 0.3..7.0),
    TP_FR(CarGroup.TYRES, L("Spredaj desno", "Front right"), "bar", 1, 0.3..7.0),
    TP_RL(CarGroup.TYRES, L("Zadaj levo", "Rear left"), "bar", 1, 0.3..7.0),
    TP_RR(CarGroup.TYRES, L("Zadaj desno", "Rear right"), "bar", 1, 0.3..7.0),
    TT_FL(CarGroup.TYRES, L("Temperatura spredaj levo", "Temperature front left"), "°C", 0, -39.0..120.0),
    TT_FR(CarGroup.TYRES, L("Temperatura spredaj desno", "Temperature front right"), "°C", 0, -39.0..120.0),
    TT_RL(CarGroup.TYRES, L("Temperatura zadaj levo", "Temperature rear left"), "°C", 0, -39.0..120.0),
    TT_RR(CarGroup.TYRES, L("Temperatura zadaj desno", "Temperature rear right"), "°C", 0, -39.0..120.0),

    AUX_SOC(CarGroup.AUX, L("Napolnjenost", "State of charge"), "%", 0, 1.0..100.0),
    AUX_V(CarGroup.AUX, L("Napetost", "Voltage"), "V", 1, 6.0..17.0),
    AUX_A(CarGroup.AUX, L("Tok", "Current"), "A", 1, -250.0..250.0),
    AUX_T(CarGroup.AUX, L("Temperatura", "Temperature"), "°C", 0, -39.0..90.0),
    AUX_AGE(CarGroup.AUX, L("Starost (šteje avto)", "Age (counted by the car)"), "", 0, 0.0..9_000.0, once = true),

    OIL_LIFE(CarGroup.OIL, L("Preostala življenjska doba olja", "Oil life remaining"), "%", 0, 0.0..100.0, once = true),
    OIL_KM(CarGroup.OIL, L("Prevoženo od menjave olja", "Distance since oil change"), "km", 0, 0.0..60_000.0, once = true),
    SERV_KM(CarGroup.OIL, L("Do servisa", "Until service"), "km", 0, 0.0..60_000.0, once = true),
    OIL_T(CarGroup.OIL, L("Temperatura olja", "Oil temperature"), "°C", 0, -39.0..190.0),
    OIL_P(CarGroup.OIL, L("Tlak olja", "Oil pressure"), "bar", 1, 0.0..12.0, fast = true),

    DPF_SOOT(CarGroup.DPF, L("Zasedenost s sajami", "Soot load"), "%", 0, 0.0..200.0),
    DPF_KM(CarGroup.DPF, L("Prevoženo od zadnjega čiščenja", "Distance since last regeneration"), "km", 0, 0.0..20_000.0),

    TQ_ENG(CarGroup.ENGINE, L("Navor motorja", "Engine torque"), "Nm", 0, -300.0..1_500.0, fast = true),
    INJ_MS(CarGroup.ENGINE, L("Čas vbrizga", "Injection time"), "ms", 2, 0.0..60.0, fast = true),
    FUEL_LO(CarGroup.ENGINE, L("Tlak goriva – nizkotlačni", "Fuel pressure – low side"), "bar", 1, 0.0..15.0, fast = true),
    FUEL_HI(CarGroup.ENGINE, L("Tlak goriva – visokotlačni", "Fuel pressure – high side"), "bar", 0, 0.0..3_000.0, fast = true),
    FUEL_HT(CarGroup.ENGINE, L("Visokotlačni – zahtevani", "High side – target"), "bar", 0, 0.0..3_000.0, fast = true),
    CAT_T1(CarGroup.ENGINE, L("Katalizator – pred", "Catalyst – front"), "°C", 0, -39.0..1_100.0),
    CAT_T2(CarGroup.ENGINE, L("Katalizator – za", "Catalyst – rear"), "°C", 0, -39.0..1_100.0),
    PUMP(CarGroup.ENGINE, L("Električna vodna črpalka", "Electric water pump"), "rpm", 0, 0.0..10_000.0),
    THERMO(CarGroup.ENGINE, L("Električni termostat", "Electric thermostat"), "%", 0, 0.0..100.0),
    FAN(CarGroup.ENGINE, L("Ventilator hladilnika", "Cooling fan"), "%", 0, 0.0..100.0),
    KNOCK_F(CarGroup.ENGINE, L("Popravek vžiga zaradi klenkanja", "Knock ignition correction"), "°", 1, -40.0..40.0, fast = true),
    KNOCK_L(CarGroup.ENGINE, L("Naučena vrednost klenkanja", "Knock learned value"), "°", 1, -40.0..40.0),
    VVT_I(CarGroup.ENGINE, L("Sesalna odmična gred", "Intake camshaft"), "°", 1, 0.0..120.0, fast = true),
    VVT_IT(CarGroup.ENGINE, L("Sesalna – zahtevano", "Intake – target"), "°", 1, 0.0..120.0, fast = true),
    VVT_E(CarGroup.ENGINE, L("Izpušna odmična gred", "Exhaust camshaft"), "°", 1, 0.0..120.0, fast = true),
    VVT_ET(CarGroup.ENGINE, L("Izpušna – zahtevano", "Exhaust – target"), "°", 1, 0.0..120.0, fast = true),
    TRIM_IDLE(CarGroup.ENGINE, L("Popravek mešanice – prosti tek", "Mixture correction – idle"), "%", 1, -49.9..50.0),
    TRIM_LOW(CarGroup.ENGINE, L("Popravek mešanice – nizka obremenitev", "Mixture correction – low load"), "%", 1, -49.9..50.0),
    TRIM_MID1(CarGroup.ENGINE, L("Popravek mešanice – srednja 1", "Mixture correction – medium 1"), "%", 1, -49.9..50.0),
    TRIM_MID2(CarGroup.ENGINE, L("Popravek mešanice – srednja 2", "Mixture correction – medium 2"), "%", 1, -49.9..50.0),
    TRIM_HIGH(CarGroup.ENGINE, L("Popravek mešanice – visoka obremenitev", "Mixture correction – high load"), "%", 1, -49.9..50.0),
    MIS_1(CarGroup.ENGINE, L("Izpadi vžiga – valj 1", "Misfires – cylinder 1"), "", 0, 0.0..65_000.0),
    MIS_2(CarGroup.ENGINE, L("Izpadi vžiga – valj 2", "Misfires – cylinder 2"), "", 0, 0.0..65_000.0),
    MIS_3(CarGroup.ENGINE, L("Izpadi vžiga – valj 3", "Misfires – cylinder 3"), "", 0, 0.0..65_000.0),
    MIS_4(CarGroup.ENGINE, L("Izpadi vžiga – valj 4", "Misfires – cylinder 4"), "", 0, 0.0..65_000.0),
    MIS_5(CarGroup.ENGINE, L("Izpadi vžiga – valj 5", "Misfires – cylinder 5"), "", 0, 0.0..65_000.0),
    MIS_6(CarGroup.ENGINE, L("Izpadi vžiga – valj 6", "Misfires – cylinder 6"), "", 0, 0.0..65_000.0),

    GEAR_T(CarGroup.GEARBOX, L("Temperatura olja menjalnika", "Gearbox oil temperature"), "°C", 0, -39.0..190.0),

    WS_FL(CarGroup.WHEELS, L("Spredaj levo", "Front left"), "km/h", 1, 0.0..320.0, fast = true),
    WS_FR(CarGroup.WHEELS, L("Spredaj desno", "Front right"), "km/h", 1, 0.0..320.0, fast = true),
    WS_RL(CarGroup.WHEELS, L("Zadaj levo", "Rear left"), "km/h", 1, 0.0..320.0, fast = true),
    WS_RR(CarGroup.WHEELS, L("Zadaj desno", "Rear right"), "km/h", 1, 0.0..320.0, fast = true),

    // --------------------------------------------- razširjeni nabor (zahteva lastnika 25. 12. 2026: »zberi čisto vse možne podatke«)
    FUEL_KM_DTC(CarGroup.MILEAGE, L("Prevoženo od brisanja napak", "Distance since codes were cleared"), "km", 0, 0.0..65534.0, once = true),
    MIL_KM(CarGroup.MILEAGE, L("Prevoženo s prižgano lučko motorja", "Distance with the engine light on"), "km", 0, 0.0..65534.0, once = true),
    WARMUPS(CarGroup.MILEAGE, L("Ogrevanj od brisanja napak", "Warm-ups since codes were cleared"), "", 0, 0.0..255.0, once = true),
    DRIVE_H(CarGroup.MILEAGE, L("Skupni čas vožnje", "Total driving time"), "h", 0, 1.0..65000.0, once = true),
    CLU1_KM(CarGroup.MILEAGE, L("Kilometri ob prilagoditvi sklopke 1", "Odometer at clutch 1 adaptation"), "km", 0, 1.0..1999999.0, once = true),
    CLU2_KM(CarGroup.MILEAGE, L("Kilometri ob prilagoditvi sklopke 2", "Odometer at clutch 2 adaptation"), "km", 0, 1.0..1999999.0, once = true),
    TRANS_KM(CarGroup.MILEAGE, L("Kilometri menjalnika", "Gearbox distance"), "km", 0, 10.0..1999999.0, once = true),
    RANGE(CarGroup.MILEAGE, L("Doseg", "Range remaining"), "km", 0, 0.0..2500.0),
    TPS_FL(CarGroup.TYRES, L("Predpisano spredaj levo", "Set point front left"), "bar", 1, 1.0..6.0, once = true),
    TPS_FR(CarGroup.TYRES, L("Predpisano spredaj desno", "Set point front right"), "bar", 1, 1.0..6.0, once = true),
    TPS_RL(CarGroup.TYRES, L("Predpisano zadaj levo", "Set point rear left"), "bar", 1, 1.0..6.0, once = true),
    TPS_RR(CarGroup.TYRES, L("Predpisano zadaj desno", "Set point rear right"), "bar", 1, 1.0..6.0, once = true),
    TP_SPARE(CarGroup.TYRES, L("Rezervno kolo", "Spare tyre"), "bar", 1, 0.3..7.0),
    AUX_AH(CarGroup.AUX, L("Zmogljivost", "Capacity"), "Ah", 0, 10.0..250.0, once = true),
    AUX_R(CarGroup.AUX, L("Notranja upornost", "Internal resistance"), "mΩ", 1, 0.5..100.0),
    AUX_V0(CarGroup.AUX, L("Napetost v mirovanju", "Voltage at rest"), "V", 2, 8.0..15.0),
    AUX_CAPAGE(CarGroup.AUX, L("Staranje – izguba zmogljivosti", "Ageing – capacity"), "%", 0, 0.0..100.0, once = true),
    AUX_POWAGE(CarGroup.AUX, L("Staranje – izguba moči", "Ageing – power"), "%", 0, 0.0..100.0, once = true),
    AUX_CHG(CarGroup.AUX, L("Skupaj napolnjeno", "Total charged"), "Ah", 0, 0.0..1000000.0, once = true),
    AUX_DIS(CarGroup.AUX, L("Skupaj izpraznjeno", "Total discharged"), "Ah", 0, 0.0..1000000.0, once = true),
    GEN_A(CarGroup.AUX, L("Tok alternatorja", "Alternator current"), "A", 0, -50.0..400.0),
    GEN_LOAD(CarGroup.AUX, L("Obremenitev alternatorja", "Alternator load"), "%", 0, 0.0..100.0),
    GEN_V(CarGroup.AUX, L("Napetost alternatorja", "Alternator voltage"), "V", 1, 6.0..17.0),
    GEN_VT(CarGroup.AUX, L("Zahtevana polnilna napetost", "Target charging voltage"), "V", 1, 10.0..17.0),
    GEN_W(CarGroup.AUX, L("Moč alternatorja", "Alternator power"), "W", 0, 0.0..6000.0),
    CMV(CarGroup.AUX, L("Napetost na krmilniku", "Control unit voltage"), "V", 1, 6.0..17.0),
    OIL_LEVEL(CarGroup.OIL, L("Višina olja", "Oil level"), "mm", 0, 1.0..200.0),
    OIL_LMIN(CarGroup.OIL, L("Višina olja – najmanj", "Oil level – minimum"), "mm", 0, 1.0..200.0, once = true),
    OIL_LMAX(CarGroup.OIL, L("Višina olja – največ", "Oil level – maximum"), "mm", 0, 1.0..200.0, once = true),
    OIL_LPCT(CarGroup.OIL, L("Višina olja", "Oil level"), "%", 0, 0.0..150.0),
    OIL_WEAR(CarGroup.OIL, L("Kazalnik obrabe motorja (0 = nov)", "Engine wear index (0 = new)"), "%", 0, 0.0..100.0, once = true),
    OIL_SUMP(CarGroup.OIL, L("Temperatura olja v koritu", "Oil sump temperature"), "°C", 0, -39.0..190.0),
    DPF_DP(CarGroup.DPF, L("Tlačna razlika filtra", "Filter pressure difference"), "mbar", 0, -50.0..1500.0, fast = true),
    DPF_FUEL(CarGroup.DPF, L("Gorivo od zadnjega čiščenja", "Fuel used since last regeneration"), "l", 1, 0.0..500.0),
    DPF_TI(CarGroup.DPF, L("Temperatura pred filtrom", "Temperature before filter"), "°C", 0, -39.0..1100.0),
    DPF_TO(CarGroup.DPF, L("Temperatura za filtrom", "Temperature after filter"), "°C", 0, -39.0..1100.0),
    DPF_ASH(CarGroup.DPF, L("Pepel v filtru", "Filter ash"), "%", 0, 0.0..200.0, once = true),
    DPF_G(CarGroup.DPF, L("Masa saj", "Soot mass"), "g", 1, 0.0..200.0),
    DPF_N(CarGroup.DPF, L("Število čiščenj", "Number of regenerations"), "", 0, 0.0..65000.0, once = true),
    EGT_1(CarGroup.EXHAUST, L("Izpušni plini – tipalo 1", "Exhaust gas – sensor 1"), "°C", 0, -39.0..1200.0),
    EGT_2(CarGroup.EXHAUST, L("Izpušni plini – tipalo 2", "Exhaust gas – sensor 2"), "°C", 0, -39.0..1200.0),
    EGT_3(CarGroup.EXHAUST, L("Izpušni plini – tipalo 3", "Exhaust gas – sensor 3"), "°C", 0, -39.0..1200.0),
    EGT_4(CarGroup.EXHAUST, L("Izpušni plini – tipalo 4", "Exhaust gas – sensor 4"), "°C", 0, -39.0..1200.0),
    EGT(CarGroup.EXHAUST, L("Izpušni plini", "Exhaust gas"), "°C", 0, -39.0..1200.0),
    CAT_TC(CarGroup.EXHAUST, L("Katalizator (izračun avta)", "Catalyst (calculated by the car)"), "°C", 0, -39.0..1200.0),
    EGR(CarGroup.EXHAUST, L("Vračanje izpušnih plinov (EGR)", "Exhaust gas recirculation (EGR)"), "%", 0, 0.0..100.0, fast = true),
    EGR_T(CarGroup.EXHAUST, L("Temperatura EGR", "EGR temperature"), "°C", 0, -39.0..900.0),
    EVAP(CarGroup.EXHAUST, L("Odzračevanje rezervoarja (EVAP)", "Fuel vapour purge (EVAP)"), "%", 0, 0.0..100.0),
    LAMBDA(CarGroup.EXHAUST, L("Lambda", "Lambda"), "", 2, 0.5..16.0, fast = true),
    BOOST(CarGroup.INTAKE, L("Tlak polnjenja", "Boost pressure"), "kPa", 0, -100.0..400.0, fast = true),
    BOOST_T(CarGroup.INTAKE, L("Zahtevani tlak polnjenja", "Target boost pressure"), "kPa", 0, -100.0..400.0, fast = true),
    CHARGE_T(CarGroup.INTAKE, L("Temperatura polnilnega zraka", "Charge air temperature"), "°C", 0, -39.0..250.0),
    WGATE(CarGroup.INTAKE, L("Krmiljenje turbine", "Turbo control"), "%", 0, 0.0..100.0, fast = true),
    WGATE_T(CarGroup.INTAKE, L("Krmiljenje turbine – zahtevano", "Turbo control – target"), "%", 0, 0.0..100.0, fast = true),
    TIP(CarGroup.INTAKE, L("Tlak pred dušilno loputo", "Pressure before throttle"), "kPa", 0, 10.0..400.0, fast = true),
    MAFQ(CarGroup.INTAKE, L("Pretok zraka", "Air flow"), "g/s", 1, 0.0..600.0, fast = true),
    INMAN_T(CarGroup.INTAKE, L("Zrak v sesalni cevi", "Air in intake manifold"), "°C", 0, -39.0..200.0),
    THR_D(CarGroup.INTAKE, L("Dušilna loputa – zahtevano", "Throttle – target"), "°", 1, 0.0..95.0, fast = true),
    THR_A(CarGroup.INTAKE, L("Dušilna loputa", "Throttle"), "°", 1, 0.0..95.0, fast = true),
    GRILL(CarGroup.INTAKE, L("Loputa hladilne maske", "Grille shutter"), "%", 0, 0.0..100.0),
    CHT(CarGroup.ENGINE, L("Glava motorja", "Cylinder head"), "°C", 0, -39.0..200.0),
    BLOCK_T(CarGroup.ENGINE, L("Blok motorja", "Engine block"), "°C", 0, -39.0..200.0),
    RAD_T(CarGroup.ENGINE, L("Hladilna za hladilnikom", "Coolant after radiator"), "°C", 0, -39.0..150.0),
    THERMO_A(CarGroup.ENGINE, L("Termostat – odprtost", "Thermostat – opening"), "%", 0, 0.0..100.0),
    FAN_D(CarGroup.ENGINE, L("Ventilator hladilnika", "Cooling fan"), "%", 0, 0.0..100.0),
    FUEL_T(CarGroup.ENGINE, L("Temperatura goriva", "Fuel temperature"), "°C", 0, -39.0..150.0),
    RAIL(CarGroup.ENGINE, L("Tlak v vodu goriva", "Fuel rail pressure"), "bar", 0, 0.0..3000.0, fast = true),
    RAIL_T(CarGroup.ENGINE, L("Tlak v vodu goriva – zahtevani", "Fuel rail pressure – target"), "bar", 0, 0.0..3000.0, fast = true),
    FUEL_LOT(CarGroup.ENGINE, L("Nizkotlačni – zahtevani", "Low side – target"), "bar", 1, 0.0..15.0, fast = true),
    PUMP_D(CarGroup.ENGINE, L("Črpalka goriva", "Fuel pump"), "%", 0, 0.0..100.0),
    FUEL_RATE(CarGroup.ENGINE, L("Pretok goriva", "Fuel flow"), "l/h", 1, 0.0..250.0, fast = true),
    FUEL_L(CarGroup.ENGINE, L("Gorivo v rezervoarju", "Fuel in tank"), "l", 0, 0.0..200.0),
    TQ_REF(CarGroup.ENGINE, L("Referenčni navor", "Reference torque"), "Nm", 0, 50.0..1500.0, once = true),
    TQ_LOSS(CarGroup.ENGINE, L("Izgube motorja", "Engine losses"), "Nm", 0, -300.0..400.0, fast = true),
    TQ_DRV(CarGroup.ENGINE, L("Navor, ki ga zahteva voznik", "Torque requested by driver"), "Nm", 0, -300.0..1500.0, fast = true),
    TQ_LIM(CarGroup.ENGINE, L("Omejitev navora", "Torque limit"), "Nm", 0, 0.0..3000.0, fast = true),
    IGN(CarGroup.ENGINE, L("Predvžig", "Ignition advance"), "°", 1, -60.0..70.0, fast = true),
    KNOCK_R(CarGroup.ENGINE, L("Zakasnitev vžiga zaradi klenkanja", "Knock retard"), "°", 1, -30.0..30.0, fast = true),
    OCTANE(CarGroup.ENGINE, L("Prilagoditev na oktansko število", "Octane adjustment"), "", 2, -1.1..1.1),
    STFT(CarGroup.ENGINE, L("Kratkoročni popravek mešanice", "Short-term fuel trim"), "%", 1, -50.0..50.0, fast = true),
    LTFT(CarGroup.ENGINE, L("Dolgoročni popravek mešanice", "Long-term fuel trim"), "%", 1, -50.0..50.0),
    MIS_ALL(CarGroup.ENGINE, L("Izpadi vžiga skupaj", "Misfires in total"), "", 0, 0.0..65000.0),
    GLOW(CarGroup.ENGINE, L("Žarilne svečke", "Glow plugs"), "%", 0, 0.0..100.0),
    ECU_T(CarGroup.ENGINE, L("Temperatura krmilnika", "Control unit temperature"), "°C", 0, -39.0..150.0),
    START_MS(CarGroup.ENGINE, L("Trajanje zagona", "Engine starting time"), "ms", 0, 1.0..20000.0),
    CAM_IA(CarGroup.ENGINE, L("Sesalna odmična gred (kot)", "Intake camshaft (angle)"), "°", 1, -90.0..120.0, fast = true),
    CAM_IS(CarGroup.ENGINE, L("Sesalna odmična gred (kot) – zahtevano", "Intake camshaft (angle) – target"), "°", 1, -90.0..120.0, fast = true),
    CAM_EA(CarGroup.ENGINE, L("Izpušna odmična gred (kot)", "Exhaust camshaft (angle)"), "°", 1, -90.0..120.0, fast = true),
    CAM_ES(CarGroup.ENGINE, L("Izpušna odmična gred (kot) – zahtevano", "Exhaust camshaft (angle) – target"), "°", 1, -90.0..120.0, fast = true),
    KNK_1(CarGroup.ENGINE, L("Zakasnitev vžiga – valj 1", "Knock retard – cylinder 1"), "°", 1, -30.0..30.0, fast = true),
    KNK_2(CarGroup.ENGINE, L("Zakasnitev vžiga – valj 2", "Knock retard – cylinder 2"), "°", 1, -30.0..30.0, fast = true),
    KNK_3(CarGroup.ENGINE, L("Zakasnitev vžiga – valj 3", "Knock retard – cylinder 3"), "°", 1, -30.0..30.0, fast = true),
    KNK_4(CarGroup.ENGINE, L("Zakasnitev vžiga – valj 4", "Knock retard – cylinder 4"), "°", 1, -30.0..30.0, fast = true),
    KNK_5(CarGroup.ENGINE, L("Zakasnitev vžiga – valj 5", "Knock retard – cylinder 5"), "°", 1, -30.0..30.0, fast = true),
    KNK_6(CarGroup.ENGINE, L("Zakasnitev vžiga – valj 6", "Knock retard – cylinder 6"), "°", 1, -30.0..30.0, fast = true),
    IGC_1(CarGroup.ENGINE, L("Popravek vžiga – valj 1", "Ignition correction – cylinder 1"), "°", 1, -60.0..60.0, fast = true),
    IGC_2(CarGroup.ENGINE, L("Popravek vžiga – valj 2", "Ignition correction – cylinder 2"), "°", 1, -60.0..60.0, fast = true),
    IGC_3(CarGroup.ENGINE, L("Popravek vžiga – valj 3", "Ignition correction – cylinder 3"), "°", 1, -60.0..60.0, fast = true),
    IGC_4(CarGroup.ENGINE, L("Popravek vžiga – valj 4", "Ignition correction – cylinder 4"), "°", 1, -60.0..60.0, fast = true),
    IGC_5(CarGroup.ENGINE, L("Popravek vžiga – valj 5", "Ignition correction – cylinder 5"), "°", 1, -60.0..60.0, fast = true),
    IGC_6(CarGroup.ENGINE, L("Popravek vžiga – valj 6", "Ignition correction – cylinder 6"), "°", 1, -60.0..60.0, fast = true),
    INJ_1(CarGroup.ENGINE, L("Popravek šobe 1", "Injector correction 1"), "", 2, -20.0..20.0),
    INJ_2(CarGroup.ENGINE, L("Popravek šobe 2", "Injector correction 2"), "", 2, -20.0..20.0),
    INJ_3(CarGroup.ENGINE, L("Popravek šobe 3", "Injector correction 3"), "", 2, -20.0..20.0),
    INJ_4(CarGroup.ENGINE, L("Popravek šobe 4", "Injector correction 4"), "", 2, -20.0..20.0),
    INJ_5(CarGroup.ENGINE, L("Popravek šobe 5", "Injector correction 5"), "", 2, -20.0..20.0),
    INJ_6(CarGroup.ENGINE, L("Popravek šobe 6", "Injector correction 6"), "", 2, -20.0..20.0),
    INF_1(CarGroup.ENGINE, L("Faktor popravka šobe 1", "Injector correction factor 1"), "", 3, 0.3..1.7),
    INF_2(CarGroup.ENGINE, L("Faktor popravka šobe 2", "Injector correction factor 2"), "", 3, 0.3..1.7),
    INF_3(CarGroup.ENGINE, L("Faktor popravka šobe 3", "Injector correction factor 3"), "", 3, 0.3..1.7),
    INF_4(CarGroup.ENGINE, L("Faktor popravka šobe 4", "Injector correction factor 4"), "", 3, 0.3..1.7),
    CMP_1(CarGroup.ENGINE, L("Preizkus kompresije – valj 1", "Compression test – cylinder 1"), "rpm", 0, 1.0..2000.0),
    CMP_2(CarGroup.ENGINE, L("Preizkus kompresije – valj 2", "Compression test – cylinder 2"), "rpm", 0, 1.0..2000.0),
    CMP_3(CarGroup.ENGINE, L("Preizkus kompresije – valj 3", "Compression test – cylinder 3"), "rpm", 0, 1.0..2000.0),
    CMP_4(CarGroup.ENGINE, L("Preizkus kompresije – valj 4", "Compression test – cylinder 4"), "rpm", 0, 1.0..2000.0),
    CMP_5(CarGroup.ENGINE, L("Preizkus kompresije – valj 5", "Compression test – cylinder 5"), "rpm", 0, 1.0..2000.0),
    CMP_6(CarGroup.ENGINE, L("Preizkus kompresije – valj 6", "Compression test – cylinder 6"), "rpm", 0, 1.0..2000.0),
    GEAR(CarGroup.GEARBOX, L("Prestava", "Gear"), "", 0, 0.0..10.0, fast = true),
    SLIP(CarGroup.GEARBOX, L("Drsenje pretvornika", "Torque converter slip"), "rpm", 0, -500.0..8000.0, fast = true),
    TURB_RPM(CarGroup.GEARBOX, L("Vrtljaji turbine menjalnika", "Turbine speed"), "rpm", 0, 0.0..10000.0, fast = true),
    IN_RPM(CarGroup.GEARBOX, L("Vhodna gred", "Input shaft"), "rpm", 0, 0.0..12000.0, fast = true),
    OUT_RPM(CarGroup.GEARBOX, L("Izhodna gred", "Output shaft"), "rpm", 0, 0.0..12000.0, fast = true),
    CLU_T(CarGroup.GEARBOX, L("Temperatura sklopke", "Clutch temperature"), "°C", 0, -39.0..500.0),
    CLU1_T(CarGroup.GEARBOX, L("Temperatura sklopke 1", "Clutch 1 temperature"), "°C", 0, -39.0..500.0),
    CLU2_T(CarGroup.GEARBOX, L("Temperatura sklopke 2", "Clutch 2 temperature"), "°C", 0, -39.0..500.0),
    CLU1_MAX(CarGroup.GEARBOX, L("Sklopka 1 – najvišja doslej", "Clutch 1 – highest so far"), "°C", 0, -39.0..900.0, once = true),
    CLU2_MAX(CarGroup.GEARBOX, L("Sklopka 2 – najvišja doslej", "Clutch 2 – highest so far"), "°C", 0, -39.0..900.0, once = true),
    CLU1_P(CarGroup.GEARBOX, L("Tlak sklopke 1", "Clutch 1 pressure"), "bar", 1, 0.0..60.0, fast = true),
    CLU2_P(CarGroup.GEARBOX, L("Tlak sklopke 2", "Clutch 2 pressure"), "bar", 1, 0.0..60.0, fast = true),
    LINE_P(CarGroup.GEARBOX, L("Tlak v menjalniku", "Gearbox pressure"), "bar", 1, 0.0..80.0, fast = true),
    RATIO(CarGroup.GEARBOX, L("Prestavno razmerje", "Gear ratio"), "", 2, 0.2..20.0, fast = true),
    PUL1(CarGroup.GEARBOX, L("CVT – vhodna jermenica", "CVT – primary pulley"), "rpm", 0, 0.0..10000.0, fast = true),
    PUL2(CarGroup.GEARBOX, L("CVT – izhodna jermenica", "CVT – secondary pulley"), "rpm", 0, 0.0..12000.0, fast = true),
    STEER(CarGroup.CHASSIS, L("Kot volana", "Steering wheel angle"), "°", 0, -900.0..900.0, fast = true),
    STEER_T(CarGroup.CHASSIS, L("Navor na volanu", "Steering torque"), "Nm", 1, -30.0..30.0, fast = true),
    BRK_P(CarGroup.CHASSIS, L("Tlak zavorne tekočine", "Brake fluid pressure"), "bar", 0, -5.0..250.0, fast = true),
    BRK_POS(CarGroup.CHASSIS, L("Zavorni pedal", "Brake pedal"), "%", 0, 0.0..100.0, fast = true),
    BRK_MM(CarGroup.CHASSIS, L("Hod zavornega pedala", "Brake pedal travel"), "mm", 0, 0.0..200.0, fast = true),
    BRK_V(CarGroup.CHASSIS, L("Podtlak zavornega ojačevalnika", "Brake booster pressure"), "kPa", 0, -110.0..110.0, fast = true),
    G_LAT(CarGroup.CHASSIS, L("Bočni pospešek", "Lateral acceleration"), "m/s²", 1, -20.0..20.0, fast = true),
    G_LON(CarGroup.CHASSIS, L("Vzdolžni pospešek", "Longitudinal acceleration"), "m/s²", 1, -20.0..20.0, fast = true),
    YAW(CarGroup.CHASSIS, L("Zasuk vozila", "Yaw rate"), "°/s", 1, -180.0..180.0, fast = true),
    CRUISE(CarGroup.CHASSIS, L("Nastavljeni tempomat", "Cruise control speed"), "km/h", 0, 1.0..250.0),
    CABIN_T(CarGroup.CLIMATE, L("Temperatura v kabini", "Cabin temperature"), "°C", 1, -39.0..85.0),
    OUT_T(CarGroup.CLIMATE, L("Zunanja temperatura", "Outside temperature"), "°C", 1, -39.0..70.0),
    EVA_T(CarGroup.CLIMATE, L("Uparjalnik klime", "A/C evaporator"), "°C", 1, -39.0..85.0),
    AC_P(CarGroup.CLIMATE, L("Tlak hladiva klime", "A/C refrigerant pressure"), "bar", 1, 0.0..45.0),
    AC_RPM(CarGroup.CLIMATE, L("Kompresor klime", "A/C compressor"), "rpm", 0, 0.0..12000.0),
    AC_NM(CarGroup.CLIMATE, L("Obremenitev s kompresorjem klime", "A/C compressor load"), "Nm", 1, 0.0..100.0),
    HUM(CarGroup.CLIMATE, L("Vlaga zraka", "Air humidity"), "%", 0, 1.0..100.0),
    SCREEN_T(CarGroup.CLIMATE, L("Vetrobransko steklo", "Windscreen"), "°C", 1, -39.0..85.0),
    HV_SOC(CarGroup.HYBRID, L("Napolnjenost pogonske baterije", "Drive battery charge"), "%", 1, 0.1..100.0),
    HV_SOH(CarGroup.HYBRID, L("Zdravje pogonske baterije (pove avto)", "Drive battery health (told by the car)"), "%", 1, 30.0..110.0, once = true),
    HV_V(CarGroup.HYBRID, L("Napetost pogonske baterije", "Drive battery voltage"), "V", 0, 30.0..1000.0, fast = true),
    HV_A(CarGroup.HYBRID, L("Tok pogonske baterije", "Drive battery current"), "A", 1, -900.0..900.0, fast = true),
    HV_T(CarGroup.HYBRID, L("Temperatura pogonske baterije", "Drive battery temperature"), "°C", 0, -39.0..90.0),
    HV_TMAX(CarGroup.HYBRID, L("Pogonska baterija – najtoplejši del", "Drive battery – warmest part"), "°C", 0, -39.0..90.0),
    HV_TMIN(CarGroup.HYBRID, L("Pogonska baterija – najhladnejši del", "Drive battery – coldest part"), "°C", 0, -39.0..90.0),
    HV_CMIN(CarGroup.HYBRID, L("Najnižja napetost celice", "Lowest cell voltage"), "V", 3, 0.5..4.6),
    HV_CMAX(CarGroup.HYBRID, L("Najvišja napetost celice", "Highest cell voltage"), "V", 3, 0.5..4.6),
    HV_KWH(CarGroup.HYBRID, L("Energija v pogonski bateriji", "Energy in drive battery"), "kWh", 1, 0.1..250.0),
    MOT_RPM(CarGroup.HYBRID, L("Vrtljaji elektromotorja", "Electric motor speed"), "rpm", 0, -20000.0..20000.0, fast = true),
    MOT_NM(CarGroup.HYBRID, L("Navor elektromotorja", "Electric motor torque"), "Nm", 0, -1200.0..1200.0, fast = true),
    MOTR_NM(CarGroup.HYBRID, L("Navor zadnjega elektromotorja", "Rear motor torque"), "Nm", 0, -1000.0..1000.0, fast = true),
    MOT_T(CarGroup.HYBRID, L("Temperatura elektromotorja", "Electric motor temperature"), "°C", 0, -39.0..220.0),
    INV_T(CarGroup.HYBRID, L("Temperatura pretvornika", "Inverter temperature"), "°C", 0, -39.0..180.0),
    INV_CT(CarGroup.HYBRID, L("Hladilna tekočina pretvornika", "Inverter coolant"), "°C", 0, -39.0..120.0),
    HV_CT(CarGroup.HYBRID, L("Hladilna tekočina baterije", "Battery coolant"), "°C", 0, -39.0..90.0),
    DCDC_T(CarGroup.HYBRID, L("Temperatura pretvornika 12 V", "12 V converter temperature"), "°C", 0, -39.0..150.0),
    DCDC_A(CarGroup.HYBRID, L("Tok pretvornika 12 V", "12 V converter current"), "A", 0, -50.0..400.0),
    DCDC_V(CarGroup.HYBRID, L("Izhod pretvornika 12 V", "12 V converter output"), "V", 1, 6.0..17.0),
    ;

    val odometer: Boolean get() = this == ODO || this == ODO_U
    val pressure: Boolean get() = group == CarGroup.TYRES && unit == "bar"

    companion object {
        val PRESSURES = listOf(TP_FL, TP_FR, TP_RL, TP_RR)
        val TYRE_TEMPS = listOf(TT_FL, TT_FR, TT_RL, TT_RR)
        /** števci izpadov in popravki šob po valjih */
        val CYLINDERS = setOf(MIS_1, MIS_2, MIS_3, MIS_4, MIS_5, MIS_6, INJ_1, INJ_2, INJ_3, INJ_4, INJ_5, INJ_6, INF_1, INF_2, INF_3, INF_4)
        val WHEELS = listOf(WS_FL, WS_FR, WS_RL, WS_RR)
    }
}

/** Zapis ene vrednosti; surovo × [mul] + [add]. [sideUnsure] = zadnji kolesi sta pri nekaterih modelih zamenjani. */
class CarField(
    val item: CarItem, val bit: Int, val len: Int, val mul: Double, val add: Double,
    val signed: Boolean, val little: Boolean, val sideUnsure: Boolean, val size: IntRange,
) {
    fun value(data: IntArray): Double? {
        if (data.size !in size) return null
        var b = data
        if (little) {
            val from = bit / 8; val n = len / 8
            if (bit % 8 != 0 || from + n > b.size) return null
            b = b.copyOf().also { for (k in 0 until n) it[from + k] = data[from + n - 1 - k] }
        }
        val r = HvDecoder.raw(b, bit, len, signed) ?: return null
        // same enice = »ni podatka« (nepovezano tipalo, neprogramiran števec)
        if (len >= 16 && !signed && r == (1L shl len) - 1) return null
        // ničla pri zapisu, ki se začne visoko (npr. 99 °C), je nepriključeno tipalo, ne temperatura
        if (r == 0L && add > 0 && item.unit == "°C") return null
        val unit = if (item != CarItem.ODO_U) 1.0 else when (data[0]) { 1 -> 1.0; 2 -> 1.609344; else -> return null }
        val v = (r * mul + add) * unit
        // predznak toka je pri vsaki znamki drugačen – pokaže se le velikost
        return (if (item.unit == "A") kotlin.math.abs(v) else v).takeIf { it in item.limits }
    }
}

class CarCommand(val ecu: HvEcu, val cmd: String, val fields: List<CarField>) {
    val fast: Boolean get() = fields.any { it.item.fast }
    val once: Boolean get() = fields.all { it.item.once }

    /** Vrednosti odgovora; če dva možna zapisa iste količine dasta različno smiselno vrednost, je ne pokažemo. */
    fun values(b: IntArray): Map<CarItem, Double> = fields.groupBy { it.item }.mapNotNull { (item, fs) ->
        val v = fs.mapNotNull { it.value(b) }.distinct()
        if (v.size == 1) item to v[0] else null
    }.toMap()

    fun sideUnsure(b: IntArray): Boolean = fields.any { it.sideUnsure && it.value(b) != null }
}

/** Znamke z enakimi krmilniki. Ukaz, na katerega avto ne odgovori, se opusti; česar ne pošlje, se ne prikaže. */
enum class CarFamily(val label: String, val makes: List<String>, private vararg val data: String) {
    TOYOTA("Toyota / Lexus", listOf("toyota", "lexus", "daihatsu", "scion"), CarCatalogData.TOYOTA),
    VAG("Volkswagen / Audi / Škoda / SEAT / Cupra", listOf("volkswagen", "vw", "audi", "skoda", "seat", "cupra", "bentley", "lamborghini"), CarCatalogData.VAG),
    PORSCHE("Porsche", listOf("porsche"), CarCatalogData.PORSCHE),
    FORD("Ford / Lincoln", listOf("ford", "lincoln"), CarCatalogData.FORD),
    HYUNDAI_KIA("Hyundai / Kia / Genesis", listOf("hyundai", "kia", "genesis"), CarCatalogData.HK),
    BMW("BMW / MINI", listOf("bmw", "mini", "rolls-royce"), CarCatalogData.BMW),
    MERCEDES("Mercedes-Benz", listOf("mercedes-benz", "mercedes"), CarCatalogData.MERCEDES),
    PSA("Peugeot / Citroën / DS / Opel", listOf("peugeot", "citroen", "ds", "opel", "vauxhall"), CarCatalogData.PSA),
    RENAULT("Renault / Dacia", listOf("renault", "dacia", "alpine"), CarCatalogData.RENAULT),
    FCA("Fiat / Jeep / Alfa Romeo / Chrysler / Dodge", listOf("fiat", "jeep", "alfa romeo", "abarth", "lancia", "chrysler", "dodge", "ram", "maserati"), CarCatalogData.FCA),
    NISSAN("Nissan / Infiniti", listOf("nissan", "infiniti", "datsun"), CarCatalogData.NISSAN),
    MAZDA("Mazda", listOf("mazda"), CarCatalogData.MAZDA),
    HONDA("Honda / Acura", listOf("honda", "acura"), CarCatalogData.HONDA),
    VOLVO("Volvo / Polestar", listOf("volvo", "polestar"), CarCatalogData.VOLVO),
    JLR("Jaguar / Land Rover", listOf("jaguar", "land rover"), CarCatalogData.JLR),
    MITSUBISHI("Mitsubishi", listOf("mitsubishi"), CarCatalogData.MITSU),
    SUBARU("Subaru", listOf("subaru"), CarCatalogData.SUBARU),
    SUZUKI("Suzuki", listOf("suzuki", "maruti"), CarCatalogData.SUZUKI),
    GM("Chevrolet / Cadillac / Buick / GMC", listOf("chevrolet", "cadillac", "buick", "gmc", "pontiac", "holden"), CarCatalogData.GM),
    MG("MG", listOf("mg", "saic"), CarCatalogData.MG),
    HAVAL("Haval / GWM", listOf("haval", "gwm", "great wall"), CarCatalogData.HAVAL),
    BYD("BYD", listOf("byd"), CarCatalogData.BYD),
    CHANGAN("Changan", listOf("changan"), CarCatalogData.CHANGAN),
    AIWAYS("Aiways", listOf("aiways"), CarCatalogData.AIWAYS),
    ;

    val commands: List<CarCommand> by lazy { data.flatMap { d -> d.lines().filter { it.isNotBlank() }.map(CarCatalog::parse) } }

    companion object {
        fun of(make: String?): CarFamily? {
            val m = make?.lowercase()?.trim()?.replace('š', 's')?.replace('ë', 'e')?.ifEmpty { null } ?: return null
            return entries.firstOrNull { m in it.makes } ?: entries.firstOrNull { f -> f.makes.any { it.length > 3 && m.startsWith(it) } }
        }
    }
}

/** Zaprt seznam za CommandPolicy in imena krmilnikov. */
object CarCatalog {
    internal fun parse(line: String): CarCommand {
        val p = line.trim().split(' ')
        val a = p[0].removeSuffix("*").split('/')
        val ecu = HvEcu(a[0], a[1], a[2].ifEmpty { null }, p[0].endsWith("*"), a[3].ifEmpty { null }, a[4].ifEmpty { null })
        return CarCommand(ecu, p[1], p.drop(2).map { f ->
            val t = f.split(':')
            val flags = t.getOrElse(5) { "" }
            val size = flags.substringAfter('@', "").split('-').mapNotNull { it.toIntOrNull() }
            CarField(CarItem.valueOf(t[0]), t[1].toInt(), t[2].toInt(), t[3].toDouble(), t[4].toDouble(),
                's' in flags, 'l' in flags, 'x' in flags, if (size.size == 2) size[0]..size[1] else 0..4095)
        })
    }

    /** vrednosti za opozorila in kartico na prvi strani – berejo se tudi brez odprtega zaslona (redko) */
    fun light(c: CarCommand) = c.fields.any { lightItem(it.item) }
    fun lightItem(i: CarItem) = i.odometer || i == CarItem.HOURS || i.group == CarGroup.TYRES || i in LIGHT
    private val LIGHT = setOf(CarItem.AUX_SOC, CarItem.OIL_LIFE, CarItem.OIL_KM, CarItem.SERV_KM, CarItem.DPF_SOOT, CarItem.DPF_KM)

    private val commands by lazy { CarFamily.entries.flatMap { it.commands } }
    val allowed: Map<String, Set<String>> by lazy { commands.groupBy { it.ecu.header }.mapValues { (_, c) -> c.map { it.cmd }.toSet() } }
    val receive: Set<String> by lazy { commands.map { it.ecu.rx }.toSet() }
    val flowHeaders: Set<String> by lazy { commands.filter { it.ecu.confirm }.map { it.ecu.flowId }.toSet() }
    val priorities: Set<String> by lazy { commands.mapNotNull { it.ecu.priority }.toSet() }
    /** razširjeni naslovi (BMW, Toyotin krmilnik karoserije) in naslovi testerja */
    val extended: Set<String> by lazy { commands.mapNotNull { it.ecu.ext }.toSet() }
    val testers: Set<String> by lazy { commands.mapNotNull { it.ecu.tester }.toSet() + "F1" }

    private val engine = L("Motor", "Engine")
    private val gearbox = L("Menjalnik", "Gearbox")
    private val cluster = L("Instrumentna plošča", "Instrument cluster")
    private val body = L("Elektronika karoserije", "Body electronics")
    private val brakes = L("Zavore (ABS)", "Brakes (ABS)")
    private val steering = L("Servo volan", "Power steering")

    /** Ime krmilnika, če ga zanesljivo poznamo, sicer njegov naslov (nič ugibanja). */
    fun name(f: CarFamily, ecu: HvEcu): L {
        val h = ecu.header
        val known = when {
            ecu.ext != null && f == CarFamily.BMW -> when (ecu.ext) { "12" -> engine; "18" -> gearbox; "29" -> brakes; "40" -> body; "60" -> cluster; else -> null }
            h == "7E0" || h == "DA10F1" || h == "DA11F1" || h == "DA0EF1" -> engine
            h == "7E1" || h == "DA18F1" || h == "DA1DF1" || h == "DA1EF1" -> gearbox
            f == CarFamily.TOYOTA -> when (h) { "700" -> engine; "701" -> gearbox; "7D2" -> L("Hibridni sistem", "Hybrid system"); "747" -> L("Visokonapetostna baterija", "High-voltage battery"); else -> null }
            f == CarFamily.FORD || f == CarFamily.MAZDA || f == CarFamily.VOLVO -> when (h) {
                "720" -> cluster; "726" -> body; "730" -> steering; "760" -> brakes; "764" -> L("Sprednji radar ali kamera", "Front radar or camera"); else -> null }
            f == CarFamily.VAG || f == CarFamily.PORSCHE -> if (h == "714") cluster else null
            f == CarFamily.HYUNDAI_KIA -> if (h == "7C6") cluster else null
            f == CarFamily.RENAULT -> when (h) { "743" -> cluster; "740" -> brakes; else -> null }
            f == CarFamily.PSA -> when (h) { "6A8" -> engine; "6A9" -> gearbox; else -> null }
            else -> null
        }
        return known ?: (h + (ecu.ext?.let { "/$it" } ?: "")).let { L("Krmilnik $it", "Control unit $it") }
    }
}
