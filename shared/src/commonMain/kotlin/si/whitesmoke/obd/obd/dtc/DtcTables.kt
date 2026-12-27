package si.whitesmoke.obd.obd.dtc

// USTVARJENO samodejno – ne urejaj ročno. Pomeni kod napak: zbirka Wal33D/dtc-database (licenca MIT, © 2024 Waleed Judah,
// glej NOTICE); Toyota / Lexus dopolnjena z lastnimi kratkimi opisi po javno dostopni servisni dokumentaciji.

/** Kosi besedila po skupinah znamk; razberejo se šele ob prvi uporabi. */
internal object DtcTables {
    val groups: Map<String, List<String>> = mapOf(
        "GENERIC" to listOf(DtcData0.GENERIC_0, DtcData0.GENERIC_1, DtcData0.GENERIC_2, DtcData0.GENERIC_3, DtcData0.GENERIC_4, DtcData1.GENERIC_5, DtcData1.GENERIC_6, DtcData1.GENERIC_7, DtcData1.GENERIC_8),
        "FORD" to listOf(DtcData1.FORD_0),
        "GM" to listOf(DtcData2.GM_0),
        "VAG" to listOf(DtcData2.VAG_0),
        "VAG_MORE" to listOf(DtcData6.VAG_MORE_0),
        "BMW" to listOf(DtcData2.BMW_0),
        "MAZDA" to listOf(DtcData2.MAZDA_0),
        "JAGUAR" to listOf(DtcData2.JAGUAR_0),
        "CHRYSLER" to listOf(DtcData3.CHRYSLER_0),
        "HONDA" to listOf(DtcData3.HONDA_0),
        "SUBARU" to listOf(DtcData3.SUBARU_0),
        "HK" to listOf(DtcData3.HK_0),
        "NISSAN" to listOf(DtcData3.NISSAN_0),
        "TOYOTA" to listOf(DtcData4.TOYOTA_0),
        "MITSUBISHI" to listOf(DtcData4.MITSUBISHI_0),
        "MERCEDES" to listOf(DtcData4.MERCEDES_0),
        "SUZUKI" to listOf(DtcData4.SUZUKI_0),
        "MIXED" to listOf(DtcData4.MIXED_0, DtcData5.MIXED_1, DtcData5.MIXED_2),
    )
}
