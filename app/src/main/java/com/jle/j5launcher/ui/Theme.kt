@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.jle.j5launcher.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jle.j5launcher.R

data class Pal(
    val night: Boolean,
    val panel: Color, val hero: Color, val text: Color, val sub: Color, val accent: Color,
    val float: Color, val dock: Color, val line: Color, val btn: Color,
    val track: Color, val warn: Color, val roadDash: Color, val beam: Color
)

val DayPal = Pal(
    false, Color(0xFFF4F4F4), Color(0xFFF1F1F2), Color(0xFF171A20), Color(0xFF4F5156), Color(0xFF3E6AE1),
    Color(0xFFFFFFFF), Color(0xFFFFFFFF), Color(0xFFE3E3E3), Color(0x0F000000),
    Color(0xFFDCDDDF), Color(0xFFF08A24), Color(0x4D171A20), Color(0xF2FFFFFF)
)
val NightPal = Pal(
    true, Color(0xFF0D0E10), Color(0xFF202226), Color(0xFFF4F4F4), Color(0xFFB4B5B8), Color(0xFF4F7CF0),
    Color(0xFF2A2C31), Color(0xFF141518), Color(0xFF2A2C30), Color(0x14FFFFFF),
    Color(0xFF3A3C41), Color(0xFFF5A524), Color(0x8CFFFFFF), Color(0x8CFFF0CD)
)
val LocalPal = compositionLocalOf { DayPal }

val Thai = FontFamily(
    Font(R.font.noto_sans_thai, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.noto_sans_thai, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.noto_sans_thai, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.noto_sans_thai, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)
val Inter = FontFamily(
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

/** Line icons drawn from 24×24 SVG paths, the same set as the design board. */
private val iconCache = HashMap<String, ImageVector>()
fun lineIcon(d: String, stroke: Float = 2f, filled: Boolean = false): ImageVector = iconCache.getOrPut("$d|$stroke|$filled") {
    ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).apply {
        addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = if (filled) SolidColor(Color.Black) else null,
            stroke = if (filled) null else SolidColor(Color.Black),
            strokeLineWidth = stroke, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round
        )
    }.build()
}

object Ic {
    const val search = "M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16zM21 21l-4.3-4.3"
    const val mic = "M9 3h6v11H9zM5 11a7 7 0 0 0 14 0M12 18v3"
    const val gear = "M12 15a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM12 2v3M12 19v3M2 12h3M19 12h3M4.9 4.9l2.1 2.1M17 17l2.1 2.1M4.9 19.1L7 17M17 7l2.1-2.1"
    const val home = "M3 11l9-8 9 8M5 10v10h14V10"
    const val work = "M3 8h18v12H3zM9 8V5h6v3M3 13h18"
    const val clock = "M12 21a9 9 0 1 0 0-18 9 9 0 0 0 0 18zM12 7v5l3 2"
    const val prev = "M5 5h2.5v14H5zM19 5L9 12l10 7z"
    const val next = "M16.5 5H19v14h-2.5zM5 5l10 7-10 7z"
    const val play = "M7 4l13 8-13 8z"
    const val pause = "M7 4h3v16H7zM14 4h3v16h-3z"
    const val grid = "M5 5h3v3H5zM10.5 5h3v3h-3zM16 5h3v3h-3zM5 10.5h3v3H5zM10.5 10.5h3v3h-3zM16 10.5h3v3h-3zM5 16h3v3H5zM10.5 16h3v3h-3zM16 16h3v3h-3z"
    const val close = "M6 6l12 12M18 6L6 18"
    const val swap = "M7 4v16M3 8l4-4 4 4M17 20V4M13 16l4 4 4-4"
    const val plus = "M12 5v14M5 12h14"
    const val wifiOff = "M3 3l18 18M2 8.8a15 15 0 0 1 20 0M5 12.5a10 10 0 0 1 14 0M8.5 16a5 5 0 0 1 7 0"
    const val wifi = "M2 8.8a15 15 0 0 1 20 0M5 12.5a10 10 0 0 1 14 0M8.5 16a5 5 0 0 1 7 0M12 19.5h.01"
    const val split = "M4 4h16v16H4zM4 12h16"
    const val star = "M12 3l2.6 5.6 6 .7-4.5 4.1 1.2 6L12 16.4 6.7 19.4l1.2-6L3.4 9.3l6-.7z"
    const val minus = "M5 12h14"
    const val check = "M4 12l5 5L20 6"
    const val arrow = "M12 2l7 19-7-4-7 4z"
    const val chevron = "M9 6l6 6-6 6"
    const val music = "M9 18V5l12-2v13M6 21a3 3 0 1 0 0-6 3 3 0 0 0 0 6zM18 19a3 3 0 1 0 0-6 3 3 0 0 0 0 6z"
}

@Composable
fun pal(): Pal = LocalPal.current
