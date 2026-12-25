package si.whitesmoke.obd.obd

import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef

/**
 * Zamrznjena slika (Mode 02, FS-DTC-10, zahteva lastnika 12. 12. 2026): vrednosti, ki jih je krmilnik shranil v trenutku,
 * ko je zaznal napako (npr. ali je bil motor hladen, kako hitro je vozilo peljalo). Samo branje.
 */
data class FreezeFrame(/** koda, ki je sliko sprožila; null = krmilnik je ne pove */ val code: String?, val values: List<Pair<PidDef, Double>>) {
    val isEmpty: Boolean get() = values.isEmpty()

    companion object {
        /** podatki za »42 PID 00« iz bajtov odgovora ali null */
        fun payload(bytes: IntArray, pid: Int): IntArray? {
            for (i in 0 until bytes.size - 2) {
                if (bytes[i] == 0x42 && bytes[i + 1] == pid && bytes[i + 2] == 0) return bytes.copyOfRange(i + 3, bytes.size)
            }
            return null
        }

        /** vrednosti kataloga za en PID (število napak in GPS v sliki nimata pomena) */
        fun decode(pid: Int, data: IntArray, scale: si.whitesmoke.obd.obd.pid.PidScale = si.whitesmoke.obd.obd.pid.PidScale.NONE): List<Pair<PidDef, Double>> =
            PidCatalog.forPid(pid).mapNotNull { d -> d.decodeOrNull(data)?.let { d to scale.apply(d.key, it) } }
    }
}
