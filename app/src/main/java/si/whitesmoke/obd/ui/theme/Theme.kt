package si.whitesmoke.obd.ui.theme

import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.whitesmoke.obd.data.ThemeMode
import si.whitesmoke.obd.obd.pid.Zone

/*
 * Identiteta WhiteSmoke 2.0 (GR-UX-01: identiteta je plast nad sistemom žetonov Temelja).
 * Zamisel »instrumentna plošča«: topel papirnat ton in grafit (namesto hladne sive), glavna barva temni petrol
 * (kot osvetlitev merilnikov), signalno oranžna samo za kazalce in poudarke na ploskvah. Kontrasti po GR-UX-02
 * (≥ 4,5 : 1 za besedilo, ≥ 3 : 1 za robove in ikone) v obeh temah – preverjeno z izračunom, glej CS §9.
 */
@Immutable
data class StatusColors(
    val ok: Color, val okSoft: Color,
    val warn: Color, val warnSoft: Color,
    val danger: Color, val dangerSoft: Color,
    val info: Color, val infoSoft: Color,
    val accent: Color, val muted: Color,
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
    accent = Color(0xFFE05A1B), muted = Color(0xFF585D63),
)
private val DarkStatus = StatusColors(
    ok = Color(0xFF6FD3A0), okSoft = Color(0xFF12291D),
    warn = Color(0xFFF2B655), warnSoft = Color(0xFF30230C),
    danger = Color(0xFFFF8F82), dangerSoft = Color(0xFF371714),
    info = Color(0xFF8CB9EC), infoSoft = Color(0xFF15263A),
    accent = Color(0xFFFF8A3D), muted = Color(0xFFA9AEB4),
)

private val Light = lightColorScheme(
    primary = Color(0xFF0B5563), onPrimary = Color.White, primaryContainer = Color(0xFFD7E9EC), onPrimaryContainer = Color(0xFF083F49),
    secondary = Color(0xFF4A5056), onSecondary = Color.White, secondaryContainer = Color(0xFFE6E2DB), onSecondaryContainer = Color(0xFF1C1E21),
    tertiary = Color(0xFFB84A12), onTertiary = Color.White,
    background = Color(0xFFF3F1EC), onBackground = Color(0xFF17191C),
    surface = Color(0xFFFFFFFF), onSurface = Color(0xFF17191C),
    surfaceVariant = Color(0xFFECE8E1), onSurfaceVariant = Color(0xFF585D63),
    surfaceContainer = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFF7F5F1), surfaceContainerHighest = Color(0xFFECE8E1),
    outline = Color(0xFF85898E), outlineVariant = Color(0xFFDDD8CF),
    inverseSurface = Color(0xFF23272B), inverseOnSurface = Color(0xFFF1EEE9), inversePrimary = Color(0xFF7FD0DC),
    error = Color(0xFFAE2A1F), onError = Color.White,
)
private val Dark = darkColorScheme(
    primary = Color(0xFF6CC7D4), onPrimary = Color(0xFF05292F), primaryContainer = Color(0xFF123A41), onPrimaryContainer = Color(0xFFB2E6EE),
    secondary = Color(0xFFC3C7CC), onSecondary = Color(0xFF1C1E21), secondaryContainer = Color(0xFF2C3136), onSecondaryContainer = Color(0xFFECEAE6),
    tertiary = Color(0xFFFF8A3D), onTertiary = Color(0xFF2B1204),
    background = Color(0xFF101214), onBackground = Color(0xFFECEAE6),
    surface = Color(0xFF1A1D20), onSurface = Color(0xFFECEAE6),
    surfaceVariant = Color(0xFF24282C), onSurfaceVariant = Color(0xFFA9AEB4),
    surfaceContainer = Color(0xFF1A1D20), surfaceContainerLow = Color(0xFF1A1D20),
    surfaceContainerHigh = Color(0xFF202427), surfaceContainerHighest = Color(0xFF24282C),
    outline = Color(0xFF747A81), outlineVariant = Color(0xFF30353A),
    inverseSurface = Color(0xFFECEAE6), inverseOnSurface = Color(0xFF1A1D20), inversePrimary = Color(0xFF0B5563),
    error = Color(0xFFFF8F82), onError = Color(0xFF2B0A06),
)

/** Manj »mehurčkaste« oblike kot privzeti Material: natančen, tehničen videz. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(18.dp),
)

/** Številke kot na merilniku: enakomerno široke števke (tabular-nums, GR-UX-01). */
const val TABULAR = "tnum"

private val AppTypography = Typography().let { t ->
    t.copy(
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.sp),
        titleSmall = t.titleSmall.copy(fontWeight = FontWeight.SemiBold),
        labelSmall = t.labelSmall.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp),
        bodyMedium = t.bodyMedium.copy(fontFeatureSettings = TABULAR),
        bodySmall = t.bodySmall.copy(fontFeatureSettings = TABULAR),
        displaySmall = t.displaySmall.copy(fontWeight = FontWeight.SemiBold, fontFeatureSettings = TABULAR, letterSpacing = (-0.5).sp),
    )
}

/** Oznaka skupine / naslov plošče: male velike črke z razmikom (kot napisi na armaturi). */
val Overline: TextStyle get() = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp)

val LocalStatus = staticCompositionLocalOf { LightStatus }

@Composable
fun WhiteSmokeTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    // sistemski vrstici (ura, navigacija) sledita izbrani temi aplikacije, ne le temi telefona
    val activity = LocalContext.current as? ComponentActivity
    LaunchedEffect(dark, activity) {
        val style = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { dark }
        activity?.enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
    }
    CompositionLocalProvider(LocalStatus provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, shapes = AppShapes, typography = AppTypography, content = content)
    }
}
