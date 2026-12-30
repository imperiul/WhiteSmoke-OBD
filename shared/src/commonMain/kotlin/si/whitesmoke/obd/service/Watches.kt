package si.whitesmoke.obd.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.car.CarChecks
import si.whitesmoke.obd.data.SettingsRepository
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.health.HealthKeys
import si.whitesmoke.obd.health.HealthMonitor
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.measure.TripWatch
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.platform.AppPlatform
import si.whitesmoke.obd.platform.currentTimeMillis
import si.whitesmoke.obd.platform.nanoTime

/** Zazna začetek in konec čiščenja filtra delcev iz zastavice PID 8B (FS-DPF-01); čista logika za preizkuse. */
class DpfTracker {
    private var startMs = 0L
    private var running = false
    private var lastActiveMs = 0L
    private var fromStart = false
    private var odo: Double? = null
    /** ali je bila v tej povezavi že prebrana vrednost »ne poteka« – le tedaj je začetek res viden */
    private var sawIdle = false

    /** [active] = null: ni svežega podatka; [engineOn] = motor teče. Vrne končano čiščenje. */
    fun feed(nowMs: Long, active: Boolean?, engineOn: Boolean, odoKm: Double?): DpfEvent? {
        when (active) {
            true -> {
                if (!running) { running = true; startMs = nowMs; fromStart = sawIdle }
                lastActiveMs = nowMs; odo = odoKm
                return null
            }
            false -> {
                sawIdle = true
                return if (running) finish(if (engineOn) DpfEnd.DONE else DpfEnd.ENGINE_OFF) else null
            }
            null -> return if (running && nowMs - lastActiveMs > LOST_MS) finish(if (engineOn) DpfEnd.UNKNOWN else DpfEnd.ENGINE_OFF) else null
        }
    }

    /** Konec povezave. */
    fun end(): DpfEvent? { val e = if (running) finish(DpfEnd.UNKNOWN) else null; sawIdle = false; return e }

    private fun finish(end: DpfEnd): DpfEvent? {
        running = false
        val min = (lastActiveMs - startMs) / 60_000.0
        return if (min < MIN_MINUTES) null else DpfEvent(startMs, min, odo, end, fromStart)
    }

    companion object {
        const val LOST_MS = 60_000L
        /** krajše zastavice so šum, ne čiščenje */
        const val MIN_MINUTES = 0.5
    }
}

/** Sproti vodi števec kilometrov in dnevnik DPF aktivnega vozila; demo se nikoli ne zapiše. */
class CarLogWatch(private val obd: ObdManager, private val trip: TripWatch, private val settings: SettingsRepository) {
    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            val dpf = DpfTracker()
            var lastTrip = 0.0
            var pending = 0.0
            var odoSeen = -1.0
            var live = false
            var ecuSeen = -1.0
            while (true) {
                delay(3_000)
                val connected = obd.state.value is ConnectionState.Connected && obd.demoVehicle == null
                if (!connected) {
                    if (obd.state.value is ConnectionState.Connecting && obd.demoVehicle == null) continue // kratka prekinitev
                    if (live) dpf.end()?.let { e -> settings.updateCarLog { it.addDpf(e) } }
                    live = false; lastTrip = 0.0; pending = 0.0; odoSeen = -1.0
                    obd.awaitConnection()
                    continue
                }
                live = true
                val v = obd.values.value
                val now = nanoTime() / 1e6
                // števec: iz avta (PID A6), vmes ali brez njega prevožena pot; brez vpisa ali avta ostane prazen
                val total = trip.state.value.distanceKm
                pending += (total - lastTrip).takeIf { it > 0 } ?: 0.0
                lastTrip = total
                val a6 = v[ODOMETER]
                // brez PID A6: števec iz krmilnikov, če se ti med seboj ujemajo; vmes se prišteva prevožena pot
                val ecu = if (a6 != null) null else obd.car.value?.let { CarChecks.mileage(it.odometers) }?.takeIf { it.state == CarChecks.Mileage.MATCH || it.state == CarChecks.Mileage.ONE }?.referenceKm
                if (ecu != null && ecu != ecuSeen) {
                    ecuSeen = ecu; pending = 0.0
                    settings.updateCarLog { it.copy(odoKm = ecu, odoMeasured = true) }
                }
                if (a6 != null && a6.timeMs > odoSeen && a6.value > 0) {
                    odoSeen = a6.timeMs; pending = 0.0
                    if (settings.carLog.value.odoKm != a6.value) settings.updateCarLog { it.copy(odoKm = a6.value, odoMeasured = true) }
                } else if (pending >= 0.1) {
                    val add = pending; pending = 0.0
                    if (settings.carLog.value.odoKm != null) settings.updateCarLog { it.copy(odoKm = it.odoKm!! + add) }
                }
                fun fresh(k: Int) = v[k]?.takeIf { now - it.timeMs < 15_000 }?.value
                dpf.feed(currentTimeMillis(), fresh(HealthKeys.DPF_REGEN)?.let { it > 0.5 }, (fresh(HealthKeys.RPM) ?: 0.0) > 400, settings.carLog.value.odoKm)
                    ?.let { e -> settings.updateCarLog { it.addDpf(e) } }
            }
        }
    }

    companion object { const val ODOMETER = 0xA6 }
}

/**
 * Samodejna prekinitev (FS-OZD-03): dokler aplikacija bere, nekateri krmilniki ne zaspijo in praznijo akumulator avta. Ko avto miruje
 * z ugasnjenim motorjem, se povezava zato konča: v ozadju hitro, na zaslonu pozneje (branje napak ob vklopljenem kontaktu).
 * Polnjenje ([volts]) pomeni, da je hibrid ali električni avto vklopljen, čeprav motor miruje; [other] = avto pošilja vsaj kak drug podatek
 * (električni avto, ki vrtljajev in hitrosti ne pošilja).
 */
class IdleGuard {
    private var since: Double? = null

    fun shouldStop(nowMs: Double, visible: Boolean, rpm: Double?, speed: Double?, volts: Double? = null, other: Boolean = false): Boolean {
        val answers = other || rpm != null || speed != null
        if ((rpm ?: 0.0) > 100 || (speed ?: 0.0) > 1 || (volts ?: 0.0) >= CHARGING_V) { since = null; return false }
        val s = since ?: nowMs.also { since = it }
        return nowMs - s >= when { visible -> if (answers) VISIBLE_MS else LIMIT_MS; answers -> LIMIT_MS; else -> SILENT_MS }
    }

    companion object {
        /** v ozadju, kontakt vklopljen, motor ugasnjen; na zaslonu, ko avto ne odgovarja več */
        const val LIMIT_MS = 5 * 60_000.0
        /** v ozadju, avto ne odgovarja več (kontakt izklopljen) */
        const val SILENT_MS = 2 * 60_000.0
        /** aplikacija je na zaslonu, kontakt vklopljen */
        const val VISIBLE_MS = 20 * 60_000.0
        const val CHARGING_V = 13.0
    }
}

/** Izbere opozorila za zvočno obvestilo (FS-OZD-02): samo nova nevarna, isto največ enkrat na [REPEAT_MS]. */
class AlertGate {
    private val shown = mutableMapOf<String, Double>()

    fun next(nowMs: Double, insights: List<Insight>): List<Insight> = insights.filter { i ->
        if (i.severity != Severity.DANGER) return@filter false
        val last = shown[i.id]
        (last == null || nowMs - last > REPEAT_MS).also { if (it) shown[i.id] = nowMs }
    }

    fun reset() = shown.clear()

    companion object { const val REPEAT_MS = 10 * 60_000.0 }
}

/** Obvestila ob nevarnih vrednostih in samodejna prekinitev v ozadju. */
class BackgroundWatch(private val obd: ObdManager, private val health: HealthMonitor, private val settings: SettingsRepository, private val platform: AppPlatform) {
    /** ali je aplikacija na zaslonu (nastavi AppRoot) */
    @kotlin.concurrent.Volatile var visible = true

    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            val gate = AlertGate()
            var guard = IdleGuard()
            while (true) {
                delay(2_000)
                val now = nanoTime() / 1e6
                if (obd.state.value !is ConnectionState.Connected) {
                    if (obd.state.value !is ConnectionState.Connecting) { gate.reset(); guard = IdleGuard(); obd.awaitConnection() }
                    continue
                }
                if (settings.settings.value.alerts) gate.next(now, health.insights.value).forEach { platform.alert(it.title.get(), it.text.get()) }
                val v = obd.values.value
                fun fresh(k: Int) = v[k]?.takeIf { now - it.timeMs < 30_000 }?.value
                val answers = v.any { (k, x) -> k != PidKeys.ADAPTER_VOLTAGE && !PidKeys.isGps(k) && now - x.timeMs < 30_000 }
                if (guard.shouldStop(now, visible, fresh(HealthKeys.RPM), fresh(HealthKeys.SPEED) ?: fresh(PidKeys.GPS_SPEED)?.takeIf { it > 10 }, fresh(PidKeys.ADAPTER_VOLTAGE), answers)) {
                    guard = IdleGuard()
                    obd.disconnect()
                    if (visible) platform.toast(L("Motor je ugasnjen, zato je povezava prekinjena – da se akumulator avta ne prazni.", "The engine is off, so the connection was closed to protect the car battery.").get())
                }
            }
        }
    }
}
