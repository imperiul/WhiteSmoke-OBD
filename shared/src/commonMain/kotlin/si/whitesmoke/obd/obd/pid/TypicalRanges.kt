package si.whitesmoke.obd.obd.pid

import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import kotlin.math.roundToInt

/** Kje je vrednost glede na običajno območje (FS-PID-07). */
enum class RangeStatus { BELOW, IN, ABOVE }

/**
 * Običajne vrednosti za orientacijo (FS-PID-06): ogret motor, osebno vozilo, od prostega teka do zmerne vožnje.
 * So okvirne – posamezna vozila lahko delujejo zunaj teh meja povsem brezhibno. Kjer izrecne vrednosti ni, se
 * uporabi območje »normalno« iz [PidDef.zones].
 */
object TypicalRanges {

    private val explicit: Map<Int, ClosedFloatingPointRange<Double>> = buildMap {
        put(0x04, 15.0..60.0)
        put(0x05, 85.0..105.0)
        for (k in listOf(0x06, 0x08)) put(k, -10.0..10.0)
        for (k in listOf(0x07, 0x09)) put(k, -8.0..8.0)
        put(0x0A, 250.0..400.0)
        put(0x0B, 25.0..250.0)
        put(PidKeys.RPM, 700.0..3000.0)
        put(0x0E, 5.0..35.0)
        put(0x0F, -10.0..50.0)
        put(0x10, 2.0..50.0)
        put(0x22, 250.0..400.0)
        put(0x23, 25000.0..180000.0)
        put(0x2C, 0.0..60.0)
        put(0x33, 85.0..103.0)
        for (k in 0x3C..0x3F) put(k, 300.0..850.0)
        put(0x42, 13.5..14.7)
        put(0x44, 0.85..1.05)
        put(0x59, 25000.0..200000.0)
        put(0x5C, 90.0..120.0)
        put(0x5E, 0.5..15.0)
        put(0x9D, 0.1..5.0)
        put(0x9E, 20.0..800.0)
        put(0xA2, 2.0..80.0)
        put(PidKeys.ADAPTER_VOLTAGE, 12.4..14.7)
        for (k in 0x55..0x58) put(k, -5.0..5.0)
        // večvrednostni
        for (i in 0..1) put(PidKeys.sub(0x67, i), 85.0..105.0)
        for (i in 0..1) put(PidKeys.sub(0x68, i), -10.0..60.0)
        for (i in 0..1) put(PidKeys.sub(0x77, i), 20.0..60.0)
        for (i in 0..3) put(PidKeys.sub(0x70, i), 100.0..250.0)
        for (i in 0..1) put(PidKeys.sub(0x6F, i), 90.0..102.0)
        for (i in 0..1) put(PidKeys.sub(0x74, i), 20000.0..220000.0)
        for (pid in listOf(0x75, 0x76)) {
            put(PidKeys.sub(pid, 0), -10.0..40.0)
            put(PidKeys.sub(pid, 1), 30.0..180.0)
            put(PidKeys.sub(pid, 2), 300.0..900.0)
            put(PidKeys.sub(pid, 3), 200.0..750.0)
        }
        for (pid in listOf(0x78, 0x79)) for (i in 0..3) put(PidKeys.sub(pid, i), 250.0..850.0)
        for (i in 0..1) put(PidKeys.sub(0x73, i), 100.0..250.0)
        put(PidKeys.sub(0x7A, 0), 0.0..15.0)
        put(0x7C, 200.0..650.0)
        put(PidKeys.sub(0x7C, 1), 200.0..650.0)
        put(PidKeys.sub(0x83, 0), 50.0..800.0)
        put(PidKeys.sub(0x83, 1), 0.0..50.0)
        for (i in 0..1) put(PidKeys.sub(0x6D, i), 25000.0..200000.0)
        put(PidKeys.sub(0x6B, 0), 80.0..300.0)
        for (i in 0 until 8) {
            put(PidKeys.sub(0x14 + i, 0), 0.1..0.9)
            put(PidKeys.sub(0x14 + i, 1), -10.0..10.0)
        }
    }

    /** Splošno običajno območje ali null, če ga ni smiselno podati (npr. hitrost, nivo goriva). */
    fun of(def: PidDef): ClosedFloatingPointRange<Double>? {
        explicit[def.key]?.let { return it }
        var from = def.min
        for (z in def.zones) {
            if (z.zone == Zone.NORMAL) {
                val to = minOf(z.below, def.max)
                return if (to > from) from..to else null
            }
            from = maxOf(from, z.below)
        }
        return null
    }

    /**
     * Običajno območje, prilagojeno vozilu (FS-VOZ-04): gorivo, turbo, prostornina, prosti tek, rdeče polje in tlak
     * polnjenja spremenijo meje parametrov, na katere vplivajo. Za ostale ostane splošna meja. null = ni smiselne meje
     * (npr. tlak turba pri motorju brez turba).
     */
    fun of(def: PidDef, spec: VehicleSpec?, year: Int? = null): ClosedFloatingPointRange<Double>? {
        val base = of(def)
        if (spec == null || spec.isEmpty) return base
        val v = VehicleProfile(spec, year)
        return adapt(def.key, base, v)
    }

    /** true, če je meja za ta parameter prilagojena podatkom vozila */
    fun isAdapted(def: PidDef, spec: VehicleSpec?, year: Int? = null): Boolean =
        spec != null && !spec.isEmpty && of(def, spec, year) != of(def)

    fun status(value: Double, range: ClosedFloatingPointRange<Double>): RangeStatus = when {
        value < range.start -> RangeStatus.BELOW
        value > range.endInclusive -> RangeStatus.ABOVE
        else -> RangeStatus.IN
    }

    /** Izpeljane lastnosti vozila; manjkajoče vrednosti se ocenijo iz goriva. */
    private class VehicleProfile(s: VehicleSpec, val year: Int?) {
        val fuel = s.fuel
        val diesel = fuel == FuelType.DIESEL
        val hybrid = fuel == FuelType.HYBRID
        val petrolLike = fuel == FuelType.PETROL || fuel == FuelType.GAS || hybrid
        /** dizli po letu 2000 imajo praktično vsi turbo */
        val turbo: Boolean? = s.turbo ?: if (diesel && (year == null || year >= 2000)) true else null
        val disp = s.displacementL
        val idle: Double? = s.idleRpm ?: when {
            hybrid -> null
            diesel -> 800.0
            fuel == FuelType.UNKNOWN -> null
            disp != null && disp >= 3.0 -> 650.0
            else -> 750.0
        }
        val red: Double? = s.redlineRpm ?: when {
            diesel -> 4500.0
            hybrid -> 5500.0
            petrolLike -> 6500.0
            else -> null
        }
        val boostBar: Double = s.maxBoostBar ?: if (diesel) 1.3 else 1.0
    }

    private fun r50(x: Double) = (x / 50).roundToInt() * 50.0

    private fun adapt(key: Int, base: ClosedFloatingPointRange<Double>?, v: VehicleProfile): ClosedFloatingPointRange<Double>? {
        val coolants = setOf(0x05, PidKeys.sub(0x67, 0), PidKeys.sub(0x67, 1))
        val boosts = (0..3).map { PidKeys.sub(0x70, it) }.toSet()
        val rails = setOf(0x23, 0x59, PidKeys.sub(0x6D, 0), PidKeys.sub(0x6D, 1))
        val egts = (0..3).flatMap { listOf(PidKeys.sub(0x78, it), PidKeys.sub(0x79, it)) }.toSet()
        return when {
            key == PidKeys.RPM -> {
                // od malo pod prostim tekom do zmerne vožnje (~55 % rdečega polja)
                val lo = if (v.hybrid) 0.0 else v.idle?.let { r50(it - 150) } ?: base?.start ?: return base
                val hi = v.red?.let { r50(it * 0.55) } ?: base?.endInclusive ?: return base
                lo..hi
            }
            key == 0x04 -> if (v.diesel) 10.0..70.0 else base
            key in coolants -> when { v.hybrid -> 40.0..100.0; v.diesel -> 80.0..100.0; else -> base }
            key == 0x5C -> when { v.hybrid -> 40.0..115.0; v.diesel -> 85.0..115.0; else -> base }
            key == 0x0B -> {
                // absolutni tlak v sesalnem kolektorju: bencin z loputo ima podtlak, dizel ne
                val top = if (v.turbo == true) 101.0 + v.boostBar * 100 else 103.0
                when { v.diesel -> 95.0..top; v.petrolLike -> 25.0..top; else -> base }
            }
            key in boosts -> if (v.turbo == false) null else 95.0..(111.0 + v.boostBar * 100)
            key == PidKeys.sub(0x74, 0) || key == PidKeys.sub(0x74, 1) -> if (v.turbo == false) null else base
            key == 0x10 -> v.disp?.let { d ->
                val lo = if (v.diesel) 3.5 * d else 1.3 * d
                val hi = if (v.turbo == true) 25.0 * d else 15.0 * d
                lo..hi
            } ?: base
            key == 0x5E -> v.disp?.let { d -> (if (v.diesel) 0.25 * d else 0.4 * d)..(6.0 * d) } ?: base
            key == 0x0A || key == 0x22 -> if (v.diesel) null else base
            key in rails -> when {
                v.diesel -> 25000.0..(if ((v.year ?: 2010) >= 2010) 200000.0 else 160000.0)
                v.petrolLike -> 3000.0..20000.0
                else -> base
            }
            key == 0x44 -> when { v.diesel -> 1.2..4.0; v.petrolLike -> 0.85..1.05; else -> base }
            key in 0x3C..0x3F -> when { v.diesel -> 150.0..550.0; v.petrolLike -> 300.0..850.0; else -> base }
            key in egts -> when { v.diesel -> 150.0..650.0; v.petrolLike -> 250.0..850.0; else -> base }
            key == 0x0E -> if (v.diesel) null else base
            key == 0x42 || key == PidKeys.ADAPTER_VOLTAGE -> if (v.hybrid) 13.0..14.8 else base
            else -> base
        }
    }
}
