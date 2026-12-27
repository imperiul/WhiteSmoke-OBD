package si.whitesmoke.obd.health

import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.obd.toyota.ToyotaEcu

/** Sistemi vozila, kot jih pozna voznik (FS-HLT-07) – namesto tehničnih oznak. */
enum class CarSystem { ENGINE, EXHAUST, COOLING, CHARGING, GEARBOX, HYBRID, BRAKES, AIRBAGS, BODY }

/**
 * Stanje enega sistema. [UNREAD] = napake še niso prebrane: aplikacija nikoli ne pokaže »brez napak«, če jih ni
 * prebrala. [codes] so najdene napake, [insight] najhujša ugotovitev iz živih meritev.
 */
data class SystemStatus(val system: CarSystem, val level: Level, val codes: List<String>, val insight: Insight?) {
    enum class Level { OK, UNREAD, INFO, WARN, DANGER }
}

object SystemOverview {
    /** Kateremu sistemu pripada koda napake (po skupinah SAE J2012). */
    fun systemOf(code: String): CarSystem {
        val c = code.uppercase()
        return when {
            c.startsWith("C") -> CarSystem.BRAKES
            c.startsWith("B") -> CarSystem.BODY
            c in COOLING -> CarSystem.COOLING
            c.startsWith("P0A") || c.startsWith("P0B") || c.startsWith("P0C") || c.startsWith("P0D") -> CarSystem.HYBRID
            c.startsWith("P07") || c.startsWith("P08") || c.startsWith("P09") -> CarSystem.GEARBOX
            c.startsWith("P046") -> CarSystem.ENGINE // merilnik goriva
            c.startsWith("P04") || c.startsWith("P20") || c.startsWith("P24") -> CarSystem.EXHAUST
            c.startsWith("P056") || c.startsWith("P062") -> CarSystem.CHARGING
            else -> CarSystem.ENGINE
        }
    }

    private val SAFETY = setOf(CarSystem.BRAKES, CarSystem.AIRBAGS)
    private val COOLING = setOf("P0115", "P0116", "P0117", "P0118", "P0119", "P0125", "P0126", "P0128", "P0217", "P0480", "P0481", "P0482")

    private fun systemOf(i: Insight): CarSystem? = when (i.id) {
        "coolant", "coolant-forecast", "thermostat", "trend-coolant", "trend-warmup" -> CarSystem.COOLING
        "charging", "battery", "trend-charging", "trend-battery", "car-aux" -> CarSystem.CHARGING
        "car-tyres" -> CarSystem.BRAKES
        "car-mileage" -> CarSystem.BODY
        "catalyst", "link-catalyst", "link-dpf", "dpf-regen" -> CarSystem.EXHAUST
        "link-thermostat", "link-thermostat-ok" -> CarSystem.COOLING
        "link-voltage", "link-old-voltage" -> CarSystem.CHARGING
        "link-chassis", "link-wheel", "link-brakes" -> CarSystem.BRAKES
        "link-gearbox", "link-gearbox-read" -> CarSystem.GEARBOX
        "link-hybrid" -> CarSystem.HYBRID
        "link-fan" -> CarSystem.COOLING
        "link-scr", "link-egr" -> CarSystem.EXHAUST
        // kode so prikazane posebej, »vse v redu« pa ni lastnost enega sistema
        "stored", "pending", "ok", "cause-none", "cause-make", "link-network", "link-sensor-supply" -> null
        else -> CarSystem.ENGINE
    }

    fun build(insights: List<Insight>, dtc: DtcResult?, ecus: Map<ToyotaEcu, EcuDtc>, toyota: Boolean, combustion: Boolean = true): List<SystemStatus> {
        val read = dtc as? DtcResult.Codes
        val codes = read?.codes.orEmpty().groupBy(::systemOf)
        val ecuOf = mapOf(CarSystem.HYBRID to listOf(ToyotaEcu.HYBRID, ToyotaEcu.BATTERY), CarSystem.BRAKES to listOf(ToyotaEcu.BRAKES), CarSystem.AIRBAGS to listOf(ToyotaEcu.AIRBAG),
            CarSystem.BODY to listOf(ToyotaEcu.CLIMATE, ToyotaEcu.METER))
        return CarSystem.entries.mapNotNull { s ->
            val own = ecuOf[s]
            val ecuResults = own.orEmpty().map { ecus[it] }
            val found = (codes[s].orEmpty() + ecuResults.filterIsInstance<EcuDtc.Codes>().flatMap { it.codes }).distinct()
            // zavore, zračne blazine in hibrid imajo svoj krmilnik; brez njega jih splošni OBD ne vidi, zato se ne pokažejo
            if (own != null && !toyota && found.isEmpty()) return@mapNotNull null
            // krmilnik je bil vprašan in ga vozilo nima: sistema ne ponujamo
            if (own != null && found.isEmpty() && ecuResults.all { it is EcuDtc.NoResponse }) return@mapNotNull null
            if (!combustion && s in setOf(CarSystem.ENGINE, CarSystem.EXHAUST, CarSystem.GEARBOX) && found.isEmpty()) return@mapNotNull null
            val worst = insights.filter { systemOf(it) == s && it.severity > Severity.OK }.maxByOrNull { it.severity }
            val known = if (own != null) ecuResults.none { it == null || (it is EcuDtc.Codes && it.partial) } && ecuResults.any { it is EcuDtc.Codes } else read != null
            val level = when {
                // varnostna napaka (zavore, zračne blazine) je nevarnost tudi brez sklepa iz meritev
                worst?.severity == Severity.DANGER || (s in SAFETY && found.any { DtcLibrary.explain(it, if (toyota) "Toyota" else null).let { e -> e.danger != null && e.severity == DtcSeverity.HIGH } }) -> SystemStatus.Level.DANGER
                found.isNotEmpty() || worst?.severity == Severity.WARN -> SystemStatus.Level.WARN
                worst != null -> SystemStatus.Level.INFO
                !known -> SystemStatus.Level.UNREAD
                else -> SystemStatus.Level.OK
            }
            SystemStatus(s, level, found, worst)
        }
    }
}
