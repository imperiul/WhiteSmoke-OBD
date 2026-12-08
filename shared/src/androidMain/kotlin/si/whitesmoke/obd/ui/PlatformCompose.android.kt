package si.whitesmoke.obd.ui

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = BackHandler(enabled, onBack)

@Composable
actual fun SystemBarsEffect(dark: Boolean) {
    val activity = LocalContext.current as? ComponentActivity
    LaunchedEffect(dark, activity) {
        val style = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark }
        activity?.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
}

@Composable
actual fun ProtectFromOverlays() {
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.DisposableEffect(view) {
        // velja za celotno okno potrditve (vsak dialog ima svoje okno)
        view.rootView.filterTouchesWhenObscured = true
        view.filterTouchesWhenObscured = true
        onDispose { }
    }
}
