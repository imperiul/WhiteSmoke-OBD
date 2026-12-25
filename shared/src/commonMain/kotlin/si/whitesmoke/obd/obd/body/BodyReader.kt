package si.whitesmoke.obd.obd.body

import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.ev.HvEcu
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.obd.vin.VinInfo
import si.whitesmoke.obd.platform.concurrentMap
import si.whitesmoke.obd.platform.nanoTime

/** Stanje naprav: [values] (stanja 1 / 0, sicer izmerjena vrednost). [rounds] = koliko celih krogov je prebranih. */
data class BodyData(
    val family: BodyFamily,
    val values: Map<BodyItem, Double> = emptyMap(),
    val rounds: Int = 0,
    /** noben ukaz ne vrača podatkov več (kontakt izključen, starejše vozilo ali drugačen zapis) */
    val silent: Boolean = false,
)

/**
 * Bere stanje naprav (FS-NAP-02), samo ukaze iz [BodyCatalog]. Po povezavi enkrat preizkusi, ali vozilo sploh kaj pošlje
 * (po en krmilnik na krog, da ne ustavi ostalega branja) – sicer se zaslon v vmesniku ne ponudi. Nato bere le, dokler
 * je zaslon odprt.
 */
internal class BodyReader {
    private val _data = MutableStateFlow<BodyData?>(null)
    val data: StateFlow<BodyData?> = _data.asStateFlow()

    @Volatile private var demand = false
    @Volatile private var family: BodyFamily? = null
    private val misses = concurrentMap<String, Int>()
    private val lastOn = concurrentMap<BodyItem, Double>()
    private var lastSlowMs = 0.0
    private var probeAt = 0
    private val probed = mutableMapOf<BodyItem, Double>()
    /** krmilniki na vodilu MS-CAN (Ford, Mazda; le čip STN) in tisti, pri katerih je to že preizkušeno (FS-MOD-04) */
    private val msEcus = mutableSetOf<String>()
    private val msTried = mutableSetOf<String>()

    fun setDemand(on: Boolean) { demand = on }

    fun setFamily(f: BodyFamily?) {
        if (f == family) return
        family = f
        reset()
    }

    /** Pozabi vse prebrano in opuščene ukaze (nova povezava ali gumb »Poskusi znova«). */
    fun reset() {
        misses.clear(); lastOn.clear(); lastSlowMs = 0.0; probeAt = 0; probed.clear(); msEcus.clear(); msTried.clear()
        _data.value = null
    }

    fun wanted(bus: EcuBus): Boolean = (demand || _data.value == null) && family != null && bus.info.isCan && _data.value?.silent != true

    private fun key(c: BodyCommand) = c.ecu.header + c.cmd
    private fun dropped(c: BodyCommand) = (misses[key(c)] ?: 0) >= ObdManager.NO_DATA_LIMIT

    suspend fun poll(bus: EcuBus) {
        val f = family ?: return
        if (!demand && _data.value == null) { probe(bus, f); return }
        val now = nanoTime() / 1e6
        val slow = now - lastSlowMs >= if (bus.info.capable) SLOW_MS / 2 else SLOW_MS
        if (slow) lastSlowMs = now
        val values = _data.value?.values.orEmpty().toMutableMap()
        for ((ecu, list) in f.commands.filter { !dropped(it) && (slow || it.fast) }.groupBy { it.ecu }) {
            if (!demand || family != f) return // uporabnik je zaslon zaprl ali zamenjal znamko
            readEcu(bus, ecu, list, values)
        }
        if (family != f) return
        val silent = f.commands.all(::dropped)
        if (silent) bus.log(tr("Naprave (${f.label}): vozilo ne pošilja podatkov", "Vehicle functions (${f.label}): no data from the vehicle"))
        _data.value = BodyData(f, if (silent) emptyMap() else values, (_data.value?.rounds ?: 0) + 1, silent)
    }

    private suspend fun probe(bus: EcuBus, f: BodyFamily) {
        val ecus = f.commands.groupBy { it.ecu }.toList()
        ecus.getOrNull(probeAt)?.let { (ecu, list) -> readEcu(bus, ecu, list, probed) }
        if (family == f && ++probeAt >= ecus.size) _data.value = BodyData(f, probed.toMap(), 1, f.commands.all(::dropped))
    }

    private suspend fun readEcu(bus: EcuBus, ecu: HvEcu, list: List<BodyCommand>, values: MutableMap<BodyItem, Double>) {
        val ms = ecu.header in msEcus
        var alive = false
        val ok = bus.withHvEcu(ecu, ms) { s ->
            for (c in list) {
                val r = s.execute(c.cmd, 1_000)
                val p = HvDecoder.payload(r.lines, c.cmd)
                if (p != null) {
                    alive = true
                    misses.remove(key(c))
                    apply(c, p, values)
                    continue
                }
                val nrc = ToyotaHybridDecoder.negative(ElmResponseParser.frameBytes(r.lines), c.cmd.take(2).toInt(16))
                if (nrc != null) alive = true
                val unknown = nrc == 0x11 || nrc == 0x12 || nrc == 0x31
                misses[key(c)] = if (unknown) ObdManager.NO_DATA_LIMIT else (misses[key(c)] ?: 0) + 1
                if (dropped(c)) c.fields.forEach { values.remove(it.item) }
            }
        }
        // adapter naslova ni potrdil: krmilnika ni mogoče brati
        if (ok == null) list.forEach { misses[key(it)] = (misses[key(it)] ?: 0) + 1 }
        if (alive) { msTried += ecu.header; return }
        if (ecu.header in msTried) return
        // Ford in Mazda: krmilnik, ki na glavnem vodilu molči, enkrat preizkusi še na MS-CAN
        if (!ms && bus.canTryMs(ecu, family == BodyFamily.FORD || family == BodyFamily.MAZDA)) {
            msEcus += ecu.header
            list.forEach { misses.remove(key(it)) }
            readEcu(bus, ecu, list, values)
        } else if (ms) { msTried += ecu.header; msEcus -= ecu.header }
    }

    private fun apply(c: BodyCommand, b: IntArray, out: MutableMap<BodyItem, Double>) {
        val now = nanoTime() / 1e6
        for ((item, fields) in c.fields.groupBy { it.item }) {
            var v = fields.firstNotNullOfOrNull { it.value(b) }
            if (item.blink) {
                if (v == 1.0) lastOn[item] = now
                else if (v == 0.0 && now - (lastOn[item] ?: -BLINK_HOLD_MS) < BLINK_HOLD_MS) v = 1.0
            }
            if (v != null) out[item] = v else out.remove(item)
        }
    }

    /** Surovi odgovori vseh ukazov znamke – poročilo za razvijalca (FS-NAP-05). Brez VIN. */
    suspend fun capture(bus: EcuBus, vehicle: VinInfo?, onProgress: (Int, Int) -> Unit): String {
        val f = family ?: return ""
        val sb = StringBuilder()
        sb.appendLine("WhiteSmoke OBD – vehicle functions · ${f.name}")
        sb.appendLine("adapter: ${bus.info.version} · protocol: ${bus.info.protocolCode} ${bus.info.protocolName}")
        vehicle?.let { sb.appendLine("vehicle: ${it.make ?: "?"} ${it.modelYear ?: ""}") }
        var done = 0
        for ((ecu, list) in f.commands.groupBy { it.ecu }) {
            val ok = bus.withHvEcu(ecu, ecu.header in msEcus) { s ->
                for (c in list) {
                    val r = s.execute(c.cmd, 1_500)
                    sb.appendLine("${ecu.header} ${c.cmd}: " + if (r.status == ElmStatus.OK) r.lines.joinToString(" | ") else r.status.name)
                    onProgress(++done, f.commands.size)
                }
            }
            if (ok == null) { sb.appendLine("${ecu.header}: not confirmed by the adapter"); done += list.size }
        }
        return sb.toString()
    }

    private companion object {
        const val SLOW_MS = 5_000.0
        /** smernik utripne približno vsakih 0,7 s; z branjem vsake 1–2 s ga ujamemo vsaj enkrat v tem času */
        const val BLINK_HOLD_MS = 4_000.0
    }
}
