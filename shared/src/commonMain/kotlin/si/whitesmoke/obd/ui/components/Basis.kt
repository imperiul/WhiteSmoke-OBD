package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import si.whitesmoke.obd.health.Insight
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.pid.PidCatalog

/**
 * Od kod številka, ki je vozilo ali telefon ne izmeri neposredno (FS-UI-16, zahteva lastnika 14. 12. 2026). Vsak tak
 * prikaz ima oznako »ocena« ([estimate]) ali »izračun«; dotik pove, kako je vrednost nastala in koliko ji gre zaupati.
 * [text] ima dva odstavka (kako \n\n zanesljivost). Če se spremeni formula ali meja, se spremeni tudi besedilo.
 */
enum class Basis(val estimate: Boolean, val text: Int) {
    BATTERY_CHARGE(true, R.string.est_bat_soc),
    BATTERY_STATE(true, R.string.est_bat_state),
    FUEL_FROM_AIR(true, R.string.est_fuel_maf),
    TRIP(false, R.string.est_trip),
    RANGE(true, R.string.est_range),
    WARM_UP(true, R.string.est_warm),
    REDLINE(true, R.string.est_redline),
    CELL_HEALTH(true, R.string.est_cells),
    RESISTANCE(true, R.string.est_resistance),
    MOTOR_POWER(false, R.string.est_motor_power),
    HV_POWER(false, R.string.est_hv_power),
    FINDINGS(true, R.string.est_findings),
    SOH(true, R.string.est_soh),
    INSIGHT(true, R.string.est_insight),
    TREND(true, R.string.est_trend),
    STOPPING(true, R.string.est_stopping),
    PROJECTED_STOP(true, R.string.est_projected),
    ACCELERATION(false, R.string.est_accel),
    BRAKING(false, R.string.est_brake),
    TURBO(true, R.string.est_turbo),
    BATTERY_TEST(false, R.string.est_battery_test),
    ENGINE_POWER(false, R.string.est_engine_power),
    SYSTEM_POWER(false, R.string.est_system_power),
    TRIP_COST(false, R.string.est_trip_cost),
    ODOMETER(true, R.string.est_odometer),
    DPF_LOG(true, R.string.est_dpf_log),
    EV_SHARE(false, R.string.est_ev_share),
    LIFETIME_SPEED(false, R.string.est_life_speed),
    ;

    companion object {
        /** napoved iz poteka vrednosti ali sklep iz trenutnih vrednosti */
        /** null: ugotovitev je podatek vozila (shranjene ali čakajoče napake), ne ocena */
        fun of(i: Insight): Basis? = if (i.id in FACTS) null else if (i.id.startsWith("trend-") || i.id.endsWith("-forecast")) TREND else INSIGHT
        private val FACTS = setOf("stored", "pending", "stored-count", "dpf-regen")
    }
}

/** Oznaka »ocena« / »izračun«; dotik odpre razlago. [title] = kaj je ocenjeno, [data] = uporabljeni podatki. */
@Composable
fun BasisTag(basis: Basis, title: String, modifier: Modifier = Modifier, data: String? = null) {
    var open by remember { mutableStateOf(false) }
    Box(
        modifier.heightIn(min = 40.dp).clip(MaterialTheme.shapes.small)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.cd_explain, title)) { open = true }.padding(horizontal = 4.dp),
        contentAlignment = Alignment.Center,
    ) { BasisChip(basis) }
    if (open) BasisDialog(basis, title, data) { open = false }
}

/** Neopazna oznaka (podoba »servisna risba«): »≈ ocena« ali »izračun« s pikčasto črto pod besedo, kot opomba na risbi. */
@Composable
internal fun BasisChip(basis: Basis) {
    val c = MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        (if (basis.estimate) "≈ " else "") + stringResource(if (basis.estimate) R.string.est_tag else R.string.calc_tag),
        style = MaterialTheme.typography.labelMedium, color = c, maxLines = 1,
        modifier = Modifier.drawBehind {
            val y = size.height - 1.dp.toPx()
            drawLine(c, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1.2.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.dp.toPx())))
        },
    )
}

@Composable
internal fun BasisDialog(basis: Basis, title: String, data: String? = null, onDismiss: () -> Unit) {
    val parts = stringResource(basis.text).split("\n\n")
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) } },
        title = { Text(title + " – " + stringResource(if (basis.estimate) R.string.est_tag else R.string.calc_tag), style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Part(stringResource(R.string.est_how), parts.first())
                if (data != null) Part(stringResource(R.string.est_data), data)
                parts.getOrNull(1)?.let { Part(stringResource(R.string.est_trust), it) }
            }
        },
    )
}

@Composable
private fun Part(head: String, text: String) {
    Text(head, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
}

/** Imena senzorjev, iz katerih izhaja ugotovitev. */
fun Insight.dataNames(): String? = keys.mapNotNull { PidCatalog[it]?.name?.get() }.distinct().joinToString(", ").ifEmpty { null }
