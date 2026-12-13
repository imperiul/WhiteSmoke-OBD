package si.whitesmoke.obd.obd.ev

import si.whitesmoke.obd.data.FuelType

/** Kaj naj se bere za to vozilo: znamka + pogon. */
data class HvChoice(val family: HvFamily, val electric: Boolean, val manual: Boolean = false) {
    val variants: List<HvVariant> get() = family.variants(electric)
    val toyota: Boolean get() = family == HvFamily.TOYOTA
}

/** Izbira vira naprednih podatkov (FS-EV-04): ročna nastavitev vozila, sicer znamka iz VIN ali profila in pogon. */
object HvChooser {
    const val OFF = "OFF"

    /**
     * [setting] = null (samodejno), [OFF] ali ime [HvFamily]; [toyotaOn] = stara nastavitev »Toyota / Lexus hibrid«;
     * [socPid] = vozilo podpira standardni PID napolnjenosti baterije (5B), torej gre za hibrid ali električno.
     */
    fun choose(make: String?, fuel: FuelType, setting: String?, toyotaOn: Boolean, demo: Boolean, socPid: Boolean): HvChoice? {
        if (setting == OFF) return null
        val electric = fuel == FuelType.ELECTRIC
        HvFamily.entries.firstOrNull { it.name == setting }?.let {
            return HvChoice(it, electric || (fuel == FuelType.UNKNOWN && it.hybrid.isEmpty() && it.electric.isNotEmpty()), manual = true)
        }
        if (fuel == FuelType.DIESEL) return null
        // demo: simulator pozna Toyotin hibrid in električno vozilo v zapisu Hyundai / Kia
        if (demo) return if (electric) HvChoice(HvFamily.HYUNDAI_KIA, true) else HvChoice(HvFamily.TOYOTA, false)
        val family = HvFamily.of(make)
        if (electric) return HvChoice(family?.takeIf { it.knows(true) } ?: HvFamily.OTHER, true)
        if (family == HvFamily.TOYOTA || (family == null && toyotaOn)) return HvChoice(HvFamily.TOYOTA, false)
        if (fuel == FuelType.HYBRID || (fuel == FuelType.UNKNOWN && socPid)) {
            // pri neznanem pogonu znamka, ki pozna le električna vozila (npr. Volvo, Renault), pomeni električno
            val known = family?.takeIf { it.knows(false) }
            if (known != null) return HvChoice(known, false)
            if (fuel == FuelType.UNKNOWN && family?.knows(true) == true) return HvChoice(family, true)
            return HvChoice(HvFamily.OTHER, false)
        }
        return null
    }

    private val rearModels = Regex("ioniq ?[56]|ev[69]|gv60|mg ?4|seal\\b", RegexOption.IGNORE_CASE)

    /** Ali slika pokaže motor zadaj (le za lepši prikaz; pri štirikolesnem pogonu poganjata obe osi). */
    fun rearMotor(variant: HvVariant?, model: String?): Boolean = variant?.rearMotor == true || (model != null && rearModels.containsMatchIn(model))
}
