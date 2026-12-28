package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import si.whitesmoke.obd.health.DiagSummary
import si.whitesmoke.obd.health.FaultReader
import si.whitesmoke.obd.obd.dtc.DtcSeverity
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.components.MenuGroup
import si.whitesmoke.obd.ui.components.MenuLine
import si.whitesmoke.obd.ui.components.MenuRow
import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.Detail
import si.whitesmoke.obd.obd.pid.PidCatalog
import androidx.compose.material3.AssistChip
import androidx.compose.foundation.layout.FlowRow
import si.whitesmoke.obd.ui.components.Basis
import si.whitesmoke.obd.ui.components.BasisTag
import si.whitesmoke.obd.ui.components.dataNames
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlin.math.abs
import kotlin.math.floor
import kotlinx.coroutines.launch
import si.whitesmoke.obd.obd.pid.PidKeys
import si.whitesmoke.obd.AppServices
import androidx.compose.ui.draw.drawBehind
import si.whitesmoke.obd.health.Certainty
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.health.InsightKind
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.health.VehicleReport
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.tr
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.DtcResult
import si.whitesmoke.obd.obd.EcuDtc
import si.whitesmoke.obd.obd.monitor.MonitorResult
import si.whitesmoke.obd.obd.monitor.MonitorTest
import si.whitesmoke.obd.obd.monitor.MonitorTests
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Samopreverjanj ne ponujamo, če jih povezano vozilo ne pozna (FS-UI-15). */
internal fun monitorOffered(connected: Boolean, selfTests: Boolean?, supported: Set<Int>) =
    !connected || selfTests != false || supported.isEmpty() || PidKeys.MONITOR_STATUS in supported

/**
 * Diagnoza (FS-NVG-07): zgoraj odgovor, ali je kaj narobe, pod njim naloge, spodaj pri palcu glavni gumb za branje.
 * Naloge odprejo svoje strani: stanje sistemov, napake, vsi krmilniki, samopreverjanja in brisanje.
 */
@Composable
fun DiagnosisScreen(app: AppServices, open: Open) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val engine by app.obd.engine.collectAsStateWithLifecycle()
    val insights by app.health.insights.collectAsStateWithLifecycle()
    val dtc by app.obd.dtc.collectAsStateWithLifecycle()
    val ecus by app.obd.ecuCodes.collectAsStateWithLifecycle()
    val modules by app.obd.modules.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val connected = state is ConnectionState.Connected
    val make = vin?.make ?: si.whitesmoke.obd.ui.components.LocalVehicle.current?.make
    val toyota = rememberToyotaEnabled(app) && app.obd.canAddressEcus
    val diesel = rememberFuel(app) == si.whitesmoke.obd.data.FuelType.DIESEL
    val sum = DiagSummary.of(dtc, ecus.values.filterIsInstance<EcuDtc.Codes>() + modules?.results.orEmpty().values, make, diesel)
    val warnings = insights.filter { it.severity >= Severity.WARN }
    val scope = rememberCoroutineScope()
    var reading by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val first = warnings.firstOrNull()
            when {
                !connected -> Notice(stringResource(R.string.health_connect_first), NoticeKind.INFO, stringResource(R.string.status_disconnected))
                sum.state == DiagSummary.State.CODES -> Notice(
                    listOfNotNull(sum.severity?.label?.get()?.replaceFirstChar { it.uppercase() }, first?.title?.get()).joinToString("\n"),
                    if (sum.severity == DtcSeverity.HIGH || warnings.any { it.severity == Severity.DANGER }) NoticeKind.DANGER else NoticeKind.WARN,
                    stringResource(R.string.dtc_count, sum.codes))
                first != null -> Notice(first.title.get(), if (warnings.any { it.severity == Severity.DANGER }) NoticeKind.DANGER else NoticeKind.WARN, stringResource(R.string.health_banner_warn, warnings.size))
                sum.state == DiagSummary.State.CLEAN -> Notice(stringResource(R.string.nav_clean_text), NoticeKind.OK, stringResource(R.string.nav_clean))
                sum.state == DiagSummary.State.PARTIAL -> Notice(stringResource(R.string.ecux_partial), NoticeKind.WARN)
                else -> Notice(stringResource(R.string.nav_unread_text), NoticeKind.INFO, stringResource(R.string.nav_unread))
            }
            MenuGroup(stringResource(R.string.nav_want)) {
                MenuRow(Icons.Filled.Warning, stringResource(R.string.nav_diag_codes), stringResource(R.string.nav_diag_codes_text), badge = sum.codes) { open(Tab.DIAG_CODES, 0) }
                MenuLine()
                if (!connected || toyota || app.obd.canReadModules) {
                    MenuRow(AppIcons.Gears, stringResource(R.string.nav_diag_units), stringResource(R.string.nav_diag_units_text), badge = sum.unitCodes) { open(Tab.DIAG_UNITS, 0) }
                    MenuLine()
                }
                MenuRow(AppIcons.Pulse, stringResource(R.string.nav_diag_systems), stringResource(R.string.nav_diag_systems_text), badge = warnings.size) { open(Tab.DIAG_SYSTEMS, 0) }
                if (monitorOffered(connected, engine.selfTests, supported)) {
                    MenuLine()
                    MenuRow(AppIcons.Stopwatch, stringResource(R.string.diag_monitor), stringResource(R.string.nav_monitor_text)) { open(Tab.DIAG_MONITOR, 0) }
                }
            }
            MenuGroup(stringResource(R.string.nav_fixed)) {
                MenuRow(Icons.Filled.Delete, stringResource(R.string.clr_tab), stringResource(R.string.nav_clear_text)) { open(Tab.DIAG_CLEAR, 0) }
                MenuLine()
                MenuRow(Icons.Filled.Share, stringResource(R.string.report_title), stringResource(R.string.nav_report_text)) { open(Tab.REPORT, 0) }
            }
        }
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            reading?.let { Text(stringResource(R.string.ecux_reading, it), style = MaterialTheme.typography.bodySmall) }
            if (!connected) Button(modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = { open(Tab.CONNECTION, 0) }) { Text(stringResource(R.string.connect_adapter)) }
            else Button(enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp), onClick = {
                busy = true
                scope.launch { try { FaultReader.all(app.obd, make, toyota) { reading = it.get() } } finally { busy = false; reading = null } }
            }) { Text(stringResource(if (busy) R.string.sys_reading else R.string.sys_read)) }
        }
    }
}

/** Kode vseh krmilnikov razen motorja (FS-TOY-05, FS-MOD-01) na svoji strani. */
@Composable
fun UnitCodesScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val connected = state is ConnectionState.Connected
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (!connected) Text(stringResource(R.string.dtc_connect_first))
        UnitCodes(app, connected)
    }
}

@Composable
fun MonitorScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val engine by app.obd.engine.collectAsStateWithLifecycle()
    val connected = state is ConnectionState.Connected
    MonitorPane(app, !connected || engine.selfTests != false, !connected || supported.isEmpty() || PidKeys.MONITOR_STATUS in supported)
}

/** Poročilo za mehanika na svoji strani (prej na dnu opozoril). */
@Composable
fun ReportScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val insights by app.health.insights.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp)) {
        if (state !is ConnectionState.Connected) Text(stringResource(R.string.health_connect_first)) else ReportCard(app, insights)
    }
}

@Composable
fun InsightsScreen(app: AppServices, open: Open) {
    val insights by app.health.insights.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val drives by app.settings.drives.collectAsStateWithLifecycle()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state !is ConnectionState.Connected) {
            Text(stringResource(R.string.health_connect_first), style = MaterialTheme.typography.bodyMedium)
            return@Column
        }
        // skupni vzrok je najpomembnejši odgovor, zato je nad seznamom sistemov (FS-HLT-10)
        insights.firstOrNull { it.primary }?.let { InsightCard(it) }
        SystemsCard(app, insights) { open(Tab.DIAG_CODES, 0) }
        if (insights.isEmpty()) Text(stringResource(R.string.health_collecting), style = MaterialTheme.typography.bodyMedium)
        // najprej nevarno, nato opozorila, informacije in na koncu »vse v redu«
        insights.filterNot { it.primary }.sortedWith(si.whitesmoke.obd.health.HealthAnalyzer.ORDER).forEach { InsightCard(it) }
        MenuGroup { MenuRow(Icons.Filled.Share, stringResource(R.string.report_title), stringResource(R.string.nav_report_text)) { open(Tab.REPORT, 0) } }
        Notice(stringResource(R.string.health_disclaimer), NoticeKind.INFO, stringResource(R.string.health_disclaimer_title))
        Text(
            stringResource(R.string.health_basis, drives.size) + " " +
                stringResource(if (s.healthBackground) R.string.health_bg_on else R.string.health_bg_off),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Poročilo za mehanika (FS-HLT-05): manjkajoče podatke najprej prebere, nato pokaže besedilo za kopiranje. */
@Composable
private fun ReportCard(app: AppServices, insights: List<Insight>) {
    val scope = rememberCoroutineScope()
    var busy by androidx.compose.runtime.remember { mutableStateOf(false) }
    var withVin by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var pdf by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<ByteArray?>(null) }
    var text by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf<String?>(null) }
    SectionCard(title = stringResource(R.string.report_title)) {
        Text(stringResource(R.string.report_text), style = MaterialTheme.typography.bodySmall)
        // nepopoln odgovor krmilnika mora biti v poročilu označen
        fun full(name: String, r: EcuDtc.Codes) = if (r.partial) "$name (" + tr("odgovor ni popoln", "incomplete answer") + ")" else name
        fun make(asPdf: Boolean) {
            busy = true
            scope.launch {
                try {
                    if (app.obd.dtc.value !is DtcResult.Codes) app.obd.readCodes()
                    if (app.obd.readiness.value == null) app.obd.readReadiness()
                    if (app.obd.freezeFrame.value == null) app.obd.readFreezeFrame()
                    val ecus = app.obd.ecuCodes.value.mapNotNull { (e, r) -> (r as? EcuDtc.Codes)?.let { full(e.label.get(), it) to it.codes } }.toMap() +
                        app.obd.modules.value?.results.orEmpty().map { (m, r) -> full(m.title.get(), r) to r.codes }
                    val whenText = si.whitesmoke.obd.platform.formatDateTimeShort(si.whitesmoke.obd.platform.currentTimeMillis(), Lang.current.name.lowercase())
                    if (asPdf) {
                        pdf = app.platform.renderPdf { c -> si.whitesmoke.obd.health.ReportPdf.draw(c, reportDoc(app, insights, ecus, whenText, withVin)) }
                        if (pdf == null) app.platform.toast(si.whitesmoke.obd.i18n.string(R.string.pdf_failed))
                    } else text = VehicleReport.build(app.settings.activeVehicle, app.obd.dtc.value, app.obd.freezeFrame.value,
                        app.obd.readiness.value, insights, app.obd.values.value, ecus, whenText, app.obd.vehicle.value?.make, carSections(app))
                } finally { busy = false }
            }
        }
        Button(enabled = !busy, onClick = { make(false) }) { Text(stringResource(R.string.report_make)) }
        androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(stringResource(R.string.pdf_text), style = MaterialTheme.typography.bodySmall)
        Toggle(withVin, stringResource(R.string.pdf_vin), stringResource(R.string.pdf_vin_text)) { withVin = it }
        si.whitesmoke.obd.ui.components.OutlinedButton(enabled = !busy, onClick = { make(true) }) { Text(stringResource(R.string.pdf_make)) }
    }
    val save = app.ui.rememberFileSaver { ok -> app.platform.toast(si.whitesmoke.obd.i18n.string(if (ok) R.string.file_saved else R.string.file_failed)) }
    pdf?.let { bytes ->
        val name = "WhiteSmoke-OBD-report.pdf"
        AlertDialog(
            onDismissRequest = { pdf = null },
            title = { Text(stringResource(R.string.pdf_ready)) },
            text = { Text(stringResource(R.string.pdf_ready_text)) },
            confirmButton = { Button(onClick = { app.platform.shareFile(name, "application/pdf", bytes); pdf = null }) { Text(stringResource(R.string.pdf_share)) } },
            dismissButton = { TextButton(onClick = { save(name, "application/pdf", bytes); pdf = null }) { Text(stringResource(R.string.save)) } },
        )
    }
    text?.let { t ->
        AlertDialog(
            onDismissRequest = { text = null },
            title = { Text(stringResource(R.string.report_title)) },
            text = { SelectionContainer {
                Text(t, style = MaterialTheme.typography.bodySmall, modifier = Modifier.verticalScroll(rememberScrollState())) } },
            confirmButton = { Button(onClick = { app.platform.copyText(t) }) { Text(stringResource(R.string.hyb_copy)) } },
            dismissButton = { TextButton(onClick = { text = null }) { Text(stringResource(R.string.close)) } },
        )
    }
}

/** Ena ugotovitev: nujnost = barva + ikona + besedilo (GR-UX-02), vrsta (zdaj / trend / napoved) kot oznaka. */
@Composable
internal fun InsightCard(i: Insight) {
    val st = LocalStatus.current
    val (fg, bg) = when (i.severity) {
        Severity.DANGER -> st.danger to st.dangerSoft
        Severity.WARN -> st.warn to st.warnSoft
        Severity.INFO -> st.info to st.infoSoft
        Severity.OK -> st.ok to st.okSoft
    }
    val icon = when (i.severity) {
        Severity.DANGER, Severity.WARN -> Icons.Filled.Warning
        Severity.INFO -> Icons.Filled.Info
        Severity.OK -> Icons.Filled.CheckCircle
    }
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp)).background(bg).padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(icon, null, tint = fg, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(severityLabel(i.severity)), color = fg, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Icon(if (i.kind == InsightKind.NOW) AppIcons.Pulse else AppIcons.Trend, null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(stringResource(kindLabel(i.kind)), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                Basis.of(i)?.let { BasisTag(it, i.title.get(), data = i.dataNames()) }
            }
            if (i.primary) Text(stringResource(R.string.cause_primary), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(i.title.get(), style = if (i.primary) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            i.certainty?.let { CertaintyLine(it) }
            Text(i.text.get(), style = MaterialTheme.typography.bodyMedium)
            if (i.chain.isNotEmpty()) CauseChain(i.chain.map { it.get() })
            if (i.proof.isNotEmpty()) {
                Text(stringResource(R.string.cause_why), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                i.proof.forEach { Text("• " + it.get(), style = MaterialTheme.typography.bodySmall) }
            }
            i.advice?.let {
                Text(stringResource(R.string.health_advice), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(it.get(), style = MaterialTheme.typography.bodySmall)
            }
            val open = LocalDetails.current
            val sensors = i.keys.mapNotNull { PidCatalog[it] }.distinct()
            if (sensors.isNotEmpty()) FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                sensors.take(6).forEach { d -> AssistChip(onClick = { open(Detail.Sensor(d)) }, label = { Text(d.name.get()) }) }
            }
            i.missing?.let {
                Text(stringResource(R.string.cause_missing), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Text(it.get(), style = MaterialTheme.typography.bodySmall)
            }
            if (i.primary) {
                Text(stringResource(R.string.cause_codes, i.codes.joinToString(", ")), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                if (i.unexplained.isNotEmpty()) Text(stringResource(R.string.cause_rest, i.unexplained.joinToString(", ")), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

/** Zanesljivost vzroka: znak in beseda, nikoli le barva. */
@Composable
private fun CertaintyLine(c: Certainty) {
    val st = LocalStatus.current
    val (icon, color, text) = when (c) {
        Certainty.CONFIRMED -> Triple(Icons.Filled.CheckCircle, st.ok, R.string.cert_confirmed)
        Certainty.LIKELY -> Triple(Icons.Filled.Info, st.info, R.string.cert_likely)
        Certainty.POSSIBLE -> Triple(Icons.Filled.Info, st.muted, R.string.cert_possible)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(stringResource(text), style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.Bold)
    }
}

/** Veriga vzrok → posledica: oštevilčeni koraki, povezani s črto. */
@Composable
private fun CauseChain(steps: List<String>) {
    val line = MaterialTheme.colorScheme.outline
    Text(stringResource(R.string.cause_chain), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    steps.forEachIndexed { k, s ->
        Row(Modifier.fillMaxWidth().drawBehind {
            val x = 12.dp.toPx()
            if (k < steps.lastIndex) drawLine(line, androidx.compose.ui.geometry.Offset(x, 24.dp.toPx()), androidx.compose.ui.geometry.Offset(x, size.height + 6.dp.toPx()), 2.dp.toPx())
        }, verticalAlignment = Alignment.Top) {
            androidx.compose.foundation.layout.Box(Modifier.size(24.dp).clip(androidx.compose.foundation.shape.CircleShape)
                .background(if (k == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Text("${k + 1}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold,
                    color = if (k == 0) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(10.dp))
            Text(s, style = MaterialTheme.typography.bodyMedium, fontWeight = if (k == 0) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f).padding(top = 2.dp))
        }
    }
}

private fun severityLabel(s: Severity) = when (s) {
    Severity.DANGER -> R.string.sev_danger
    Severity.WARN -> R.string.sev_warn
    Severity.INFO -> R.string.sev_info
    Severity.OK -> R.string.sev_ok
}

private fun kindLabel(k: InsightKind) = when (k) {
    InsightKind.NOW -> R.string.kind_now
    InsightKind.TREND -> R.string.kind_trend
    InsightKind.FORECAST -> R.string.kind_forecast
}

/** Samopreverjanja krmilnika (Mode 06): rezultati testov z mejami; poudarjeni izpadi vžiga po valjih. */
@Composable
private fun MonitorPane(app: AppServices, selfTests: Boolean, readiness: Boolean) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val result by app.obd.monitor.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val connected = state is ConnectionState.Connected
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (readiness) ReadinessCard(app, connected)
        if (selfTests) SectionCard(title = stringResource(R.string.m06_title)) {
            Text(stringResource(R.string.m06_text), style = MaterialTheme.typography.bodySmall)
            if (!connected) Text(stringResource(R.string.dtc_connect_first))
            Button(enabled = connected && !busy, onClick = {
                busy = true
                scope.launch { app.obd.readMonitorTests(); busy = false }
            }) { Text(stringResource(if (busy) R.string.m06_reading else R.string.m06_read)) }
            when (val r = result) {
                is MonitorResult.NotSupported -> Notice(r.reason.get(), NoticeKind.INFO)
                is MonitorResult.Failed -> Notice(stringResource(R.string.m06_failed), NoticeKind.WARN)
                is MonitorResult.Tests -> {
                    val failed = r.tests.count { !it.passed }
                    if (r.tests.isEmpty()) Notice(stringResource(R.string.m06_none), NoticeKind.INFO)
                    else if (failed == 0) Notice(stringResource(R.string.m06_all_ok, r.tests.size), NoticeKind.OK)
                    else Notice(stringResource(R.string.m06_some_failed, failed, r.tests.size), NoticeKind.WARN)
                }
                null -> Unit
            }
        }
        (result as? MonitorResult.Tests)?.tests?.let { tests ->
            val misfires = tests.filter { it.cylinder != null && it.tid == 0x0C }
            if (misfires.isNotEmpty()) SectionCard(title = stringResource(R.string.m06_misfire_title)) {
                Text(stringResource(R.string.m06_misfire_text), style = MaterialTheme.typography.bodySmall)
                misfires.sortedBy { it.cylinder }.forEach { t ->
                    MisfireRow(t, misfires.maxOf { it.value })
                }
            }
            tests.filter { !(it.cylinder != null && it.tid == 0x0C) }.groupBy { it.mid }.forEach { (mid, group) ->
                SectionCard(title = MonitorTests.midName(mid).get()) {
                    group.forEach { TestRow(it) }
                }
            }
        }
    }
}

@Composable
private fun MisfireRow(t: MonitorTest, maxValue: Double) {
    val st = LocalStatus.current
    val bad = t.value > 0
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.m06_cylinder, t.cylinder ?: 0), Modifier.width(72.dp), fontWeight = FontWeight.Medium)
        val frac = if (maxValue > 0) (t.value / maxValue).toFloat().coerceIn(0f, 1f) else 0f
        Box(
            Modifier.weight(1f).padding(horizontal = 8.dp).height(14.dp).clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            if (frac > 0f) Box(
                Modifier.fillMaxHeight().fillMaxWidth(frac).background(if (bad) st.warn else st.ok),
            )
        }
        Icon(if (bad) Icons.Filled.Warning else Icons.Filled.CheckCircle, null, tint = if (bad) st.warn else st.ok, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(4.dp))
        Text(Fmt.num(t.value, 0), fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TestRow(t: MonitorTest) {
    val st = LocalStatus.current
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(if (t.passed) Icons.Filled.CheckCircle else Icons.Filled.Warning, null,
            tint = if (t.passed) st.ok else st.danger, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(MonitorTests.tidName(t.mid, t.tid).get(), style = MaterialTheme.typography.bodyMedium)
            Text(
                stringResource(R.string.m06_limits, fmt(t.min), fmt(t.max), t.unit) + " · " +
                    stringResource(if (t.passed) R.string.m06_pass else R.string.m06_fail),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(fmt(t.value) + if (t.unit.isNotEmpty()) " " + t.unit else "", fontWeight = FontWeight.Bold)
    }
}

private fun fmt(x: Double): String = when {
    abs(x) >= 100 || x == floor(x) -> Fmt.num(x, 0)
    abs(x) >= 1 -> Fmt.num(x, 2)
    else -> Fmt.num(x, 3)
}

/** Pripravljenost za tehnični pregled (FS-RDY-01): stanje emisijskih samopreverjanj iz PID 0101. */
@Composable
private fun ReadinessCard(app: AppServices, connected: Boolean) {
    val r by app.obd.readiness.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var failed by remember { mutableStateOf(false) }
    val st = LocalStatus.current
    SectionCard(title = stringResource(R.string.rdy_title)) {
        Text(stringResource(R.string.rdy_text), style = MaterialTheme.typography.bodySmall)
        Button(enabled = connected && !busy, onClick = {
            busy = true; failed = false
            scope.launch { failed = app.obd.readReadiness() == null; busy = false }
        }) { Text(stringResource(R.string.rdy_read)) }
        if (failed) Notice(stringResource(R.string.rdy_failed), NoticeKind.WARN)
        r?.let { rd ->
            when {
                rd.mil -> Notice(stringResource(R.string.rdy_mil, rd.dtcCount), NoticeKind.WARN)
                rd.incomplete == 0 -> Notice(stringResource(R.string.rdy_all_ok, rd.monitors.size), NoticeKind.OK)
                else -> Notice(stringResource(R.string.rdy_some, rd.incomplete, rd.monitors.size), NoticeKind.WARN)
            }
            rd.monitors.forEach { m ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (m.complete) Icons.Filled.CheckCircle else Icons.Filled.Warning, null,
                        tint = if (m.complete) st.ok else st.warn, modifier = Modifier.size(20.dp))
                    Text(m.name.get(), Modifier.weight(1f).padding(start = 8.dp))
                    Text(stringResource(if (m.complete) R.string.rdy_complete else R.string.rdy_incomplete),
                        color = if (m.complete) st.ok else st.warn, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
