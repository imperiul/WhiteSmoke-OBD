package si.whitesmoke.obd.data

import si.whitesmoke.obd.obd.monitor.MonitorTest
import si.whitesmoke.obd.obd.monitor.MonitorTests

/**
 * Podatki vozila, ki jih aplikacija razbere iz vozila samega – brez interneta in brez vpisovanja (FS-VOZ-10, od
 * 2.1.4). Le dejstva, ki jih vozilo sporoči ali izmeri; nič se ne ugiba:
 * - gorivo iz PID 0x51 ali vrste motorja v PID 0x01 (dizel),
 * - turbo, če vozilo pozna senzorje turbine ali je bil izmerjen nadtlak v sesalnem kolektorju,
 * - število valjev iz samopreverjanj izpadov vžiga po valjih (Mode 06),
 * Vrtljaji prostega teka se namenoma ne učijo iz vozila: pokvarjen motor bi si tako nastavil napačno normalo in
 * okvara bi ostala skrita.
 */
object SpecFromCar {
    /** PID-i, ki jih pošiljajo le motorji s turbo polnilnikom (krmiljenje polnjenja, turbina, tlak/temp. polnjenja) */
    val TURBO_PIDS = setOf(0x6F, 0x70, 0x74, 0x75, 0x76, 0x77)

    /** izmerjen nadtlak nad zračnim tlakom (kPa), ki ga motor brez turba ne more doseči */
    const val BOOST_EVIDENCE_KPA = 20.0

    data class Facts(
        val fuelCode: Int? = null,
        val diesel: Boolean? = null,
        val supported: Set<Int> = emptySet(),
        val monitor: List<MonitorTest> = emptyList(),
        /** največji izmerjen nadtlak (MAP − zračni tlak) v kPa ali null */
        val maxBoostKpa: Double? = null,
    )

    fun fuel(f: Facts): FuelType = FuelType.ofPid51(f.fuelCode).takeIf { it != FuelType.UNKNOWN }
        ?: if (f.diesel == true) FuelType.DIESEL else FuelType.UNKNOWN

    fun turbo(f: Facts): Boolean? = when {
        f.supported.any { it in TURBO_PIDS } -> true
        (f.maxBoostKpa ?: 0.0) > BOOST_EVIDENCE_KPA -> true
        else -> null // ni dokaza – motor brez turba ali vozilo podatka ne pošilja; ne trdimo »brez turba«
    }

    fun cylinders(f: Facts): Int? = f.monitor.mapNotNull { MonitorTests.misfireCylinder(it.mid) }.maxOrNull()?.takeIf { it in 2..12 }

    /**
     * Dopolni podatke vozila: izpolni le prazna polja, vpisa uporabnika ali podatkov iz registra nikoli ne prepiše.
     * Vrne null, če ni nič novega.
     */
    fun merge(old: VehicleSpec?, f: Facts): VehicleSpec? {
        val base = old ?: VehicleSpec(source = SOURCE)
        val fuel = fuel(f)
        val turbo = turbo(f)
        val cyl = cylinders(f)
        val next = base.copy(
            fuel = if (base.fuel == FuelType.UNKNOWN) fuel else base.fuel,
            turbo = base.turbo ?: turbo?.takeIf { fuel != FuelType.ELECTRIC },
            cylinders = base.cylinders ?: cyl,
        )
        return next.takeIf { it != base && !(old == null && next.copy(source = null) == VehicleSpec()) }
    }

    /** oznaka vira »iz vozila« (FS-VOZ-10) */
    const val SOURCE = "car"
}
