package si.whitesmoke.obd.measure

import si.whitesmoke.obd.data.FuelType

/**
 * Potovalni računalnik (FS-POT-01; po zgledu Torque / inCarDoc): prevožena pot (∫v dt), čas vožnje, povprečna
 * hitrost, porabljeno gorivo in poraba (L/100 km). Gorivo iz PID 5E (L/h), sicer pri bencinu ocena iz pretoka zraka
 * (MAF, stehiometrično razmerje 14,7 : 1, gostota 0,745 kg/L). Pri dizlu brez PID 5E poraba ni na voljo
 * (razmerje zrak/gorivo se pri dizlu močno spreminja). Vse informativno.
 */
class TripComputer(private val petrolEstimate: Boolean) {

    data class State(
        val distanceKm: Double = 0.0,
        val drivingS: Double = 0.0,
        val fuelL: Double? = null,
        /** trenutna poraba: L/100 km med vožnjo, sicer null */
        val instantL100: Double? = null,
        /** trenutna poraba v L/h (tudi v prostem teku) */
        val instantLph: Double? = null,
        val fuelEstimated: Boolean = false,
        /** vožnja z ugasnjenim motorjem (hibrid, FS-POT-02): čas in pot, ko se avto pelje, vrtljaji pa so pod 100 */
        val evS: Double = 0.0,
        val evKm: Double = 0.0,
        /** čas vožnje, ko so bili vrtljaji znani (osnova za delež) */
        val rpmDrivingS: Double = 0.0,
    ) {
        /** delež časa vožnje brez motorja v %; null, dokler ni vsaj pol minute vožnje z znanimi vrtljaji */
        val evSharePct: Double? get() = if (rpmDrivingS >= 30) evS / rpmDrivingS * 100 else null
        val avgKmh: Double? get() = if (drivingS > 10) distanceKm / (drivingS / 3600) else null
        val avgL100: Double? get() = if (fuelL != null && distanceKm > 0.5) fuelL / distanceKm * 100 else null
    }

    companion object {
        /**
         * Ali se poraba sme oceniti iz pretoka zraka: le pri bencinu. [set] = gorivo iz profila, [pid51] = gorivo po
         * krmilniku, [diesel] = vrsta motorja po krmilniku (PID 01). Če ni znano nič, ocene ni – raje nič kot izmišljeno.
         */
        fun canEstimate(set: FuelType?, pid51: Int?, diesel: Boolean?): Boolean = when {
            diesel == true -> false
            pid51 != null && pid51 != 0 -> pid51 == 1 || pid51 == 9 || pid51 == 17
            set != null && set != FuelType.UNKNOWN -> set == FuelType.PETROL || set == FuelType.HYBRID
            else -> diesel == false
        }
    }

    var state = State(); private set
    private var lastT: Double? = null
    private var lastKmh: Double? = null
    private var lastLph: Double? = null

    /** litri na uro iz PID 5E ali (bencin) iz MAF v g/s */
    fun lph(fuelRate: Double?, mafGs: Double?): Pair<Double, Boolean>? = when {
        fuelRate != null -> fuelRate to false
        mafGs != null && petrolEstimate -> mafGs * 3600 / 14.7 / 745 to true
        else -> null
    }

    fun feed(tMs: Double, kmh: Double?, fuelRate: Double?, mafGs: Double?, rpm: Double? = null): State {
        val l = lph(fuelRate, mafGs)
        val prevT = lastT
        var s = state
        if (prevT != null && tMs > prevT) {
            val dt = ((tMs - prevT) / 1000).coerceAtMost(10.0) // vrzel v podatkih ne šteje kot vožnja
            if (kmh != null) {
                val v0 = lastKmh ?: kmh
                val km = (v0 + kmh) / 2 * dt / 3600
                s = s.copy(distanceKm = s.distanceKm + km, drivingS = s.drivingS + if (kmh > 1) dt else 0.0)
                if (rpm != null && kmh > 1) {
                    val off = rpm < 100
                    s = s.copy(rpmDrivingS = s.rpmDrivingS + dt, evS = s.evS + if (off) dt else 0.0, evKm = s.evKm + if (off) km else 0.0)
                }
            }
            if (l != null) {
                val f0 = lastLph ?: l.first
                s = s.copy(fuelL = (s.fuelL ?: 0.0) + (f0 + l.first) / 2 * dt / 3600, fuelEstimated = s.fuelEstimated || l.second)
            }
        }
        s = s.copy(
            instantLph = l?.first,
            instantL100 = if (l != null && kmh != null && kmh > 5) l.first / kmh * 100 else null,
        )
        lastT = tMs; if (kmh != null) lastKmh = kmh; if (l != null) lastLph = l.first
        state = s
        return s
    }

    fun reset() { state = State(); lastT = null; lastKmh = null; lastLph = null }
}
