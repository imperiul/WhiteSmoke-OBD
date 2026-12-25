package si.whitesmoke.obd.sim

/**
 * Izmišljene okvare za preizkus diagnoze (FS-DEM-04): simulator pokaže znake okvare v živih podatkih in shrani kode
 * napak, kot bi jih pravo vozilo. Tako se preveri, ali aplikacija sama poveže kode in meritve v pravilen sklep.
 */
enum class Fault {
    NONE,
    /** dizel: šoba enega valja izven tolerance – motor rahlo cuka, v prostem teku nihajo obrati; Toyota prižge še VSC/ABS */
    INJECTOR,
    /** dizel: šoba pušča – valj slabo dela, v vodu ni dovolj tlaka goriva (Toyota P1238 + P0093) */
    INJECTOR_LEAK,
    /** alternator ne polni: napetost med vožnjo pod 12,5 V in pada */
    ALTERNATOR,
    /** termostat obstal odprt: motor se med vožnjo ne ogreje čez ~66 °C */
    THERMOSTAT,
    /** puščanje zraka za merilnikom zraka: revna mešanica v prostem teku, pod obremenitvijo skoraj normalna */
    VACUUM_LEAK,
    /** iztrošen katalizator: lambda sonda za katalizatorjem niha kot sonda pred njim */
    CATALYST,
    /** puščanje polnilnega zraka (cev turbine): pod polno obremenitvijo premalo tlaka */
    BOOST_LEAK,
    /** zamašen filter delcev: velik diferenčni tlak že v prostem teku */
    DPF_CLOGGED,
    ;

    companion object {
        fun of(name: String?): Fault = entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: NONE
    }
}
