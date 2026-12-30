package com.jle.j5launcher

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

data class AppInfo(val label: String, val pkg: String, val icon: ImageBitmap)

object Apps {
    var all by mutableStateOf(listOf<AppInfo>())

    const val GMAPS = "com.google.android.apps.maps"
    const val WAZE = "com.waze"
    private val DEFAULT_DOCK = listOf(
        "com.google.android.youtube", "com.netflix.mediaclient", "com.android.chrome",
        "com.spotify.music", "com.google.android.apps.youtube.music", WAZE, GMAPS, "com.disney.disneyplus"
    )
    private val DEFAULT_PAIRS = listOf("com.netflix.mediaclient", "com.spotify.music", "com.disney.disneyplus", "com.monomax.android", "com.google.android.youtube")

    fun load(ctx: Context) {
        val pm = ctx.packageManager
        val list = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .filter { it.activityInfo.packageName != ctx.packageName }
            .map {
                AppInfo(
                    it.loadLabel(pm).toString(), it.activityInfo.packageName,
                    it.loadIcon(pm).toBitmap(144, 144).asImageBitmap()
                )
            }
            .distinctBy { it.pkg }
            .sortedBy { it.label.lowercase() }
        all = list
        val installed = list.map { it.pkg }.toSet()
        if (Prefs.dock.isEmpty()) {
            val d = DEFAULT_DOCK.filter { it in installed }.toMutableList()
            for (a in list) { if (d.size >= 7) break; if (a.pkg !in d) d += a.pkg }
            Prefs.set { dock = d.take(7) }
        }
        if (Prefs.pairs.isEmpty()) {
            Prefs.set { pairs = DEFAULT_PAIRS.filter { it in installed }.take(4) }
        }
    }

    fun find(pkg: String) = all.firstOrNull { it.pkg == pkg }

    fun launch(ctx: Context, pkg: String, adjacent: Boolean = false) {
        val i = ctx.packageManager.getLaunchIntentForPackage(pkg) ?: return toast(ctx, tr("ไม่พบแอปนี้", "App not found"))
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (adjacent) i.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        try { ctx.startActivity(i) } catch (_: Exception) { toast(ctx, tr("เปิดแอปไม่ได้", "Could not open app")) }
    }

    fun navPkg() = when (Prefs.navApp) { "waze" -> WAZE; "papago" -> find("papago")?.pkg ?: all.firstOrNull { it.label.contains("papago", true) }?.pkg ?: GMAPS; else -> GMAPS }

    /** Start navigation in the chosen nav app, side by side with the launcher (drive mode). */
    fun navigate(ctx: Context, dest: String) {
        if (dest.isBlank()) return
        Prefs.set { recent = dest }
        val uri = when (Prefs.navApp) {
            "waze" -> Uri.parse("https://waze.com/ul?q=${Uri.encode(dest)}&navigate=yes")
            "gmaps" -> Uri.parse("google.navigation:q=${Uri.encode(dest)}")
            else -> Uri.parse("geo:0,0?q=${Uri.encode(dest)}")
        }
        openUri(ctx, uri, if (Prefs.navApp == "papago") navPkg() else navPkg())
    }

    /** Search a place: the nav app's own search finds Thai shops and addresses best. */
    fun search(ctx: Context, query: String) {
        if (query.isBlank()) { launch(ctx, navPkg(), adjacent = Prefs.autoDrive); return }
        openUri(ctx, Uri.parse("geo:0,0?q=${Uri.encode(query)}"), navPkg())
    }

    private fun openUri(ctx: Context, uri: Uri, pkg: String) {
        val i = Intent(Intent.ACTION_VIEW, uri).setPackage(pkg).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        if (Prefs.autoDrive) i.addFlags(Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT)
        try { ctx.startActivity(i) } catch (_: ActivityNotFoundException) {
            try { ctx.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            catch (_: Exception) { toast(ctx, tr("ไม่พบแอปนำทาง", "No navigation app found")) }
        }
    }

    /** Favourite pair: nav app on one side, the chosen app on the other. */
    fun openPair(ctx: Context, pkg: String) {
        launch(ctx, navPkg(), adjacent = true)
        Handler(Looper.getMainLooper()).postDelayed({ launch(ctx, pkg) }, 900)
    }

    fun toast(ctx: Context, msg: String) { Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show() }
}
