package si.whitesmoke.obd.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.string
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.obd.car.CarSection
import si.whitesmoke.obd.obd.control.ControlFamily
import si.whitesmoke.obd.obd.pid.PidCatalog
import si.whitesmoke.obd.platform.currentTimeMillis
import si.whitesmoke.obd.service.Days
import si.whitesmoke.obd.service.DueLevel
import si.whitesmoke.obd.ui.Finder
import si.whitesmoke.obd.ui.Tab
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.DevReport
import si.whitesmoke.obd.ui.components.Detail
import si.whitesmoke.obd.ui.components.Fmt
import si.whitesmoke.obd.ui.components.KeyValue
import si.whitesmoke.obd.ui.components.LocalDetails
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.MenuGroup
import si.whitesmoke.obd.ui.components.MenuLine
import si.whitesmoke.obd.ui.components.MenuRow
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.OutlinedButton
import si.whitesmoke.obd.ui.components.SearchBox
import si.whitesmoke.obd.ui.components.SectionCard
import si.whitesmoke.obd.ui.components.TermsDialog
import si.whitesmoke.obd.update.UpdateInfo

/** Odpre zaslon; število je del zaslona (Podatki, Meritve) ali sklop podatkov avta. */
typealias Open = (Tab, Int) -> Unit

/** Mesto v aplikaciji: vrstica menija in hkrati zadetek iskanja. [group] = sklop v meniju, 0 = le v iskanju. */
private class Place(
    val tab: Tab, val title: String, val text: String, val icon: ImageVector, val part: Int = 0,
    val group: Int = 0, val path: String = "", val words: List<String> = emptyList(), val value: String? = null,
)

private const val MAX_SENSORS = 12

/** Vse funkcije aplikacije na enem mestu (FS-NVG-02); česar povezani avto ne podpira, se ne ponudi (FS-UI-15). */
@Composable
private fun places(app: AppServices): List<Place> {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val vin by app.obd.vehicle.collectAsStateWithLifecycle()
    val discovery by app.obd.discovery.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val car by app.obd.car.collectAsStateWithLifecycle()
    val log by app.settings.carLog.collectAsStateWithLifecycle()
    val vehicle = LocalVehicle.current
    val connected = state is ConnectionState.Connected
    val units = !connected || app.obd.canReadBody
    val hv = rememberHvChoice(app, vehicle)
    val control = ControlFamily.of(vin?.make ?: vehicle?.make)
    val today = Days.of(currentTimeMillis())
    val due = log.items.map { it to log.due(it, today) }.filter { it.second.level != DueLevel.OK }.maxByOrNull { it.second.level }
    val menu = stringResource(R.string.tab_menu); val data = stringResource(R.string.tab_sensors)
    val perf = stringResource(R.string.tab_performance); val diag = stringResource(R.string.tab_diagnosis)
    val settings = stringResource(R.string.tab_settings)
    val fromCar = "$data → " + stringResource(R.string.nav_p_car); val charts = "$data → " + stringResource(R.string.nav_p_charts)
    return buildList {
        add(Place(Tab.CONNECTION, stringResource(R.string.nav_vehicles),
            (vehicle?.name?.let { "$it · " } ?: "") + stringResource(if (connected) R.string.nav_adapter_on else R.string.nav_adapter_off),
            AppIcons.Car, group = 1, path = menu, words = listOf("adapter bluetooth wifi VIN ELM327", stringResource(R.string.veh_profiles))))
        if (control != null) add(Place(Tab.CONTROL, stringResource(R.string.ctl_title), stringResource(R.string.nav_control_text), AppIcons.Tune, group = 1, path = menu,
            words = control.actions.map { it.label.get() } + control.settings.map { it.label.get() } + control.codings.map { it.label.get() }))
        add(Place(Tab.SERVICE, stringResource(R.string.srv_title),
            due?.let { (i, d) -> i.name.ifBlank { stringResource(i.type.label) } + " – " + stringResource(if (d.level == DueLevel.DUE) R.string.srv_due else R.string.srv_soon) } ?: stringResource(R.string.nav_service_text),
            Icons.Filled.Build, group = 1, path = menu, words = listOf(stringResource(R.string.nav_service_text), "DPF")))
        add(Place(Tab.REPORT, stringResource(R.string.report_title), stringResource(R.string.nav_report_text), Icons.Filled.Share, group = 2, path = menu, words = listOf("PDF")))
        if (units) add(Place(Tab.DISCOVERY, stringResource(R.string.disc_title), stringResource(R.string.disc_card), Icons.Filled.Search, group = 2, path = menu, value = discovery.progress))
        add(Place(Tab.SETTINGS, settings, stringResource(R.string.nav_settings_text), Icons.Filled.Settings, group = 3, path = menu))
        add(Place(Tab.HELP, stringResource(R.string.nav_help), stringResource(R.string.nav_help_text), Icons.Filled.Info, group = 3, path = menu, words = listOf(stringResource(R.string.licenses_title))))

        // le v iskanju: deli drugih zaslonov
        if (hv != null) add(Place(Tab.HYBRID, stringResource(if (hv.electric) R.string.ev_title else R.string.hyb_title), stringResource(R.string.nav_hybrid_text), AppIcons.CarBattery, path = fromCar))
        if (units) {
            add(Place(Tab.CARDATA, stringResource(R.string.car_title), "", AppIcons.Chart, path = fromCar))
            // sklopi, ki jih avto ima; brez povezave vsi
            CarSection.entries.filter { it != CarSection.AUX }.filter { s -> !connected || car?.let { s.items(it).isNotEmpty() || (s == CarSection.SERVICE && it.odometers.isNotEmpty()) } == true }.forEach { s ->
                add(Place(Tab.CARDATA, stringResource(s.title), "", s.icon, part = s.ordinal + 1, path = fromCar,
                    words = s.groups.map { it.label.get() } + if (s == CarSection.WHEELS) listOf(stringResource(R.string.nav_tyres)) else emptyList()))
            }
            add(Place(Tab.BODY, stringResource(R.string.body_title), "", AppIcons.Car, path = fromCar, words = listOf(stringResource(R.string.nav_control_text))))
            add(Place(Tab.ALLDATA, stringResource(R.string.raw_title), "", AppIcons.Chart, path = fromCar))
        }
        add(Place(Tab.BATTERY, stringResource(R.string.bat_title), "", AppIcons.CarBattery, path = fromCar, words = listOf("12 V", stringResource(R.string.sec_aux))))
        add(Place(Tab.SENSORS, stringResource(R.string.nav_p_charts), "", AppIcons.Chart, part = 2, path = charts, words = listOf(stringResource(R.string.trip_title), stringResource(R.string.tp_title))))
        listOf(R.string.perf_accel, R.string.perf_braking, R.string.compare_tab, R.string.perf_records).forEachIndexed { i, t ->
            add(Place(Tab.PERFORMANCE, stringResource(t), "", AppIcons.Stopwatch, part = i, path = perf))
        }
        add(Place(Tab.DIAG_CODES, stringResource(R.string.nav_diag_codes), "", Icons.Filled.Warning, path = diag, words = listOf("DTC", stringResource(R.string.diag_codes))))
        add(Place(Tab.DIAG_UNITS, stringResource(R.string.nav_diag_units), "", AppIcons.Gears, path = diag, words = listOf("ABS ESP DTC")))
        add(Place(Tab.DIAG_SYSTEMS, stringResource(R.string.nav_diag_systems), "", AppIcons.Pulse, path = diag, words = listOf(stringResource(R.string.diag_insights))))
        if (monitorOffered(connected, app.obd.engine.value.selfTests, supported)) add(Place(Tab.DIAG_MONITOR, stringResource(R.string.diag_monitor), "", AppIcons.Stopwatch, path = diag))
        add(Place(Tab.DIAG_CLEAR, stringResource(R.string.clr_tab), "", Icons.Filled.Delete, path = diag))
        SETTING_PAGES.forEach { p ->
            add(Place(p.tab, stringResource(p.tab.label), "", p.icon, path = settings))
            p.items.forEach { add(Place(p.tab, stringResource(it), "", p.icon, path = settings + " → " + stringResource(p.tab.label))) }
        }
        add(Place(Tab.LINK, stringResource(R.string.nav_link), "", AppIcons.Bluetooth, path = settings, words = listOf(stringResource(R.string.log_title))))
    }
}

@Composable
fun MenuScreen(app: AppServices, open: Open) {
    val all = places(app)
    var query by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SearchBox(query, stringResource(R.string.nav_search)) { query = it }
        if (query.isNotBlank()) Results(app, query, all, open)
        else listOf(R.string.nav_g_car, R.string.nav_g_tools, R.string.nav_g_app).forEachIndexed { i, t ->
            MenuGroup(stringResource(t)) {
                all.filter { it.group == i + 1 }.forEachIndexed { n, p ->
                    if (n > 0) MenuLine()
                    MenuRow(p.icon, p.title, p.text, p.value) { open(p.tab, p.part) }
                }
            }
        }
    }
}

@Composable
private fun Results(app: AppServices, query: String, all: List<Place>, open: Open) {
    val state by app.obd.state.collectAsStateWithLifecycle()
    val supported by app.obd.supported.collectAsStateWithLifecycle()
    val unavailable by app.obd.unavailable.collectAsStateWithLifecycle()
    val values by app.obd.values.collectAsStateWithLifecycle()
    val car by app.obd.car.collectAsStateWithLifecycle()
    val detail = LocalDetails.current
    val connected = state is ConnectionState.Connected
    val found = Finder.find(query, all) { listOf(it.title) + it.words }.distinctBy { it.tab to it.title }
    val sensors = Finder.find(query, if (connected) PidCatalog.displayable(supported).filter { it.key !in unavailable } else PidCatalog.all) { listOf(it.name.get(), it.category.label.get()) }.take(MAX_SENSORS)
    val items = Finder.find(query, if (connected) car?.seen.orEmpty().sortedBy { it.ordinal } else emptyList()) { listOf(it.group.label.get() + " " + it.label.get(), it.label.get()) }.take(MAX_SENSORS)
    val keys = sensors.map { it.key }.toSet()
    // prikazani zadetki se berejo, da imajo ob sebi živo vrednost
    DisposableEffect(keys, items) {
        app.obd.setDemand("menu", keys); app.obd.setCarFocus("menu", items.toSet())
        onDispose { app.obd.setDemand("menu", emptySet()); app.obd.setCarFocus("menu", emptySet()) }
    }
    if (found.isEmpty() && sensors.isEmpty() && items.isEmpty()) { Text(stringResource(R.string.nav_none)); return }
    val pages = found.filter { !it.path.startsWith(stringResource(R.string.tab_settings)) }
    listOf(R.string.nav_functions to pages, R.string.tab_settings to found - pages.toSet()).forEach { (t, l) ->
        if (l.isNotEmpty()) MenuGroup(stringResource(t)) {
            l.forEachIndexed { n, p -> if (n > 0) MenuLine(); MenuRow(p.icon, p.title, p.path) { open(p.tab, p.part) } }
        }
    }
    if (sensors.isNotEmpty() || items.isNotEmpty()) MenuGroup(stringResource(R.string.nav_sensors)) {
        items.forEachIndexed { n, i ->
            if (n > 0) MenuLine()
            MenuRow(AppIcons.Chart, i.group.label.get() + " – " + i.label.get(), null, car?.values?.get(i)?.let { i.show(it) }) { detail(Detail.Car(i)) }
        }
        sensors.forEachIndexed { n, s ->
            if (n > 0 || items.isNotEmpty()) MenuLine()
            MenuRow(AppIcons.Chart, s.name.get(), s.category.label.get(), values[s.key]?.let { "${Fmt.value(s, it.value)} ${s.unit}".trim() }) { detail(Detail.Sensor(s)) }
        }
    }
}

/** Pomoč in o aplikaciji (FS-NVG-06): navodila, prijava težave, novosti, pogoji in licence. */
@Composable
fun HelpScreen(app: AppServices) {
    var terms by remember { mutableStateOf(false) }
    if (terms) TermsDialog(onAccept = null, onDecline = { terms = false })
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        MenuGroup {
            MenuRow(Icons.Filled.List, stringResource(R.string.nav_guide), stringResource(R.string.nav_guide_text)) {
                if (!app.platform.openUrl(UpdateInfo.REPO + "/blob/main/docs/NAVODILA_EN.md")) app.platform.toast(string(R.string.dtc_no_browser))
            }
            MenuLine()
            MenuRow(Icons.Filled.Warning, stringResource(R.string.dev_report_problem), stringResource(R.string.dev_report_problem_text)) { DevReport.send(app, "Problem report", null) }
        }
        SectionCard(title = stringResource(R.string.whats_new_title, app.platform.versionName)) { Text(stringResource(R.string.whats_new_text), style = MaterialTheme.typography.bodySmall) }
        SectionCard(title = stringResource(R.string.about_title)) {
            KeyValue(stringResource(R.string.app_name), app.platform.versionName)
            OutlinedButton(onClick = { terms = true }) { Text(stringResource(R.string.terms_show)) }
            Notice(stringResource(R.string.read_only_text), NoticeKind.INFO, stringResource(R.string.read_only_title))
            Notice(stringResource(R.string.disclaimer_text), NoticeKind.INFO, stringResource(R.string.disclaimer_title))
            Text(stringResource(R.string.privacy_text), style = MaterialTheme.typography.bodySmall)
            Text(stringResource(R.string.licenses_title), fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.licenses_text), style = MaterialTheme.typography.bodySmall)
            si.whitesmoke.obd.ui.components.ObdbCredit(app)
            Text(si.whitesmoke.obd.ui.components.DataSources.MIT, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Stran nastavitev in nastavitve na njej (za iskanje). */
class SettingPage(val tab: Tab, val text: Int, val icon: ImageVector, val items: List<Int>)

val SETTING_PAGES = listOf(
    SettingPage(Tab.SET_LOOK, R.string.nav_set_look_text, AppIcons.Palette, listOf(R.string.home_style_title, R.string.settings_display, R.string.compact_view, R.string.settings_theme)),
    SettingPage(Tab.SET_LANGUAGE, R.string.nav_set_language_text, AppIcons.Globe, emptyList()),
    SettingPage(Tab.SET_ALERTS, R.string.nav_set_alerts_text, Icons.Filled.Notifications, listOf(R.string.alert_setting, R.string.bg_setting, R.string.health_drives_saved)),
    SettingPage(Tab.SET_READING, R.string.nav_set_reading_text, AppIcons.Gauge, listOf(R.string.settings_profile, R.string.health_background, R.string.read_all)),
    SettingPage(Tab.SET_BACKUP, R.string.nav_set_backup_text, AppIcons.Home, emptyList()),
    SettingPage(Tab.SET_UPDATES, R.string.nav_set_updates_text, Icons.Filled.Refresh, emptyList()),
    SettingPage(Tab.SET_ADVANCED, R.string.nav_set_advanced_text, AppIcons.Pulse, listOf(R.string.term_title)),
)
