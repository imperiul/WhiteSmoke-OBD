package si.whitesmoke.obd.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.whitesmoke.obd.data.ThemeMode
import si.whitesmoke.obd.obd.pid.Zone
import si.whitesmoke.obd.ui.SystemBarsEffect
import si.whitesmoke.obd.ui.condensedFamily

/*
 * Identiteta WhiteSmoke (GR-UX-01: identiteta je plast nad sistemom žetonov Temelja), osvežena 13. 12. 2026.
 * Zamisel »instrumentna plošča«: aluminij in asfalt za podlago, jekleno modra za gumbe in poudarke, rdeče-oranžna
 * samo za kazalce in izbrani zavihek, ozka pisava napisov in številk kot na merilnikih. Kontrasti po GR-UX-02
 * (≥ 4,5 : 1 za besedilo, ≥ 3 : 1 za robove in ikone) v obeh temah – preverjeno z izračunom, glej CS §9.
 */
@Immutable
data class StatusColors(
    val ok: Color, val okSoft: Color,
    val warn: Color, val warnSoft: Color,
    val danger: Color, val dangerSoft: Color,
    val info: Color, val infoSoft: Color,
    val accent: Color, val muted: Color,
    /** gorivo na shemi pogona (motor, menjalnik, kolesa pri motorju z notranjim izgorevanjem) – 20. 12. 2026 */
    val fuel: Color,
) {
    fun of(zone: Zone?): Pair<Color, Color> = when (zone) {
        Zone.COLD, Zone.LOW -> info to infoSoft
        Zone.NORMAL -> ok to okSoft
        Zone.ELEVATED -> warn to warnSoft
        Zone.HIGH -> danger to dangerSoft
        null -> muted to Color.Transparent
    }
}

private val LightStatus = StatusColors(
    ok = Color(0xFF1B6E45), okSoft = Color(0xFFE3F0E7),
    warn = Color(0xFF8A4600), warnSoft = Color(0xFFFAEFDA),
    danger = Color(0xFFAE2A1F), dangerSoft = Color(0xFFF9E6E3),
    info = Color(0xFF1E5A9C), infoSoft = Color(0xFFE4EDF6),
    accent = Color(0xFFE2541B), muted = Color(0xFF555B61),
    fuel = Color(0xFF6B5A2E),
)
private val DarkStatus = StatusColors(
    ok = Color(0xFF6FD3A0), okSoft = Color(0xFF12291D),
    warn = Color(0xFFF2B655), warnSoft = Color(0xFF30230C),
    danger = Color(0xFFFF8F82), dangerSoft = Color(0xFF371714),
    info = Color(0xFF8CB9EC), infoSoft = Color(0xFF15263A),
    accent = Color(0xFFFF7F45), muted = Color(0xFFABB0B4),
    fuel = Color(0xFFD9C08A),
)

private val Light = lightColorScheme(
    primary = Color(0xFF2B4A5E), onPrimary = Color.White, primaryContainer = Color(0xFFD9E3E9), onPrimaryContainer = Color(0xFF16303F),
    secondary = Color(0xFF4A5056), onSecondary = Color.White, secondaryContainer = Color(0xFFD9E3E9), onSecondaryContainer = Color(0xFF16303F),
    tertiary = Color(0xFFB5400F), onTertiary = Color.White,
    background = Color(0xFFEDEFF0), onBackground = Color(0xFF14171A),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF14171A),
    surfaceVariant = Color(0xFFE3E6E8), onSurfaceVariant = Color(0xFF555B61),
    surfaceContainer = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF6F7F8), surfaceContainerHighest = Color(0xFFE3E6E8),
    outline = Color(0xFF7E858B), outlineVariant = Color(0xFFD0D5D8),
    inverseSurface = Color(0xFF23272A), inverseOnSurface = Color(0xFFEDEFF0), inversePrimary = Color(0xFFA9C3D3),
    error = Color(0xFFAE2A1F), onError = Color.White,
)
private val Dark = darkColorScheme(
    primary = Color(0xFFA9C3D3), onPrimary = Color(0xFF0F2431), primaryContainer = Color(0xFF263A47), onPrimaryContainer = Color(0xFFD3E4EE),
    secondary = Color(0xFFC3C7CA), onSecondary = Color(0xFF1B1E20), secondaryContainer = Color(0xFF263A47), onSecondaryContainer = Color(0xFFD3E4EE),
    tertiary = Color(0xFFFF7F45), onTertiary = Color(0xFF2B1204),
    background = Color(0xFF0F1112), onBackground = Color(0xFFEEECE7),
    surface = Color(0xFF1B1E20), onSurface = Color(0xFFEEECE7),
    surfaceVariant = Color(0xFF262A2D), onSurfaceVariant = Color(0xFFABB0B4),
    surfaceContainer = Color(0xFF1B1E20), surfaceContainerLow = Color(0xFF1B1E20),
    surfaceContainerHigh = Color(0xFF212527), surfaceContainerHighest = Color(0xFF262A2D),
    outline = Color(0xFF757C82), outlineVariant = Color(0xFF32373A),
    inverseSurface = Color(0xFFEEECE7), inverseOnSurface = Color(0xFF1B1E20), inversePrimary = Color(0xFF2B4A5E),
    error = Color(0xFFFF8F82), onError = Color(0xFF2B0A06),
)

/** Manj »mehurčkaste« oblike kot privzeti Material: natančen, tehničen videz. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(3.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(6.dp),
    large = RoundedCornerShape(8.dp),
    extraLarge = RoundedCornerShape(10.dp),
)

/** Številke kot na merilniku: enakomerno široke števke (tabular-nums, GR-UX-01). */
const val TABULAR = "tnum"

/** Ozka pisava napisov in številk (Roboto Condensed, Apache 2.0); tekoče besedilo ostane v pisavi telefona. */
val Condensed: FontFamily = condensedFamily()

private fun TextStyle.condensed(weight: FontWeight = FontWeight.Bold, spacing: Double = 0.0) =
    copy(fontFamily = Condensed, fontWeight = weight, letterSpacing = spacing.sp, fontFeatureSettings = TABULAR)

private val AppTypography = Typography().run {
    copy(
        displayLarge = displayLarge.condensed(), displayMedium = displayMedium.condensed(), displaySmall = displaySmall.condensed(),
        headlineLarge = headlineLarge.condensed(), headlineMedium = headlineMedium.condensed(), headlineSmall = headlineSmall.condensed(),
        titleLarge = titleLarge.condensed().copy(fontSize = 24.sp), titleMedium = titleMedium.condensed().copy(fontSize = 18.sp),
        titleSmall = titleSmall.condensed().copy(fontSize = 16.sp),
        labelLarge = labelLarge.condensed(spacing = 0.2).copy(fontSize = 15.sp), labelMedium = labelMedium.condensed(spacing = 0.2).copy(fontSize = 13.sp),
        labelSmall = labelSmall.condensed(FontWeight.Normal, 0.3).copy(fontSize = 12.sp),
        bodyLarge = bodyLarge.copy(letterSpacing = 0.sp),
        bodyMedium = bodyMedium.copy(fontFeatureSettings = TABULAR, letterSpacing = 0.sp),
        bodySmall = bodySmall.copy(fontFeatureSettings = TABULAR, letterSpacing = 0.sp),
    )
}

/** Velika vrednost na merilniku ali kartici; velikost določi klicatelj. */
val Numerals = TextStyle(fontFamily = Condensed, fontWeight = FontWeight.Bold, fontFeatureSettings = TABULAR)

/** Oznaka skupine / naslov plošče: male velike črke z razmikom (kot napisi na armaturi). */
val Overline = TextStyle(fontFamily = Condensed, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)

val LocalStatus = staticCompositionLocalOf { LightStatus }

@Composable
fun WhiteSmokeTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    // sistemski vrstici (ura, navigacija) sledita izbrani temi aplikacije, ne le temi telefona
    SystemBarsEffect(dark)
    CompositionLocalProvider(LocalStatus provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, shapes = AppShapes, typography = AppTypography, content = content)
    }
}
