package si.whitesmoke.obd.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.readBytes
import platform.Foundation.NSBundle
import platform.Foundation.NSData
import platform.Foundation.dataWithContentsOfFile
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

/** Pisavi sta med viri aplikacije (ios/project.yml); če ju ni, ostane pisava telefona. */
@OptIn(ExperimentalForeignApi::class)
actual fun condensedFamily(): FontFamily {
    fun font(name: String, weight: FontWeight) = NSBundle.mainBundle.pathForResource(name, "ttf")
        ?.let { NSData.dataWithContentsOfFile(it) }
        ?.let { d -> Font(name, d.bytes!!.readBytes(d.length.toInt()), weight) }
    val fonts = listOfNotNull(font("roboto_condensed_regular", FontWeight.Normal), font("roboto_condensed_bold", FontWeight.Bold))
    return if (fonts.isEmpty()) FontFamily.Default else FontFamily(fonts)
}
