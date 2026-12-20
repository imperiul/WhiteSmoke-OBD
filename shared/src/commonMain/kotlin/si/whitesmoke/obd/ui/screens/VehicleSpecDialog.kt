package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.BasisTag
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.floor
import kotlinx.coroutines.launch
import si.whitesmoke.obd.data.AiSpecParser
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.data.Vehicle
import si.whitesmoke.obd.data.VehicleSpec
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.formatString
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.net.EngineOption
import si.whitesmoke.obd.net.EuVehicleData
import si.whitesmoke.obd.net.LookupResult
import si.whitesmoke.obd.net.VehicleLookup
import si.whitesmoke.obd.platform.AppPlatform
import si.whitesmoke.obd.ui.LocalPlatform
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton

/** Število iz polja: sprejme decimalno vejico ali piko; prazno ali neveljavno → null. */
private fun num(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it > 0 }

private fun show(d: Double?): String = when {
    d == null -> ""
    d == floor(d) -> d.toLong().toString()
    else -> d.toString().let { if (Lang.current != AppLanguage.EN) it.replace('.', ',') else it }
}

private sealed interface LookupState {
    data object Idle : LookupState
    data object Busy : LookupState
    data class Message(val text: String, val ok: Boolean) : LookupState
}

/**
 * Podatki o vozilu (FS-VOZ-04, FS-VOZ-05; zahteva lastnika 7. 12. 2026): ročno se vpišejo samo osnovni podatki
 * (znamka, model, letnik, gorivo, po želji VIN); podatke o motorju aplikacija na pritisk gumba poišče na spletu
 * (EPA fueleconomy.gov, NHTSA vPIC). Ročni popravek podatkov motorja je skrit in neobvezen.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
/** [reported] = gorivo, ki ga sporoča povezano vozilo (le za trenutno povezano vozilo), za opozorilo ob nasprotju */
fun VehicleSpecDialog(vehicle: Vehicle, onDismiss: () -> Unit, reported: FuelType = FuelType.UNKNOWN, onSave: (Vehicle) -> Unit) {
    val ctx = LocalPlatform.current
    val scope = rememberCoroutineScope()
    val s0 = vehicle.spec ?: VehicleSpec()
    var make by remember { mutableStateOf(vehicle.make ?: "") }
    var model by remember { mutableStateOf(s0.model ?: "") }
    var year by remember { mutableStateOf(vehicle.year?.toString() ?: "") }
    var vin by remember { mutableStateOf(vehicle.vin ?: "") }
    var fuel by remember { mutableStateOf(s0.fuel) }
    var turbo by remember { mutableStateOf(s0.turbo) }
    var disp by remember { mutableStateOf(show(s0.displacementL)) }
    var cyl by remember { mutableStateOf(s0.cylinders?.toString() ?: "") }
    var kw by remember { mutableStateOf(show(s0.powerKw)) }
    var idle by remember { mutableStateOf(show(s0.idleRpm)) }
    var red by remember { mutableStateOf(show(s0.redlineRpm)) }
    var boost by remember { mutableStateOf(show(s0.maxBoostBar)) }
    var source by remember { mutableStateOf(s0.source) }
    var lookup by remember { mutableStateOf<LookupState>(LookupState.Idle) }
    var models by remember { mutableStateOf<List<String>>(emptyList()) }
    var engines by remember { mutableStateOf<List<EngineOption>>(emptyList()) }
    var advanced by remember { mutableStateOf(false) }
    var aiOpen by remember { mutableStateOf(false) }
    var aiText by remember { mutableStateOf("") }
    var aiMsg by remember { mutableStateOf<Pair<String, Boolean>?>(null) }
    val txtAiNone = stringResource(R.string.ai_none)
    val txtAiDone = stringResource(R.string.ai_done)
    val txtNoTurbo = stringResource(R.string.ai_no_turbo)
    val txtIdle = stringResource(R.string.ai_idle_short)
    val txtRed = stringResource(R.string.ai_red_short)

    val yearInt = year.trim().toIntOrNull()?.takeIf { it in 1980..2100 }
    val vinClean = vin.uppercase().filter { it.isLetterOrDigit() }

    val txtNone = stringResource(R.string.veh_lookup_none)
    val txtModelsNone = stringResource(R.string.veh_models_none)
    val txtFailed = stringResource(R.string.veh_lookup_failed)
    val txtDone = stringResource(R.string.veh_lookup_done)
    val txtPick = stringResource(R.string.veh_pick_engine)
    val txtCyl = stringResource(R.string.veh_cyl_short)
    val txtCommon = stringResource(R.string.veh_most_common)

    /** Vpiše najdene podatke; vrne opis najdenega (prazen, če ni nič novega). */
    fun apply(r: LookupResult, src: String): List<String> {
        val filled = mutableListOf<String>()
        if (make.isBlank()) r.make?.let { make = it }
        if (year.isBlank()) r.year?.let { year = it.toString() }
        if (model.isBlank()) r.spec.model?.let { model = it }
        if (r.spec.fuel != FuelType.UNKNOWN) { fuel = r.spec.fuel; filled += r.spec.fuel.label.get() }
        r.spec.displacementL?.let { disp = show(it); filled += Fmt.num(it, 1) + " L" }
        r.spec.cylinders?.let { cyl = it.toString(); filled += "$it $txtCyl" }
        r.spec.turbo?.let { turbo = it; if (it) filled += "turbo" }
        r.spec.powerKw?.let { kw = show(it); filled += Fmt.num(it, 0) + " kW" }
        if (filled.isNotEmpty()) source = src
        return filled
    }

    fun pickEngine(e: EngineOption) {
        e.spec?.let { sp -> engines = emptyList(); lookup = LookupState.Message(formatString(txtDone, apply(LookupResult(null, null, sp), "rdw").joinToString(" · ")), true); return }
        lookup = LookupState.Busy
        scope.launch {
            VehicleLookup.engineDetails(e.id).fold(
                onSuccess = { r -> engines = emptyList(); lookup = LookupState.Message(formatString(txtDone, apply(r, "epa").joinToString(" · ")), true) },
                onFailure = { ex -> lookup = LookupState.Message(formatString(txtFailed, ex.message ?: ex::class.simpleName), false) },
            )
        }
    }

    /** En gumb za vse: najprej VIN (NHTSA), nato znamka + model + letnik (EPA). */
    fun searchAll() {
        lookup = LookupState.Busy
        engines = emptyList()
        scope.launch {
            val found = mutableListOf<String>()
            var error: String? = null
            if (vinClean.length == 17) {
                VehicleLookup.byVin(vinClean, yearInt).onSuccess { found += apply(it, "vpic") }.onFailure { error = it.message }
            }
            val y = year.trim().toIntOrNull()
            // 1) Evropa: register RDW (pokriva evropske modele), 2) ZDA: EPA
            var eu: List<EngineOption> = emptyList()
            if (make.isNotBlank() && model.isNotBlank() && y != null) {
                EuVehicleData.engineOptions(make, model, y).fold(
                    onSuccess = { list -> eu = list },
                    onFailure = { error = it.message ?: it::class.simpleName },
                )
                when {
                    eu.size == 1 -> { found += apply(LookupResult(null, null, eu[0].spec!!), "rdw"); error = null }
                    eu.size > 1 -> { engines = eu; error = null }
                }
            }
            if (eu.isEmpty() && make.isNotBlank() && model.isNotBlank() && y != null) {
                VehicleLookup.engineOptions(make, model, y).fold(
                    onSuccess = { list ->
                        when {
                            list.size == 1 -> VehicleLookup.engineDetails(list[0].id).onSuccess { found += apply(it, "epa") }
                            list.size > 1 -> engines = list
                        }
                    },
                    onFailure = { if (found.isEmpty()) error = it.message ?: it::class.simpleName },
                )
            }
            lookup = when {
                engines.isNotEmpty() -> LookupState.Message(txtPick, true)
                found.isNotEmpty() -> LookupState.Message(formatString(txtDone, found.distinct().joinToString(" · ")), true)
                error != null -> LookupState.Message(formatString(txtFailed, error), false)
                else -> LookupState.Message(txtNone, false)
            }
        }
    }

    fun build(): Vehicle {
        val spec = VehicleSpec(
            model = model.trim().ifEmpty { null }, fuel = fuel, turbo = turbo,
            displacementL = num(disp)?.takeIf { it < 10 }, cylinders = cyl.trim().toIntOrNull()?.takeIf { it in 1..16 },
            powerKw = num(kw), idleRpm = num(idle)?.takeIf { it in 300.0..2000.0 },
            redlineRpm = num(red)?.takeIf { it in 2000.0..12000.0 }, maxBoostBar = num(boost)?.takeIf { it < 5 },
            source = source ?: "manual",
        )
        return vehicle.copy(
            make = make.trim().ifEmpty { null }, year = yearInt,
            vin = vinClean.takeIf { it.length == 17 } ?: vehicle.vin,
            spec = spec.takeIf { !it.isEmpty || it.model != null },
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(stringResource(R.string.veh_spec_title) + " – " + vehicle.name,
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Notice(stringResource(R.string.veh_spec_hint), NoticeKind.INFO)

                // ------------------------------------------------------------------ osnovni podatki (ročno)
                Field(make, { make = it.take(30) }, stringResource(R.string.veh_make), caps = true)
                Field(model, { model = it.take(40) }, stringResource(R.string.veh_model), caps = true)
                if (models.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    models.take(40).forEach { m -> FilterChip(selected = m == model, onClick = { model = m }, label = { Text(m) }) }
                }
                TextButton(enabled = make.isNotBlank() && lookup != LookupState.Busy, onClick = {
                    lookup = LookupState.Busy
                    scope.launch {
                        val eu = EuVehicleData.models(make, yearInt).getOrDefault(emptyList())
                        (if (eu.isNotEmpty()) Result.success(eu) else VehicleLookup.models(make, yearInt)).fold(
                            onSuccess = { list -> models = list; lookup = if (list.isEmpty()) LookupState.Message(txtModelsNone, false) else LookupState.Idle },
                            onFailure = { e -> lookup = LookupState.Message(formatString(txtFailed, e.message ?: e::class.simpleName), false) },
                        )
                    }
                }) { Text(stringResource(R.string.veh_lookup_models)) }
                Field(year, { year = it.filter(Char::isDigit).take(4) }, stringResource(R.string.veh_year), KeyboardType.Number)
                Text(stringResource(R.string.veh_fuel), style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FuelType.entries.forEach { f -> FilterChip(selected = fuel == f, onClick = { fuel = f }, label = { Text(f.label.get()) }) }
                }
                // vpis nasprotuje vozilu (FS-VOZ-10): diagnoza uporabi podatek vozila
                if (FuelType.conflicts(fuel, reported)) Notice(formatString(stringResource(R.string.veh_fuel_conflict), reported.label.get()), NoticeKind.WARN)
                Field(vin, { vin = it.uppercase().filter(Char::isLetterOrDigit).take(17) }, stringResource(R.string.veh_vin_hint), caps = true)

                // ------------------------------------------------------------------ splet (samo na pritisk)
                Button(
                    enabled = lookup != LookupState.Busy && (vinClean.length == 17 || (make.isNotBlank() && model.isNotBlank() && yearInt != null)),
                    onClick = { searchAll() }, modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Filled.Search, null)
                    Text(stringResource(R.string.veh_online), Modifier.padding(start = 8.dp))
                }
                Text(stringResource(R.string.veh_online_hint), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                when (val l = lookup) {
                    LookupState.Busy -> Text(stringResource(R.string.veh_lookup_busy))
                    is LookupState.Message -> Notice(l.text, when { engines.isNotEmpty() -> NoticeKind.INFO; l.ok -> NoticeKind.OK; else -> NoticeKind.WARN })
                    LookupState.Idle -> Unit
                }
                engines.forEachIndexed { i, e ->
                    OutlinedButton(onClick = { pickEngine(e) }, modifier = Modifier.fillMaxWidth()) {
                        Text(e.spec?.let { optionLabel(it, txtCyl, if (i == 0) txtCommon else null) } ?: e.label)
                    }
                }
                if (lookup is LookupState.Message && (lookup as LookupState.Message).ok.not() && make.isNotBlank()) {
                    OutlinedButton(onClick = {
                        val q = listOf(make, model, year).filter { it.isNotBlank() }.joinToString(" ") +
                            if (Lang.current == AppLanguage.SL) " tehnični podatki motor" else " engine specifications"
                        ctx.webSearch(q)
                    }) { Text(stringResource(R.string.veh_browser)) }
                }

                // ------------------------------------------------------------------ pomoč z AI (FS-VOZ-09)
                Row(
                    Modifier.fillMaxWidth().clickable { aiOpen = !aiOpen }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.ai_title), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold)
                    Icon(if (aiOpen) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
                }
                if (aiOpen) {
                    Text(stringResource(R.string.ai_steps), style = MaterialTheme.typography.bodySmall)
                    val prompt = AiSpecParser.prompt(make, model, year, fuel, Lang.current == AppLanguage.SL)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AI_TOOLS.forEach { (name, url) ->
                            OutlinedButton(enabled = make.isNotBlank() || model.isNotBlank(), onClick = { askAi(ctx, prompt, url) }) { Text(name) }
                        }
                        // katero koli drugo AI aplikacijo uporabnika: vprašanje se samo kopira
                        OutlinedButton(enabled = make.isNotBlank() || model.isNotBlank(), onClick = { askAi(ctx, prompt, null) }) {
                            Text(stringResource(R.string.ai_other))
                        }
                    }
                    if (make.isBlank() && model.isBlank()) Text(stringResource(R.string.ai_need_make), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error)
                    Text(stringResource(R.string.ai_privacy), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = aiText, onValueChange = { aiText = it.take(6000) }, minLines = 4, maxLines = 10,
                        label = { Text(stringResource(R.string.ai_paste_label)) }, modifier = Modifier.fillMaxWidth(),
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { ctx.readClipboard()?.let { aiText = it.take(6000) } }) { Text(stringResource(R.string.ai_paste)) }
                        Button(enabled = aiText.isNotBlank(), onClick = {
                            val p = AiSpecParser.parse(aiText)
                            val filled = mutableListOf<String>()
                            if (make.isBlank()) p.make?.let { make = it.take(30); filled += it }
                            if (model.isBlank()) p.model?.let { model = it.take(40); filled += it }
                            if (year.isBlank()) p.year?.let { year = it.toString(); filled += it.toString() }
                            if (p.fuel != FuelType.UNKNOWN) { fuel = p.fuel; filled += p.fuel.label.get() }
                            p.displacementL?.let { disp = show(it); filled += Fmt.num(it, 1) + " L" }
                            p.cylinders?.let { cyl = it.toString(); filled += "$it $txtCyl" }
                            p.turbo?.let { turbo = it; filled += if (it) "turbo" else txtNoTurbo }
                            p.powerKw?.let { kw = show(it); filled += Fmt.num(it, 0) + " kW" }
                            p.idleRpm?.let { idle = show(floor(it + 0.5)); filled += "$txtIdle ${Fmt.num(it, 0)}" }
                            p.redlineRpm?.let { red = show(it); filled += "$txtRed ${Fmt.num(it, 0)}" }
                            p.maxBoostBar?.let { boost = show(it); filled += Fmt.num(it, 2) + " bar" }
                            if (filled.isNotEmpty()) { source = "ai"; advanced = true }
                            aiMsg = if (filled.isEmpty()) txtAiNone to false else formatString(txtAiDone, filled.joinToString(" · ")) to true
                        }) { Text(stringResource(R.string.ai_parse)) }
                    }
                    aiMsg?.let { (t, ok) -> Notice(t, if (ok) NoticeKind.OK else NoticeKind.WARN) }
                }

                // ------------------------------------------------------------------ podatki motorja (skrito, neobvezno)
                Row(
                    Modifier.fillMaxWidth().clickable { advanced = !advanced }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.veh_manual_more), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold)
                    Icon(if (advanced) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
                }
                if (advanced) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.veh_turbo), style = MaterialTheme.typography.labelLarge)
                        // register EU turba ne vodi: predizpolnjena vrednost je sklep iz moči
                        if (source == "rdw" && turbo != null) BasisTag(Basis.TURBO, stringResource(R.string.veh_turbo))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = turbo == null, onClick = { turbo = null }, label = { Text(stringResource(R.string.veh_unknown)) })
                        FilterChip(selected = turbo == true, onClick = { turbo = true }, label = { Text(stringResource(R.string.veh_yes)) })
                        FilterChip(selected = turbo == false, onClick = { turbo = false }, label = { Text(stringResource(R.string.veh_no)) })
                    }
                    Field(disp, { disp = it.take(5) }, stringResource(R.string.veh_disp), KeyboardType.Decimal)
                    Field(cyl, { cyl = it.filter(Char::isDigit).take(2) }, stringResource(R.string.veh_cyl), KeyboardType.Number)
                    Field(kw, { kw = it.take(5) }, stringResource(R.string.veh_power), KeyboardType.Decimal)
                    Field(idle, { idle = it.filter(Char::isDigit).take(4) }, stringResource(R.string.veh_idle), KeyboardType.Number)
                    Field(red, { red = it.filter(Char::isDigit).take(5) }, stringResource(R.string.veh_red), KeyboardType.Number)
                    if (turbo != false) Field(boost, { boost = it.take(4) }, stringResource(R.string.veh_boost), KeyboardType.Decimal)
                } else {
                    // kratek povzetek tega, kar je znano
                    val known = listOfNotNull(
                        num(disp)?.let { Fmt.num(it, 1) + " L" }, cyl.toIntOrNull()?.let { "$it $txtCyl" },
                        turbo?.let { if (it) "turbo" else null }, num(kw)?.let { Fmt.num(it, 0) + " kW" },
                    )
                    if (known.isNotEmpty()) Text(known.joinToString(" · "), style = MaterialTheme.typography.bodySmall)
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    Button(onClick = { onSave(build()) }) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
}

@Composable
private fun Field(value: String, onChange: (String) -> Unit, label: String, type: KeyboardType = KeyboardType.Text, caps: Boolean = false) {
    OutlinedTextField(
        value = value, onValueChange = onChange, singleLine = true, label = { Text(label) },
        keyboardOptions = KeyboardOptions(keyboardType = type,
            capitalization = if (caps) KeyboardCapitalization.Words else KeyboardCapitalization.None),
        modifier = Modifier.fillMaxWidth(),
    )
}

/** Oznaka različice iz registra EU, npr. »1,6 L · 4 valji · dizel · 85 kW · turbo«. */
private fun optionLabel(s: VehicleSpec, cyl: String, extra: String?): String = listOfNotNull(
    s.displacementL?.let { Fmt.num(it, 1) + " L" }, s.cylinders?.let { "$it $cyl" }, s.fuel.label.get(),
    s.powerKw?.let { Fmt.num(it, 0) + " kW" }, if (s.turbo == true) "turbo" else null, extra,
).joinToString(" · ")

/**
 * Zunanja AI orodja (FS-VOZ-09): odprejo se v brskalniku telefona. Aplikacija ne pošlje ničesar – vprašanje (brez VIN)
 * samo kopira v odložišče; kjer spletni naslov to podpira, je vprašanje že vpisano.
 */
private val AI_TOOLS = listOf(
    "ChatGPT" to "https://chatgpt.com/?q=",
    "Gemini" to "https://gemini.google.com/app",
    "Copilot" to "https://copilot.microsoft.com/?q=",
    "Perplexity" to "https://www.perplexity.ai/search?q=",
)

/** [url] = null: samo kopira vprašanje (za katero koli AI aplikacijo uporabnika). */
private fun askAi(ctx: AppPlatform, prompt: String, url: String?) {
    ctx.copyText(prompt)
    ctx.toast(string(if (url == null) R.string.ai_copied_only else R.string.ai_copied))
    if (url == null) return
    val target = if (url.endsWith("=")) url + si.whitesmoke.obd.platform.urlEncode(prompt) else url
    if (!ctx.openUrl(target)) ctx.toast(string(R.string.dtc_no_browser))
}
