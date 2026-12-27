package si.whitesmoke.obd.ui

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Settings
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import si.whitesmoke.obd.ui.screens.ConnectionScreen
import si.whitesmoke.obd.ui.screens.DashboardScreen
import si.whitesmoke.obd.ui.screens.DiagnosisScreen
import si.whitesmoke.obd.ui.screens.HomeScreen
import si.whitesmoke.obd.ui.screens.HybridScreen
import si.whitesmoke.obd.ui.screens.BodyScreen
import si.whitesmoke.obd.ui.screens.CarScreen
import si.whitesmoke.obd.ui.screens.PerformanceScreen
import si.whitesmoke.obd.ui.screens.SensorsScreen
import si.whitesmoke.obd.ui.screens.ServiceScreen
import si.whitesmoke.obd.ui.screens.SettingsScreen
import si.whitesmoke.obd.ui.screens.TerminalScreen
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.WhiteSmokeTheme

enum class Tab(val label: Int, val icon: ImageVector, val inBar: Boolean = true) {
    DASHBOARD(R.string.tab_dashboard, AppIcons.Home),
    SENSORS(R.string.tab_sensors, AppIcons.Chart),
    PERFORMANCE(R.string.tab_performance, AppIcons.Stopwatch),
    DIAGNOSIS(R.string.tab_diagnosis, AppIcons.Pulse),
    CONNECTION(R.string.tab_connection, AppIcons.Car),
    // nastavitve so za ikono zobnika v zgornji vrstici (5 zavihkov je največ za telefon)
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings, inBar = false),
    // hibridni sistem ali električni pogon (FS-TOY-01, FS-EV-05): odpre se s kartice na Moji strani
    HYBRID(R.string.hyb_title, AppIcons.Car, inBar = false),
    // stanje naprav: luči, vrata, klima (FS-NAP-03); odpre se z vrstice na Moji strani
    BODY(R.string.body_title, AppIcons.Car, inBar = false),
    // podatki več krmilnikov: kilometri, pnevmatike, olje … (FS-KRM-03)
    CARDATA(R.string.car_title, AppIcons.Car, inBar = false),
    // vsi javno znani podatki znamke (FS-VSE-04); odpre se s kartice na zavihku Senzorji
    ALLDATA(R.string.raw_title, AppIcons.Chart, inBar = false),
    // iskanje neobjavljenih podatkov (FS-ISK); odpre se z zaslona »Vsi podatki avta«
    DISCOVERY(R.string.disc_title, AppIcons.Chart, inBar = false),
    // servisna knjižica in dnevnik DPF (FS-SRV-01); odpre se iz zavihka Vozilo
    SERVICE(R.string.srv_title, AppIcons.Tune, inBar = false),
    // upravljanje funkcij vozila (FS-UPR-01); odpre se iz zavihka Vozilo
    CONTROL(R.string.ctl_title, AppIcons.Tune, inBar = false),
    // terminal za ukaze (FS-TRM-01); odpre se iz Nastavitev
    TERMINAL(R.string.term_title, AppIcons.Pulse, inBar = false),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(app: AppServices, initialTab: Tab = Tab.DASHBOARD) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var beforeSettings by rememberSaveable { mutableStateOf(Tab.DASHBOARD) }
    // jezik aplikacije (Nastavitve) – ob spremembi se vmesnik zgradi na novo (kot recreate() na Androidu)
    val lang = settings.language
    CompositionLocalProvider(LocalAppLanguage provides lang, LocalPlatform provides app.platform) {
    key(lang) {
    WhiteSmokeTheme(settings.theme) {
        val state by app.obd.state.collectAsStateWithLifecycle()
        val insights by app.health.insights.collectAsStateWithLifecycle()
        val warnings = insights.count { it.severity >= Severity.WARN }
        // terminal se odpre iz Nastavitev, zato »Nazaj« vodi tja
        val back = { tab = when (tab) { Tab.TERMINAL -> Tab.SETTINGS; Tab.DISCOVERY -> Tab.ALLDATA; else -> beforeSettings } }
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
                        Column {
                            Text(stringResource(if (tab == Tab.HYBRID && hv?.electric == true) R.string.ev_title else tab.label), style = MaterialTheme.typography.titleLarge)
                            ConnectionLine(state)
                        }
                    },
                    actions = {
                        CoffeeButton(app)
                        if (tab != Tab.SETTINGS && tab != Tab.TERMINAL) IconButton(onClick = { beforeSettings = if (tab.inBar) tab else Tab.DASHBOARD; tab = Tab.SETTINGS }) {
                            Icon(Icons.Filled.Settings, stringResource(R.string.tab_settings))
                        } else Spacer(Modifier.width(12.dp))
                    },
                )
            },
            bottomBar = {
                Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Tab.entries.filter { it.inBar }.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t, onClick = { tab = t },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.tertiary,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = Color.Transparent,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            icon = {
                                if (t == Tab.DIAGNOSIS && warnings > 0) BadgedBox(badge = { Badge { Text(warnings.toString()) } }) { Icon(t.icon, null) }
                                else Icon(t.icon, null)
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
                when (tab) {
                    Tab.DASHBOARD -> {
                        val goHybrid = { beforeSettings = Tab.DASHBOARD; tab = Tab.HYBRID }
                        val goBody = { beforeSettings = Tab.DASHBOARD; tab = Tab.BODY }
                        val goCar = { beforeSettings = Tab.DASHBOARD; tab = Tab.CARDATA }
                        // videz prve strani izbere uporabnik v Nastavitvah (FS-DSH-13)
                        if (settings.homeStyle == HomeStyle.CARDS) DashboardScreen(app, { tab = Tab.CONNECTION }, { tab = Tab.DIAGNOSIS }, goHybrid, goBody, goCar)
                        else HomeScreen(app, settings.homeStyle == HomeStyle.COCKPIT, { tab = Tab.CONNECTION }, { tab = Tab.DIAGNOSIS }, goHybrid, goBody, goCar)
                    }
                    Tab.SENSORS -> SensorsScreen(app) { beforeSettings = Tab.SENSORS; tab = Tab.ALLDATA }
                    Tab.PERFORMANCE -> PerformanceScreen(app)
                    Tab.DIAGNOSIS -> DiagnosisScreen(app)
                    Tab.CONNECTION -> ConnectionScreen(app, { beforeSettings = Tab.CONNECTION; tab = Tab.CONTROL }) { beforeSettings = Tab.CONNECTION; tab = Tab.SERVICE }
                    Tab.SETTINGS -> SettingsScreen(app) { tab = Tab.TERMINAL }
                    Tab.SERVICE -> ServiceScreen(app)
                    Tab.CONTROL -> si.whitesmoke.obd.ui.screens.ControlScreen(app)
                    Tab.TERMINAL -> TerminalScreen(app)
                    Tab.HYBRID -> HybridScreen(app)
                    Tab.BODY -> BodyScreen(app)
                    Tab.CARDATA -> CarScreen(app) { tab = Tab.ALLDATA }
                    Tab.ALLDATA -> si.whitesmoke.obd.ui.screens.AllDataScreen(app) { tab = Tab.DISCOVERY }
                    Tab.DISCOVERY -> si.whitesmoke.obd.ui.screens.DiscoveryScreen(app)
                }
            }
        }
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
                onConnect = { app.settings.update { it.copy(onboardingDone = true, lastSeenVersion = app.platform.versionName) }; tab = Tab.CONNECTION },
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
            UpdatePrompt(app, manual = tab == Tab.SETTINGS)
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
            overflow = TextOverflow.Ellipsis)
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
