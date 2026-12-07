package si.whitesmoke.obd.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import si.whitesmoke.obd.ui.components.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.delay
import si.whitesmoke.obd.R
import si.whitesmoke.obd.WhiteSmokeApp
import si.whitesmoke.obd.data.Coffee
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.theme.LocalStatus

/** Odpre stran Buy Me a Coffee v brskalniku telefona (FS-KAV-01). */
fun openCoffee(context: android.content.Context, app: WhiteSmokeApp) {
    app.coffee.clicked()
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(Coffee.URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
}

/** Stalno vidna ikona kave v zgornji vrstici. */
@Composable
fun CoffeeButton(app: WhiteSmokeApp) {
    val context = LocalContext.current
    IconButton(onClick = { openCoffee(context, app) }) {
        Icon(AppIcons.Coffee, stringResource(R.string.coffee_title), tint = LocalStatus.current.accent)
    }
}

/**
 * Občasna prošnja za kavo z zabavnim sporočilom (FS-KAV-02): po povezavi z vozilom (ne v demo načinu), ko
 * [Coffee.Store.due] to dovoli. Sporočilo je naključno iz `coffee_jokes`.
 */
@Composable
fun CoffeePrompt(app: WhiteSmokeApp) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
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
        confirmButton = { Button(onClick = { show = false; openCoffee(context, app) }) { Text(stringResource(R.string.coffee_yes)) } },
        dismissButton = { TextButton(onClick = { show = false }) { Text(stringResource(R.string.coffee_later)) } },
    )
}
