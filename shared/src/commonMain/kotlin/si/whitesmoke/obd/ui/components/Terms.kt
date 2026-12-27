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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringFor
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.ui.components.Button

/**
 * Pogoji uporabe (docs/POGOJI_UPORABE.md). Ob spremembi besedila povečaj različico – uporabnik jih sprejme znova.
 * 2: dodana točka o jeziku, avtor premaknjen na konec besedila (zahteva lastnika 7. 12. 2026).
 */
object Terms {
    /** 3 = 2.0.0: brisanje napak (točka 7) – spremenjene pogoje je treba ponovno sprejeti */
    /** 4 = 2.1.0: brisanje napak drugih krmilnikov in napredni podatki Toyota (točka 7, odločitev 8. 12. 2026) */
    /** 6 = 2.2.2: preizkusni ukazi vozilu (točka 7, zahteva lastnika 27. 12. 2026) */
    const val VERSION = 6

    /** Jeziki, v katerih so pogoji vedno prikazani – slovensko besedilo prevlada. */
    val LANGUAGES = listOf("en", "sl")

    /** angleščina je primarna (odločitev 13. 12. 2026); v slovenski aplikaciji je slovensko besedilo prvo */
    fun ordered(lang: AppLanguage) =
        if (lang == AppLanguage.SL) LANGUAGES.reversed() else LANGUAGES
}

/**
 * Pogoji uporabe in omejitev odgovornosti (zahteva lastnika 7. 12. 2026). [onAccept] != null → obvezen sprejem ob
 * prvem zagonu (okna ni mogoče zapreti mimo gumbov; »Ne sprejemam« zapre aplikacijo). [onAccept] == null → samo ogled.
 * Pogoji so vedno prikazani v obeh jezikih (angleško, nato slovensko; v slovenski aplikaciji obratno).
 */
@Composable
fun TermsDialog(onAccept: (() -> Unit)?, onDecline: () -> Unit) {
    var checked by rememberSaveable { mutableStateOf(false) }
    val mandatory = onAccept != null
    // besedilo pogojev v vsakem jeziku posebej (privzeti values = slovenščina, values-en = angleščina)
    val texts = remember {
        Terms.ordered(Lang.current).map { tag ->
            val l = AppLanguage.of(tag.uppercase())
            stringFor(l, R.string.terms_lang) to stringFor(l, R.string.terms_text)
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
