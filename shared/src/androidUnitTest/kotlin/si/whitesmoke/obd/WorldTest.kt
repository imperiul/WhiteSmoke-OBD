package si.whitesmoke.obd

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.health.VehicleReport
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.obd.ObdManager
import si.whitesmoke.obd.obd.PollingProfile
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.ev.HvChooser
import si.whitesmoke.obd.obd.modules.ModuleBus
import si.whitesmoke.obd.obd.modules.ModuleFamily
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import java.util.concurrent.ConcurrentLinkedQueue
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.abs

/**
 * FS-HLT-09 (zahteva lastnika 25. 12. 2026): vse znamke × vsi pogoni × obdobja 1998–2025, vsako vozilo skozi pravo pot
 * povezave. Preveri se kot uporabnik (vrednosti), mehanik (napake vseh krmilnikov, poročilo, brisanje) in QA (varnost ukazov).
 */
class WorldTest {
    private val problems = ConcurrentLinkedQueue<String>()
    private val checks = AtomicInteger()
    private fun check(ok: Boolean, what: () -> String) { checks.incrementAndGet(); if (!ok) problems += what() }

    private fun cars(): List<Car7> {
        val makes = (ModuleFamily.entries.flatMap { it.makes } + CarFamily.entries.flatMap { it.makes } +
            listOf("ssangyong", "isuzu", "saab", "lada", "chery", "nio", "xpeng", "")).distinct()
        var n = 0
        return makes.flatMap { m -> Drive.entries.flatMap { d -> Era.entries.filter { e ->
            when (d) { Drive.EV, Drive.PHEV -> e.year >= 2010; Drive.HYBRID -> e.year >= 2003; Drive.MILD -> e.year >= 2015; else -> true }
        }.map { e -> n++; Car7(m, d, e, Kit.entries[(n * 7 + n / 4 + SHIFT) % 4], n + SHIFT * 100_003) } } }
    }

    @Test fun everyMakeDriveAndEra() {
        val list = cars()
        val sem = Semaphore(PARALLEL)
        runBlocking { withContext(Dispatchers.Default) { list.map { c -> async { sem.withPermit {
            try { visit(c) } catch (e: Throwable) { problems += "${c.tag}: izjema $e ${e.stackTrace.firstOrNull { "whitesmoke" in it.className }}" }
        } } }.awaitAll() } }
        val groups = problems.groupBy { it.substringAfter(": ").replace(Regex("[0-9][0-9A-Fa-f.,-]*"), "#").take(60) }
        val report = "vozil: ${list.size}, preverjanj: ${checks.get()}, težav: ${problems.size}\n" +
            groups.entries.sortedByDescending { it.value.size }.joinToString("\n") { (k, v) -> "${v.size} × $k\n      " + v.sorted().take(4).joinToString("\n      ") }
        java.io.File("build/world-report.txt").writeText(report)
        assertTrue("vozil ${list.size}", list.size > 3_000)
        assertTrue(report.take(6_000), problems.isEmpty())
    }

    private suspend fun visit(c: Car7) {
        val t = Elm7(c)
        val obd = ObdManager()
        obd.profile = PollingProfile.entries[c.seed % 3]
        obd.connect(t)
        try {
            withTimeoutOrNull(60_000) { while (obd.state.value !is ConnectionState.Connected && obd.state.value !is ConnectionState.Failed) delay(50) }
            check(obd.state.value is ConnectionState.Connected) { "${c.tag}: ni povezave: ${obd.state.value}" }
            if (obd.state.value !is ConnectionState.Connected) return
            user(c, obd)
            mechanic(c, obd)
            for (v in t.violations.distinct().take(3)) check(false) { "${c.tag}: varnost: $v" }
            check(t.clears == 1) { "${c.tag}: varnost: brisanj ${t.clears}" }
        } finally { obd.disconnect() }
    }

    private suspend fun user(c: Car7, obd: ObdManager) {
        if (!(c.noisy && obd.vehicle.value == null)) check(obd.vehicle.value?.vin == c.vin) { "${c.tag}: VIN ${obd.vehicle.value?.vin} namesto ${c.vin}" }
        if (c.vin != null && obd.vehicle.value != null) check(obd.vehicle.value?.modelYear == c.era.year) { "${c.tag}: letnik ${obd.vehicle.value?.modelYear} namesto ${c.era.year}" }
        val want = PidCatalog.displayable(obd.supported.value).map { it.key }.filter { !PidKeys.isGps(it) }.toSet()
        obd.setDemand("test", want)
        check(want.containsAll(c.truth.keys)) { "${c.tag}: niso ponujeni senzorji ${c.truth.keys - want}" }
        withTimeoutOrNull(30_000) { while (c.truth.keys.any { it !in obd.values.value }) delay(50) }
        val got = obd.values.value
        for ((k, v) in c.truth) {
            val g = got[k]?.value
            check(g != null && abs(g - v) <= abs(v) * 1e-6 + 1e-6) { "${c.tag}: senzor ${PidCatalog[k]?.name?.en}: $g namesto $v" }
        }
        // nič, česar avto ne pošilja
        val extra = got.keys.filter { PidCatalog[it]?.pid !in c.units.flatMap { u -> u.pids.keys } && it != PidKeys.ADAPTER_VOLTAGE }
        check(extra.isEmpty()) { "${c.tag}: izmišljeni senzorji $extra" }
        val fuel = obd.engine.value.let { FuelType.reported(it.fuelCode, it.diesel) }
        check((c.drive == Drive.DIESEL) == (fuel == FuelType.DIESEL)) { "${c.tag}: gorivo $fuel" }
        // sklepi iz zdravih vrednosti
        val out = HealthAnalyzer.analyze(HealthInput({ got[it]?.value }, { _, _ -> emptyList() }, reportedFuel = fuel))
        out.forEach { i -> ScenarioChecks.textProblems(i).forEach { p -> check(false) { "${c.tag}: ${i.id}: $p" } } }
        out.filter { it.severity >= Severity.WARN && it.id !in listOf("mil", "stored-count") }.forEach { i -> check(false) { "${c.tag}: lažni alarm ${i.id}: ${i.title.en}" } }
        if (fuel == FuelType.ELECTRIC) check(out.none { it.id in ScenarioChecks.engineOnly }) { "${c.tag}: motorni sklep pri EV" }
    }

    private suspend fun mechanic(c: Car7, obd: ObdManager) {
        obd.setDemand("test", emptySet())
        val r = obd.readCodes()
        check(r is DtcResult.Codes || c.noisy) { "${c.tag}: branje napak $r" }
        if (r is DtcResult.Codes) for ((kind, sel) in listOf<Pair<DtcKind, (Unit7) -> List<Int>>>(DtcKind.STORED to { it.stored }, DtcKind.PENDING to { it.pending }, DtcKind.PERMANENT to { it.permanent })) {
            val exp = c.codes(sel)
            val sent = r.byKind[kind].orEmpty().toSet()
            // česar ni mogoče prebrati do konca, mora biti označeno – nikoli izmišljeno ali zamolčano
            if (hard(c)) check((sent == exp || ((r.partial || kind in r.unsupported) && exp.containsAll(sent)))) { "${c.tag}: neoznačen izpad $kind $sent namesto $exp" }
            else check(!r.partial && sent == exp) { "${c.tag}: napake $kind ${r.byKind[kind]} namesto $exp" }
        }
        val rd = obd.readReadiness()
        check(rd != null && rd.mil == c.units.any { it.stored.isNotEmpty() } && rd.dtcCount == c.units.sumOf { it.stored.size } && rd.diesel == (c.drive == Drive.DIESEL)) { "${c.tag}: pripravljenost ${rd?.mil} ${rd?.dtcCount}" }
        var units = emptyMap<String, List<String>>()
        if (c.era.can) {
            check(obd.canReadModules) { "${c.tag}: krmilnikov ni mogoče brati" }
            val s = obd.readModuleCodes(c.make)!!
            val found = s.results.map { (m, v) -> m.address + "/" + m.bus to v }.toMap()
            for (m in c.modules) {
                val basic = c.kit == Kit.CLONE || c.kit == Kit.CLONE_HEADERS
                // česar adapter ne zmore: razširjeni naslovi in potrditev okvirov, vodilo MS-CAN
                if (basic && m.m.ecu.ext != null) continue
                if (m.m.bus == ModuleBus.MS && c.kit != Kit.STN) { check(s.msUnreachable) { "${c.tag}: MS-CAN ni omenjen" }; continue }
                val f = found[m.m.address + "/" + m.m.bus]
                if (c.noisy || (basic && m.m.ecu.confirm)) {
                    val exp = m.codes.map { own(c.make, it) }.toSet()
                    check(f == null || f.codes.toSet() == exp || (f.partial && exp.containsAll(f.codes))) { "${c.tag}: neoznačen izpad krmilnika ${m.m.address}: ${f?.codes} ${f?.partial} namesto $exp" }
                    continue
                }
                check(f?.codes?.toSet() == m.codes.map { own(c.make, it) }.toSet() && f?.partial == false) { "${c.tag}: krmilnik ${m.m.address} ${m.m.bus}: ${f?.codes} namesto ${m.codes.map { own(c.make, it) }}" }
            }
            val real = (c.modules.map { it.m.address + "/" + it.m.bus } + s.results.keys.filter { it.tx in c.units.map(Unit7::tx) }.map { it.address + "/" + it.bus }).toSet()
            check(found.keys.all { it in real }) { "${c.tag}: izmišljen krmilnik ${found.keys - real}" }
            if (!c.noisy) for (u in c.units) check(s.results.entries.firstOrNull { it.key.tx == u.tx }?.value?.codes?.toSet() == u.stored.map(::dtc).toSet()) { "${c.tag}: ${u.tx} ${s.results.entries.firstOrNull { it.key.tx == u.tx }?.value}" }
            units = s.results.map { (m, v) -> m.title.en to v.codes }.toMap()
        }
        extras(c, obd)
        val insights = HealthAnalyzer.analyze(HealthInput({ obd.values.value[it]?.value }, { _, _ -> emptyList() },
            storedCodes = c.codes { it.stored }.toList(), pendingCodes = c.codes { it.pending }.toList(), otherCodes = units.values.flatten()))
        insights.forEach { i -> ScenarioChecks.textProblems(i).forEach { p -> check(false) { "${c.tag}: ${i.id}: $p" } } }
        if (c.codes { it.stored }.isNotEmpty()) check(insights.any { it.severity >= Severity.WARN }) { "${c.tag}: napake brez opozorila" }
        for (code in c.codes { it.stored }) { val e = DtcLibrary.explain(code, c.make, c.drive == Drive.DIESEL); check(e.title.en.isNotBlank() && e.fixes.sl.isNotBlank()) { "${c.tag}: razlaga $code" } }
        val report = VehicleReport.sections(r, null, rd, insights, obd.values.value, units).joinToString { s -> s.rows.joinToString { it.label + it.value } }
        for (code in (r as? DtcResult.Codes)?.byKind?.get(DtcKind.STORED).orEmpty() + units.values.flatten()) check(code in report) { "${c.tag}: v poročilu manjka $code" }
        // brisanje: po potrditvi se napake preberejo znova
        val cl = obd.clearCodes()
        check(cl == ObdManager.ClearResult.Cleared) { "${c.tag}: brisanje $cl" }
        check((obd.dtc.value as? DtcResult.Codes)?.byKind?.get(DtcKind.STORED)?.isEmpty() == true) { "${c.tag}: po brisanju ${obd.dtc.value}" }
    }

    private fun hard(c: Car7) = c.noisy || c.noFilter

    /** zamrznjena slika, samopreverjanja, kalibracije in podatki krmilnikov znamke */
    private suspend fun extras(c: Car7, obd: ObdManager) {
        val e = c.units[0]
        val f = obd.readFreezeFrame()
        if (e.stored.isEmpty()) check(f == null || f.isEmpty) { "${c.tag}: zamrznjena slika brez napake $f" }
        else {
            check(f?.code == dtc(e.stored[0])) { "${c.tag}: slika ${f?.code} namesto ${dtc(e.stored[0])}" }
            for ((d, v) in f?.values.orEmpty()) c.truth[d.key]?.let { t -> check(abs(t - v) < 1e-6 * abs(t) + 1e-6) { "${c.tag}: slika ${d.name.en} $v namesto $t" } }
            if (!c.noisy) check((f?.values?.size ?: 0) >= c.truth.keys.count { it != 0x01 && it != 0x51 } - 1) { "${c.tag}: slika ima le ${f?.values?.size}" }
        }
        val mon = obd.readMonitorTests()
        val exp = c.tests.take(c.units.size).flatMap { t -> t.flatMap { (mid, tids) -> tids.map { mid to it } } }.toSet()
        if (c.era.can) {
            val got = (mon as? MonitorResult.Tests)?.tests.orEmpty().map { it.mid to it.tid }.toSet()
            check(if (hard(c)) exp.containsAll(got) else got == exp) { "${c.tag}: samopreverjanja $got namesto $exp" }
            check((mon as? MonitorResult.Tests)?.tests.orEmpty().all { it.passed && it.value == it.tid.toDouble() }) { "${c.tag}: vrednost samopreverjanja" }
            val cal = obd.ecu.value?.calibrationIds.orEmpty()
            check(cal.all { it in listOf("ENGINE-CAL-0001", "GEARBX-CAL-0002") } && (hard(c) || cal.size == c.units.size)) { "${c.tag}: kalibracije $cal" }
        }
        val fam = CarFamily.of(c.make)
        if (!c.era.can || fam == null) return
        obd.setCarFamily(fam)
        obd.setCarDemand(true)
        withTimeoutOrNull(25_000) { while (obd.car.value.let { it == null || it.searching }) delay(50) }
        val data = obd.car.value
        check(data != null && !data.searching) { "${c.tag}: podatki krmilnikov: $data" }
        for ((i, v) in data?.values.orEmpty()) {
            val t = c.sim!!.values.getValue(i)
            if (!c.sim.has(i)) continue // navidezno vozilo v skupnem odgovoru pusti ničle
            val fields = fam.commands.flatMap { it.fields }.filter { it.item == i }
            // zapis ne more hraniti vsake vrednosti: dovoljen je korak zapisa ali njegova skrajna vrednost
            val ok = fields.any { x ->
                val n = if (x.signed) x.len - 1 else x.len
                val ends = listOf(x.add + (if (x.signed) -((1L shl n) - 2) else 0L) * x.mul, x.add + ((1L shl n) - 2) * x.mul)
                abs(v - t.coerceIn(ends.min(), ends.max())) <= abs(x.mul) * 0.51 + 1e-9
            }
            check(ok) { "${c.tag}: krmilnik $i: $v namesto $t" }
        }
        for (o in data?.odometers.orEmpty()) check(abs(o.km - 87_654.0) <= o.stepKm || o.km == 65_534.0 * o.stepKm) { "${c.tag}: števec ${o.source.en}: ${o.km}" }
        obd.setCarDemand(false)
        val hv = HvChooser.choose(c.make, FuelType.ofPid51(when (c.drive) { Drive.EV -> 8; Drive.HYBRID, Drive.PHEV -> 17; Drive.DIESEL -> 4; else -> 1 }), null, false, demo = false, socPid = 0x5B in c.truth)
        val body = BodyFamily.of(c.make)
        obd.setHybridChoice(hv); obd.setHybridDemand("test", hv != null)
        obd.setBodyFamily(body); obd.setBodyDemand(body != null)
        if (hv != null || body != null) delay(2_500)
        // krmilnika baterije to vozilo nima: brez izmišljenih podatkov; kar pošlje v skupnem zapisu, mora biti enako
        obd.hybrid.value?.let { h ->
            check(h.soh == null || abs(h.soh!! - 96.0) <= 1.0) { "${c.tag}: baterija SOH ${h.soh}" }
            check(h.cells.isEmpty() && h.blocks.isEmpty()) { "${c.tag}: baterija: celice ${h.cells.take(4)}" }
        }
        obd.setHybridDemand("test", false); obd.setBodyDemand(false)
        // po vseh preklopih naslovov mora običajno branje delovati naprej
        val before = obd.values.value[PidKeys.SPEED]?.timeMs ?: 0.0
        obd.setDemand("test", setOf(PidKeys.SPEED))
        withTimeoutOrNull(20_000) { while ((obd.values.value[PidKeys.SPEED]?.timeMs ?: 0.0) <= before) delay(50) }
        check((obd.values.value[PidKeys.SPEED]?.timeMs ?: 0.0) > before && obd.values.value[PidKeys.SPEED]?.value == c.truth[PidKeys.SPEED]) { "${c.tag}: po branju krmilnikov hitrost ${obd.values.value[PidKeys.SPEED]}" }
        obd.setDemand("test", emptySet())
    }

    private companion object { const val PARALLEL = 900
        /** druga naključna vozila in razpored adapterjev: spremenljivka okolja WORLD_SEED */
        val SHIFT = System.getenv("WORLD_SEED")?.toIntOrNull() ?: 0 }
}
