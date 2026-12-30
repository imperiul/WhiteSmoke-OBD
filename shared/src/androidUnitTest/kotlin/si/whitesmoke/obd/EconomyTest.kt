package si.whitesmoke.obd

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.SeriesHistory
import si.whitesmoke.obd.obd.raw.RawCatalog
import si.whitesmoke.obd.obd.raw.RawExtra
import si.whitesmoke.obd.obd.raw.RawTables
import si.whitesmoke.obd.ui.components.paced
import kotlin.random.Random

/** FS-ELM-10: varčnejši zapis in prikaz ne smeta spremeniti rezultatov (izmišljeni podatki). */
class EconomyTest {

    /** prejšnji zapis zgodovine (do 2.2.5) za primerjavo */
    private class Reference(val rawMs: Double, val maxRaw: Int, val bucketMs: Double, val totalMs: Double) {
        val raw = ArrayDeque<Sample>(); val old = ArrayDeque<Sample>()
        var start = Double.NaN; var lo: Sample? = null; var hi: Sample? = null
        fun add(s: Sample) {
            raw.addLast(s)
            while (raw.size > maxRaw || raw.first().timeMs < s.timeMs - rawMs) compress(raw.removeFirst())
            while (old.isNotEmpty() && old.first().timeMs < s.timeMs - totalMs - bucketMs) old.removeFirst()
        }
        private fun compress(s: Sample) {
            if (start.isNaN() || s.timeMs >= start + bucketMs) { old.addAll(bucket()); start = s.timeMs; lo = s; hi = s; return }
            if (s.value < lo!!.value) lo = s
            if (s.value > hi!!.value) hi = s
        }
        private fun bucket(): List<Sample> {
            val a = lo ?: return emptyList(); val b = hi ?: return emptyList()
            return if (a === b) listOf(a) else if (a.timeMs <= b.timeMs) listOf(a, b) else listOf(b, a)
        }
        fun since(from: Double, lead: Boolean): List<Sample> {
            val all = if (raw.isNotEmpty() && raw.first().timeMs <= from) raw.toList() else old + bucket() + raw
            val i = all.indexOfFirst { it.timeMs >= from }
            if (i < 0) return if (lead) all.takeLast(1) else emptyList()
            return all.subList(if (lead && i > 0) i - 1 else i, all.size)
        }
    }

    @Test fun historyIsIdenticalToThePreviousOne() {
        for (seed in 0 until 40) {
            val r = Random(seed)
            val raw = r.nextDouble(100.0, 3_000.0); val max = r.nextInt(3, 80); val bucket = r.nextDouble(20.0, 300.0); val total = r.nextDouble(1_000.0, 20_000.0)
            val a = Reference(raw, max, bucket, total); val b = SeriesHistory(raw, max, bucket, total)
            var t = 0.0
            repeat(1_500) { n ->
                t += if (r.nextInt(60) == 0) r.nextDouble(500.0, 9_000.0) else r.nextDouble(1.0, 60.0)
                val s = Sample(t, r.nextInt(20).toDouble())
                a.add(s); b.add(s)
                if (n % 7 == 0) for (from in listOf(t - r.nextDouble(0.0, total * 1.2), t, t + 1, -1.0)) for (lead in listOf(true, false))
                    assertEquals("$seed/$n/$from/$lead", a.since(from, lead), b.since(from, lead))
                assertEquals(s, b.last)
            }
        }
    }

    /** Zaprt seznam ukazov mora biti natanko enak kot pri razbiranju vseh vrstic zbirke. */
    @Test fun closedListIsUnchanged() {
        val want = HashMap<String, MutableSet<String>>()
        for (p in RawTables.data.values.flatten() + RawExtra.data.values) {
            var set: MutableSet<String>? = null
            for (line in p.lineSequence()) if (line.startsWith("=")) set = want.getOrPut(line.drop(1).substringBefore('/')) { HashSet() }
                else if (line.isNotEmpty()) set?.add(line.substringBefore(';'))
        }
        assertTrue(want.values.sumOf { it.size } > 5_000)
        assertEquals(want, RawCatalog.allowed)
        assertFalse(RawCatalog.allows("7E0", "22F190")); assertFalse(RawCatalog.allows("123", "221000")); assertFalse(RawCatalog.allows("7E0", ""))
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test fun screenGetsTheLatestValueButNotEveryOne() = runTest {
        val f = MutableStateFlow(0); val seen = mutableListOf<Int>()
        val job = launch { f.paced(100) { currentTime }.collect { seen += it } }
        runCurrent(); assertEquals(listOf(0), seen) // prva takoj
        for (i in 1..200) { f.value = i; advanceTimeBy(5); runCurrent() }
        assertTrue("${seen.size}", seen.size in 9..12)
        advanceTimeBy(200); runCurrent()
        assertEquals(200, seen.last()) // zadnja se ne izgubi
        job.cancel()
    }
}
