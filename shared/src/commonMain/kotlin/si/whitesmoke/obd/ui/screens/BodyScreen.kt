package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.shown
import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.Detail
import androidx.compose.ui.semantics.Role
import si.whitesmoke.obd.sim.DemoCar
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.body.BodyData
import si.whitesmoke.obd.obd.body.BodyFamily
import si.whitesmoke.obd.obd.body.BodyGroup
import si.whitesmoke.obd.obd.body.BodyItem
import si.whitesmoke.obd.obd.body.BodyKind
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.DevReportButton
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline

/** Znamka, po kateri se berejo naprave: ročna izbira, sicer VIN ali profil. Sporoči jo tudi plasti OBD. */
@Composable
fun rememberBodyFamily(app: AppServices): BodyFamily? {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val family = BodyFamily.entries.firstOrNull { it.name == vehicle?.bodySource }
        ?: if ((state as? ConnectionState.Connected)?.demo == true && app.obd.demoCar == DemoCar.MIXED) BodyFamily.HYUNDAI_KIA else BodyFamily.of(vin?.make ?: vehicle?.make)
    DisposableEffect(family) { app.obd.setBodyFamily(family); onDispose { } }
    return family
}

/** Ali je vozilo poslalo vsaj eno stanje – šele tedaj se zaslon Naprave ponudi (FS-UI-15). */
fun BodyData?.usable(family: BodyFamily?): Boolean = this != null && this.family == family && !silent && values.isNotEmpty()

/** Vrstica na prvi strani, ki odpre zaslon Naprave (FS-NAP-03). Sama ničesar ne bere. */
@Composable
fun BodyEntryCard(onOpen: () -> Unit) {
    SectionCard(Modifier.clickable(onClick = onOpen)) {
        Text(stringResource(R.string.body_title).uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
        Text(stringResource(R.string.body_card_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * Zaslon Naprave v vozilu (FS-NAP-03): luči, vrata, pasovi, ogrevanje, klima – kar vozilo pošlje. Bere se le, dokler
 * je zaslon odprt. Česar vozilo ne pošlje, se ne pokaže.
 */
@Composable
fun BodyScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val data by app.obd.body.shown()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val connected = state as? ConnectionState.Connected
    val make = vin?.make ?: vehicle?.make
    val family = rememberBodyFamily(app)

    DisposableEffect(family, connected != null) {
        app.obd.setBodyDemand(true)
        onDispose { app.obd.setBodyDemand(false) }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (connected == null) { Text(stringResource(R.string.health_connect_first)); return@Column }
        if (!app.obd.canReadBody) { Notice(stringResource(R.string.body_not_can), NoticeKind.WARN); return@Column }
        val d = data?.takeIf { it.family == family }
        when {
            family == null -> Notice(if (make == null) stringResource(R.string.body_unknown_make) else stringResource(R.string.body_no_make, make), NoticeKind.WARN)
            d == null -> { Text(stringResource(R.string.body_waiting)); LinearProgressIndicator(Modifier.fillMaxWidth()) }
            d.silent -> {
                Notice(stringResource(R.string.body_silent, family.label), NoticeKind.WARN)
                Button(onClick = { app.obd.resetBody() }) { Text(stringResource(R.string.body_retry)) }
            }
            else -> {
                BodyGroup.entries.forEach { g ->
                    val items = BodyItem.entries.filter { it.group == g && it in d.values }
                    if (items.isNotEmpty()) SectionCard(title = g.label.get()) { Tiles(items, d.values) }
                }
                Text(stringResource(R.string.body_missing_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Notice(stringResource(R.string.body_experimental), NoticeKind.INFO, stringResource(R.string.hyb_experimental_title))
        SectionCard(title = stringResource(R.string.body_make)) { BodyMakeRow(app, family) }
        if (family != null) SectionCard(title = stringResource(R.string.hyb_capture)) {
            Text(stringResource(R.string.body_report_text), style = MaterialTheme.typography.bodySmall)
            DevReportButton(app, "Vehicle functions report", enabled = true) { app.obd.captureBody(it) }
        }
    }
}

/** Ploščice v dveh (tablica: štirih) stolpcih. */
@Composable
private fun Tiles(items: List<BodyItem>, values: Map<BodyItem, Double>) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val columns = if (maxWidth >= 560.dp) 4 else 2
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.chunked(columns).forEach { row ->
                Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { BodyTile(Modifier.weight(1f).fillMaxHeight(), it, values.getValue(it)) }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun bodyWord(item: BodyItem, value: Double): String {
    val on = value == 1.0
    return when (item.kind) {
        BodyKind.SWITCH -> stringResource(if (on) R.string.body_on else R.string.body_off)
        BodyKind.OPEN -> stringResource(if (on) R.string.body_open else R.string.body_closed)
        BodyKind.LOCK -> stringResource(if (on) R.string.body_locked else R.string.body_unlocked)
        BodyKind.BRAKE -> stringResource(if (on) R.string.body_brake_on else R.string.body_brake_off)
        BodyKind.BELT -> stringResource(if (on) R.string.body_belt_on else R.string.body_belt_off)
        BodyKind.TEMP -> Fmt.num(value, 1) + " °C"
        BodyKind.PERCENT -> Fmt.num(value, 0) + " %"
        BodyKind.LEVEL -> Fmt.num(value, 0)
    }
}

/** Stanje = barva + oblika pike (polna / prazna) + beseda, zato je berljivo tudi brez barv (GR-UX-02). */
@Composable
private fun BodyTile(modifier: Modifier, item: BodyItem, value: Double) {
    val st = LocalStatus.current
    val on = value == 1.0
    val open = LocalDetails.current
    val about = stringResource(R.string.body_experimental)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val word = bodyWord(item, value)
    val color: Color = when {
        !item.kind.state -> MaterialTheme.colorScheme.onSurface
        !on -> muted
        item.kind == BodyKind.OPEN || item.kind == BodyKind.BRAKE || item == BodyItem.HAZARD -> st.warn
        item == BodyItem.HIGH_BEAM -> st.info
        else -> st.ok
    }
    Column(
        modifier.clip(MaterialTheme.shapes.medium).clickable(role = Role.Button) {
            open(Detail.Other(item.group.label.get() + " – " + item.label.get().replaceFirstChar { it.lowercase() }, item.group.label.get() + ": " + item.label.get(), about,
                word = { a -> a.obd.body.shown().value?.values?.get(item)?.let { bodyWord(item, it) } }))
        }.border(1.dp, if (item.kind.state && on) color else MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
            .padding(10.dp).semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(item.label.get(), style = MaterialTheme.typography.bodySmall, color = muted)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (item.kind.state) Box(Modifier.size(12.dp).clip(CircleShape).then(if (on) Modifier.background(color) else Modifier.border(2.dp, muted, CircleShape)))
            Text(word, style = MaterialTheme.typography.titleSmall, color = color, fontWeight = if (on || !item.kind.state) FontWeight.Bold else FontWeight.Normal)
        }
    }
}

/** Znamka: samodejno iz VIN ali profila, lahko jo izbere uporabnik (shrani se v profil vozila). */
@Composable
fun BodyMakeRow(app: AppServices, family: BodyFamily?) {
    val vehicle = LocalVehicle.current ?: return
    var pick by remember { mutableStateOf(false) }
    val name = family?.label ?: "–"
    Text(if (vehicle.bodySource == null) stringResource(R.string.hv_auto) + ": " + name else name, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
    OutlinedButton(onClick = { pick = true }) { Text(stringResource(R.string.hv_choose)) }
    if (pick) AlertDialog(
        onDismissRequest = { pick = false },
        title = { Text(stringResource(R.string.body_make)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                fun set(v: String?) { app.settings.updateVehicle(vehicle.id) { it.copy(bodySource = v) }; pick = false }
                Choice(vehicle.bodySource == null, stringResource(R.string.hv_auto)) { set(null) }
                BodyFamily.entries.forEach { f -> Choice(vehicle.bodySource == f.name, f.label) { set(f.name) } }
            }
        },
        confirmButton = { TextButton(onClick = { pick = false }) { Text(stringResource(R.string.close)) } },
    )
}
