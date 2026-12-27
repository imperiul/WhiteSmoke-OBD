package si.whitesmoke.obd.ui.components

import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.Overline

enum class NoticeKind { INFO, WARN, OK, DANGER }

@Composable
fun Notice(text: String, kind: NoticeKind = NoticeKind.INFO, title: String? = null) {
    val s = LocalStatus.current
    val (fg, bg, icon) = when (kind) {
        NoticeKind.INFO -> Triple(s.info, s.infoSoft, Icons.Filled.Info)
        NoticeKind.WARN -> Triple(s.warn, s.warnSoft, Icons.Filled.Warning)
        NoticeKind.OK -> Triple(s.ok, s.okSoft, Icons.Filled.Lock)
        NoticeKind.DANGER -> Triple(s.danger, s.dangerSoft, Icons.Filled.Warning)
    }
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(MaterialTheme.shapes.medium).background(bg),
        verticalAlignment = Alignment.Top,
    ) {
        Box(Modifier.width(4.dp).fillMaxHeight().background(fg))
        Spacer(Modifier.width(10.dp))
        Icon(icon, null, tint = fg, modifier = Modifier.padding(top = 12.dp).size(20.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.padding(top = 12.dp, bottom = 12.dp, end = 12.dp)) {
            if (title != null) Text(title, color = fg, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
            Text(text, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Razdelek v podobi »servisna risba« (odločitev lastnika 20. 12. 2026): ploskev brez sence s tankim robom, kratek naslov
 * z velikimi črkami, desno drobna opomba ([aside]) ali oznaka ocene. [flush] = vsebina brez stranskega odmika (mreža vrednosti).
 */
@Composable
fun SectionCard(
    modifier: Modifier = Modifier, title: String? = null, basis: Basis? = null, aside: String? = null, flush: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier.fillMaxWidth(),
        shape = PanelShape,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        if (title != null) Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = if (basis != null) 8.dp else 16.dp, top = if (basis != null) 4.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text(title.uppercase(), style = Overline, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            if (aside != null) Text(aside, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (basis != null) BasisTag(basis, title)
        }
        Column(
            Modifier.padding(start = if (flush) 0.dp else 16.dp, end = if (flush) 0.dp else 16.dp, top = if (title != null) 6.dp else 14.dp, bottom = if (flush) 0.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), content = content,
        )
    }
}

/** skoraj pravokotni robovi: tehnična risba, ne »mehurček« */
val PanelShape = androidx.compose.foundation.shape.RoundedCornerShape(2.dp)

/**
 * Kartica z NASTAVITVAMI (FS-UI-09, zahteva lastnika 7. 12. 2026): vizualno jasno ločena od kartic z meritvami –
 * obroba, tonirano ozadje brez sence, ikona in nad naslovom oznaka »Nastavitev«. Meritve so bele dvignjene kartice
 * ([SectionCard]); nastavitve so »vgrajene« obrobljene plošče. Tako ju uporabnik ne pomeša.
 */
/**
 * Izstopajoča obrobljena plošča (FS-UI-12): povezava z adapterjem pod Vozilo – debela obroba v primarni barvi in
 * glava z ikono, da jo uporabnik takoj najde.
 */
@Composable
fun HighlightCard(title: String, icon: ImageVector, content: @Composable ColumnScope.() -> Unit) {
    Card(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(title.uppercase(), style = Overline, color = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

@Composable
fun SettingsCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        // izrazita obroba (zahteva lastnika 7. 12. 2026): nastavitve se takoj ločijo od meritev
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(36.dp).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.settings_badge).uppercase(), style = Overline,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(title, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            content()
        }
    }
}

/** Naslov skupine na zaslonu (npr. »Meritve v živo«, »Nastavitve«) – hierarhija GR-UX-16. */
@Composable
fun GroupHeader(text: String, icon: ImageVector? = null) {
    Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text.uppercase(), style = Overline, color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(10.dp))
        HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outlineVariant)
    }
}

/** Gumb "i" s pojasnilom (GR-UX-09). */
@Composable
fun InfoButton(title: String, text: String) {
    var open by remember { mutableStateOf(false) }
    IconButton(onClick = { open = true }) {
        Icon(Icons.Outlined.Info, stringResource(R.string.cd_explain, title), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (open) {
        AlertDialog(
            onDismissRequest = { open = false },
            confirmButton = { TextButton(onClick = { open = false }) { Text(stringResource(R.string.close)) } },
            title = { Text(title) },
            text = { Text(text) },
        )
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, text: String, actions: @Composable () -> Unit = {}) {
    Column(
        Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        actions()
    }
}

@Composable
fun KeyValue(label: String, value: String, basis: Basis? = null, detail: Detail? = null) {
    // dotik kjer koli v vrstici: podrobnosti podatka ali razlaga, kako je nastal (FS-UI-18)
    val open = LocalDetails.current
    val target = detail ?: basis?.let { Detail.How(it, label) }
    // FlowRow: dolga vrednost gre v novo vrstico, namesto da bi se stisnila v ozek stolpec
    FlowRow(Modifier.fillMaxWidth().then(if (target != null) Modifier.clickable(role = Role.Button) { open(target) }.heightIn(min = 40.dp) else Modifier).padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween, itemVerticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(end = 12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f, fill = false))
            if (basis != null) BasisTag(basis, label, Modifier.padding(start = 2.dp))
            if (detail != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Napis v eni vrstici (zavihki): če je predolg, se pomanjša, namesto da bi se prelomil sredi besede ali odrezal. */
@Composable
fun FitText(text: String, style: TextStyle) {
    BasicText(
        text, maxLines = 1, softWrap = false, style = style.copy(color = LocalContentColor.current, textAlign = TextAlign.Center),
        autoSize = TextAutoSize.StepBased(minFontSize = 7.sp, maxFontSize = style.fontSize),
    )
}
