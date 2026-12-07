package si.whitesmoke.obd.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import si.whitesmoke.obd.ui.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import si.whitesmoke.obd.i18n.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.i18n.R
import si.whitesmoke.obd.AppServices
import si.whitesmoke.obd.obd.ConnectionState

/** Prošnja za lokacijo, ko so na zaslonu podatki GPS (FS-GPS-02). V demo načinu ni potrebna. */
@Composable
fun GpsPermissionNotice(app: AppServices) {
    val granted by app.gps.permission.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { app.gps.refreshPermission() }
    val request = app.ui.rememberLocationRequest { app.gps.refreshPermission() }
    if (granted || (state as? ConnectionState.Connected)?.demo == true) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Notice(stringResource(R.string.gps_permission_text), NoticeKind.INFO, stringResource(R.string.gps_permission_title))
        OutlinedButton(onClick = request) { Text(stringResource(R.string.gps_permission_allow)) }
    }
}
