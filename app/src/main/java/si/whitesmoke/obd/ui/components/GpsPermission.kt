package si.whitesmoke.obd.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import si.whitesmoke.obd.ui.components.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import si.whitesmoke.obd.R
import si.whitesmoke.obd.WhiteSmokeApp
import si.whitesmoke.obd.obd.ConnectionState

/** Prošnja za lokacijo, ko so na zaslonu podatki GPS (FS-GPS-02). V demo načinu ni potrebna. */
@Composable
fun GpsPermissionNotice(app: WhiteSmokeApp) {
    val granted by app.gps.permission.collectAsStateWithLifecycle()
    val state by app.obd.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { app.gps.refreshPermission() }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { app.gps.refreshPermission() }
    if (granted || (state as? ConnectionState.Connected)?.demo == true) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Notice(stringResource(R.string.gps_permission_text), NoticeKind.INFO, stringResource(R.string.gps_permission_title))
        OutlinedButton(onClick = {
            launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }) { Text(stringResource(R.string.gps_permission_allow)) }
    }
}
