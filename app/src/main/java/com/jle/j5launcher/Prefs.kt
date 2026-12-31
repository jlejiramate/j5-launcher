package com.jle.j5launcher

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Settings saved on the box. Each value is Compose state, so the UI updates when it changes. */
object Prefs {
    private lateinit var sp: SharedPreferences

    var themeMode by mutableStateOf("auto")      // auto | light | dark
    var autoBy by mutableStateOf("sun")          // sun | time
    var darkFrom by mutableStateOf("18:30")
    var darkTo by mutableStateOf("06:15")
    var sceneAnim by mutableStateOf(true)
    var speedLimit by mutableStateOf(120)
    var navApp by mutableStateOf("gmaps")        // gmaps | waze | papago
    var lang by mutableStateOf("th")             // th | en
    var autoDrive by mutableStateOf(true)
    var dock by mutableStateOf(listOf<String>())
    var pairs by mutableStateOf(listOf<String>())
    var homeAddr by mutableStateOf("")
    var workAddr by mutableStateOf("")
    var recent by mutableStateOf("")
    var startSplit by mutableStateOf(true)       // open nav app in split screen when the box starts
    var iconStyle by mutableStateOf("carplay")   // carplay | original
    var iconPack by mutableStateOf("")          // package of an installed icon pack, or ""
    var onboarded by mutableStateOf(false)
    var lastLat by mutableStateOf(13.7563)
    var lastLon by mutableStateOf(100.5018)

    fun init(ctx: Context) {
        sp = ctx.getSharedPreferences("j5", Context.MODE_PRIVATE)
        themeMode = sp.getString("themeMode", themeMode)!!
        autoBy = sp.getString("autoBy", autoBy)!!
        darkFrom = sp.getString("darkFrom", darkFrom)!!
        darkTo = sp.getString("darkTo", darkTo)!!
        sceneAnim = sp.getBoolean("sceneAnim", sceneAnim)
        speedLimit = sp.getInt("speedLimit", speedLimit)
        navApp = sp.getString("navApp", navApp)!!
        lang = sp.getString("lang", lang)!!
        autoDrive = sp.getBoolean("autoDrive", autoDrive)
        dock = sp.getString("dock", "")!!.split(",").filter { it.isNotBlank() }
        pairs = sp.getString("pairs", "")!!.split(",").filter { it.isNotBlank() }
        homeAddr = sp.getString("homeAddr", "")!!
        workAddr = sp.getString("workAddr", "")!!
        recent = sp.getString("recent", "")!!
        startSplit = sp.getBoolean("startSplit", startSplit)
        iconStyle = sp.getString("iconStyle", iconStyle)!!
        iconPack = sp.getString("iconPack", "")!!
        onboarded = sp.getBoolean("onboarded", false)
        lastLat = sp.getFloat("lastLat", lastLat.toFloat()).toDouble()
        lastLon = sp.getFloat("lastLon", lastLon.toFloat()).toDouble()
    }

    fun save() {
        sp.edit()
            .putString("themeMode", themeMode).putString("autoBy", autoBy)
            .putString("darkFrom", darkFrom).putString("darkTo", darkTo)
            .putBoolean("sceneAnim", sceneAnim).putInt("speedLimit", speedLimit)
            .putString("navApp", navApp).putString("lang", lang).putBoolean("autoDrive", autoDrive)
            .putString("dock", dock.joinToString(",")).putString("pairs", pairs.joinToString(","))
            .putString("homeAddr", homeAddr).putString("workAddr", workAddr).putString("recent", recent)
            .putBoolean("startSplit", startSplit).putString("iconStyle", iconStyle).putString("iconPack", iconPack)
            .putBoolean("onboarded", onboarded)
            .putFloat("lastLat", lastLat.toFloat()).putFloat("lastLon", lastLon.toFloat())
            .apply()
    }

    fun set(block: Prefs.() -> Unit) { this.block(); save() }
}

/** Tiny two-language helper: Thai by default, English when chosen in settings. */
fun tr(th: String, en: String): String = if (Prefs.lang == "en") en else th
