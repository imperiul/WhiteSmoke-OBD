package si.whitesmoke.obd.ui.components

import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.obd.toyota.HybridData

/** Vrednosti hibridnega in električnega pogona, ki imajo svoje podrobnosti (graf, razlaga, izvor; FS-UI-18). */
enum class HybridValue(val label: Int, val unit: String, val decimals: Int, val what: L, val basis: Basis? = null, val read: (HybridData) -> Double?) {
    SOC(R.string.drv_hv, "%", 0, L("Koliko energije je v pogonski bateriji. Hibrid jo namenoma drži okrog sredine, da baterija dlje zdrži.",
        "How much energy is in the drive battery. A hybrid deliberately keeps it around the middle so the battery lasts longer."), read = { it.socShown }),
    SOC_RAW(R.string.hv_soc_raw, "%", 1, L("Napolnjenost brez rezerve, ki jo proizvajalec skrije na armaturni plošči.", "Charge without the reserve that the maker hides on the dashboard."), read = { it.soc }),
    VOLTAGE(R.string.hyb_voltage, "V", 0, L("Napetost celotne pogonske baterije. Pod obremenitvijo malo pade, pri polnjenju zraste; velik padec pomeni večjo notranjo upornost.",
        "Voltage of the whole drive battery. It drops a little under load and rises when charging; a large drop means higher internal resistance."), read = { it.hvVoltage }),
    CURRENT(R.string.hyb_current, "A", 1, L("Tok baterije: pozitiven = baterija poganja, negativen = se polni.", "Battery current: positive = the battery drives, negative = it is charging."), read = { it.hvCurrent }),
    POWER(R.string.hyb_power, "kW", 1, L("Moč, ki jo baterija daje (pozitivno) ali sprejema pri zaviranju in polnjenju (negativno).", "Power the battery gives (positive) or takes when braking and charging (negative)."), Basis.HV_POWER, { it.powerKw }),
    MOTOR_POWER(R.string.hyb_motor_power, "kW", 1, L("Moč na gredi elektromotorja: pozitivna = poganja kolesa, negativna = zavira in polni baterijo.", "Power at the electric motor’s shaft: positive = drives the wheels, negative = brakes and charges the battery."), Basis.MOTOR_POWER, { it.motorKw }),
    MOTOR_RPM(R.string.hyb_motor_rpm, "/min", 0, L("Vrtljaji elektromotorja, ki je povezan s kolesi, zato rastejo s hitrostjo.", "Speed of the electric motor. It is connected to the wheels, so it rises with road speed."), read = { it.motorRpm }),
    MOTOR_TORQUE(R.string.hyb_motor_torque, "Nm", 0, L("Vrtilna sila elektromotorja; na voljo je že od mirovanja. Negativna pomeni zaviranje z motorjem.", "Turning force of the electric motor, available from standstill. Negative means the motor is braking."), read = { it.motorTorque }),
    MOTOR_T(R.string.ev_motor_t, "°C", 0, L("Temperatura elektromotorja. Med dolgim vzponom ali ostro vožnjo zraste.", "Temperature of the electric motor. It rises on long climbs and hard driving."), read = { it.motorT }),
    GEN_RPM(R.string.hyb_gen_rpm, "/min", 0, L("Vrtljaji generatorja (MG1), ki polni baterijo in zaganja motor.", "Speed of the generator (MG1), which charges the battery and starts the engine."), read = { it.genRpm }),
    GEN_TORQUE(R.string.hyb_gen_torque, "Nm", 0, L("Vrtilna sila generatorja (MG1).", "Turning force of the generator (MG1)."), read = { it.genTorque }),
    GEN_T(R.string.hyb_gen_t, "°C", 0, L("Temperatura generatorja (MG1).", "Temperature of the generator (MG1)."), read = { it.genT }),
    INV_MOTOR_T(R.string.hyb_inv_motor, "°C", 0, L("Pretvornik spreminja enosmerni tok baterije v izmeničnega za elektromotor. Ima svoje hlajenje; pregrevanje lahko pomeni premalo hladilne tekočine ali pokvarjeno črpalko.",
        "The inverter turns battery current into the alternating current the motor needs. It has its own cooling; overheating can mean low coolant or a failed pump."), read = { it.motorInverterT }),
    INV_GEN_T(R.string.hyb_inv_gen, "°C", 0, L("Temperatura pretvornika za generator.", "Temperature of the generator’s inverter."), read = { it.genInverterT }),
    INV_COOLANT_T(R.string.hyb_inv_coolant, "°C", 0, L("Hladilna tekočina pretvornika – ločena od tekočine motorja.", "Coolant of the inverter – separate from the engine’s coolant."), read = { it.inverterCoolantT }),
    CONVERTER_T(R.string.hyb_converter_t, "°C", 0, L("Del, ki zviša napetost baterije za elektromotor.", "The part that raises the battery voltage for the motor."), read = { it.converterT }),
    BOOST_V(R.string.hyb_boost, "V", 0, L("Napetost za elektromotor po zvišanju. Pri večji zahtevi po moči jo avto dvigne.", "Voltage for the motor after boosting. The car raises it when you ask for more power."), read = { it.voltageAfterBoost }),
    FAN(R.string.hyb_fan, "%", 0, L("Kako močno piha ventilator baterije. Če pogosto deluje na polno, preverite, ali sta dovod zraka in filter pri zadnji klopi čista.",
        "How hard the battery fan is blowing. If it often runs at full speed, check that the air inlet and filter near the rear seat are clean."), read = { it.fanPercent }),
    BATTERY_T(R.string.hv_temp_max, "°C", 0, L("Najtoplejši del pogonske baterije. Vročina jo najhitreje stara.", "The warmest part of the drive battery. Heat ages it fastest."), read = { it.hottest }),
    BATTERY_T_MIN(R.string.hv_temp_min, "°C", 0, L("Najhladnejši del pogonske baterije. Hladna baterija daje in sprejema manj moči.", "The coldest part of the drive battery. A cold battery gives and accepts less power."), read = { it.tempMin ?: it.batteryTemps.minOrNull() }),
    BATTERY_T_AVG(R.string.hv_temp_avg, "°C", 0, L("Temperatura pogonske baterije. Vročina jo hitreje stara; tipala naj kažejo podobno, velika razlika pomeni slabše hlajenje enega dela.", "Drive battery temperature. Heat ages it faster; the sensors should read alike, a large difference means one part is cooled less well."), read = { it.tempAvg }),
    SOH(R.string.ev_soh, "%", 1, L("Koliko prvotne kapacitete je po podatku avta še ostalo.", "How much of the original capacity is left according to the car."), Basis.SOH, { it.soh }),
    ENERGY(R.string.ev_energy, "kWh", 1, L("Energija, ki je trenutno v bateriji.", "Energy currently in the battery."), read = { it.energyKwh }),
    CAPACITY(R.string.ev_capacity, "Ah", 1, L("Kapaciteta baterije, kot jo pozna krmilnik. Z leti počasi pada.", "Battery capacity as known by the control unit. It slowly falls over the years."), read = { it.capacityAh }),
    RESISTANCE(R.string.hyb_resistance, "mΩ", 0, L("Koliko se baterija upira toku. Z leti in v mrazu zraste, zato ima baterija manj moči.", "How much the battery resists current. It grows with age and cold, so the battery has less power."), Basis.RESISTANCE, { it.resistanceMilliOhm }),
}
