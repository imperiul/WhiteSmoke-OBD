package si.whitesmoke.obd

import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.health.HealthAnalyzer
import si.whitesmoke.obd.health.HealthInput
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.platform.hex
import si.whitesmoke.obd.sim.DemoCar
import si.whitesmoke.obd.sim.Fault
import si.whitesmoke.obd.sim.VehicleSimulator

/** Delavnica za preizkuse: simulator vozi, analiza dobi zgodovino meritev kot v aplikaciji (FS-HLT-08). */
internal class Bench(car: DemoCar, fault: Fault) {
    private var t = 0L
    val sim = VehicleSimulator(clock = { t }, car = car, fault = fault)
    private val hist = mutableMapOf<Int, MutableList<Sample>>()
    private var now = 0.0
    private val defs = PidCatalog.all.filter { it.pid in sim.supported && it.pid % 0x20 != 0 }

    /** vozi [minutes] minut, vzorec vsake pol sekunde (kot hiter adapter) */
    fun drive(minutes: Double) {
        repeat((minutes * 120).toInt()) {
            t += 500_000_000L; now += 500.0
            sim.advanceToNow()
            for (d in defs) {
                val raw = sim.raw(d.pid)
                val v = if (raw != null) d.decode(raw.toIntArray()) else if (d.key == d.pid) sim.value(d.pid) else null
                if (v != null && !v.isNaN() && !v.isInfinite()) hist.getOrPut(d.key) { mutableListOf() } += Sample(now, v)
            }
            hist.getOrPut(PidKeys.ADAPTER_VOLTAGE) { mutableListOf() } += Sample(now, sim.batteryVoltage())
        }
    }

    fun code(p: Pair<Int, Int>) = "P" + p.first.hex() + p.second.hex()

    val drivenMs: Double get() = now

    /** analiza, kot bi jo aplikacija naredila v trenutku [at] (ms od začetka vožnje) */
    fun analyze(
        other: List<String> = emptyList(),
        at: Double = now,
        runningMin: Double = at / 60_000,
        spec: VehicleSpec? = null,
        extraStored: List<String> = emptyList(),
        pending: List<String> = emptyList(),
    ): List<Insight> = HealthAnalyzer.analyze(HealthInput(
        value = { k -> hist[k]?.lastOrNull { it.timeMs <= at }?.value },
        history = { k, w -> hist[k].orEmpty().filter { it.timeMs >= at - w && it.timeMs <= at } },
        spec = spec,
        runningMin = runningMin,
        storedCodes = (sim.storedCodes.map(::code) + extraStored).distinct(),
        pendingCodes = pending,
        otherCodes = other,
        reportedFuel = FuelType.reported(sim.car.fuelCode, sim.car.diesel),
        make = if (sim.car.toyota) "Toyota" else null,
    ))
}
