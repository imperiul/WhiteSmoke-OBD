package si.whitesmoke.obd.obd.vin

import si.whitesmoke.obd.platform.currentYear

import si.whitesmoke.obd.i18n.L

/** Podatki, razbrani iz VIN (FS-VOZ-01). Proizvajalec je le podatek iz VIN – brez logotipov (CLAUDE.md §8). */
data class VinInfo(
    val vin: String,
    /** proizvajalec po kodi WMI (prvi trije znaki) ali null, če ni v vgrajenem seznamu */
    val make: String?,
    val country: L?,
    /** modelno leto po 10. znaku ali null */
    val modelYear: Int?,
)

/**
 * Razčlenitev VIN brez interneta (ISO 3779). Seznam WMI je okrnjen na pogoste znamke v Evropi; za neznane se
 * prikaže samo VIN in država.
 */
object VinDecoder {

    private val allowed = ('0'..'9') + ('A'..'Z').filter { it != 'I' && it != 'O' && it != 'Q' }

    private val wmi: Map<String, String> = mapOf(
        "WVW" to "Volkswagen", "WV1" to "Volkswagen", "WV2" to "Volkswagen", "VWV" to "Volkswagen",
        "WAU" to "Audi", "WUA" to "Audi", "TRU" to "Audi",
        "WBA" to "BMW", "WBS" to "BMW", "WBY" to "BMW", "WMW" to "MINI",
        "WDB" to "Mercedes-Benz", "WDD" to "Mercedes-Benz", "W1K" to "Mercedes-Benz", "WDF" to "Mercedes-Benz",
        "W1V" to "Mercedes-Benz", "WME" to "smart",
        "WP0" to "Porsche", "WP1" to "Porsche",
        "W0L" to "Opel", "W0V" to "Opel", "WF0" to "Ford", "1FA" to "Ford", "1FM" to "Ford",
        "TMB" to "Škoda", "VSS" to "SEAT", "VSK" to "Nissan",
        "VF1" to "Renault", "UU1" to "Dacia", "VF3" to "Peugeot", "VR3" to "Peugeot", "VF7" to "Citroën",
        "VR7" to "Citroën", "VR1" to "DS",
        "ZFA" to "Fiat", "ZAR" to "Alfa Romeo", "ZLA" to "Lancia", "ZFF" to "Ferrari", "ZHW" to "Lamborghini",
        "ZAM" to "Maserati",
        "JTD" to "Toyota", "JTE" to "Toyota", "JTM" to "Toyota", "JTN" to "Toyota", "JTH" to "Lexus",
        "SB1" to "Toyota", "VNK" to "Toyota", "NMT" to "Toyota",
        "JHM" to "Honda", "SHH" to "Honda", "JMZ" to "Mazda", "JMB" to "Mitsubishi",
        "JN1" to "Nissan", "SJN" to "Nissan", "JSA" to "Suzuki", "TSM" to "Suzuki", "JF1" to "Subaru",
        "KMH" to "Hyundai", "TMA" to "Hyundai", "NLH" to "Hyundai", "KNA" to "Kia", "KNE" to "Kia", "U5Y" to "Kia",
        "YV1" to "Volvo", "LYV" to "Volvo", "YS3" to "Saab",
        "SAL" to "Land Rover", "SAJ" to "Jaguar", "SCC" to "Lotus",
        "1G1" to "Chevrolet", "KL1" to "Chevrolet", "5YJ" to "Tesla", "LRW" to "Tesla", "XP7" to "Tesla",
        // električna vozila in športni terenci (FS-EV-04)
        "WVG" to "Volkswagen", "WA1" to "Audi", "W1N" to "Mercedes-Benz", "VXK" to "Opel", "3FM" to "Ford",
        "YSM" to "Polestar", "LPS" to "Polestar", "KM8" to "Hyundai", "LC0" to "BYD",
        "LSJ" to "MG", "SAR" to "MG", "LGX" to "BYD",
    ) + listOf(
        // javni seznam oznak WMI (pregled 25. 12. 2026); oznaka, ki jo ima več znamk, je zapisana kot skupina, dvoumne pa izpuščene
        "Acura" to "19U 19V 2HN 5J8 JH4",
        "Alfa Romeo" to "ZAS",
        "Alpine" to "VFA",
        "Aston Martin" to "SCF SD7",
        "BMW" to "3MW 4US 5UX 5YM LBV WB5 WBX",
        "BYD" to "LPE",
        "Bentley" to "SCB SJA",
        "Buick" to "1G4 2G4 3G4 5GA KL4",
        "Cadillac" to "1G6 1GY 2G6 3GY",
        "Changan" to "LS4 LS5 LS6",
        "Chery" to "LVT LVV",
        "Chevrolet" to "1GC 1GN 2G1 2GN 3G1 3GC 3GN 9BG KL7 KL8",
        "Chrysler Group" to "1C3 1C4 1C6 2C3 2C4 3C3 3C4 3C6 3C7",
        "Citroën" to "935",
        "Daihatsu" to "JDA",
        "Dodge" to "1B3 1B4 1D4 1D7 2B3 2B4 2D4 3D4",
        "Fiat" to "9BD VXF",
        "Ford" to "1FB 1FC 1FD 1FT 2FA 2FM 2FT 3FA 3FE 6FP 8AF 9BF MAJ MNB MPB NM0",
        "GMC" to "1GK 1GT 2GK 2GT 3GK 3GT",
        "GWM" to "LGW",
        "Geely" to "LB3",
        "Genesis" to "KMT KMU",
        "Honda" to "19X 1HG 2HG 2HJ 2HK 3CZ 3HG 5FN 5J6 7FA JHL LHG LUC MRH NLA SHS",
        "Hyundai" to "5NM 5NP 5NT 9BH LBE MAL NLJ",
        "Hyundai / Kia" to "3KM 3KP 5XY 7YA",
        "Infiniti" to "3PC 5N3 JNK JNR JNX SJK",
        "Isuzu" to "4S2 JAA JAB JAC MPA",
        "Iveco" to "ZCF",
        "Jaguar" to "SAD",
        "Jeep" to "1J4 1J7 1J8 ZAC",
        "Kia" to "5XX KND MZB U6Y",
        "Lada" to "XTA",
        "Lamborghini" to "ZPB",
        "Leapmotor" to "LFZ",
        "Lexus" to "2T2 58A JT6 JT8 JTJ",
        "Lincoln" to "1LN 2LM 3LN 5LM",
        "MG" to "SDP",
        "MINI" to "WMZ",
        "Maserati" to "ZN6",
        "Maxus" to "LSK",
        "Mazda" to "1YV 3MV 3MZ 4F2 7MM JM0 JM1 JM3 JM6 JM7",
        "McLaren" to "SBM",
        "Mercedes-Benz" to "4JG 55S 8AC VSA W1W WDC",
        "Mitsubishi" to "4A3 4A4 JA3 JA4 JMY ML3 MMB MMC XMC",
        "NIO" to "LJ1",
        "Nissan" to "1N4 1N6 3N1 3N6 3N8 JN6 MDH MNT",
        "Nissan / Infiniti" to "5N1 JN8",
        "Opel" to "VXE",
        "Peugeot" to "8AD 936 9V8",
        "Polestar" to "YSR",
        "Renault" to "8A1 93Y MEE X7L",
        "Rivian" to "7FC 7PD",
        "SsangYong" to "KPA KPB KPT",
        "Subaru" to "4S3 4S4 JF2 JF3",
        "Suzuki" to "JS2 JS3 MA3 MBH",
        "Tesla" to "7G2 7SA SFZ",
        "Toyota" to "2T1 2T3 3TM 3TY 4T1 4T3 4T4 5TB 5TD 5TE 5TF 5YF 9BR AHT JT2 JT3 JT4 JTF JTG JTK JTL LFM MR0 MR2 YAR",
        "Volkswagen" to "1V2 1VW 3VV 3VW 8AW 9BW AAV",
        "Volkswagen / Škoda" to "MEX XW8",
        "Volvo" to "7JD 7JR LVY YV4",
        "XPeng" to "L1N LMV",
        "smart" to "HES",
    ).flatMap { (make, codes) -> codes.split(' ').map { it to make } }

    /** Država po prvem znaku (oz. obsegu prvih dveh znakov). */
    fun country(vin: String): L? {
        val a = vin.getOrNull(0) ?: return null
        val b = vin.getOrNull(1) ?: return null
        return when (a) {
            'W' -> L("Nemčija", "Germany")
            'V' -> when (b) {
                in 'F'..'R' -> L("Francija", "France")
                in 'S'..'W' -> L("Španija", "Spain")
                in 'A'..'E' -> L("Avstrija", "Austria")
                else -> null
            }
            'Z' -> L("Italija", "Italy")
            'T' -> when (b) { in 'J'..'P' -> L("Češka", "Czech Republic"); in 'A'..'H' -> L("Švica", "Switzerland"); in 'R'..'V' -> L("Madžarska", "Hungary"); else -> null }
            'S' -> when (b) { in 'A'..'M' -> L("Združeno kraljestvo", "United Kingdom"); in 'U'..'Z' -> L("Poljska", "Poland"); else -> null }
            'Y' -> when (b) { in 'S'..'W' -> L("Švedska", "Sweden"); in 'A'..'E' -> L("Belgija", "Belgium"); else -> null }
            'U' -> if (b in '5'..'7') L("Slovaška", "Slovakia") else L("Romunija", "Romania")
            'N' -> L("Turčija", "Turkey")
            'J' -> L("Japonska", "Japan")
            'K' -> L("Južna Koreja", "South Korea")
            'L' -> L("Kitajska", "China")
            '1', '4', '5', '7' -> L("ZDA", "USA")
            '2' -> L("Kanada", "Canada")
            '3' -> L("Mehika", "Mexico")
            else -> null
        }
    }

    /**
     * Modelno leto po 10. znaku. Črke se ponovijo na 30 let – izbere se najnovejše leto, ki ni v prihodnosti
     * (dovoljeno eno leto naprej, ker modelno leto prehiteva koledarsko).
     */
    fun modelYear(vin: String, currentYear: Int = currentYear()): Int? {
        val codes = "ABCDEFGHJKLMNPRSTVWXY123456789"
        val i = codes.indexOf(vin.getOrNull(9) ?: return null)
        if (i < 0) return null
        var y = 1980 + i
        while (y + 30 <= currentYear + 1) y += 30
        return y
    }

    fun isValid(vin: String) = vin.length == 17 && vin.all { it in allowed }

    fun decode(vin: String): VinInfo = VinInfo(vin, wmi[vin.take(3)], country(vin), modelYear(vin))

    /** VIN iz sestavljenega odgovora enega krmilnika: 49 02 01 + 17 znakov. */
    fun parse(m: IntArray): String? = m.drop(3).filter { it != 0 }.map { it.toChar() }.filter { it in allowed }.take(17).joinToString("").takeIf { isValid(it) }

    /**
     * Iz odgovora na 0902 izlušči VIN. Podpira CAN (večokvirni »0:«, »1:« …, vrstica z dolžino), starejše
     * protokole (vsaka vrstica »49 02 nn …«), presledke ali brez in 11-bitne glave.
     */
    fun parseResponse(lines: List<String>): String? {
        val bytes = mutableListOf<Int>()
        for (raw in lines) {
            var hex = raw.uppercase().replace(Regex("^[0-9A-F]:\\s*"), "").replace(" ", "")
            if (hex.isEmpty() || !hex.all { it in '0'..'9' || it in 'A'..'F' }) continue
            if (hex.length == 3) continue // dolžina večokvirnega odgovora (npr. 014)
            if (hex.length % 2 == 1) hex = hex.substring(3) // 11-bitna glava (7E8)
            var b = hex.chunked(2).map { it.toInt(16) }
            val idx = (0 until b.size - 1).firstOrNull { b[it] == 0x49 && b[it + 1] == 0x02 }
            if (idx != null) b = b.drop(idx + 3) // 49 02 + število/zaporedna številka
            bytes += b
        }
        val chars = bytes.filter { it != 0 }.map { it.toChar() }
        if (chars.isEmpty()) return null
        val vin = chars.filter { it in allowed }.take(17).joinToString("")
        return vin.takeIf { isValid(it) }
    }
}
