package si.whitesmoke.obd.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Snemanje podatkov (FS-SNE-01; po zgledu Car Scanner / Torque): vsaka nova vrednost prikazanih senzorjev se zapiše
 * v datoteko CSV v predpomnilniku telefona; »Ustavi in deli« jo pošlje z Androidovim oknom za deljenje (e-pošta,
 * Drive …). Lokacija GPS se nikoli ne zapiše. Aplikacija sama ničesar ne pošlje. Ob novem snemanju se stari posnetki
 * zbrišejo.
 */
class Recorder(private val ctx: Context, private val obd: ObdManager) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var job: Job? = null
    private var file: File? = null
    private val _rows = MutableStateFlow<Int?>(null)
    /** null = ne snema, sicer število zapisanih vrstic */
    val rows: StateFlow<Int?> = _rows.asStateFlow()

    fun start() {
        if (job != null) return
        val dir = File(ctx.cacheDir, "recordings").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
        val f = File(dir, "whitesmoke-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date()) + ".csv")
        file = f
        _rows.value = 0
        job = scope.launch {
            val last = HashMap<Int, Double>()
            val t0 = System.nanoTime() / 1e6 // isti časovni okvir kot LiveValue.timeMs
            f.bufferedWriter().use { w ->
                w.write(header()); w.newLine()
                obd.values.collect { values ->
                    var n = 0
                    for ((k, v) in values) {
                        if (PidKeys.isGps(k)) continue // lokacija se ne shranjuje
                        if (last[k] == v.timeMs || v.timeMs < t0) continue // vrednosti izpred začetka snemanja se ne zapišejo
                        last[k] = v.timeMs
                        w.write(row((v.timeMs - t0) / 1000, k, v.value)); w.newLine(); n++
                    }
                    if (n > 0) { w.flush(); _rows.value = (_rows.value ?: 0) + n }
                }
            }
        }
    }

    /** Ustavi snemanje in vrne namero za deljenje (ali null, če ni podatkov). */
    fun stopAndShare(): Intent? {
        job?.cancel(); job = null
        val count = _rows.value ?: 0
        _rows.value = null
        val f = file ?: return null
        if (count == 0) return null
        val uri = FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
        return Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/csv").putExtra(Intent.EXTRA_STREAM, uri)
                .putExtra(Intent.EXTRA_SUBJECT, f.name).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION),
            null,
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    companion object {
        fun header() = "time_s,code,sensor,value,unit"
        fun row(tS: Double, key: Int, value: Double): String {
            val d = PidCatalog[key]
            val name = (d?.name?.en ?: "key $key").replace(',', ' ')
            return "%.2f,%s,%s,%s,%s".format(Locale.ROOT, tS, d?.command ?: "", name, String.format(Locale.ROOT, "%.3f", value), d?.unit ?: "")
        }
    }
}
