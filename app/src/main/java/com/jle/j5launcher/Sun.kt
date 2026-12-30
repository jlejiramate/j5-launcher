package com.jle.j5launcher

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

/** Sunrise and sunset (local hours, e.g. 18.03) from the NOAA formulas. Works offline. */
object Sun {
    fun times(lat: Double, lon: Double, cal: Calendar = Calendar.getInstance()): Pair<Double, Double> {
        val day = cal.get(Calendar.DAY_OF_YEAR)
        val tzHours = TimeZone.getDefault().getOffset(cal.timeInMillis) / 3_600_000.0
        val g = 2 * PI / 365 * (day - 1)
        val eqTime = 229.18 * (0.000075 + 0.001868 * cos(g) - 0.032077 * sin(g) - 0.014615 * cos(2 * g) - 0.040849 * sin(2 * g))
        val decl = 0.006918 - 0.399912 * cos(g) + 0.070257 * sin(g) - 0.006758 * cos(2 * g) +
            0.000907 * sin(2 * g) - 0.002697 * cos(3 * g) + 0.00148 * sin(3 * g)
        val latR = Math.toRadians(lat)
        val cosHa = (cos(Math.toRadians(90.833)) / (cos(latR) * cos(decl))) - tan(latR) * tan(decl)
        val ha = Math.toDegrees(acos(cosHa.coerceIn(-1.0, 1.0)))
        val rise = (720 - 4 * (lon + ha) - eqTime) / 60 + tzHours
        val set = (720 - 4 * (lon - ha) - eqTime) / 60 + tzHours
        return rise to set
    }

    fun hourNow(cal: Calendar = Calendar.getInstance()): Double =
        cal.get(Calendar.HOUR_OF_DAY) + cal.get(Calendar.MINUTE) / 60.0

    fun fmt(h: Double): String {
        val m = ((h - floor(h)) * 60).roundToInt()
        return "%02d:%02d".format(floor(h).toInt() + m / 60, m % 60)
    }

    private fun parse(s: String): Double = s.split(":").let { it[0].toDouble() + it.getOrElse(1) { "0" }.toDouble() / 60 }

    /** Whether the launcher should use the dark theme right now. */
    fun isNight(): Boolean {
        val now = hourNow()
        return when (Prefs.themeMode) {
            "light" -> false
            "dark" -> true
            else -> if (Prefs.autoBy == "time") {
                val from = parse(Prefs.darkFrom); val to = parse(Prefs.darkTo)
                if (from > to) now >= from || now < to else now in from..to
            } else {
                val (rise, set) = times(Prefs.lastLat, Prefs.lastLon)
                now < rise || now >= set
            }
        }
    }
}
