package si.whitesmoke.obd.measure

import kotlin.math.abs

/**
 * Izloči posamezne nemogoče vzorce hitrosti (poceni kloni občasno vrnejo 0 ali tujo vrednost), preden pridejo do
 * katere koli meritve – sicer bi ena lažna ničla pri 60 km/h pomenila »ustavitev« in lažen rekord. Skok, ki ga
 * naslednji vzorec potrdi, je resničen (npr. vrzel v podatkih).
 */
class SpeedFilter {
    private var last: Pair<Double, Double>? = null
    private var suspect: Double? = null

    /** Ali vzorec (čas ms, km/h) velja. */
    fun accept(tMs: Double, kmh: Double): Boolean {
        val a = last
        val s = suspect
        if (a != null && impossible(a, tMs, kmh) && (s == null || abs(s - kmh) > 10)) { suspect = kmh; return false }
        suspect = null
        last = tMs to kmh
        return true
    }

    /** Več kot ~2 g, z rezervo 2 km/h zaradi zaokroževanja na cele km/h. */
    private fun impossible(a: Pair<Double, Double>, tMs: Double, kmh: Double): Boolean {
        val dv = abs(kmh - a.second) - 2
        return dv > 0 && dv / 3.6 / ((tMs - a.first) / 1000) > 20.0
    }
}
