package si.whitesmoke.obd.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.RecordFile
import si.whitesmoke.obd.platform.RecordStorage
import si.whitesmoke.obd.platform.fixed
import si.whitesmoke.obd.platform.nanoTime

/**
 * Snemanje podatkov (FS-SNE-01; po zgledu Car Scanner / Torque): vsaka nova vrednost prikazanih senzorjev se zapiše
 * v datoteko CSV na telefonu; »Ustavi in deli« jo odpre v oknu za deljenje telefona (e-pošta, Drive, Datoteke …).
 * Lokacija GPS se nikoli ne zapiše. Aplikacija sama ničesar ne pošlje. Ob novem snemanju se stari posnetki zbrišejo.
 */
class Recorder(private val obd: ObdManager, private val storage: RecordStorage) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var file: RecordFile? = null
    private val _rows = MutableStateFlow<Int?>(null)
    /** null = ne snema, sicer število zapisanih vrstic */
    val rows: StateFlow<Int?> = _rows.asStateFlow()

    fun start() {
        if (job != null) return
        val f = runCatching { storage.create() }.getOrNull() ?: return
        file = f
        _rows.value = 0
        job = scope.launch {
            val last = HashMap<Int, Double>()
            val t0 = nanoTime() / 1e6 // isti časovni okvir kot LiveValue.timeMs
            try {
                f.writeLine(header())
                obd.values.collect { values ->
                    var n = 0
                    for ((k, v) in values) {
                        if (PidKeys.isGps(k)) continue // lokacija se ne shranjuje
                        if (last[k] == v.timeMs || v.timeMs < t0) continue // vrednosti izpred začetka snemanja se ne zapišejo
                        last[k] = v.timeMs
                        f.writeLine(row((v.timeMs - t0) / 1000, k, v.value)); n++
                    }
                    if (n > 0) { f.flush(); _rows.value = (_rows.value ?: 0) + n }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // poln pomnilnik ali pravkar zaprta datoteka: snemanje se konča, zapisano ostane
            } finally {
                runCatching { f.close() }
            }
        }
    }

    /** Ustavi snemanje in odpre okno za deljenje; false, če ni podatkov. */
    fun stopAndShare(): Boolean {
        val j = job
        job = null
        val count = _rows.value ?: 0
        _rows.value = null
        val f = file ?: return false
        j?.cancel()
        runCatching { f.close() }
        if (count == 0) return false
        storage.share(f)
        return true
    }

    companion object {
        fun header() = "time_s,code,sensor,value,unit"
        fun row(tS: Double, key: Int, value: Double): String {
            val d = PidCatalog[key]
            val name = (d?.name?.en ?: "key $key").replace(',', ' ')
            return tS.fixed(2) + "," + (d?.command ?: "") + "," + name + "," + value.fixed(3) + "," + (d?.unit ?: "")
        }
    }
}
