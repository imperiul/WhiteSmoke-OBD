package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import si.whitesmoke.obd.ui.components.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import si.whitesmoke.obd.i18n.stringArrayResource
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.Coffee
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Odpre stran Buy Me a Coffee v brskalniku telefona (FS-KAV-01). */
fun openCoffee(app: AppServices) {
    app.coffee.clicked()
    app.platform.openUrl(Coffee.URL)
}

/** Stalno viden gumb za kavo v zgornji vrstici: oranžna skodelica z napisom (FS-KAV-01). */
@Composable
fun CoffeeButton(app: AppServices) {
    val label = stringResource(R.string.coffee_title)
    Row(
        Modifier.heightIn(min = 48.dp).clickable(role = Role.Button, onClickLabel = label) { openCoffee(app) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // tertiary/onTertiary: kontrast besedila ≥ 4,5 : 1 v obeh temah
        Row(
            Modifier.clip(PanelShape).background(MaterialTheme.colorScheme.tertiary).padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(AppIcons.Coffee, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onTertiary)
            Spacer(Modifier.width(6.dp))
            Text(stringResource(R.string.coffee_short), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiary, maxLines = 1)
        }
    }
}

/** Kartica na dnu prve strani (FS-KAV-03): šaljiv stavek in jasen gumb; nikoli med podatki o vozilu. V Nastavitvah ([settings]) je vedno. */
@Composable
fun CoffeeCard(app: AppServices, modifier: Modifier = Modifier, settings: Boolean = false) {
    var show by remember { mutableStateOf(settings || app.coffee.showCard()) }
    if (!show) return
    val jokes = stringArrayResource(R.array.coffee_jokes)
    val at = rememberSaveable { (0..999).random() }
    val st = LocalStatus.current
    Row(
        modifier.fillMaxWidth().clip(PanelShape).background(MaterialTheme.colorScheme.surface)
            .border(2.dp, st.accent, PanelShape).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(AppIcons.Coffee, null, Modifier.size(40.dp), tint = st.accent)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.coffee_title), style = MaterialTheme.typography.titleMedium)
            Text(jokes[at % jokes.size], style = MaterialTheme.typography.bodyMedium)
            Text(stringResource(if (settings) R.string.coffee_menu_text else R.string.coffee_card_text), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { openCoffee(app); show = settings }) { Text(stringResource(R.string.coffee_yes)) }
        }
    }
}

/**
 * Občasna prošnja za kavo z zabavnim sporočilom (FS-KAV-02): po povezavi z vozilom (ne v demo načinu), ko
 * [Coffee.Store.due] to dovoli. Sporočilo je naključno iz `coffee_jokes`.
 */
@Composable
fun CoffeePrompt(app: AppServices) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    var show by rememberSaveable { mutableStateOf(false) }
    var counted by remember { mutableStateOf(false) }
    val real = (state as? ConnectionState.Connected)?.demo == false
    LaunchedEffect(real) {
        if (!real) { counted = false; return@LaunchedEffect }
        if (!counted) { app.coffee.countConnect(); counted = true }
        delay(20_000) // ne takoj ob povezavi
        if (app.coffee.due()) { app.coffee.asked(); show = true }
    }
    if (!show) return
    val jokes = stringArrayResource(R.array.coffee_jokes)
    val joke = remember { jokes.random() }
    AlertDialog(
        onDismissRequest = { show = false },
        icon = { Icon(AppIcons.Coffee, null, tint = LocalStatus.current.accent) },
        title = { Text(stringResource(R.string.coffee_prompt_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(joke, style = MaterialTheme.typography.bodyLarge)
                Text(stringResource(R.string.coffee_prompt_text), style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = { Button(onClick = { show = false; openCoffee(app) }) { Text(stringResource(R.string.coffee_yes)) } },
        dismissButton = { TextButton(onClick = { show = false }) { Text(stringResource(R.string.coffee_later)) } },
    )
}
