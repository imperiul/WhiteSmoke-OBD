package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.platform.fixed

/** Število iz vnosa z decimalno vejico ali piko; null = prazno ali ni število v mejah. */
fun parseNumber(s: String, max: Double): Double? =
    s.trim().replace(" ", "").replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0 && it <= max }

@Composable
fun NumberField(value: String, label: String, decimals: Boolean = false, onChange: (String) -> Unit) = OutlinedTextField(
    value, { v -> onChange(v.filter { it.isDigit() || (decimals && it in ",.") }.take(9)) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(label) },
    keyboardOptions = KeyboardOptions(keyboardType = if (decimals) KeyboardType.Decimal else KeyboardType.Number),
)

/** Cena goriva za izračun stroškov (FS-STR-01); prazno = brez stroškov. */
@Composable
fun FuelPriceDialog(price: Double?, currency: String, onDismiss: () -> Unit, onSave: (Double?, String) -> Unit) {
    var p by remember { mutableStateOf(price?.fixed(3) ?: "") }
    var c by remember { mutableStateOf(currency) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.cost_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.cost_text))
                NumberField(p, stringResource(R.string.cost_price), decimals = true) { p = it }
                OutlinedTextField(c, { c = it.take(5) }, Modifier.fillMaxWidth(), singleLine = true, label = { Text(stringResource(R.string.cost_currency)) })
            }
        },
        confirmButton = {
            TextButton(enabled = p.isBlank() || (parseNumber(p, 10_000.0) ?: 0.0) > 0, onClick = { onSave(parseNumber(p, 10_000.0), c.trim().ifBlank { "€" }) }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
