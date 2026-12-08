package si.whitesmoke.obd.ui

import androidx.compose.runtime.Composable

// Drobci vmesnika, ki so na Androidu in iPhonu različni (androidMain / iosMain).

/** Sistemska tipka »Nazaj« (Android). Na iPhonu je ni – tam se uporablja puščica v zgornji vrstici. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

/** Sistemski vrstici (ura, navigacija) sledita izbrani temi aplikacije, ne le temi telefona. */
@Composable
expect fun SystemBarsEffect(dark: Boolean)

/** Storitve telefona za dele vmesnika, ki nimajo dostopa do AppServices (npr. kartica napake). */
val LocalPlatform = androidx.compose.runtime.staticCompositionLocalOf<si.whitesmoke.obd.platform.AppPlatform> { error("AppPlatform ni nastavljen") }

/**
 * Potrditvena okna (brisanje napak): dotik se ne upošteva, če čez okno leži druga aplikacija (tapjacking,
 * OWASP MASVS-PLATFORM-3). Android: filterTouchesWhenObscured; iPhone tega napada ne pozna.
 */
@Composable
expect fun ProtectFromOverlays()
