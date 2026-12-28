package si.whitesmoke.obd.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.data.HomeStyle
import si.whitesmoke.obd.health.Severity
import si.whitesmoke.obd.i18n.LocalAppLanguage
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.i18n.stringResource
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.components.AppIcons
import si.whitesmoke.obd.ui.components.Button
import si.whitesmoke.obd.ui.components.CoffeeButton
import si.whitesmoke.obd.ui.components.CoffeePrompt
import si.whitesmoke.obd.ui.components.FitText
import si.whitesmoke.obd.ui.components.LocalApp
import si.whitesmoke.obd.ui.components.LocalVehicle
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.Terms
import si.whitesmoke.obd.ui.components.TermsDialog
import si.whitesmoke.obd.ui.components.UpdatePrompt
import si.whitesmoke.obd.obd.car.CarSection
import si.whitesmoke.obd.ui.screens.*
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.WhiteSmokeTheme

/** Zasloni. Prvih pet je v spodnji vrstici, ostali so podstrani (pot vodi [NavPath]); do vseh vodi zavihek Meni (FS-NVG-02). */
enum class Tab(val label: Int, val icon: ImageVector? = null) {
    DASHBOARD(R.string.tab_dashboard, AppIcons.Home),
    SENSORS(R.string.tab_sensors, AppIcons.Chart),
    PERFORMANCE(R.string.tab_performance, AppIcons.Stopwatch),
    DIAGNOSIS(R.string.tab_diagnosis, AppIcons.Pulse),
    MENU(R.string.tab_menu, Icons.Filled.Menu),
    CONNECTION(R.string.nav_vehicles), LINK(R.string.nav_link), CONTROL(R.string.ctl_title), SERVICE(R.string.srv_title),
    HYBRID(R.string.hyb_title), BODY(R.string.body_title), CARDATA(R.string.car_title), ALLDATA(R.string.raw_title), DISCOVERY(R.string.disc_title), BATTERY(R.string.bat_title),
    DIAG_SYSTEMS(R.string.nav_diag_systems), DIAG_CODES(R.string.nav_diag_codes), DIAG_UNITS(R.string.nav_diag_units), DIAG_MONITOR(R.string.diag_monitor), DIAG_CLEAR(R.string.clr_tab), REPORT(R.string.report_title),
    SETTINGS(R.string.tab_settings), SET_LOOK(R.string.nav_set_look), SET_LANGUAGE(R.string.settings_language), SET_ALERTS(R.string.nav_set_alerts), SET_READING(R.string.nav_set_reading),
    SET_BACKUP(R.string.bak_title), SET_UPDATES(R.string.upd_card), SET_ADVANCED(R.string.nav_set_advanced), TERMINAL(R.string.term_title), HELP(R.string.nav_help),
    ;

    val inBar: Boolean get() = icon != null
}

private val PathSaver = listSaver<List<Tab>, String>(save = { p -> p.map { it.name } }, restore = { l -> l.map(Tab::valueOf) })

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(app: AppServices, initialTab: Tab = Tab.DASHBOARD) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    var path by rememberSaveable(stateSaver = PathSaver) { mutableStateOf(NavPath.go(NavPath.HOME, initialTab)) }
    val tab = path.last()
    // odprti deli zaslonov Podatki in Meritve ter izbrani sklop podatkov avta
    var dataPart by rememberSaveable { mutableStateOf(0) }
    var perfPart by rememberSaveable { mutableStateOf(0) }
    var carPart by rememberSaveable { mutableStateOf(0) }
    var link by rememberSaveable { mutableStateOf(false) }
    // jezik aplikacije (Nastavitve) – ob spremembi se vmesnik zgradi na novo (kot recreate() na Androidu)
    val lang = settings.language
    CompositionLocalProvider(LocalAppLanguage provides lang, LocalPlatform provides app.platform) {
    key(lang) {
    WhiteSmokeTheme(settings.theme) {
        val state by app.obd.state.collectAsStateWithLifecycle()
        val insights by app.health.insights.collectAsStateWithLifecycle()
        val warnings = insights.count { it.severity >= Severity.WARN }
        // zapuščena podstran se naslednjič odpre na začetku, zavihki pa tam, kjer jih je uporabnik pustil
        val kept = rememberSaveableStateHolder()
        fun move(to: List<Tab>) { (path - to.toSet()).filter { !it.inBar }.forEach { kept.removeState(it.name) }; path = to }
        val back = { move(NavPath.back(path)) }
        val open: Open = { t, part ->
            when (t) { Tab.SENSORS -> dataPart = part; Tab.PERFORMANCE -> perfPart = part; Tab.CARDATA -> carPart = part; else -> {} }
            move(NavPath.go(path, t))
        }
        PlatformBackHandler(!tab.inBar) { back() }
        // samodejna prekinitev v ozadju (FS-OZD-03) sme delovati le, ko aplikacija ni na zaslonu
        LifecycleStartEffect(Unit) {
            app.background.visible = true
            onStopOrDispose { app.background.visible = false }
        }
        app.ui.NotificationPermission(app)
        val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
        val activeId by app.settings.activeId.collectAsStateWithLifecycle()
        val activeVehicle = vehicles.firstOrNull { it.id == activeId }
        val hv = si.whitesmoke.obd.ui.screens.rememberHvChoice(app, activeVehicle)
        val details = si.whitesmoke.obd.ui.components.rememberDetailStack()
        CompositionLocalProvider(LocalVehicle provides activeVehicle, LocalApp provides app, si.whitesmoke.obd.ui.components.LocalDetails provides { d -> details.add(d) }) {
        si.whitesmoke.obd.ui.components.DetailHost(app, details)
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    navigationIcon = {
                        if (!tab.inBar) IconButton(onClick = back) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                        }
                    },
                    title = {
                        val change = stringResource(R.string.nav_open_connection)
                        Column(Modifier.clickable(onClickLabel = change, role = Role.Button) { link = true }.padding(vertical = 4.dp)) {
                            Text(stringResource(if (tab == Tab.HYBRID && hv?.electric == true) R.string.ev_title else tab.label), style = MaterialTheme.typography.titleLarge)
                            ConnectionLine(state)
                        }
                    },
                    actions = {
                        CoffeeButton(app)
                        Spacer(Modifier.width(12.dp))
                    },
                )
            },
            bottomBar = {
                Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Tab.entries.filter { it.inBar }.forEach { t ->
                        NavigationBarItem(
                            selected = path.first() == t, onClick = { move(listOf(t)) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.tertiary,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            icon = {
                                if (t == Tab.DIAGNOSIS && warnings > 0) BadgedBox(badge = { Badge { Text(warnings.toString()) } }) { Icon(t.icon!!, null) }
                                else Icon(t.icon!!, null)
                            },
                            // dolge oznake (npr. »Meine Ansicht«, »A minha vista«) se pomanjšajo namesto odreza
                            label = { FitText(stringResource(t.label), MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { pad ->
            Column(Modifier.padding(pad)) {
                kept.SaveableStateProvider(tab.name) {
                when (tab) {
                    Tab.DASHBOARD -> {
                        val goHybrid = { open(Tab.HYBRID, 0) }
                        val goBody = { open(Tab.BODY, 0) }
                        val goCar = { open(Tab.CARDATA, 0) }
                        val goConnect = { open(Tab.CONNECTION, 0) }
                        val goDiagnosis = { open(Tab.DIAG_SYSTEMS, 0) }
                        // videz prve strani izbere uporabnik v Nastavitvah (FS-DSH-13)
                        if (settings.homeStyle == HomeStyle.CARDS) DashboardScreen(app, goConnect, goDiagnosis, goHybrid, goBody, goCar)
                        else HomeScreen(app, settings.homeStyle == HomeStyle.COCKPIT, goConnect, goDiagnosis, goHybrid, goBody, goCar)
                    }
                    Tab.SENSORS -> DataScreen(app, dataPart, { dataPart = it }, open)
                    Tab.PERFORMANCE -> PerformanceScreen(app, perfPart) { perfPart = it }
                    Tab.DIAGNOSIS -> DiagnosisScreen(app, open)
                    Tab.MENU -> MenuScreen(app, open)
                    Tab.CONNECTION -> ConnectionScreen(app) { open(Tab.LINK, 0) }
                    Tab.LINK -> LinkScreen(app)
                    Tab.CONTROL -> ControlScreen(app)
                    Tab.SERVICE -> ServiceScreen(app)
                    Tab.HYBRID -> HybridScreen(app)
                    Tab.BODY -> BodyScreen(app)
                    Tab.CARDATA -> CarScreen(app, CarSection.entries.getOrNull(carPart - 1)) { open(Tab.ALLDATA, 0) }
                    Tab.ALLDATA -> AllDataScreen(app) { open(Tab.DISCOVERY, 0) }
                    Tab.DISCOVERY -> DiscoveryScreen(app)
                    Tab.BATTERY -> BatteryScreen(app)
                    Tab.DIAG_SYSTEMS -> InsightsScreen(app, open)
                    Tab.DIAG_CODES -> DtcScreen(app)
                    Tab.DIAG_UNITS -> UnitCodesScreen(app)
                    Tab.DIAG_MONITOR -> MonitorScreen(app)
                    Tab.DIAG_CLEAR -> ClearCodesPane(app)
                    Tab.REPORT -> ReportScreen(app)
                    Tab.SETTINGS -> SettingsScreen(app, open)
                    Tab.SET_LOOK -> LookSettings(app)
                    Tab.SET_LANGUAGE -> LanguageSettings(app)
                    Tab.SET_ALERTS -> AlertSettings(app)
                    Tab.SET_READING -> ReadingSettings(app)
                    Tab.SET_BACKUP -> BackupSettings(app)
                    Tab.SET_UPDATES -> UpdatePage(app)
                    Tab.SET_ADVANCED -> AdvancedSettings(app, open)
                    Tab.TERMINAL -> TerminalScreen(app)
                    Tab.HELP -> HelpScreen(app)
                }
                }
            }
        }
        if (link) ConnectionSheet(app, { link = false }, open)
        }

        if (settings.termsAccepted < Terms.VERSION) {
            // pogoji uporabe: obvezen sprejem pred kakršno koli uporabo (tudi ob spremembi pogojev)
            TermsDialog(
                onAccept = { app.settings.update { it.copy(termsAccepted = Terms.VERSION) } },
                onDecline = { app.platform.exitApp() },
            )
        } else if (!settings.onboardingDone) {
            Onboarding(
                onLater = { app.settings.update { it.copy(onboardingDone = true, lastSeenVersion = app.platform.versionName) } },
                onConnect = { app.settings.update { it.copy(onboardingDone = true, lastSeenVersion = app.platform.versionName) }; open(Tab.CONNECTION, 0) },
            )
        } else if (settings.lastSeenVersion != app.platform.versionName) {
            AlertDialog(
                onDismissRequest = { app.settings.update { it.copy(lastSeenVersion = app.platform.versionName) } },
                confirmButton = {
                    TextButton(onClick = { app.settings.update { it.copy(lastSeenVersion = app.platform.versionName) } }) { Text(stringResource(R.string.ok)) }
                },
                title = { Text(stringResource(R.string.whats_new_title, app.platform.versionName)) },
                text = { Text(stringResource(R.string.whats_new_text)) },
            )
        } else {
            CoffeePrompt(app)
            UpdatePrompt(app, manual = tab == Tab.SET_UPDATES)
        }
    }
    }
    }
}

@Composable
private fun ConnectionLine(state: ConnectionState) {
    val s = LocalStatus.current
    val (text, color) = when (state) {
        is ConnectionState.Connected -> (if (state.demo) stringResource(R.string.status_demo) else stringResource(R.string.status_connected, state.label)) to s.ok
        is ConnectionState.Connecting -> stringResource(R.string.status_connecting, state.step) to s.info
        is ConnectionState.Failed -> stringResource(R.string.status_failed) to s.danger
        ConnectionState.Disconnected -> stringResource(R.string.status_disconnected) to s.muted
    }
    // stanje povezave kot lučka na armaturi: barvna pika + besedilo (nikoli samo barva)
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
        Box(
            Modifier.size(8.dp).background(color, CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1,
            overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        Icon(Icons.Filled.ArrowDropDown, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** Prvi vstop (GR-UX-08): kaj aplikacija počne, varnost, povezava z adapterjem. */
@Composable
private fun Onboarding(onLater: () -> Unit, onConnect: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.onboarding_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.onboarding_text))
                Notice(stringResource(R.string.read_only_text), NoticeKind.INFO, stringResource(R.string.read_only_title))
                Notice(stringResource(R.string.safety_text), NoticeKind.WARN, stringResource(R.string.safety_title))
            }
        },
        confirmButton = { Button(onClick = onConnect) { Text(stringResource(R.string.connect_adapter)) } },
        dismissButton = { TextButton(onClick = onLater) { Text(stringResource(R.string.later)) } },
    )
}
