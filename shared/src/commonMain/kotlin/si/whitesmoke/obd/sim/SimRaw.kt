package si.whitesmoke.obd.sim

import si.whitesmoke.obd.obd.body.BodyCatalog
import si.whitesmoke.obd.obd.car.CarCatalog
import si.whitesmoke.obd.obd.ev.HvCatalog
import si.whitesmoke.obd.obd.raw.RawCommand
import si.whitesmoke.obd.obd.raw.RawFamily

/**
 * Izmišljeni odgovori za »Vsi podatki« (FS-VSE): prvi krmilniki znamke poznajo približno polovico ukazov, ostali molčijo – kot pri
 * pravem avtu. Ukazov, ki jih imajo drugi katalogi, ne prevzame, da ostane tam vse po starem.
 */
class SimRaw(family: RawFamily?) {
    private val commands: Map<String, RawCommand> by lazy {
        family?.commands.orEmpty().filter { c -> c.ecu.header.let { h -> OTHER.none { it[h]?.contains(c.cmd) == true } } }.associateBy { id(it.ecu.header, it.ecu.ext, it.cmd) }
    }
    private val alive: Set<String> by lazy { family?.commands.orEmpty().map { it.ecu.header + "/" + it.ecu.ext }.distinct().filterIndexed { i, _ -> i % 3 == 0 }.toSet() }

    private fun id(h: String, ext: String?, cmd: String) = "$h/$ext $cmd"
    fun knows(c: RawCommand) = c.cmd.hashCode() % 2 == 0

    fun answer(header: String, ext: String?, cmd: String): List<Int>? {
        val c = commands[id(header, ext, cmd)] ?: return null
        if ("$header/$ext" !in alive) return null
        if (!knows(c)) return listOf(0x7F, cmd.take(2).toInt(16), 0x31)
        val size = c.signals.maxOf { (it.bit + it.len + 7) / 8 }
        return cmd.chunked(2).map { it.toInt(16) }.let { listOf(it[0] + 0x40) + it.drop(1) } + List(size) { (cmd.hashCode() ushr (it % 3 * 8) and 0x3F) + it % 7 }
    }

    private companion object { val OTHER = listOf(HvCatalog.allowed, BodyCatalog.allowed, CarCatalog.allowed) }
}
