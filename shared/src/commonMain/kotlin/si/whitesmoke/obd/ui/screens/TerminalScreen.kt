package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.elm.CommandPolicy
import si.whitesmoke.obd.obd.elm.Terminal
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.SectionCard

private class TermLine(val command: String, val answer: String, val meaning: List<String>, val ms: Long?, val refused: Boolean)

private val EXAMPLES = listOf("010C", "0105", "ATRV", "03", "0600", "ATI")

/** Terminal za ukaze (FS-TRM-01): samo branje; zavrnjen ukaz se ne pošlje in dobi razlago. Zgodovina je le v pomnilniku. */
@Composable
fun TerminalScreen(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val lines = remember { mutableStateListOf<TermLine>() }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    val connected = state is ConnectionState.Connected
    val noAnswer = stringResource(R.string.term_no_answer)

    fun send(text: String) {
        val c = CommandPolicy.normalize(text)
        if (c.isEmpty() || busy) return
        fun add(l: TermLine) { lines.add(0, l); while (lines.size > 50) lines.removeAt(lines.lastIndex) }
        val no = Terminal.refusal(c)
        if (no != null) { add(TermLine(c, no.get(), emptyList(), null, true)); return }
        busy = true
        scope.launch {
            try {
                val r = app.obd.terminal(c)
                val answer = r?.lines?.joinToString("\n")?.ifBlank { null } ?: r?.raw?.trim()?.ifBlank { null } ?: noAnswer
                add(TermLine(c, answer, r?.let { Terminal.explain(c, it.lines, app.obd.pidScale) }.orEmpty(), r?.elapsedMs, false))
                input = ""
            } finally { busy = false }
        }
    }

    Column(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Notice(stringResource(R.string.term_info), NoticeKind.INFO)
        if (!connected) Notice(stringResource(R.string.health_connect_first), NoticeKind.WARN)
        SectionCard {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(input, { input = it.take(Terminal.MAX_LENGTH) }, Modifier.weight(1f), singleLine = true,
                    label = { Text(stringResource(R.string.term_command)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false, imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(onSend = { if (connected) send(input) }))
                Button(enabled = connected && !busy && input.isNotBlank(), onClick = { send(input) }) { Text(stringResource(R.string.term_send)) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EXAMPLES.forEach { e -> FilterChip(false, { send(e) }, { Text(e, fontFamily = FontFamily.Monospace) }, enabled = connected && !busy) }
            }
        }
        if (lines.isNotEmpty()) SectionCard(title = stringResource(R.string.term_history)) {
            SelectionContainer {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    lines.forEach { l ->
                        Column {
                            Text("> " + l.command + (l.ms?.let { "   ($it ms)" } ?: ""), fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            if (l.refused) Text(stringResource(R.string.term_refused) + " " + l.answer, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                            else Text(l.answer, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodySmall)
                            l.meaning.forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) }
                        }
                    }
                }
            }
            Row {
                TextButton(onClick = { app.platform.copyText(lines.reversed().joinToString("\n\n") { "> ${it.command}\n${it.answer}" }) }) { Text(stringResource(R.string.hyb_copy)) }
                TextButton(onClick = { lines.clear() }) { Text(stringResource(R.string.term_clear)) }
            }
        }
    }
}
