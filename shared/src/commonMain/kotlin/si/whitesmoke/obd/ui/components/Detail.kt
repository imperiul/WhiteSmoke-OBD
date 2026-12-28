package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.Sample
import si.whitesmoke.obd.obd.car.CarExplain
import si.whitesmoke.obd.obd.car.CarItem
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.obd.pid.PidDef
import si.whitesmoke.obd.obd.pid.PlainExplain
import si.whitesmoke.obd.ui.theme.Numerals

/**
 * Podrobnosti česar koli na zaslonu (FS-UI-18, zahteva lastnika 27. 12. 2026: »karkoli klikneš, da pokaže podrobnosti«).
 * Vsak zaslon le pove, kaj je bilo dotaknjeno ([LocalDetails]); okno je eno za vso aplikacijo in ima pot nazaj.
 */
sealed class Detail {
    /** senzor iz kataloga PID: potek, meje, razlaga */
    class Sensor(val def: PidDef) : Detail()
    /** podatek krmilnika */
    class Car(val item: CarItem) : Detail()
    /** hibridni ali električni pogon */
    class Hybrid(val value: HybridValue) : Detail()
    /** vse ostalo: [read] = številka (dobi graf), [word] = beseda ali že oblikovana vrednost */
    class Other(
        val title: String, val what: String, val note: String? = null, val unit: String = "", val decimals: Int = 0,
        val word: (@Composable (AppServices) -> String?)? = null, val read: (@Composable (AppServices) -> Double?)? = null,
    ) : Detail()
    /** kako je vrednost ocenjena ali izračunana */
    class How(val basis: Basis, val title: String) : Detail()
    /** vse, kar je bilo z iskanjem najdeno v enem krmilniku (FS-ISK-11) */
    class FoundUnit(val unit: String) : Detail()
    /** en najdeni podatek po bajtih */
    class Found(val unit: String, val cmd: String) : Detail()

    companion object {
        fun pid(key: Int): Detail? = PidCatalog[key]?.let(::Sensor)
    }
}

/** Odpre podrobnosti. */
val LocalDetails = staticCompositionLocalOf<(Detail) -> Unit> { {} }

@Composable
fun rememberDetailStack() = remember { mutableStateListOf<Detail>() }

/** Prikaže vrhnje okno; »nazaj« vrne na prejšnjega (iz povezanega senzorja na prvotnega). */
@Composable
fun DetailHost(app: AppServices, stack: MutableList<Detail>) {
    val top = stack.lastOrNull() ?: return
    val back: () -> Unit = { if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex) }
    key(top) {
        when (top) {
            is Detail.Sensor -> SensorDetailDialog(app, top.def, back)
            is Detail.Car -> CarDetail(app, top.item, back)
            is Detail.Hybrid -> HybridDetail(app, top.value, back)
            is Detail.Other -> ValueDialog(top.title, back) {
                ValueBody(top.read?.invoke(app), top.word?.invoke(app), top.unit, top.decimals)
                SectionCard { Answer(stringResource(R.string.q_what), top.what); Answer(stringResource(R.string.q_from), stringResource(R.string.src_car)) }
                top.note?.let { Notice(it, NoticeKind.INFO) }
            }
            is Detail.FoundUnit -> FoundUnitDetail(app, top.unit, back)
            is Detail.Found -> FoundDetail(app, top.unit, top.cmd, back)
            is Detail.How -> BasisDialog(top.basis, top.title, onDismiss = back)
        }
    }
}

@Composable
private fun CarDetail(app: AppServices, item: CarItem, onBack: () -> Unit) {
    val data by app.obd.car.collectAsStateWithLifecycle()
    val open = LocalDetails.current
    DisposableEffect(item) {
        app.obd.setCarFocus("detail", setOf(item))
        onDispose { app.obd.setCarFocus("detail", emptySet()) }
    }
    val twin = CarExplain.twin(item)
    ValueDialog(carTitle(item), onBack) {
        ValueBody(data?.values?.get(item), null, item.unit, item.decimals)
        SectionCard {
            Answer(stringResource(R.string.q_what), (twin?.let { PlainExplain.plain(it) } ?: CarExplain.of(item)).get())
            Answer(stringResource(R.string.q_from), stringResource(R.string.src_car))
        }
        Related(data?.seen.orEmpty().filter { it.group == item.group && it != item }.sortedBy { it.ordinal }.map { i ->
            carTitle(i) + (data?.values?.get(i)?.let { "  " + Fmt.num(it, i.decimals) + " " + i.unit } ?: "") to { open(Detail.Car(i)) }
        })
        Notice(stringResource(R.string.car_experimental), NoticeKind.INFO)
    }
}

/** ime s sklopom, kadar samo ime ne pove dovolj (»Spredaj levo«, »Temperatura«) */
private fun carTitle(i: CarItem): String = if (i.group.name in setOf("TYRES", "WHEELS", "AUX", "DPF")) i.group.label.get() + " – " + i.label.get().replaceFirstChar { it.lowercase() } else i.label.get()

@Composable
private fun HybridDetail(app: AppServices, v: HybridValue, onBack: () -> Unit) {
    val data by app.obd.hybrid.collectAsStateWithLifecycle()
    val open = LocalDetails.current
    DisposableEffect(v) {
        app.obd.setHybridDemand("detail", true)
        onDispose { app.obd.setHybridDemand("detail", false) }
    }
    val title = stringResource(v.label)
    ValueDialog(title, onBack) {
        ValueBody(data?.let { v.read(it) }, null, v.unit, v.decimals)
        SectionCard {
            Answer(stringResource(R.string.q_what), v.what.get())
            Answer(stringResource(R.string.q_from), stringResource(if (v.basis != null && v != HybridValue.SOH) R.string.src_app_calc else R.string.src_car))
            v.basis?.let { BasisTag(it, title, Modifier.padding(start = 84.dp)) }
        }
        val others = data?.let { d -> HybridValue.entries.filter { it != v && it.read(d) != null }.map { it to it.read(d)!! } }.orEmpty()
        Related(others.map { (o, n) -> stringResource(o.label) + "  " + Fmt.num(n, o.decimals) + " " + o.unit to { open(Detail.Hybrid(o)) } })
    }
}

@Composable
internal fun ValueDialog(title: String, onBack: () -> Unit, content: @Composable () -> Unit) {
    Dialog(onDismissRequest = onBack, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
                    Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                }
                content()
            }
        }
    }
}

private const val WINDOW_MS = 120_000.0

/** Velika vrednost in potek, odkar je okno odprto: starejših vrednosti teh podatkov aplikacija ne hrani. */
@Composable
private fun ValueBody(value: Double?, word: String?, unit: String, decimals: Int) {
    val now by rememberUpdatedState(value)
    val app = LocalApp.current
    val connected = app?.obd?.state?.collectAsStateWithLifecycle()?.value is ConnectionState.Connected
    val live by rememberUpdatedState(connected)
    val samples = remember { mutableStateListOf<Sample>() }
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            val v = now
            if (v != null && live) samples += Sample(si.whitesmoke.obd.platform.nanoTime() / 1e6, v)
            if (samples.size > 600) samples.removeAt(0)
            tick++
            delay(1_000)
        }
    }
    SectionCard {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(word ?: value?.let { Fmt.num(it, decimals) } ?: "–", fontSize = if ((word?.length ?: 0) > 10) 30.sp else 50.sp, style = Numerals, color = MaterialTheme.colorScheme.onSurface)
            if (word == null) Text(" $unit", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 8.dp))
        }
        if (value == null) return@SectionCard
        if (tick >= 0 && samples.size >= 2) {
            val shown = samples.toList()
            // okno raste od pol minute do dveh, da je potek viden takoj
            LiveChart(shown, (shown.last().timeMs - shown.first().timeMs).coerceIn(30_000.0, WINDOW_MS), unit, decimals, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY, height = 190.dp)
            Text(stringResource(R.string.det_stats, Fmt.num(shown.minOf { it.value }, decimals), Fmt.num(shown.map { it.value }.average(), decimals), Fmt.num(shown.maxOf { it.value }, decimals), unit),
                style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        }
        Text(stringResource(R.string.det_from_now) + " " + stringResource(R.string.chart_touch), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Sorodni podatki kot gumbi: z enega senzorja naravnost na drugega. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun Related(items: List<Pair<String, () -> Unit>>) {
    if (items.isEmpty()) return
    SectionCard(title = stringResource(R.string.det_related)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items.take(12).forEach { (t, go) -> AssistChip(onClick = go, label = { Text(t.trim(), style = MaterialTheme.typography.labelLarge) }) }
        }
    }
}
