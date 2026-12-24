package si.whitesmoke.obd.ui.screens

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.SpecFromCar
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.LiveValue
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.obd.toyota.HybridData
import si.whitesmoke.obd.obd.toyota.HybridFlow
import si.whitesmoke.obd.ui.components.CombustionDiagram
import si.whitesmoke.obd.ui.components.CombustionParts
import si.whitesmoke.obd.ui.components.ElectricDiagram
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.HybridDiagram
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.ModeTitle
import si.whitesmoke.obd.ui.components.SectionCard

/** PID-i sheme motorja z notranjim izgorevanjem (berejo se le, če jih vozilo podpira) */
private val CombustionKeys = listOf(PidKeys.RPM, PidKeys.SPEED, PidKeys.ENGINE_LOAD, 0x0B, 0x33, 0x2F, 0x3C, PidKeys.sub(0x7A, 0), PidKeys.ADAPTER_VOLTAGE)

/**
 * Slika vozila in pogona na prvi strani (FS-DSH-16): vedno prikazana, v vseh treh videzih (zahteva lastnika
 * 24. 12. 2026). Brez povezave ali podatka ostane risba s črticami namesto številk.
 */
@Composable
fun DriveSection(app: AppServices, goHybrid: () -> Unit) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val battery by app.obd.hybrid.collectAsStateWithLifecycle()
    val hv = rememberHvChoice(app)
    val fuel = rememberFuel(app, LocalVehicle.current)
    val connected = state is ConnectionState.Connected
    val electric = fuel == FuelType.ELECTRIC || hv?.electric == true
    if (!connected) {
        if (electric || hv != null || fuel == FuelType.HYBRID) IdleDrive(electric, false) else CombustionCard(app, false, fuel == FuelType.DIESEL)
        return
    }
    if (hv != null) HybridMiniCard(app, hv, goHybrid)
    val readable = hv != null && app.obd.canReadHybrid && battery?.silent != true
    when {
        // napredni podatki se še berejo: risba brez številk, dokler se krmilnik ne oglasi
        readable -> if (battery?.responding != true) IdleDrive(electric, true)
        // brez naprednih podatkov povemo, zakaj je pri električnem vozilu malo vrednosti
        electric -> { IdleDrive(true, true); SectionCard { Text(stringResource(R.string.ev_notice), style = MaterialTheme.typography.bodySmall) } }
        supported.isEmpty() || PidKeys.RPM in supported -> CombustionCard(app, true, fuel == FuelType.DIESEL)
    }
}

/** Risba hibrida ali električnega vozila brez podatkov. */
@Composable
private fun IdleDrive(electric: Boolean, connected: Boolean) {
    val d = HybridData()
    SectionCard(title = stringResource(if (electric) R.string.ev_title else R.string.hyb_title)) {
        // brez podatkov se stanja vozila ne trdi
        ModeTitle(stringResource(if (connected) R.string.no_value_yet else R.string.dash_empty_title), null)
        if (electric) ElectricDiagram(d, HybridFlow.electric(d, null), false, null) else HybridDiagram(d, HybridFlow.mode(d, null, null), null, null)
    }
}

/** Razdelek »Motor in pogon«: shema v obrisu avta z živimi vrednostmi. */
@Composable
private fun CombustionCard(app: AppServices, connected: Boolean, diesel: Boolean) {
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val live by app.obd.values.collectAsStateWithLifecycle()
    // po prekinjeni povezavi stare številke niso več podatek
    val values = if (connected) live else emptyMap<Int, LiveValue>()
    val keys = if (connected) CombustionKeys.filter { PidCatalog.available(it, supported, unavailable) }.toSet() else emptySet()
    DisposableEffect(keys) {
        app.obd.setDemand("drive", keys)
        onDispose { app.obd.setDemand("drive", emptySet()) }
    }
    fun v(k: Int) = values[k]?.value?.takeIf { PidCatalog.available(k, supported, unavailable) }
    val rpm = v(PidKeys.RPM)
    val kmh = v(PidKeys.SPEED)
    val load = v(PidKeys.ENGINE_LOAD)
    val on = (rpm ?: 0.0) > 400
    val turbo = LocalVehicle.current?.spec?.turbo == true || supported.any { it in SpecFromCar.TURBO_PIDS }
    val boost = if (turbo) v(0x0B)?.let { ((it - (v(0x33) ?: 101.0)) / 100).coerceAtLeast(0.0) } else null
    val dpfKey = PidKeys.sub(0x7A, 0)
    val parts = CombustionParts(
        engineOn = on, moving = (kmh ?: 0.0) > 1, rpm = rpm, turbo = turbo, boostBar = boost,
        dpf = diesel && supported.isNotEmpty() && PidCatalog.available(dpfKey, supported, unavailable), dpfKpa = v(dpfKey), catC = v(0x3C),
        fuelPct = v(0x2F), volts = values[PidKeys.ADAPTER_VOLTAGE]?.value ?: v(0x42),
    )
    val mode = stringResource(when {
        !connected -> R.string.dash_empty_title
        rpm == null -> R.string.no_value_yet
        !on -> R.string.state_engine_off
        (kmh ?: 0.0) < 2 -> R.string.drv_idle
        load != null && load < 12 -> R.string.drv_coast
        load != null && load > 60 -> R.string.drv_load
        else -> R.string.drv_drive
    }).replaceFirstChar { it.uppercase() }
    SectionCard(title = stringResource(R.string.drv_ice_title)) {
        ModeTitle(mode, kmh?.takeIf { on }?.let { Fmt.num(it, 0) + " km/h" + (load?.let { l -> " · " + Fmt.num(l, 0) + " %" } ?: "") })
        CombustionDiagram(parts)
    }
}
