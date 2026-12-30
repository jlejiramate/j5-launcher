package com.jle.j5launcher.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Design unit: the board is 900 units wide, so every size scales with the real screen. */
class U(val dp: Dp) {
    operator fun invoke(v: Number): Dp = dp * v.toFloat()
    fun sp(v: Number): TextUnit = (dp.value * v.toFloat()).sp
}

@Composable
fun T(
    text: String, size: TextUnit, color: Color, weight: FontWeight = FontWeight.Normal,
    family: FontFamily = Thai, modifier: Modifier = Modifier, maxLines: Int = 1
) = Text(text, modifier, color = color, fontSize = size, fontWeight = weight, fontFamily = family, maxLines = maxLines, overflow = TextOverflow.Ellipsis)

@Composable
fun Ico(d: String, size: Dp, tint: Color, stroke: Float = 2f, filled: Boolean = false, modifier: Modifier = Modifier) =
    Icon(lineIcon(d, stroke, filled), null, modifier.size(size), tint = tint)

fun Modifier.tap(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

@Composable
fun Modifier.plainTap(onClick: () -> Unit): Modifier =
    this.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClick)

@Composable
fun Pill(u: U, label: String, icon: String?, onClick: () -> Unit) {
    val p = pal()
    Row(
        Modifier.height(u(68)).clip(RoundedCornerShape(u(34))).background(p.float).tap(onClick).padding(horizontal = u(24)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(u(12))
    ) {
        if (icon != null) Ico(icon, u(28), p.accent)
        T(label, u.sp(26), p.text, FontWeight.Medium)
    }
}

@Composable
fun Seg(u: U, options: List<Pair<String, String>>, value: String, onPick: (String) -> Unit) {
    val p = pal()
    Row(Modifier.clip(RoundedCornerShape(u(34))).background(if (p.night) Color(0xFF2A2C31) else Color(0xFFE6E7E9)).padding(u(6)), horizontalArrangement = Arrangement.spacedBy(u(2))) {
        options.forEach { (k, label) ->
            val on = k == value
            Box(
                Modifier.height(u(56)).clip(RoundedCornerShape(u(28))).background(if (on) (if (p.night) Color(0xFF4A4D55) else Color.White) else Color.Transparent)
                    .tap { onPick(k) }.padding(horizontal = u(22)),
                contentAlignment = Alignment.Center
            ) { T(label, u.sp(24), if (on) p.text else p.sub, if (on) FontWeight.SemiBold else FontWeight.Medium) }
        }
    }
}

@Composable
fun Toggle(u: U, on: Boolean, onChange: (Boolean) -> Unit) {
    Box(Modifier.size(u(84), u(48)).clip(RoundedCornerShape(u(24))).background(if (on) Color(0xFF1F9D55) else Color(0xFF9A9DA3)).tap { onChange(!on) }) {
        Box(Modifier.padding(start = if (on) u(38) else u(4), top = u(4)).size(u(40)).clip(RoundedCornerShape(u(20))).background(Color.White))
    }
}

@Composable
fun AppIcon(u: U, app: com.jle.j5launcher.AppInfo, size: Dp) {
    Image(app.icon, app.label, Modifier.size(size).clip(RoundedCornerShape(size * 0.24f)))
}
