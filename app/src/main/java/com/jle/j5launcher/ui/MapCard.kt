package com.jle.j5launcher.ui

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.jle.j5launcher.LocationRepo
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.TilesOverlay

/** OpenStreetMap around the car. View only: taps go to the overlay above it, not the map. */
@Composable
fun MapCard(modifier: Modifier, u: U) {
    val p = pal()
    val ctx = LocalContext.current
    val map = remember { makeMap(ctx) }
    val driving = LocationRepo.kmh > 3f
    Box(modifier) {
        AndroidView({ map }, Modifier.fillMaxSize()) { m ->
            m.overlayManager.tilesOverlay.setColorFilter(if (p.night) TilesOverlay.INVERT_COLORS else null)
            val z = when { LocationRepo.kmh > 90 -> 14.0; LocationRepo.kmh > 40 -> 15.5; else -> 16.5 }
            if (m.zoomLevelDouble != z) m.controller.setZoom(z)
            m.controller.setCenter(GeoPoint(LocationRepo.lat, LocationRepo.lon))
            m.mapOrientation = if (driving) -LocationRepo.bearing else 0f
        }
        // car arrow
        Canvas(Modifier.align(Alignment.Center).size(u(56))) {
            drawCircle(p.accent.copy(alpha = 0.25f), size.minDimension / 2)
            val ang = if (driving) 0f else LocationRepo.bearing
            rotate(ang) {
                val w = size.width
                val path = Path().apply { moveTo(w * 0.5f, w * 0.16f); lineTo(w * 0.78f, w * 0.82f); lineTo(w * 0.5f, w * 0.66f); lineTo(w * 0.22f, w * 0.82f); close() }
                drawPath(path, Color.White)
                drawPath(path, p.accent, style = androidx.compose.ui.graphics.drawscope.Stroke(width = w * 0.06f))
            }
            drawCircle(p.accent, size.minDimension * 0.06f, Offset(size.width / 2, size.height * 0.56f))
        }
    }
}

private fun makeMap(ctx: Context): MapView {
    Configuration.getInstance().load(ctx, ctx.getSharedPreferences("osmdroid", Context.MODE_PRIVATE))
    Configuration.getInstance().userAgentValue = ctx.packageName
    return MapView(ctx).apply {
        setTileSource(TileSourceFactory.MAPNIK)
        setMultiTouchControls(false)
        zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
        isClickable = false
        setOnTouchListener { _, _ -> true }
        controller.setZoom(16.5)
        controller.setCenter(GeoPoint(LocationRepo.lat, LocationRepo.lon))
        isTilesScaledToDpi = true
    }
}
