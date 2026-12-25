package si.whitesmoke.obd.obd.car

import kotlin.concurrent.Volatile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import si.whitesmoke.obd.i18n.L
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.obd.EcuBus
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.elm.ElmResponseParser
import si.whitesmoke.obd.obd.elm.ElmStatus
import si.whitesmoke.obd.obd.ev.HvDecoder
import si.whitesmoke.obd.obd.toyota.ToyotaHybridDecoder
import si.whitesmoke.obd.obd.vin.VinInfo
import si.whitesmoke.obd.platform.concurrentMap
import si.whitesmoke.obd.platform.nanoTime

/** Stanje enega števca kilometrov; [stepKm] = najmanjši korak, v katerem ga krmilnik hrani. */
data class Odometer(val source: L, val km: Double, val stepKm: Double)

/** Prebrani podatki krmilnikov (FS-KRM-02). */
data class CarData(
    val family: CarFamily,
    val values: Map<CarItem, Double> = emptyMap(),
    val odometers: List<Odometer> = emptyList(),
    /** zadnji kolesi sta pri nekaterih modelih zamenjani */
    val sideUnsure: Boolean = false,
    /** še traja prvo preverjanje, kaj vozilo sploh pošlje */
    val searching: Boolean = false,
    val silent: Boolean = false,
    /** vse, kar je vozilo že poslalo; v [values] so le vrednosti, ki so še sveže */
    val seen: Set<CarItem> = values.keys,
)

/**
 * Bere podatke več krmilnikov, samo ukaze iz [CarCatalog]. Po povezavi enkrat preveri le nekaj ukazov (kilometri, pnevmatike,
 * olje …), vse ostalo pa šele, ko je zaslon odprt. Bere se v kratkih kosih, da se ostalo branje ne ustavi; ukaz, na katerega
 * vozilo ne odgovori, in krmilnik, ki molči, se opustita.
 */
internal class CarReader {
    private val _data = MutableStateFlow<CarData?>(null)
    val data: StateFlow<CarData?> = _data.asStateFlow()

    @Volatile private var demand = false
    @Volatile private var family: CarFamily? = null
    private val misses = concurrentMap<String, Int>()
    /** ukazi, ki so že vrnili vrednost */
    private val answered = concurrentMap<String, Boolean>()
    private val aliveEcus = concurrentMap<String, Boolean>()
    private val values = concurrentMap<CarItem, Double>()
    private val sources = concurrentMap<CarItem, String>()
    private val odometers = concurrentMap<String, Odometer>()
    private var unsure = false
    private var queue: List<List<CarCommand>> = emptyList()
    private var lastSlowMs = 0.0
    private var lightRounds = 0
    private var fullDone = false
    /** kaj je trenutno na prvi strani (slika vozila, sklopi); bere se samo to, FS-KRM-07 */
    private val focus = concurrentMap<String, Set<CarItem>>()
    private val readAt = concurrentMap<String, Double>()
    private val valueAt = concurrentMap<CarItem, Double>()
    private val seen = concurrentMap<CarItem, Boolean>()
    /** enkratno preverjanje, kaj vozilo še pošlje – po en kos, da ostalo branje teče */
    private var later: List<List<CarCommand>> = emptyList()
    /** krmilniki, ki odgovarjajo na vodilu MS-CAN (Ford, Mazda; le čip STN), in tisti, pri katerih je to že preizkušeno (FS-MOD-04) */
    private val msEcus = mutableSetOf<String>()
    private val msTried = mutableSetOf<String>()
    /** zmogljiv adapter: krajši razmiki med branji */
    @Volatile private var quick = false

    fun setDemand(on: Boolean) { if (on != demand) { demand = on; queue = emptyList(); lastSlowMs = 0.0 } }

    fun setFocus(owner: String, items: Set<CarItem>) { if (items.isEmpty()) focus.remove(owner) else focus[owner] = items }

    fun setFamily(f: CarFamily?) {
        if (f == family) return
        family = f
        reset()
    }

    fun reset() {
        misses.clear(); answered.clear(); aliveEcus.clear(); values.clear(); sources.clear(); odometers.clear()
        readAt.clear(); valueAt.clear(); seen.clear(); later = emptyList(); msEcus.clear(); msTried.clear()
        unsure = false; queue = emptyList(); lastSlowMs = 0.0; lightRounds = 0; fullDone = false
        _data.value = null
    }

    fun wanted(bus: EcuBus): Boolean = family != null && bus.info.isCan && _data.value?.silent != true &&
        (demand || queue.isNotEmpty() || later.isNotEmpty() || lightRounds == 0 || nanoTime() / 1e6 - lastSlowMs > BACKGROUND_MS || focusDue(nanoTime() / 1e6).isNotEmpty())

    private fun focusDue(now: Double): List<CarCommand> {
        if (focus.isEmpty()) return emptyList()
        val want = focus.values.flatten().toSet()
        return family?.commands.orEmpty().filter { c ->
            c.fields.any { it.item in want } && !dropped(c) && !(c.once && key(c) in answered) &&
                now - (readAt[key(c)] ?: -1e12) >= if (c.fields.any { it.item in want && it.item.fast }) (if (quick) FOCUS_FAST_MS / 2 else FOCUS_FAST_MS) else if (quick) FOCUS_MS / 3 else FOCUS_MS
        }
    }

    private fun ecuKey(c: CarCommand) = c.ecu.header + "/" + c.ecu.rx + "/" + c.ecu.ext.orEmpty()
    private fun key(c: CarCommand) = ecuKey(c) + c.cmd
    private fun dropped(c: CarCommand) = (misses[key(c)] ?: 0) >= ObdManager.NO_DATA_LIMIT

    suspend fun poll(bus: EcuBus) {
        val f = family ?: return
        quick = bus.info.capable
        if (queue.isEmpty()) plan(f)
        // prva stran je odprta: enkrat preveri še vse ostalo, da se vidi, katere sklope avto sploh ima
        if (!fullDone && !demand && lightRounds == 1 && focus.isNotEmpty() && (values.isNotEmpty() || odometers.isNotEmpty())) {
            fullDone = true
            later = chunks(f.commands.filter { !dropped(it) && !CarCatalog.light(it) })
        }
        if (queue.isEmpty() && later.isNotEmpty()) { queue = later.take(1); later = later.drop(1) }
        val round = queue.isNotEmpty()
        val until = nanoTime() / 1e6 + BUDGET_MS
        do {
            val part = queue.firstOrNull() ?: break
            queue = queue.drop(1)
            read(bus, part)
            if (family != f) return
        } while (nanoTime() / 1e6 < until)
        if (queue.isEmpty()) { if (demand) fullDone = true; if (lightRounds == 0 || (round && later.isEmpty())) lightRounds++ }
        // brez lahkih podatkov poskusi enkrat še vse ostalo, sicer se zaslon ne bi nikoli ponudil
        if (queue.isEmpty() && !demand && lightRounds == 1 && values.isEmpty() && odometers.isEmpty()) {
            fullDone = true
            queue = chunks(f.commands.filter { !dropped(it) && !CarCatalog.light(it) })
        }
        val searching = queue.isNotEmpty() && (lightRounds == 0 || (demand && !fullDone) || (values.isEmpty() && odometers.isEmpty()))
        val silent = f.commands.all(::dropped)
        if (silent) bus.log(tr("Podatki krmilnikov (${f.label}): vozilo ne pošilja podatkov", "Control unit data (${f.label}): no data from the vehicle"))
        // brez odprtega zaslona se objavi šele cel krog
        if (searching && !demand) return
        expire()
        _data.value = CarData(f, values.toMap(), odometers.entries.sortedBy { it.key }.map { it.value }, unsure, searching, silent, seen.keys.toSet())
    }

    /** Zastarela številka ni podatek: česar nekaj časa nismo prebrali, se ne kaže več. */
    private fun expire() {
        val now = nanoTime() / 1e6
        for ((i, at) in valueAt.toMap()) if (!i.once && now - at > if (CarCatalog.lightItem(i)) 2.5 * BACKGROUND_MS else STALE_MS) { values.remove(i); valueAt.remove(i) }
    }

    private fun plan(f: CarFamily) {
        val now = nanoTime() / 1e6
        if (!demand && lightRounds > 0 && now - lastSlowMs <= BACKGROUND_MS) { queue = chunks(focusDue(now)); return }
        val slow = now - lastSlowMs >= if (quick) SLOW_MS / 2 else SLOW_MS
        if (slow) lastSlowMs = now
        queue = chunks(f.commands.filter { c ->
            !dropped(c) && (if (demand) c.fast || slow else CarCatalog.light(c)) && !(c.once && key(c) in answered)
        })
    }

    private fun chunks(l: List<CarCommand>) = l.groupBy(::ecuKey).values.flatMap { it.chunked(CHUNK) }

    private suspend fun read(bus: EcuBus, list: List<CarCommand>) {
        val ek = ecuKey(list.first())
        val ecu = list.first().ecu
        val ms = ek in msEcus
        // Ford in Mazda: krmilnik, ki na glavnem vodilu molči, je lahko na MS-CAN
        val tryMs = ek !in msTried && ek !in aliveEcus && bus.canTryMs(ecu, family == CarFamily.FORD || family == CarFamily.MAZDA)
        val limit = if (tryMs || ms) minOf(QUIET_LIMIT, list.size) else QUIET_LIMIT
        var quiet = 0
        var silent = false
        val ok = bus.withHvEcu(ecu, ms) { s ->
            for (c in list) {
                if (dropped(c)) continue
                val r = s.execute(c.cmd, 1_000)
                readAt[key(c)] = nanoTime() / 1e6
                val p = HvDecoder.payload(r.lines, c.cmd)
                if (p != null) {
                    aliveEcus[ek] = true; answered[key(c)] = true; misses.remove(key(c))
                    apply(c, p)
                    continue
                }
                val nrc = ToyotaHybridDecoder.negative(ElmResponseParser.frameBytes(r.lines), c.cmd.take(2).toInt(16))
                if (nrc != null) aliveEcus[ek] = true
                misses[key(c)] = if (nrc == 0x11 || nrc == 0x12 || nrc == 0x31) ObdManager.NO_DATA_LIMIT else (misses[key(c)] ?: 0) + 1
                if (dropped(c)) forget(c)
                // krmilnika v tem vozilu ni: preostalih ukazov ne sprašuj (vsak bi čakal na iztek časa)
                if (nrc == null && ek !in aliveEcus && ++quiet >= limit) { silent = true; break }
            }
        }
        if (ok != null && !silent) return
        when {
            tryMs -> { msTried += ek; msEcus += ek; forgive(ek); queue = listOf(list) + queue }
            // tudi na MS-CAN ga ni: nazaj na glavno vodilo in po običajnih pravilih
            ms && ek !in aliveEcus -> { msEcus -= ek; forgive(ek); if (list.size >= QUIET_LIMIT) dropEcu(ek) }
            // molči ali adapter naslova ni potrdil: krmilnika ni mogoče brati
            else -> dropEcu(ek)
        }
    }

    private fun forgive(ek: String) = misses.keys.filter { it.startsWith(ek) }.forEach { misses.remove(it) }

    private fun dropEcu(ek: String) = family?.commands.orEmpty().filter { ecuKey(it) == ek }.forEach { misses[key(it)] = ObdManager.NO_DATA_LIMIT; forget(it) }

    private fun forget(c: CarCommand) {
        c.fields.forEach { if (sources[it.item] == key(c)) { sources.remove(it.item); values.remove(it.item); seen.remove(it.item) } }
        odometers.remove(key(c))
    }

    private fun apply(c: CarCommand, b: IntArray) {
        val got = c.values(b)
        for (item in c.fields.map { it.item }.distinct()) {
            val v = got[item]
            if (item.odometer) {
                val f = c.fields.first { it.item == item }
                if (v != null) odometers[key(c)] = Odometer(CarCatalog.name(family ?: return, c.ecu), v, f.mul)
                continue
            }
            // isti podatek lahko pošlje več krmilnikov: velja prvi, dokler odgovarja
            val src = sources[item]
            if (v != null && (src == null || src == key(c))) { values[item] = v; sources[item] = key(c); valueAt[item] = nanoTime() / 1e6; seen[item] = true }
            else if (v == null && src == key(c)) { values.remove(item); sources.remove(item) }
        }
        if (c.sideUnsure(b)) unsure = true
    }

    /** Surovi odgovori vseh ukazov znamke – poročilo za razvijalca. Brez VIN. */
    suspend fun capture(bus: EcuBus, vehicle: VinInfo?, onProgress: (Int, Int) -> Unit): String {
        val f = family ?: return ""
        val sb = StringBuilder()
        sb.appendLine("WhiteSmoke OBD – control unit data · ${f.name}")
        sb.appendLine("adapter: ${bus.info.version} · protocol: ${bus.info.protocolCode} ${bus.info.protocolName}")
        vehicle?.let { sb.appendLine("vehicle: ${it.make ?: "?"} ${it.modelYear ?: ""}") }
        var done = 0
        for ((ek, list) in f.commands.groupBy(::ecuKey)) {
            var quiet = 0; var alive = false
            val ok = bus.withHvEcu(list.first().ecu, ek in msEcus) { s ->
                for (c in list) {
                    onProgress(++done, f.commands.size)
                    if (!alive && quiet >= QUIET_LIMIT) continue
                    val r = s.execute(c.cmd, 1_500)
                    if (r.status == ElmStatus.OK) alive = true else quiet++
                    sb.appendLine("$ek${if (ek in msEcus) " MS-CAN" else ""} ${c.cmd}: " + if (r.status == ElmStatus.OK) r.lines.joinToString(" | ") else r.status.name)
                }
            }
            if (ok == null) { sb.appendLine("$ek: not confirmed by the adapter"); done += list.size }
        }
        return sb.toString()
    }

    private companion object {
        const val SLOW_MS = 6_000.0
        /** pnevmatike in ostalo za opozorila tudi brez odprtega zaslona */
        const val BACKGROUND_MS = 180_000.0
        /** koliko časa sme en obrok vzeti ostalemu branju */
        const val BUDGET_MS = 500.0
        const val CHUNK = 8
        /** osveževanje podatkov na prvi strani: hitri (hitrost koles, volan) in ostali */
        const val FOCUS_FAST_MS = 1_200.0
        const val FOCUS_MS = 12_000.0
        const val STALE_MS = 90_000.0
        const val QUIET_LIMIT = 2
    }
}
