package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.discover.FoundChange
import si.whitesmoke.obd.ui.screens.FoundNameDialog

private fun hex(b: IntArray) = b.joinToString(" ") { it.toString(16).uppercase().padStart(2, '0') }

/** Seznam vsega najdenega v krmilniku: oznaka, imena in zadnja prebrana vsebina. */
@Composable
internal fun FoundUnitDetail(app: AppServices, unit: String, onBack: () -> Unit) {
    val d by app.obd.discovery.collectAsStateWithLifecycle()
    val u = d.units.firstOrNull { it.key == unit }
    val open = LocalDetails.current
    ValueDialog(u?.module?.title?.get() ?: unit, onBack) {
        if (u == null) return@ValueDialog
        val known = remember(u.key) { app.obd.knownCommands(u) }
        Text(stringResource(R.string.disc_list_text), style = MaterialTheme.typography.bodySmall)
        SectionCard {
            var limit by remember { mutableStateOf(100) }
            val all = u.found.entries.sortedBy { it.key }
            all.take(limit).forEach { (cmd, v) ->
                val names = d.named.filter { it.change.unit == unit && it.change.cmd == cmd }.joinToString { it.name }
                Column(Modifier.fillMaxWidth().clickable(role = Role.Button) { open(Detail.Found(unit, cmd)) }.padding(vertical = 8.dp)) {
                    Text(names.ifEmpty { cmd }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                    val text = when {
                        v == null -> stringResource(R.string.disc_not_read)
                        v.bytes == null -> stringResource(R.string.disc_hidden)
                        else -> hex(v.bytes).let { if (it.length > 48) it.take(47) + " …" else it }
                    }
                    Text(listOfNotNull(cmd.takeIf { names.isNotEmpty() }, if (cmd in known) stringResource(R.string.disc_public) else null, text).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            if (all.size > limit) OutlinedButton(onClick = { limit += 200 }) { Text(stringResource(R.string.disc_more, all.size - limit)) }
        }
    }
}

/** En podatek, bran sproti: vsak bajt kot številka in po bitih; dotik ga poimenuje. */
@Composable
internal fun FoundDetail(app: AppServices, unit: String, cmd: String, onBack: () -> Unit) {
    val d by app.obd.discovery.collectAsStateWithLifecycle()
    DisposableEffect(unit, cmd) {
        app.obd.watchDiscovery(unit, cmd)
        onDispose { app.obd.watchDiscovery(null, null) }
    }
    val u = d.units.firstOrNull { it.key == unit }
    val v = u?.found?.get(cmd)
    var naming by remember { mutableStateOf<FoundChange?>(null) }
    ValueDialog(cmd, onBack) {
        Text(u?.module?.title?.get() ?: unit, style = MaterialTheme.typography.titleMedium)
        val b = v?.bytes
        when {
            v == null -> Notice(stringResource(R.string.disc_not_read), NoticeKind.INFO)
            b == null -> Notice(stringResource(R.string.disc_hidden), NoticeKind.INFO)
            else -> SectionCard {
                Text(stringResource(R.string.disc_bytes_text), style = MaterialTheme.typography.bodySmall)
                b.take(256).forEachIndexed { i, x ->
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    val old = d.named.firstOrNull { it.change.unit == unit && it.change.cmd == cmd && it.change.byte == i }
                    Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { naming = old?.change ?: FoundChange(unit, cmd, i, x, x) }.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(old?.name ?: stringResource(R.string.disc_byte, cmd, i + 1), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text(x.toString(2).padStart(8, '0'), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(x.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    naming?.let { c -> FoundNameDialog(d.named.firstOrNull { it.change.key == c.key }?.name.orEmpty(), { naming = null }) { app.obd.nameDiscovery(c, it); naming = null } }
}
