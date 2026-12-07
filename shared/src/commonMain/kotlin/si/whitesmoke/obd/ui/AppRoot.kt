package si.whitesmoke.obd.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.IconButton
import androidx.compose.material3.AlertDialog
import si.whitesmoke.obd.ui.components.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import si.whitesmoke.obd.ui.components.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.obd.ConnectionState
import si.whitesmoke.obd.ui.components.Notice
import si.whitesmoke.obd.ui.components.NoticeKind
import si.whitesmoke.obd.ui.components.CoffeeButton
import si.whitesmoke.obd.ui.components.CoffeePrompt
import si.whitesmoke.obd.ui.screens.ConnectionScreen
import si.whitesmoke.obd.ui.screens.DashboardScreen
import si.whitesmoke.obd.ui.screens.DiagnosisScreen
import si.whitesmoke.obd.ui.screens.PerformanceScreen
import si.whitesmoke.obd.ui.screens.SensorsScreen
import si.whitesmoke.obd.ui.screens.SettingsScreen
import si.whitesmoke.obd.ui.theme.LocalStatus
import si.whitesmoke.obd.ui.theme.WhiteSmokeTheme

enum class Tab(val label: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector, val inBar: Boolean = true) {
    DASHBOARD(R.string.tab_dashboard, Icons.Filled.Home),
    SENSORS(R.string.tab_sensors, Icons.Filled.List),
    PERFORMANCE(R.string.tab_performance, Icons.Filled.PlayArrow),
    DIAGNOSIS(R.string.tab_diagnosis, Icons.Filled.Warning),
    CONNECTION(R.string.tab_connection, Icons.Filled.Build),
    // nastavitve so za ikono zobnika v zgornji vrstici (5 zavihkov je največ za telefon)
    SETTINGS(R.string.tab_settings, Icons.Filled.Settings, inBar = false),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(app: AppServices, initialTab: Tab = Tab.DASHBOARD) {
    val settings by app.settings.settings.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(initialTab) }
    var beforeSettings by rememberSaveable { mutableStateOf(Tab.DASHBOARD) }
    // jezik aplikacije (Nastavitve) – ob spremembi se vmesnik zgradi na novo (kot recreate() na Androidu)
    val lang = settings.language
    androidx.compose.runtime.CompositionLocalProvider(si.whitesmoke.obd.i18n.LocalAppLanguage provides lang, LocalPlatform provides app.platform) {
    androidx.compose.runtime.key(lang) {
    WhiteSmokeTheme(settings.theme) {
        val state by app.obd.state.collectAsStateWithLifecycle()
        val insights by app.health.insights.collectAsStateWithLifecycle()
        val warnings = insights.count { it.severity >= si.whitesmoke.obd.health.Severity.WARN }
        PlatformBackHandler(tab == Tab.SETTINGS) { tab = beforeSettings }
        val vehicles by app.settings.vehicles.collectAsStateWithLifecycle()
        val activeId by app.settings.activeId.collectAsStateWithLifecycle()
        val activeVehicle = vehicles.firstOrNull { it.id == activeId }
        androidx.compose.runtime.CompositionLocalProvider(si.whitesmoke.obd.ui.components.LocalVehicle provides activeVehicle) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onBackground,
                    ),
                    navigationIcon = {
                        if (tab == Tab.SETTINGS) IconButton(onClick = { tab = beforeSettings }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                        }
                    },
                    title = {
                        Column {
                            Text(stringResource(tab.label), style = MaterialTheme.typography.titleLarge)
                            ConnectionLine(state)
                        }
                    },
                    actions = {
                        CoffeeButton(app)
                        if (tab != Tab.SETTINGS) IconButton(onClick = { beforeSettings = tab; tab = Tab.SETTINGS }) {
                            Icon(Icons.Filled.Settings, stringResource(R.string.tab_settings))
                        } else Spacer(Modifier.width(12.dp))
                    },
                )
            },
            bottomBar = {
                Column {
                androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    Tab.entries.filter { it.inBar }.forEach { t ->
                        NavigationBarItem(
                            selected = tab == t, onClick = { tab = t },
                            colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                            icon = {
                                if (t == Tab.DIAGNOSIS && warnings > 0) androidx.compose.material3.BadgedBox(badge = { androidx.compose.material3.Badge { Text(warnings.toString()) } }) { Icon(t.icon, null) }
                                else Icon(t.icon, null)
                            },
                            // dolge oznake (npr. »Meine Ansicht«, »A minha vista«) se pomanjšajo namesto odreza
                            label = {
                                androidx.compose.foundation.text.BasicText(
                                    stringResource(t.label), maxLines = 1,
                                    style = MaterialTheme.typography.labelMedium.copy(color = androidx.compose.material3.LocalContentColor.current),
                                    autoSize = androidx.compose.foundation.text.TextAutoSize.StepBased(
                                        minFontSize = 9.sp, maxFontSize = MaterialTheme.typography.labelMedium.fontSize,
                                    ),
                                )
                            },
                        )
                    }
                }
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { pad ->
            Column(Modifier.padding(pad)) {
                when (tab) {
                    Tab.DASHBOARD -> DashboardScreen(app, goConnect = { tab = Tab.CONNECTION }, goDiagnosis = { tab = Tab.DIAGNOSIS })
                    Tab.SENSORS -> SensorsScreen(app)
                    Tab.PERFORMANCE -> PerformanceScreen(app)
                    Tab.DIAGNOSIS -> DiagnosisScreen(app)
                    Tab.CONNECTION -> ConnectionScreen(app)
                    Tab.SETTINGS -> SettingsScreen(app)
                }
            }
        }
        }

        if (settings.termsAccepted < si.whitesmoke.obd.ui.components.Terms.VERSION) {
            // pogoji uporabe: obvezen sprejem pred kakršno koli uporabo (tudi ob spremembi pogojev)
            si.whitesmoke.obd.ui.components.TermsDialog(
                onAccept = { app.settings.update { it.copy(termsAccepted = si.whitesmoke.obd.ui.components.Terms.VERSION) } },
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
        } else CoffeePrompt(app)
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
        androidx.compose.foundation.layout.Box(
            Modifier.size(8.dp).background(color, androidx.compose.foundation.shape.CircleShape)
        )
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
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
