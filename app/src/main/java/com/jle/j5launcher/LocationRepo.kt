package com.jle.j5launcher

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Looper
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** GPS speed and position. Speed comes straight from the box's GPS fix. */
object LocationRepo : LocationListener {
    var kmh by mutableStateOf(0f)
    var lat by mutableStateOf(Prefs.lastLat)
    var lon by mutableStateOf(Prefs.lastLon)
    var bearing by mutableStateOf(0f)
    var hasFix by mutableStateOf(false)
    /** When the current drive started (elapsedRealtime ms), 0 when parked. */
    var driveStart by mutableStateOf(0L)
    private var stoppedSince = 0L
    private var started = false
    private var lastSave = 0L

    fun hasPermission(ctx: Context) =
        ctx.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun start(ctx: Context) {
        if (started || !hasPermission(ctx)) return
        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        try {
            if (lm.isProviderEnabled(LocationManager.GPS_PROVIDER))
                lm.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000L, 0f, this, Looper.getMainLooper())
            if (lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER))
                lm.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 5000L, 0f, this, Looper.getMainLooper())
            lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)?.let { onLocationChanged(it) }
            started = true
        } catch (_: Exception) { }
    }

    override fun onLocationChanged(loc: Location) {
        lat = loc.latitude; lon = loc.longitude; hasFix = true
        if (loc.provider == LocationManager.GPS_PROVIDER) {
            val s = if (loc.hasSpeed()) loc.speed * 3.6f else 0f
            kmh = if (s < 2f) 0f else s
            if (loc.hasBearing() && kmh > 3f) bearing = loc.bearing
        }
        val now = SystemClock.elapsedRealtime()
        if (kmh > 5f) {
            if (driveStart == 0L) driveStart = now
            stoppedSince = 0L
        } else if (driveStart != 0L) {
            if (stoppedSince == 0L) stoppedSince = now
            if (now - stoppedSince > 5 * 60_000L) driveStart = 0L   // parked for 5 minutes ends the drive
        }
        if (now - lastSave > 60_000L) {
            lastSave = now
            Prefs.set { lastLat = loc.latitude; lastLon = loc.longitude }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) {}
    override fun onProviderEnabled(provider: String) {}
    override fun onProviderDisabled(provider: String) {}
}
