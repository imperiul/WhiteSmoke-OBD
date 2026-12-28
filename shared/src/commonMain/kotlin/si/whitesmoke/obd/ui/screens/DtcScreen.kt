package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.data.FuelType
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcKind
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.dtc.DtcInfo
import si.whitesmoke.obd.obd.dtc.DtcLibrary
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.ui.LocalPlatform
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/**
 * Napake (FS-DTC): pasivno branje shranjenih (03), čakajočih (07) in trajnih (0A) kod, vgrajena razlaga z vzroki in rešitvami ter gumb
 * »Poišči na spletu«, ki odpre brskalnik telefona (iskanje izvede brskalnik). Brisanja napak ni.
 */
@Composable
fun DtcScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val dtc by app.obd.dtc.collectAsStateWithLifecycle()
    val vehicle by app.obd.vehicle.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val connected = state is ConnectionState.Connected

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Notice(stringResource(R.string.dtc_disclaimer), NoticeKind.WARN, stringResource(R.string.dtc_disclaimer_title))

        SectionCard(title = stringResource(R.string.dtc_title)) {
            Text(stringResource(R.string.dtc_text), style = MaterialTheme.typography.bodySmall)
            if (!connected) Text(stringResource(R.string.dtc_connect_first), style = MaterialTheme.typography.bodyMedium)
            Button(enabled = connected && !busy, onClick = {
                busy = true
                scope.launch { app.obd.readCodes(); busy = false }
            }) { Text(stringResource(R.string.dtc_read)) }
            when (val r = dtc) {
                is DtcResult.Codes ->
                    if (r.codes.isEmpty()) Notice(stringResource(R.string.dtc_none), NoticeKind.OK)
                    else Text(stringResource(R.string.dtc_count, r.codes.size), fontWeight = FontWeight.Bold)
                is DtcResult.Failed -> Notice(stringResource(R.string.dtc_failed, r.message), NoticeKind.WARN)
                null -> Unit
            }
            if ((dtc as? DtcResult.Codes)?.partial == true) Notice(stringResource(R.string.ecux_partial), NoticeKind.WARN)
            (dtc as? DtcResult.Codes)?.unsupported?.takeIf { it.isNotEmpty() }?.let { u ->
                Text(stringResource(R.string.dtc_unsupported, u.map { kindLabel(it) }.joinToString(", ")),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(stringResource(R.string.dtc_kinds_help), style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // najprej skupni vzrok vseh kod, nato vsaka koda posebej (FS-HLT-10)
        val insights by app.health.insights.collectAsStateWithLifecycle()
        if ((dtc as? DtcResult.Codes)?.codes?.isNotEmpty() == true) insights.firstOrNull { it.primary || it.id == "cause-none" }?.let { InsightCard(it) }

        (dtc as? DtcResult.Codes)?.let { r ->
            val diesel = rememberFuel(app) == FuelType.DIESEL
            r.codes.forEach { code -> DtcCard(DtcLibrary.explain(code, vehicle?.make, diesel), r.kindsOf(code), vehicle?.make) }
        }

        if ((dtc as? DtcResult.Codes)?.byKind?.get(DtcKind.STORED)?.isNotEmpty() == true) FreezeFrameCard(app)

        if ((dtc as? DtcResult.Codes)?.codes?.isNotEmpty() == true) Text(stringResource(R.string.dtc_search_hint),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

        UnitCodes(app, connected)
    }
}

/** Napake drugih krmilnikov: Toyota / Lexus (FS-TOY-05) in vse znamke (FS-MOD-01; pri Toyoti poleg prvih še ostali). */
@Composable
internal fun UnitCodes(app: AppServices, connected: Boolean) {
    val vehicle by app.obd.vehicle.collectAsStateWithLifecycle()
    val toyota = rememberToyotaEnabled(app)
    if (toyota && (!connected || app.obd.canAddressEcus)) EcuCodesSection(app)
    if (!connected || app.obd.canReadModules) ModuleCodesSection(app, vehicle?.make ?: si.whitesmoke.obd.ui.components.LocalVehicle.current?.make, toyota = toyota)
}

/** Zamrznjena slika (FS-DTC-10): razmere v trenutku, ko je krmilnik zaznal napako. */
@Composable
private fun FreezeFrameCard(app: AppServices) {
    val frame by app.obd.freezeFrame.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    SectionCard(title = stringResource(R.string.freeze_title)) {
        Text(stringResource(R.string.freeze_text), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(enabled = !busy, onClick = { busy = true; scope.launch { app.obd.readFreezeFrame(); busy = false } }) { Text(stringResource(R.string.freeze_read)) }
        frame?.let { f ->
            if (f.isEmpty) Text(stringResource(R.string.freeze_none), style = MaterialTheme.typography.bodyMedium)
            else {
                f.code?.let { Text(stringResource(R.string.freeze_code, it), fontWeight = FontWeight.Bold) }
                f.values.forEach { (d, v) -> KeyValue(d.name.get(), "${Fmt.value(d, v)} ${d.unit}") }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DtcCard(info: DtcInfo, kinds: List<DtcKind>, make: String?) {
    val ctx = LocalPlatform.current
    var open by rememberSaveable(info.code) { mutableStateOf(true) }
    Card(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(info.code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleLarge)
                    Text(info.title.get(), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                }
                Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                SeverityChip(info.severity)
                kinds.forEach { KindChip(it) }
            }
            info.danger?.let { Notice(it.get(), if (info.severity == DtcSeverity.HIGH) NoticeKind.DANGER else NoticeKind.WARN) }
            if (open) DtcDetails(info)
            OutlinedButton(onClick = { ctx.webSearch(DtcLibrary.searchQuery(info.code, make, Lang.current == AppLanguage.SL)) }) {
                Icon(Icons.Filled.Search, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.dtc_search))
            }
        }
    }
}

/** Vzroki, nasvet in izvor razlage – enako za motor in vse druge krmilnike (FS-DTC-11). */
@Composable
internal fun DtcDetails(info: DtcInfo) {
    info.failure?.let { Text(stringResource(R.string.dtc_failure, it.get()), style = MaterialTheme.typography.bodyMedium) }
    Text(stringResource(R.string.dtc_causes), fontWeight = FontWeight.Bold)
    Text(info.causes.get(), style = MaterialTheme.typography.bodyMedium)
    Text(stringResource(R.string.dtc_fixes), fontWeight = FontWeight.Bold)
    Text(info.fixes.get(), style = MaterialTheme.typography.bodyMedium)
    info.source.label?.let { Text(it.get(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
}

/** Koda drugega krmilnika: pomen, nujnost in opozorilo vedno vidni, vzroki in nasvet na dotik. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun DtcLine(code: String, make: String?) {
    val ctx = LocalPlatform.current
    val info = remember(code, make, Lang.current) { DtcLibrary.explain(code, make) }
    var open by rememberSaveable(code) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth().clickable { open = !open }.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(code, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text(info.title.get(), style = MaterialTheme.typography.bodyMedium)
            }
            Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, stringResource(R.string.dtc_causes))
        }
        SeverityChip(info.severity)
        info.danger?.let { Notice(it.get(), if (info.severity == DtcSeverity.HIGH) NoticeKind.DANGER else NoticeKind.WARN) }
        if (open) {
            DtcDetails(info)
            OutlinedButton(onClick = { ctx.webSearch(DtcLibrary.searchQuery(info.code, make, Lang.current == AppLanguage.SL)) }) {
                Icon(Icons.Filled.Search, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(R.string.dtc_search))
            }
        }
    }
}

/** Nujnost: barva + ikona + besedilo (GR-UX-02, nikoli samo barva). */
@Composable
private fun SeverityChip(sev: DtcSeverity) {
    val s = LocalStatus.current
    val (fg, bg) = when (sev) {
        DtcSeverity.LOW -> s.info to s.infoSoft
        DtcSeverity.MEDIUM -> s.warn to s.warnSoft
        DtcSeverity.HIGH -> s.danger to s.dangerSoft
    }
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (sev == DtcSeverity.LOW) Icons.Filled.Info else Icons.Filled.Warning, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(sev.label.get(), color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun kindLabel(kind: DtcKind): String = stringResource(
    when (kind) {
        DtcKind.STORED -> R.string.dtc_kind_stored
        DtcKind.PENDING -> R.string.dtc_kind_pending
        DtcKind.PERMANENT -> R.string.dtc_kind_permanent
    }
)

/** Vrsta kode (FS-DTC-05): ikona + besedilo, nevtralna barva (nujnost kaže SeverityChip). */
@Composable
private fun KindChip(kind: DtcKind) {
    val fg = MaterialTheme.colorScheme.onSecondaryContainer
    Row(
        Modifier.clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = when (kind) {
            DtcKind.STORED -> Icons.Filled.CheckCircle
            DtcKind.PENDING -> Icons.Filled.DateRange
            DtcKind.PERMANENT -> Icons.Filled.Lock
        }
        Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(kindLabel(kind), color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
    }
}
