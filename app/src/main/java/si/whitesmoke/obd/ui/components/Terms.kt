package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import android.content.res.Configuration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import si.whitesmoke.obd.ui.components.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import si.whitesmoke.obd.R
import java.util.Locale

/**
 * Pogoji uporabe (docs/POGOJI_UPORABE.md). Ob spremembi besedila povečaj različico – uporabnik jih sprejme znova.
 * 2: dodana točka o jeziku, avtor premaknjen na konec besedila (zahteva lastnika 7. 12. 2026).
 */
object Terms {
    /** 3 = 2.0.0: brisanje napak (točka 7) – spremenjene pogoje je treba ponovno sprejeti */
    const val VERSION = 3

    /** Jeziki, v katerih so pogoji vedno prikazani – slovensko besedilo prevlada. */
    val LANGUAGES = listOf("sl", "en")
}

/**
 * Pogoji uporabe in omejitev odgovornosti (zahteva lastnika 7. 12. 2026). [onAccept] != null → obvezen sprejem ob
 * prvem zagonu (okna ni mogoče zapreti mimo gumbov; »Ne sprejemam« zapre aplikacijo). [onAccept] == null → samo ogled.
 * Pogoji so vedno prikazani v obeh jezikih (slovensko, nato angleško), ne glede na jezik aplikacije.
 */
@Composable
fun TermsDialog(onAccept: (() -> Unit)?, onDecline: () -> Unit) {
    var checked by rememberSaveable { mutableStateOf(false) }
    val mandatory = onAccept != null
    val context = LocalContext.current
    // besedilo pogojev v vsakem jeziku posebej (privzeti values = slovenščina, values-en = angleščina)
    val texts = remember(context) {
        Terms.LANGUAGES.map { tag ->
            val cfg = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
            val c = context.createConfigurationContext(cfg)
            c.getString(R.string.terms_lang) to c.getString(R.string.terms_text)
        }
    }
    AlertDialog(
        onDismissRequest = { if (!mandatory) onDecline() },
        properties = DialogProperties(dismissOnBackPress = !mandatory, dismissOnClickOutside = !mandatory),
        title = { Text(stringResource(R.string.terms_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(
                    Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    texts.forEachIndexed { i, (lang, text) ->
                        if (i > 0) HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        Text(lang, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                        Text(text, style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (mandatory) Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Checkbox) { checked = !checked }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(checked = checked, onCheckedChange = null)
                    Text(stringResource(R.string.terms_check), Modifier.padding(start = 8.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            if (onAccept != null) Button(enabled = checked, onClick = onAccept) { Text(stringResource(R.string.terms_accept)) }
            else TextButton(onClick = onDecline) { Text(stringResource(R.string.close)) }
        },
        dismissButton = {
            if (mandatory) TextButton(onClick = onDecline) { Text(stringResource(R.string.terms_decline)) }
        },
    )
}
