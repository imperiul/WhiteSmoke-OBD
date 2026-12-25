package si.whitesmoke.obd.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Nekaj preprostih črtnih ikon (24 × 24), ki jih osnovni nabor Material ne vsebuje. Narisane so tukaj, da aplikacija
 * ne potrebuje velike knjižnice ikon. Barvo določi [androidx.compose.material3.Icon] (tint).
 */
object AppIcons {

    private fun icon(name: String, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            path(
                fill = null, stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round, pathBuilder = block,
            )
        }.build()

    /** števec (merilnik) – prikaz meritev */
    val Gauge: ImageVector by lazy {
        icon("Gauge") {
            moveTo(4f, 17f)
            arcTo(8f, 8f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 20f, y1 = 17f)
            moveTo(12f, 15f); lineTo(16f, 9f)
            moveTo(12f, 15f); lineTo(12.01f, 15f)
        }
    }

    /** drsniki – nastavitve */
    val Tune: ImageVector by lazy {
        icon("Tune") {
            moveTo(4f, 6f); lineTo(20f, 6f); moveTo(4f, 12f); lineTo(20f, 12f); moveTo(4f, 18f); lineTo(20f, 18f)
            moveTo(8f, 4f); lineTo(8f, 8f); moveTo(15f, 10f); lineTo(15f, 14f); moveTo(10f, 16f); lineTo(10f, 20f)
        }
    }

    /** globus – jezik */
    val Globe: ImageVector by lazy {
        icon("Globe") {
            moveTo(3f, 12f); arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 21f, y1 = 12f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 3f, y1 = 12f)
            moveTo(3f, 12f); lineTo(21f, 12f)
            moveTo(12f, 3f); arcTo(4.5f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 21f)
            arcTo(4.5f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = true, x1 = 12f, y1 = 3f)
        }
    }

    /** paleta – videz (tema) */
    val Palette: ImageVector by lazy {
        icon("Palette") {
            moveTo(12f, 3f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 12f, y1 = 21f)
            curveTo(13.5f, 21f, 14f, 20f, 13.5f, 18.5f)
            curveTo(13f, 17f, 14f, 15.5f, 15.5f, 15.5f)
            lineTo(18f, 15.5f)
            curveTo(20f, 15.5f, 21f, 14f, 21f, 12f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = false, isPositiveArc = false, x1 = 12f, y1 = 3f)
            close()
            moveTo(7.5f, 11f); lineTo(7.51f, 11f)
            moveTo(10f, 7.5f); lineTo(10.01f, 7.5f)
            moveTo(14.5f, 7.5f); lineTo(14.51f, 7.5f)
        }
    }

    /** srčni utrip – zdravje vozila (opozorila in napovedi) */
    val Pulse: ImageVector by lazy {
        icon("Pulse") {
            moveTo(3f, 12f); lineTo(7f, 12f); lineTo(10f, 5f); lineTo(14f, 19f); lineTo(17f, 12f); lineTo(21f, 12f)
        }
    }

    /** Bluetooth – povezava z adapterjem */
    val Bluetooth: ImageVector by lazy {
        icon("Bluetooth") {
            moveTo(7f, 7f); lineTo(17f, 17f); lineTo(12f, 22f); lineTo(12f, 2f); lineTo(17f, 7f); lineTo(7f, 17f)
        }
    }

    /** skodelica kave – podpri razvoj (FS-KAV-01) */
    val Coffee: ImageVector by lazy {
        icon("Coffee") {
            moveTo(4f, 9f); lineTo(16f, 9f); lineTo(16f, 15f)
            curveTo(16f, 18f, 14f, 20f, 11f, 20f); lineTo(9f, 20f)
            curveTo(6f, 20f, 4f, 18f, 4f, 15f); close()
            moveTo(16f, 10f); lineTo(18f, 10f)
            curveTo(20f, 10f, 21f, 11f, 21f, 12.5f)
            curveTo(21f, 14f, 20f, 15f, 18f, 15f); lineTo(16f, 15f)
            moveTo(8f, 3f); lineTo(8f, 6f); moveTo(12f, 3f); lineTo(12f, 6f)
        }
    }

    /** trend navzgor/navzdol – napovedi */
    val Trend: ImageVector by lazy {
        icon("Trend") {
            moveTo(3f, 17f); lineTo(9f, 11f); lineTo(13f, 15f); lineTo(21f, 7f)
            moveTo(15f, 7f); lineTo(21f, 7f); lineTo(21f, 13f)
        }
    }

    /** Snežinka: motor ali olje še ni ogreto. */
    val Snowflake: ImageVector by lazy {
        ImageVector.Builder("Snowflake", 24.dp, 24.dp, 24f, 24f).apply {
            path(stroke = SolidColor(Color.Black), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round) {
                moveTo(12f, 2.5f); lineTo(12f, 21.5f)
                moveTo(3.8f, 7.25f); lineTo(20.2f, 16.75f)
                moveTo(20.2f, 7.25f); lineTo(3.8f, 16.75f)
                moveTo(9.5f, 3.8f); lineTo(12f, 6.2f); lineTo(14.5f, 3.8f)
                moveTo(9.5f, 20.2f); lineTo(12f, 17.8f); lineTo(14.5f, 20.2f)
            }
        }.build()
    }

    /** cesta – kilometri in servis */
    val Road: ImageVector by lazy {
        icon("Road") {
            moveTo(5f, 21f); lineTo(9f, 3f); moveTo(19f, 21f); lineTo(15f, 3f)
            moveTo(12f, 4f); lineTo(12f, 7f); moveTo(12f, 11f); lineTo(12f, 14f); moveTo(12f, 18f); lineTo(12f, 21f)
        }
    }

    /** kolo – pnevmatike in zavore */
    val Wheel: ImageVector by lazy {
        icon("Wheel") {
            moveTo(3f, 12f); arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 21f, y1 = 12f)
            arcTo(9f, 9f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 3f, y1 = 12f)
            moveTo(8f, 12f); arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 16f, y1 = 12f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 8f, y1 = 12f)
            moveTo(12f, 3f); lineTo(12f, 8f); moveTo(12f, 16f); lineTo(12f, 21f); moveTo(3f, 12f); lineTo(8f, 12f); moveTo(16f, 12f); lineTo(21f, 12f)
        }
    }

    /** motor */
    val Engine: ImageVector by lazy {
        icon("Engine") {
            moveTo(5f, 9f); lineTo(8f, 9f); lineTo(10f, 7f); lineTo(15f, 7f); lineTo(17f, 10f); lineTo(21f, 10f); lineTo(21f, 17f)
            lineTo(17f, 17f); lineTo(15f, 19f); lineTo(9f, 19f); lineTo(7f, 16f); lineTo(5f, 16f); close()
            moveTo(2f, 10f); lineTo(2f, 15f); moveTo(9f, 4f); lineTo(15f, 4f); moveTo(12f, 4f); lineTo(12f, 7f)
        }
    }

    /** zobnika – menjalnik */
    val Gears: ImageVector by lazy {
        icon("Gears") {
            moveTo(4f, 9f); arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 12f, y1 = 9f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 4f, y1 = 9f)
            moveTo(12f, 16f); arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 20f, y1 = 16f)
            arcTo(4f, 4f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 12f, y1 = 16f)
            moveTo(8f, 3f); lineTo(8f, 5f); moveTo(8f, 13f); lineTo(8f, 15f); moveTo(2f, 9f); lineTo(4f, 9f)
            moveTo(16f, 10f); lineTo(16f, 12f); moveTo(16f, 20f); lineTo(16f, 22f); moveTo(20f, 16f); lineTo(22f, 16f)
        }
    }

    /** akumulator 12 V */
    val CarBattery: ImageVector by lazy {
        icon("CarBattery") {
            moveTo(3f, 8f); lineTo(21f, 8f); lineTo(21f, 19f); lineTo(3f, 19f); close()
            moveTo(6f, 8f); lineTo(6f, 5f); lineTo(9f, 5f); lineTo(9f, 8f); moveTo(15f, 8f); lineTo(15f, 5f); lineTo(18f, 5f); lineTo(18f, 8f)
            moveTo(6.5f, 13.5f); lineTo(10.5f, 13.5f); moveTo(15.5f, 11.5f); lineTo(15.5f, 15.5f); moveTo(13.5f, 13.5f); lineTo(17.5f, 13.5f)
        }
    }

    /** hiša – prva stran */
    val Home: ImageVector by lazy {
        icon("Home") {
            moveTo(3.5f, 11f); lineTo(12f, 4f); lineTo(20.5f, 11f)
            moveTo(6f, 9.5f); lineTo(6f, 20f); lineTo(18f, 20f); lineTo(18f, 9.5f)
            moveTo(10f, 20f); lineTo(10f, 14f); lineTo(14f, 14f); lineTo(14f, 20f)
        }
    }

    /** krivulja nad osjo – senzorji */
    val Chart: ImageVector by lazy {
        icon("Chart") {
            moveTo(4f, 20f); lineTo(20f, 20f)
            moveTo(4f, 15f); lineTo(9f, 10f); lineTo(13f, 13f); lineTo(20f, 5f)
        }
    }

    /** štoparica – meritve */
    val Stopwatch: ImageVector by lazy {
        icon("Stopwatch") {
            moveTo(5f, 13.5f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 19f, y1 = 13.5f)
            arcTo(7f, 7f, 0f, isMoreThanHalf = true, isPositiveArc = true, x1 = 5f, y1 = 13.5f)
            moveTo(12f, 13.5f); lineTo(15f, 10.5f)
            moveTo(10f, 3f); lineTo(14f, 3f)
            moveTo(12f, 3f); lineTo(12f, 6.5f)
        }
    }

    /** avto od strani – vozilo */
    val Car: ImageVector by lazy {
        icon("Car") {
            moveTo(3f, 16f); lineTo(3f, 12f); lineTo(5f, 11f); lineTo(7.5f, 6.5f); lineTo(16f, 6.5f); lineTo(19f, 11f); lineTo(21f, 12f); lineTo(21f, 16f); close()
            moveTo(5f, 11f); lineTo(19f, 11f)
            moveTo(6f, 16f); lineTo(6f, 18.5f); moveTo(18f, 16f); lineTo(18f, 18.5f)
        }
    }
}
