package si.whitesmoke.obd.platform

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToLong

// Oblikovanje števil brez Javinega String.format (deluje tudi na iPhonu).

/** Šestnajstiško z velikimi črkami, dopolnjeno z ničlami: 10.hex(2) = "0A" (kot "%02X"). */
fun Int.hex(width: Int = 2): String = toString(16).uppercase().padStart(width, '0')

/**
 * Število s [decimals] decimalkami; [grouping] = ločilo tisočic (null = brez), [point] = decimalno ločilo.
 * Zaokroževanje polovice navzgor (kot "%.nf" v Javi).
 */
fun formatNumber(x: Double, decimals: Int, grouping: Char? = null, point: Char = '.'): String {
    if (x.isNaN()) return "NaN"
    if (x.isInfinite()) return if (x > 0) "Infinity" else "-Infinity"
    val factor = 10.0.pow(decimals)
    val scaled = (abs(x) * factor).roundToLong()
    val neg = x < 0 || (x == 0.0 && 1.0 / x < 0) // kot Java: "-0"
    val whole = (scaled / factor.toLong()).toString()
    val frac = if (decimals > 0) (scaled % factor.toLong()).toString().padStart(decimals, '0') else ""
    val grouped = if (grouping == null) whole else whole.reversed().chunked(3).joinToString(grouping.toString()).reversed()
    return (if (neg) "-" else "") + grouped + (if (decimals > 0) point + frac else "")
}

/** Fiksno število decimalk s piko (kot "%.nf" z Locale.ROOT). */
fun Double.fixed(decimals: Int): String = formatNumber(this, decimals)

/** Bajti kot besedilo ISO-8859-1 (vsak bajt = en znak). */
fun ByteArray.latin1(): String = buildString(size) { this@latin1.forEach { append((it.toInt() and 0xFF).toChar()) } }
