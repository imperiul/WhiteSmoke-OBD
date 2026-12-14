package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.update.UpdateInfo

/**
 * Poročilo za razvijalca (FS-TOY-04, FS-EV-06, FS-NAP-05). Aplikacija sama ničesar ne pošlje: besedilo kopira in v
 * brskalniku odpre stran za novo prijavo na GitHubu; uporabnik ga prilepi in odda sam. V naslovu strani ni podatkov
 * o vozilu, v besedilu ni VIN.
 */
object DevReport {
    fun url(title: String, version: String): String =
        UpdateInfo.REPO + "/issues/new?title=" + encode(title) + "&body=" + encode("App version: $version\n\nPaste the report below this line (long press → Paste), then press Create.\n\n")

    private fun encode(s: String): String = buildString {
        for (b in s.encodeToByteArray()) {
            val c = (b.toInt() and 0xFF).toChar()
            if (c in 'a'..'z' || c in 'A'..'Z' || c in '0'..'9' || c in "-_.~") append(c)
            else append('%').append((b.toInt() and 0xFF).toString(16).uppercase().padStart(2, '0'))
        }
    }

    /** [text] = null: prijava težave brez zajema (Nastavitve). */
    fun send(app: AppServices, title: String, text: String?) {
        if (text != null) app.platform.copyText(text)
        if (!app.platform.openUrl(url(title, app.platform.versionName))) app.platform.toast(string(R.string.dtc_no_browser))
    }
}

/** Gumb, ki naredi zajem [capture] in pokaže besedilo z možnostjo pošiljanja ali kopiranja. */
@Composable
fun DevReportButton(app: AppServices, title: String, enabled: Boolean, primary: Boolean = false, capture: suspend ((Int, Int) -> Unit) -> String) {
    val state by app.obd.state.collectAsState()
    val scope = rememberCoroutineScope()
    var progress by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var result by remember { mutableStateOf<String?>(null) }
    val p = progress
    if (p != null) {
        Text(stringResource(R.string.hyb_capture_running, p.first, p.second), style = MaterialTheme.typography.bodySmall)
        LinearProgressIndicator({ if (p.second == 0) 0f else p.first.toFloat() / p.second }, Modifier.fillMaxWidth())
    }
    val run: () -> Unit = {
        progress = 0 to 1
        scope.launch {
            try { result = capture { a, b -> progress = a to b }.ifBlank { null } } finally { progress = null }
        }
    }
    val on = enabled && p == null && state is ConnectionState.Connected
    if (primary) Button(onClick = run, enabled = on) { Text(stringResource(R.string.hyb_capture)) }
    else OutlinedButton(onClick = run, enabled = on) { Text(stringResource(R.string.hyb_capture)) }

    result?.let { text ->
        AlertDialog(
            onDismissRequest = { result = null },
            title = { Text(stringResource(R.string.hyb_capture_done)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.dev_report_how), style = MaterialTheme.typography.bodySmall)
                    SelectionContainer {
                        Text(text, style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                            modifier = Modifier.heightIn(max = 260.dp).verticalScroll(rememberScrollState()))
                    }
                }
            },
            confirmButton = { Button(onClick = { DevReport.send(app, title, text) }) { Text(stringResource(R.string.dev_report_send)) } },
            dismissButton = {
                TextButton(onClick = { app.platform.copyText(text) }) { Text(stringResource(R.string.hyb_copy)) }
                TextButton(onClick = { result = null }) { Text(stringResource(R.string.close)) }
            },
        )
    }
}
