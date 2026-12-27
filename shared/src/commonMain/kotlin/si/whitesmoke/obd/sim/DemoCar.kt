package si.whitesmoke.obd.sim

/**
 * Izmišljena demo vozila za preizkus prikaza pri različnih znamkah in pogonih (FS-DEM-03). VIN-i so izmišljeni
 * (zaporedna številka 000001) in služijo le temu, da aplikacija prepozna znamko kot pri pravem vozilu.
 *
 * [MIXED] je dosedanji demo, ki odgovarja na vse hkrati (bencinski turbo, Toyotin hibrid, električno vozilo Kia,
 * naprave) – za preizkuse vseh zaslonov naenkrat. Ostala vozila se obnašajo kot pravi avtomobil ene znamke.
 */
enum class DemoCar(
    val vin: String?,
    /** odgovor na ATDPN: A6 = CAN 11 bit, A3 = ISO 9141-2 (starejši avto brez CAN) */
    val protocol: String,
    val toyota: Boolean = false,
    val ev: Boolean = false,
    val body: Boolean = false,
    /** koda goriva za PID 0x51 ali null, če je vozilo ne pošlje */
    val fuelCode: Int? = null,
    val pids: Set<Int>,
    /** motor na kompresijski vžig (PID 01, bajt B, bit 3) – tudi pri vozilih, ki PID 51 ne pošljejo */
    val diesel: Boolean = fuelCode == 4,
    /** hibrid Toyota / Lexus pred TNGA: krmilnik 7E2 z Mode 21 namesto 7D2 z Mode 22 */
    val olderHybrid: Boolean = false,
) {

    MIXED(VehicleSimulator.DEMO_VIN, "A6", toyota = true, ev = true, body = true, pids = TURBO_PETROL),
    /** bencinski turbo (Volkswagen Golf 1.5 TSI) – naprav VW aplikacija ne pozna */
    PETROL("WVWZZZAUZPW000001", "A6", fuelCode = 1, pids = TURBO_PETROL + 0x51),
    /** dizel s filtrom delcev in AdBlue (Peugeot 308 1.5 BlueHDi) */
    DIESEL("VF3DEMYHZRS000001", "A6", fuelCode = 4, pids = DIESEL_PIDS),
    /** Toyotin hibrid (Corolla 1.8 Hybrid) – brez turba */
    HYBRID("SB1DEMXE0RE000001", "A6", toyota = true, fuelCode = 17, pids = NA_PETROL + setOf(0x51, 0x5B)),
    /** električno vozilo (Kia e-Niro) – brez motorja z notranjim izgorevanjem */
    EV("KNADEMXE0RE000001", "A6", ev = true, body = true, fuelCode = 8, pids = setOf(0x01, 0x0D, 0x31, 0x33, 0x42, 0x46, 0x51, 0x5B, 0xA6)),
    /** Lexus CT 200h (2011): hibrid starejše generacije s kodama zavor C1214 in C1253 (primer lastnika, 27. 12. 2026) */
    CT200H("JTHDEMXE0B0000001", "A6", toyota = true, fuelCode = 17, pids = NA_PETROL + setOf(0x51, 0x5B), olderHybrid = true),
    /** Toyota Avensis 2.2 D-4D (2009): dizel brez AdBlue, Toyotini krmilniki (ABS/VSC) berljivi */
    AVENSIS("SB1BR56L09E000001", "A6", toyota = true, fuelCode = 4, pids = DIESEL_PIDS - setOf(0x85, 0x8B, 0x65)),
    /** star bencinar brez CAN in brez VIN (Opel Astra 2003) s poceni adapterjem */
    OLD(null, "A3", pids = setOf(0x01, 0x04, 0x05, 0x06, 0x07, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x11, 0x14, 0x15)),
    /** dizel Euro 5 brez AdBlue (Ford Focus 1.6 TDCi 2012), ki PID 51 ne pošlje – gorivo le iz PID 01 */
    FORD_DIESEL("WF0DEMXE0CE000001", "A6", fuelCode = null, diesel = true, pids = DIESEL_PIDS - setOf(0x51, 0x85, 0x8B, 0x65)),
    /** polni hibrid druge znamke (Hyundai Ioniq Hybrid) – brez Toyotinih krmilnikov */
    HYUNDAI_HYBRID("KMHDEMXE0KU000001", "A6", fuelCode = 17, pids = NA_PETROL + setOf(0x51, 0x5B)),
    /** priključni hibrid (Mitsubishi Outlander PHEV) */
    PHEV("JMBDEMXE0JZ000001", "A6", fuelCode = 16, pids = NA_PETROL + setOf(0x51, 0x5B)),
    /** blagi hibrid 12 V (Suzuki Swift 1.2 SHVS) – krmilnik sporoča bencin */
    MILD_HYBRID("TSMDEMXE0LB000001", "A6", fuelCode = 1, pids = NA_PETROL + 0x51),
    /** električno vozilo brez znanega kataloga (Renault Zoe) – le standardni podatki */
    RENAULT_EV("VF1DEMXE0ME000001", "A6", fuelCode = 8, pids = setOf(0x01, 0x0D, 0x33, 0x42, 0x46, 0x51, 0x5B, 0xA6)),
    /** bencin + plin (Dacia Duster 1.0 TCe LPG) */
    LPG("UU1DEMXE0NA000001", "A6", fuelCode = 12, pids = TURBO_PETROL + 0x51),
    ;

    /** električno vozilo brez motorja z notranjim izgorevanjem */
    val electric: Boolean get() = fuelCode == 8

    companion object {
        fun of(name: String?): DemoCar = entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MIXED
    }
}

private val NA_PETROL = setOf(
    0x01, 0x04, 0x05, 0x06, 0x07, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F, 0x10, 0x11, 0x1F, 0x21, 0x2F, 0x31, 0x33,
    0x3C, 0x42, 0x44, 0x46, 0x49, 0xA6,
)
private val TURBO_PETROL = NA_PETROL + setOf(0x5C, 0x5E, 0x67, 0x68, 0x70, 0x73, 0x74, 0x75, 0x77, 0x78, 0xA4, 0x61, 0x62, 0x63, 0x8E)
private val DIESEL_PIDS = setOf(
    0x01, 0x04, 0x05, 0x0B, 0x0C, 0x0D, 0x0F, 0x10, 0x11, 0x1F, 0x21, 0x23, 0x2C, 0x2F, 0x31, 0x33, 0x42, 0x46,
    0x49, 0x51, 0x5E, 0x65, 0x67, 0x68, 0x70, 0x74, 0x78, 0x7A, 0x7C, 0x85, 0x8B, 0xA6, 0x61, 0x62, 0x63,
)
