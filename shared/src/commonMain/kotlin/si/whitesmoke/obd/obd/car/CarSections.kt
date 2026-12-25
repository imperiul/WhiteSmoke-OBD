package si.whitesmoke.obd.obd.car

/** Šest sklopov podatkov na prvi strani in na zaslonu krmilnikov (FS-KRM-08, slike potrdil lastnik 25. 12. 2026). */
enum class CarSection(val groups: List<CarGroup>, /** najpomembnejše najprej: povzetek in prve vrstice */ val first: List<CarItem>) {
    WHEELS(listOf(CarGroup.TYRES, CarGroup.WHEELS, CarGroup.CHASSIS),
        CarItem.PRESSURES + listOf(CarItem.BRK_P, CarItem.STEER)),
    SERVICE(listOf(CarGroup.MILEAGE, CarGroup.OIL),
        listOf(CarItem.OIL_LIFE, CarItem.SERV_KM, CarItem.OIL_KM, CarItem.OIL_LPCT, CarItem.OIL_LEVEL, CarItem.HOURS, CarItem.RANGE)),
    ENGINE(listOf(CarGroup.ENGINE, CarGroup.INTAKE, CarGroup.EXHAUST, CarGroup.DPF),
        listOf(CarItem.DPF_SOOT, CarItem.DPF_KM, CarItem.MIS_ALL, CarItem.LTFT, CarItem.FUEL_L, CarItem.EGT, CarItem.EGT_1, CarItem.CHARGE_T, CarItem.FUEL_T)),
    GEARBOX(listOf(CarGroup.GEARBOX, CarGroup.HYBRID),
        listOf(CarItem.GEAR_T, CarItem.CLU_T, CarItem.CLU1_T, CarItem.CLU2_T, CarItem.HV_SOC, CarItem.HV_SOH, CarItem.HV_T, CarItem.MOT_T, CarItem.INV_T)),
    AUX(listOf(CarGroup.AUX),
        listOf(CarItem.AUX_SOC, CarItem.AUX_V, CarItem.AUX_AGE, CarItem.AUX_T)),
    CLIMATE(listOf(CarGroup.CLIMATE),
        listOf(CarItem.CABIN_T, CarItem.OUT_T, CarItem.EVA_T, CarItem.AC_P)),
    ;

    /** Česa v tem sklopu ima avto, najpomembnejše najprej. */
    fun items(d: CarData): List<CarItem> = (first + CarItem.entries.filter { it.group in groups && it !in first }).filter { it in d.seen && !it.odometer }

    fun present(d: CarData, odometers: List<Odometer>) = items(d).isNotEmpty() || (this == SERVICE && odometers.isNotEmpty())

    /** Ocena le tam, kjer jo imamo s čim utemeljiti; null = samo številke, brez sodbe. */
    enum class Verdict(val problem: Boolean) { OK(false), MATCH(false), LOW_TYRE(true), KM_DIFFER(true), OIL_SOON(true), BATTERY_LOW(true) }

    fun verdict(d: CarData, odometers: List<Odometer>): Verdict? = when (this) {
        WHEELS -> when {
            CarChecks.lowTyres(d.values).isNotEmpty() -> Verdict.LOW_TYRE
            CarItem.PRESSURES.all { it in d.values } -> Verdict.OK
            else -> null
        }
        SERVICE -> when {
            (d.values[CarItem.OIL_LIFE] ?: 100.0) <= CarChecks.OIL_LOW -> Verdict.OIL_SOON
            CarChecks.mileage(odometers).state == CarChecks.Mileage.DIFFERENT -> Verdict.KM_DIFFER
            CarChecks.mileage(odometers).state == CarChecks.Mileage.MATCH -> Verdict.MATCH
            else -> null
        }
        AUX -> d.values[CarItem.AUX_SOC]?.let { if (it < CarChecks.AUX_LOW) Verdict.BATTERY_LOW else Verdict.OK }
        else -> null
    }

    companion object {
        /** Sklopi, ki jih avto ima; sklop s težavo je prvi. */
        fun ordered(d: CarData, odometers: List<Odometer>): List<CarSection> =
            entries.filter { it.present(d, odometers) }.sortedByDescending { it.verdict(d, odometers)?.problem == true }
    }
}
