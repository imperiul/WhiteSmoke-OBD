package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.data.FuelType
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.GaugeStyle
import si.whitesmoke.obd.data.ThemeMode
import si.whitesmoke.obd.i18n.AppLanguage
import si.whitesmoke.obd.i18n.Lang
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.PollingProfile
import si.whitesmoke.obd.ui.Finder
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.MenuGroup
import si.whitesmoke.obd.ui.components.MenuLine
import si.whitesmoke.obd.ui.components.MenuRow
import si.whitesmoke.obd.ui.components.SearchBox
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SettingsCard
import si.whitesmoke.obd.ui.components.UpdateSettings

/** Nastavitve po temah (FS-NVG-06): kratek seznam strani in iskanje; na dnu »kava« (odločitev lastnika 25. 12. 2026). */
@Composable
fun SettingsScreen(app: AppServices, open: Open) {
    var query by rememberSaveable { mutableStateOf("") }
    // naslov nastavitve in stran, na kateri je
    val all = SETTING_PAGES.flatMap { p -> (listOf(p.tab.label) + p.items).map { stringResource(it) to p } }
    Page {
        SearchBox(query, stringResource(R.string.nav_search_set)) { query = it }
        if (query.isNotBlank()) {
            val found = Finder.find(query, all) { listOf(it.first) }
            if (found.isEmpty()) Text(stringResource(R.string.nav_none))
            else MenuGroup { found.forEachIndexed { n, (title, p) -> if (n > 0) MenuLine(); MenuRow(p.icon, title, stringResource(p.tab.label).takeIf { it != title }) { open(p.tab, 0) } } }
        } else {
            MenuGroup { SETTING_PAGES.forEachIndexed { n, p -> if (n > 0) MenuLine(); MenuRow(p.icon, stringResource(p.tab.label), stringResource(p.text)) { open(p.tab, 0) } } }
            si.whitesmoke.obd.ui.components.CoffeeCard(app, settings = true)
        }
    }
}

@Composable
private fun Page(content: @Composable ColumnScope.() -> Unit) = Column(
    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content,
)

/** Videz: prva stran, prikaz merilnikov, svetla ali temna tema. */
@Composable
fun LookSettings(app: AppServices) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    Page {
        SettingsCard(stringResource(R.string.home_style_title), AppIcons.Home, subtitle = stringResource(R.string.home_style_text)) {
            HomeStylePicker(s.homeStyle) { h -> app.settings.update { it.copy(homeStyle = h) } }
        }

        SettingsCard(stringResource(R.string.settings_display), AppIcons.Gauge, subtitle = stringResource(R.string.settings_display_text)) {
            listOf(
                GaugeStyle.DIGITAL to (R.string.gauge_digital to R.string.gauge_digital_text),
                GaugeStyle.ANALOG to (R.string.gauge_analog to R.string.gauge_analog_text),
                GaugeStyle.BOTH to (R.string.gauge_both to R.string.gauge_both_text),
            ).forEach { (g, l) ->
                Choice(s.gaugeStyle == g, stringResource(l.first), stringResource(l.second)) { app.settings.update { it.copy(gaugeStyle = g) } }
            }
            Toggle(s.compact, stringResource(R.string.compact_view), stringResource(R.string.compact_view_text)) { on ->
                app.settings.update { it.copy(compact = on) }
            }
        }

        SettingsCard(stringResource(R.string.settings_theme), AppIcons.Palette) {
            listOf(ThemeMode.SYSTEM to R.string.theme_system, ThemeMode.LIGHT to R.string.theme_light, ThemeMode.DARK to R.string.theme_dark).forEach { (m, l) ->
                Choice(s.theme == m, stringResource(l)) { app.settings.update { it.copy(theme = m) } }
            }
        }
    }
}

/** Jezik aplikacije. */
@Composable
fun LanguageSettings(app: AppServices) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    Page {
        SettingsCard(stringResource(R.string.settings_language), AppIcons.Globe) {
            AppLanguage.entries.map { it to it.native }.forEach { (lang, name) ->
                Choice(s.language == lang, name) {
                    if (s.language != lang) {
                        app.settings.update { it.copy(language = lang) }
                        Lang.current = lang
                    }
                }
            }
        }
    }
}

/** Opozorila, delovanje v ozadju in zgodovina voženj. */
@Composable
fun AlertSettings(app: AppServices) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    val drives by app.settings.drives.collectAsStateWithLifecycle()
    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) AlertDialog(
        onDismissRequest = { confirmClear = false },
        title = { Text(stringResource(R.string.health_clear_title)) },
        text = { Text(stringResource(R.string.health_clear_text)) },
        confirmButton = { TextButton(onClick = { app.settings.clearDrives(); confirmClear = false }) { Text(stringResource(R.string.health_clear_yes)) } },
        dismissButton = { TextButton(onClick = { confirmClear = false }) { Text(stringResource(R.string.cancel)) } },
    )
    Page {
        SettingsCard(stringResource(R.string.settings_health), AppIcons.Pulse, subtitle = stringResource(R.string.settings_health_text)) {
            Toggle(s.alerts, stringResource(R.string.alert_setting), stringResource(R.string.alert_setting_text)) { on ->
                app.settings.update { it.copy(alerts = on) }
            }
            Toggle(s.keepRunning, stringResource(R.string.bg_setting), stringResource(R.string.bg_setting_text)) { on ->
                app.settings.update { it.copy(keepRunning = on) }
            }
            KeyValue(stringResource(R.string.health_drives_saved), drives.size.toString())
            OutlinedButton(onClick = { confirmClear = true }, enabled = drives.isNotEmpty()) { Text(stringResource(R.string.health_clear)) }
        }
    }
}

/** Kaj in kako hitro se bere iz avta. */
@Composable
fun ReadingSettings(app: AppServices) {
    val s by app.settings.settings.collectAsStateWithLifecycle()
    Page {
        SettingsCard(stringResource(R.string.settings_profile), Icons.Filled.Refresh) {
            PollingProfile.entries.forEach { p ->
                Choice(selected = s.profile == p, title = p.title.get(), text = p.description.get()) {
                    app.settings.update { it.copy(profile = p) }
                    app.obd.profile = p
                }
            }
            Text(stringResource(R.string.settings_profile_note), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        SettingsCard(stringResource(R.string.nav_set_what), AppIcons.Chart) {
            Toggle(s.healthBackground, stringResource(R.string.health_background), stringResource(R.string.health_background_text)) { on ->
                app.settings.update { it.copy(healthBackground = on) }
            }
            Toggle(s.readAll, stringResource(R.string.read_all), stringResource(R.string.read_all_text)) { on ->
                app.settings.update { it.copy(readAll = on) }
            }
            // Toyota / Lexus hibrid – napredni podatki in napake drugih krmilnikov (FS-TOY-02, preizkusno)
            // ponudi se le, kar za to vozilo pride v poštev (FS-UI-15)
            val car = LocalVehicle.current
            val vin by app.obd.vehicle.collectAsStateWithLifecycle()
            val make = vin?.make ?: car?.make
            if (make == null || make == "Toyota" || make == "Lexus" || s.toyotaHybrid) Toggle(s.toyotaHybrid, stringResource(R.string.hyb_setting), stringResource(R.string.hyb_setting_text)) { on ->
                app.settings.update { it.copy(toyotaHybrid = on) }
            }
            // električna in hibridna vozila drugih znamk (FS-EV-04)
            if (car?.hvSource != null || (car?.spec?.fuel ?: FuelType.UNKNOWN) in setOf(FuelType.UNKNOWN, FuelType.HYBRID, FuelType.ELECTRIC)) HvSourceRow(app)
            // naprave v vozilu: znamka se izbere tu le, če je aplikacija ne prepozna
            val family = rememberBodyFamily(app)
            if (car?.bodySource != null || make == null) {
                Text(stringResource(R.string.body_title) + " – " + stringResource(R.string.body_make), style = MaterialTheme.typography.titleSmall)
                BodyMakeRow(app, family)
            }
        }
    }
}

/** Varnostna kopija. */
@Composable
fun BackupSettings(app: AppServices) {
    Page {
        BackupCard(app)
    }
}

/** Posodobitve. */
@Composable
fun UpdatePage(app: AppServices) {
    Page {
        UpdateSettings(app)
    }
}

/** Za napredne: terminal in dnevnik adapterja. */
@Composable
fun AdvancedSettings(app: AppServices, open: Open) {
    Page {
        MenuGroup {
            MenuRow(AppIcons.Pulse, stringResource(R.string.term_title), stringResource(R.string.term_card)) { open(Tab.TERMINAL, 0) }
            MenuLine()
            MenuRow(AppIcons.Bluetooth, stringResource(R.string.nav_link), stringResource(R.string.nav_link_text)) { open(Tab.LINK, 0) }
        }
    }
}

@Composable
internal fun Choice(selected: Boolean, title: String, text: String? = null, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectable(selected, role = Role.RadioButton, onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected, onClick = null)
        Column(Modifier.padding(start = 8.dp)) {
            Text(title, fontWeight = FontWeight.Medium)
            if (text != null) Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
internal fun Toggle(checked: Boolean, title: String, text: String? = null, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, fontWeight = FontWeight.Medium)
            if (text != null) Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked, onCheckedChange = null)
    }
}
