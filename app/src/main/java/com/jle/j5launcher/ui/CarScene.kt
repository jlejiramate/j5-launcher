package com.jle.j5launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.jle.j5launcher.LocationRepo
import com.jle.j5launcher.Prefs
import com.jle.j5launcher.R
import com.jle.j5launcher.Sun
import kotlin.math.*

/**
 * The car strip: parallax city, road dashes, spinning wheels and headlights, all paced by real GPS speed.
 * [compact] is the smaller strip used in drive mode under the navigation app.
 */
@Composable
fun CarScene(modifier: Modifier, compact: Boolean) {
    val p = pal()
    val night = p.night
    val farImg = ImageBitmap.imageResource(if (night) R.drawable.scene_far_night else R.drawable.scene_far_day)
    val nearCity = ImageBitmap.imageResource(if (night) R.drawable.scene_near_night else R.drawable.scene_near_day)
    val nearHw = ImageBitmap.imageResource(if (night) R.drawable.scene_hw_night else R.drawable.scene_hw_day)
    val car = ImageBitmap.imageResource(if (night) R.drawable.car_night else R.drawable.car_day)
    val rimF = ImageBitmap.imageResource(R.drawable.rim_front)
    val rimR = ImageBitmap.imageResource(R.drawable.rim_rear)

    val kmh = LocationRepo.kmh
    val moving = kmh > 0f && Prefs.sceneAnim
    var dist by remember { mutableFloatStateOf(0f) }      // design px travelled
    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(moving) {
        if (!moving) return@LaunchedEffect
        var last = 0L
        while (true) {
            withFrameNanos { t ->
                if (last != 0L) {
                    val dt = (t - last) / 1e9f
                    dist += LocationRepo.kmh / 3.6f * dt * 10f
                    time += dt
                }
                last = t
            }
        }
    }
    val highway = kmh > 100f
    val stars = remember { List(30) { i -> Offset(((i * 137.5f) % 860f + 20f) / 900f, ((i * 53f) % 150f + 6f) / 340f) } }

    Box(modifier) {
        // ---- sky + scenery (offscreen so the left side can fade out behind the speed number)
        Canvas(
            Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            val s = size.width / 900f
            val h = size.height
            // stars
            if (night) stars.forEach { drawCircle(Color.White.copy(alpha = 0.35f), 1.6f * s, Offset(it.x * size.width, it.y * h * (if (compact) 0.6f else 1f))) }
            // sun / moon
            val hour = Sun.hourNow()
            val frac = ((hour - 6.3) / (18.2 - 6.3)).coerceIn(0.0, 1.0).toFloat()
            val arc = sin(PI.toFloat() * frac)
            val r = (if (compact) 52f else 95f) * s
            val c = if (night) Offset((if (compact) 300f else 357f) * s, (if (compact) 66f else 121f) * s)
            else Offset((150f + frac * 620f) * s, ((if (compact) 120f else 230f) - arc * (if (compact) 70f else 130f)) * s)
            if (night) {
                drawCircle(Brush.radialGradient(listOf(Color(0x21CED8FF), Color.Transparent), c, r), r, c)
                drawCircle(Color(0xCCF0F3FF), r * 0.4f, c)
                drawCircle(p.hero, r * 0.36f, c + Offset(r * 0.18f, -r * 0.12f))
            } else {
                val low = hour < 7.6 || hour > 16.9
                val core = if (low) Color(0xB3FF9650) else Color(0x9EFFCE78)
                drawCircle(Brush.radialGradient(0f to core, 0.3f to core, 0.46f to core.copy(alpha = 0.22f), 0.72f to Color.Transparent, center = c, radius = r), r, c)
            }
            // far + near layers
            val farH = (if (compact) 90f else 150f) * s
            val bottomPad = (if (compact) 18f else 30f) * s
            tile(farImg, dist * 0.45f * s, h - bottomPad - farH, farH)
            val near = if (highway) nearHw else nearCity
            val nearH = (if (compact) 62f else 104f) * s
            tile(near, dist * s, h - bottomPad - nearH, nearH)
            // fade the left so the speed stays readable
            drawRect(
                Brush.horizontalGradient(0f to Color.Black.copy(alpha = 0.35f), 0.38f to Color.Black.copy(alpha = 0.5f), 0.56f to Color.Black),
                blendMode = BlendMode.DstIn
            )
        }
        // ---- road, car, beams, wheels
        Canvas(Modifier.fillMaxSize()) {
            val s = size.width / 900f
            val h = size.height
            if (moving) {
                val y = h - 8f * s
                var x = -((dist * 1.12f * s) % (74f * s))
                while (x < size.width) {
                    drawLine(p.roadDash, Offset(x, y), Offset(x + 30f * s, y), 3f * s)
                    x += 74f * s
                }
            }
            val carW = (if (compact) 360f else 590f) * s
            val carH = carW * car.height / car.width
            val right = (if (compact) -14f else -36f) * s
            val bottom = (if (compact) 3f else 6f) * s
            val bob = if (moving) sin(time * 2 * PI.toFloat() / 0.6f) * 1.2f * s else 0f
            val left = size.width - right - carW
            val top = h - bottom - carH + bob
            val k = carW / 590f
            // floor shadow
            drawOval(
                Brush.radialGradient(listOf(Color.Black.copy(alpha = if (night) 0.55f else 0.22f), Color.Transparent), Offset(left + carW * 0.5f, h - 6f * s), carW * 0.5f),
                Offset(left + 20f * k, h - 30f * k), Size(carW - 40f * k, 40f * k)
            )
            // headlight beam
            val beam = Path().apply {
                val bx = left - 300f * k; val by = top + 67.5f * k; val bw = 374f * k; val bh = 165.6f * k
                moveTo(bx + bw, by + bh * 0.15f); lineTo(bx + bw, by + bh * 0.25f); lineTo(bx, by + bh); lineTo(bx, by + bh * 0.04f); close()
            }
            drawPath(beam, Brush.horizontalGradient(listOf(Color.Transparent, p.beam.copy(alpha = p.beam.alpha * 0.45f), p.beam), left - 300f * k, left + 74f * k),
                blendMode = if (night) BlendMode.Screen else BlendMode.SrcOver)
            drawImage(car, IntOffset.Zero, IntSize(car.width, car.height), IntOffset(left.roundToInt(), top.roundToInt()), IntSize(carW.roundToInt(), carH.roundToInt()))
            // wheels
            val ang = dist * 3.4f / k
            rim(rimF, left + 168f * k, top + 146f * k, 78.5f * k, 0.844f, ang)
            rim(rimR, left + 461.2f * k, top + 142.9f * k, 72.4f * k, 0.797f, ang)
            // lamp glow
            val lamp = Color.White.copy(alpha = if (night) 0.95f else 0.75f)
            drawOval(Brush.radialGradient(listOf(lamp, Color.Transparent), Offset(left + 122.6f * k, top + 98.7f * k), 43f * k), Offset(left + 79.7f * k, top + 92f * k), Size(85.9f * k, 13.5f * k), blendMode = BlendMode.Screen)
        }
    }
}

private fun DrawScope.tile(img: ImageBitmap, offset: Float, y: Float, hgt: Float) {
    val w = img.width * hgt / img.height
    var x = -(offset % w)
    while (x < size.width) {
        drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset(x.roundToInt(), y.roundToInt()), IntSize(w.roundToInt() + 1, hgt.roundToInt()))
        x += w
    }
}

private fun DrawScope.rim(img: ImageBitmap, x: Float, y: Float, d: Float, sx: Float, deg: Float) {
    val cx = x + d / 2; val cy = y + d / 2
    // the rim is squashed horizontally (wheel seen at an angle) then spun
    scale(sx, 1f, Offset(cx, cy)) {
        rotate(deg % 360f, Offset(cx, cy)) {
            drawImage(img, IntOffset.Zero, IntSize(img.width, img.height), IntOffset((cx - d / 2 / sx * sx).roundToInt(), y.roundToInt()), IntSize(d.roundToInt(), d.roundToInt()))
        }
    }
}
