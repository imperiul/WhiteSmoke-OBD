package si.whitesmoke.obd.ui.screens

import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.Detail
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.car.CarCatalog
import si.whitesmoke.obd.obd.car.CarFamily
import si.whitesmoke.obd.obd.raw.RawAnswer
import si.whitesmoke.obd.obd.raw.RawCommand
import si.whitesmoke.obd.obd.raw.RawFamily
import si.whitesmoke.obd.obd.raw.RawSignal
import si.whitesmoke.obd.obd.toyota.ToyotaEcu
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.ObdbCredit
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SectionCard

/** Znamka za »Vsi podatki«: VIN, sicer profil vozila. Plasti OBD preda tudi, na kaj je to vozilo že odgovorilo. */
@Composable
fun rememberRawFamily(app: AppServices): RawFamily? {
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val family = RawFamily.of(vin?.make) ?: RawFamily.of(vehicle?.make)
    val demo = (state as? ConnectionState.Connected)?.demo == true
    DisposableEffect(family, vehicle?.id, demo) {
        app.obd.setRawFamily(family, if (demo || family == null) emptySet() else app.settings.rawKnown().let { k -> if (k.isEmpty()) k else family.commands.map { it.key }.toSet().intersect(k) })
        onDispose { }
    }
    return family
}

/** Kartica, ki odpre zaslon (Senzorji in Podatki krmilnikov); le, če je za znamko kaj znanega. */
@Composable
fun AllDataCard(app: AppServices, onOpen: () -> Unit) {
    val family = rememberRawFamily(app) ?: return
    if (!app.obd.canReadBody) return
    val data by app.obd.raw.collectAsStateWithLifecycle()
    SectionCard(Modifier.clickable(role = Role.Button, onClick = onOpen)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.raw_title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                val n = data?.takeIf { it.family == family }?.answers?.values?.sumOf { it.distinctSignals().size } ?: 0
                Text(if (n > 0) stringResource(R.string.raw_found, n) else stringResource(R.string.raw_card), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null)
        }
    }
}

private class Line(val command: RawCommand, val index: Int, val signal: RawSignal, val answer: RawAnswer) { val key = command.key + "#" + index }

/** Zbirka isti podatek navaja za več modelov: enako ime z enako številko istega ukaza je ena vrstica (prednost ima potrjena z enoto). */
internal fun RawAnswer.distinctSignals(): List<IndexedValue<RawSignal>> = signals.withIndex()
    .sortedBy { (_, s) -> (if (s.confirmed) 0 else 2) + if (s.unitUnknown) 1 else 0 }
    .distinctBy { (_, s) -> s.label to bytes?.let { s.read(it) }?.let { r -> if (r is RawSignal.Reading.Number) Fmt.num(r.value, 1) else r.toString() } }
    .sortedBy { it.index }

/** Prikazana vrednost; null = zadnje branje vrednosti ni vrnilo. */
internal fun RawSignal.show(a: RawAnswer): String? = a.bytes?.let { read(it) }?.let { r ->
    when (r) {
        is RawSignal.Reading.Number -> Fmt.num(r.value, r.decimals) + if (unit.isEmpty()) "" else " $unit"
        is RawSignal.Reading.Word -> r.text.get()
    }
}

internal fun rawEcuName(f: RawFamily, c: RawCommand): String =
    (if (f == RawFamily.TOYOTA && c.ecu.ext == null) ToyotaEcu.byTx(c.ecu.header)?.label?.get() else null) ?: CarCatalog.name(CarFamily.of(f.makes.first()) ?: CarFamily.TOYOTA, c.ecu).get()

/**
 * Vsi podatki (FS-VSE-04, zahteva lastnika 27. 12. 2026): uporabnik požene iskanje, aplikacija vpraša krmilnike po vseh javno znanih
 * podatkih znamke in pokaže vse, kar avto pošlje – z iskalnikom, po krmilnikih. Osvežujejo se vrednosti, ki so na zaslonu.
 */
@Composable
fun AllDataScreen(app: AppServices, onDiscover: () -> Unit = {}) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val family = rememberRawFamily(app)
    val data = app.obd.raw.collectAsStateWithLifecycle().value?.takeIf { it.family == family }
    val connected = state is ConnectionState.Connected
    var query by rememberSaveable { mutableStateOf("") }
    var onlySure by rememberSaveable { mutableStateOf(false) }
    var closed by rememberSaveable { mutableStateOf("") }
    val list = rememberLazyListState()
    // avto je znan od prej: prebere se le, na kar je že odgovoril
    LaunchedEffect(connected, family, data?.searched) {
        if (connected && app.obd.canReadBody && data != null && data.searched && !data.running && data.answers.isEmpty() && app.obd.rawKnown.isNotEmpty()) app.obd.startRaw(onlyKnown = true)
    }
    val groups = remember(data?.answers, query, onlySure) {
        data?.answers.orEmpty().entries.flatMap { (c, a) -> a.distinctSignals().map { (i, s) -> Line(c, i, s, a) } }
            .filter { l -> (!onlySure || l.signal.confirmed && !l.signal.varies) && (query.isBlank() || query.trim().split(' ').all { l.signal.label.contains(it, true) }) }
            .groupBy { it.command.ecuKey }
    }
    LaunchedEffect(list) {
        snapshotFlow { list.layoutInfo.visibleItemsInfo.mapNotNull { (it.key as? String)?.takeIf { k -> '#' in k }?.substringBeforeLast('#') }.toSet() }.collect { app.obd.setRawVisible(it) }
    }
    DisposableEffect(Unit) { onDispose { app.obd.setRawVisible(emptySet()) } }

    LazyColumn(Modifier.fillMaxSize(), list, contentPadding = PaddingValues(12.dp)) {
        item(key = "head") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.raw_text), style = MaterialTheme.typography.bodyMedium)
                val vin by app.obd.vehicle.collectAsStateWithLifecycle()
                val make = vin?.make ?: LocalVehicle.current?.make
                when {
                    !connected -> Notice(stringResource(R.string.health_connect_first), NoticeKind.INFO)
                    !app.obd.canReadBody -> Notice(stringResource(R.string.car_not_can), NoticeKind.WARN)
                    family == null -> Notice(if (make == null) stringResource(R.string.car_unknown_make) else stringResource(R.string.car_no_make, make), NoticeKind.WARN)
                    data?.running == true -> {
                        Text(stringResource(R.string.raw_progress, data.done, data.total, data.answers.values.sumOf { it.distinctSignals().size }), style = MaterialTheme.typography.bodySmall)
                        LinearProgressIndicator({ if (data.total == 0) 0f else data.done.toFloat() / data.total }, Modifier.fillMaxWidth())
                        OutlinedButton(onClick = { app.obd.stopRaw() }) { Text(stringResource(R.string.raw_stop)) }
                    }
                    else -> {
                        Text(stringResource(R.string.raw_how, family.commands.size), style = MaterialTheme.typography.bodySmall)
                        Button(onClick = { app.obd.startRaw() }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (data?.answers.isNullOrEmpty()) R.string.raw_search else R.string.raw_again)) }
                        if (data?.searched == true && data.answers.isEmpty() && app.obd.rawKnown.isEmpty()) Notice(stringResource(R.string.body_silent, family.label), NoticeKind.WARN)
                    }
                }
                if (!data?.answers.isNullOrEmpty()) {
                    Notice(stringResource(R.string.raw_warning), NoticeKind.INFO, stringResource(R.string.hyb_experimental_title))
                    OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, leadingIcon = { Icon(Icons.Filled.Search, null) }, label = { Text(stringResource(R.string.raw_filter)) })
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(onlySure, { onlySure = !onlySure }, { Text(stringResource(R.string.raw_only_sure)) })
                        Text(stringResource(R.string.raw_found, groups.values.sumOf { it.size }), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        if (family != null) groups.forEach { (ecu, lines) ->
            val open = "[$ecu]" !in closed
            item(key = "ecu $ecu") {
                Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { closed = if (open) "$closed[$ecu]" else closed.replace("[$ecu]", "") }.padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(rawEcuName(family, lines.first().command), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(lines.size.toString(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Icon(if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null)
                }
            }
            if (open) items(lines, key = { it.key }) { RawRow(it, family) }
        }
        // neobjavljeni podatki: le tam, kjer jih je mogoče brati
        if (connected && app.obd.canReadBody) item(key = "discover") { Column(Modifier.padding(top = 18.dp)) { DiscoveryCard(onDiscover) } }
        item(key = "credit") { Column(Modifier.padding(top = 18.dp)) { ObdbCredit(app) } }
    }
}

@Composable
private fun RawRow(l: Line, family: RawFamily) {
    val open = LocalDetails.current
    val warning = stringResource(R.string.raw_warning)
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    val notes = listOfNotNull(
        if (!l.signal.confirmed) stringResource(R.string.raw_unconfirmed) else null,
        if (l.signal.varies) stringResource(R.string.raw_varies) else null,
        if (l.signal.unitUnknown) stringResource(R.string.raw_no_unit) else null,
    )
    Row(Modifier.fillMaxWidth().clickable(role = Role.Button) {
        open(Detail.Other(
            l.signal.label, listOf(l.signal.label, rawEcuName(family, l.command), l.command.cmd).plus(notes).joinToString(" · "), warning, l.signal.unit, l.signal.places,
            word = { a -> a.obd.raw.collectAsStateWithLifecycle().value?.answers?.get(l.command)?.let { l.signal.show(it) } },
            read = { a -> a.obd.raw.collectAsStateWithLifecycle().value?.answers?.get(l.command)?.bytes?.let { (l.signal.read(it) as? RawSignal.Reading.Number)?.value } },
        ))
    }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(l.signal.label, style = MaterialTheme.typography.bodyMedium)
            if (notes.isNotEmpty()) Text(notes.joinToString(" · "), style = MaterialTheme.typography.labelSmall, color = muted)
        }
        Text(l.signal.show(l.answer) ?: "–", Modifier.weight(0.6f), textAlign = TextAlign.End, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
