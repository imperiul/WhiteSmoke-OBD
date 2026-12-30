package si.whitesmoke.obd.measure

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.AppStore
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.ObdManager

/** Navor in moč v enem pasu vrtljajev ([PowerRecord.BIN_RPM]). */
data class PowerPoint(val rpm: Double, val nm: Double, val kw: Double)

/**
 * Največji navor in moč ene vožnje s krivuljo po vrtljajih (FS-NAV-02, zahteva lastnika 21. 12. 2026).
 * [startMs] je začetek beleženja in hkrati ključ zapisa. [net] = krmilnik je poslal trenje motorja in je odšteto;
 * sicer so vrednosti skupaj s trenjem in zato višje od tovarniških.
 */
data class PowerRecord(
    val startMs: Long,
    val kw: Double,
    val kwRpm: Double,
    val nm: Double,
    val nmRpm: Double,
    val net: Boolean,
    val curve: List<PowerPoint>,
    /** električni del hibrida ali električnega vozila (FS-NAV-04); null = vozilo ga ne pošilja */
    val electric: ElectricRecord? = null,
    /** največja skupna moč motorja in baterije; null = manjka moč motorja ali baterije */
    val combined: CombinedRecord? = null,
    /** izračunano po FS-NAV-05; starejši zapisi so vzeli največje posamezno branje in so lahko previsoki */
    val checked: Boolean = false,
    /** avto je med potegom krivulje javil do konca pritisnjen pedal */
    val fullThrottle: Boolean = false,
) {
    /** ali so v zapisu podatki motorja z notranjim izgorevanjem (sicer le električni del) */
    val hasEngine: Boolean get() = curve.isNotEmpty() || kw > 0

    /** dovolj podatkov, da se zapis splača hraniti (ne le prosti tek ali premik po dvorišču) */
    val worthKeeping: Boolean get() = kw >= 10 || (electric != null && electric.kw >= 10)

    companion object {
        const val BIN_RPM = 250
        const val MAX_KEPT = 20

        /** Za največje vrednosti štejejo zapisi z novejšim izračunom; stari le, če novejšega še ni. */
        fun trusted(list: List<PowerRecord>): List<PowerRecord> = list.filter { it.checked }.ifEmpty { list }

        /** Doda ali posodobi zapis; ostanejo najnovejši in vedno tudi tista z največjo močjo in največjim navorom. */
        fun merge(list: List<PowerRecord>, r: PowerRecord): List<PowerRecord> {
            val all = (list.filter { it.startMs != r.startMs } + r).sortedByDescending { it.startMs }
            if (all.size <= MAX_KEPT) return all
            val best = setOfNotNull(
                trusted(all).maxBy { it.kw }.startMs, trusted(all).maxBy { it.nm }.startMs,
                all.filter { it.electric != null }.maxByOrNull { it.electric!!.kw }?.startMs,
                all.filter { it.electric?.nm != null }.maxByOrNull { it.electric!!.nm!! }?.startMs,
                trusted(all.filter { it.combined != null }).maxByOrNull { it.combined!!.kw }?.startMs,
            )
            val rest = all.filter { it.startMs !in best }.take(MAX_KEPT - best.size)
            return (all.filter { it.startMs in best } + rest).sortedByDescending { it.startMs }
        }
    }
}

/** Sproti shranjuje najboljši navor in moč vožnje, da zapis preživi tudi prekinitev ali zaprtje aplikacije. Demo se ne shrani. */
class PowerWatch(private val obd: ObdManager, private val store: AppStore) {
    init {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            var last: PowerRecord? = null
            while (true) {
                delay(3_000)
                if (obd.state.value !is ConnectionState.Connected || obd.demoVehicle != null) { obd.awaitConnection(); continue }
                val r = obd.powerSession() ?: continue
                if (r != last && r.worthKeeping) { store.savePower(r); last = r }
            }
        }
    }
}
