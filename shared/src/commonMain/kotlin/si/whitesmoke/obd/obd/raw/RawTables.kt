package si.whitesmoke.obd.obd.raw

// USTVARJENO samodejno – ne urejaj ročno.
// Vir: OBDb (https://github.com/OBDb), licenca CC BY-SA 4.0 (https://creativecommons.org/licenses/by-sa/4.0/). Podatki so združeni
// po skupinah znamk, pretvorjeni v metrične enote in zapisani v drugi obliki. TA DATOTEKA je zato pod licenco CC BY-SA 4.0,
// ne pod Apache 2.0 kot ostala koda (glej NOTICE).

internal object RawTables {
    val units = listOf("mV", "%", "A", "V", "°C", "Ah", "km", "#off|on", "", "kPa", "s", "mm", "bar", "?", "l", "°", "km/h", "rpm", "g", "kΩ", "Nm", "min", "ms", "mA", "mg/st", "#no|yes", "m/s²", "kg/h", "g/l", "h", "W", "kWh", "kW", "Ω", "m", "#on|off", "g/s", "#yes|no", "l/h", "cm", "mΩ", "rad", "kWh/100 km", "Hz", "MΩ", "m/s")
    val maps: List<String> get() = RawData6.MAPS_0.lines()
    val data: Map<String, List<String>> = mapOf(
        "HONDA" to listOf(RawData0.HONDA_0),
        "AIWAYS" to listOf(RawData0.AIWAYS_0),
        "STELLANTIS" to listOf(RawData0.STELLANTIS_0, RawData0.STELLANTIS_1),
        "VAG" to listOf(RawData0.VAG_0, RawData0.VAG_1, RawData1.VAG_2, RawData1.VAG_3),
        "BMW" to listOf(RawData1.BMW_0, RawData1.BMW_1),
        "BYD" to listOf(RawData1.BYD_0),
        "GM" to listOf(RawData1.GM_0),
        "CHANGAN" to listOf(RawData2.CHANGAN_0),
        "RENAULT" to listOf(RawData2.RENAULT_0, RawData2.RENAULT_1),
        "TOYOTA" to listOf(RawData2.TOYOTA_0, RawData2.TOYOTA_1, RawData2.TOYOTA_2),
        "NISSAN" to listOf(RawData3.NISSAN_0),
        "FISKER" to listOf(RawData3.FISKER_0),
        "FORD" to listOf(RawData3.FORD_0),
        "GAC" to listOf(RawData3.GAC_0),
        "HK" to listOf(RawData3.HK_0, RawData3.HK_1),
        "HAVAL" to listOf(RawData4.HAVAL_0),
        "JLR" to listOf(RawData4.JLR_0),
        "VOLVO" to listOf(RawData4.VOLVO_0),
        "MG" to listOf(RawData4.MG_0),
        "MAZDA" to listOf(RawData4.MAZDA_0, RawData4.MAZDA_1),
        "MERCEDES" to listOf(RawData5.MERCEDES_0),
        "MITSUBISHI" to listOf(RawData5.MITSUBISHI_0),
        "SUBARU" to listOf(RawData5.SUBARU_0),
        "SUZUKI" to listOf(RawData5.SUZUKI_0, RawData5.SUZUKI_1),
        "SMART" to listOf(RawData5.SMART_0),
    )
}
