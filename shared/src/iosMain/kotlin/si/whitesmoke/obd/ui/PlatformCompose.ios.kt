package si.whitesmoke.obd.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import si.whitesmoke.obd.ios.IosHooks

// iPhone nima sistemske tipke »Nazaj« – nastavitve se zaprejo s puščico v zgornji vrstici.
@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {}

/** Barvo ure in baterije v zgornji vrstici nastavi gostiteljski zaslon (Swift) – sledi temi aplikacije. */
@Composable
actual fun SystemBarsEffect(dark: Boolean) {
    LaunchedEffect(dark) { IosHooks.onDarkChange?.invoke(dark) }
}

@Composable
actual fun ProtectFromOverlays() {}
