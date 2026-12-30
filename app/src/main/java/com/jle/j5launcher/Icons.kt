package com.jle.j5launcher

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.Drawable
import android.os.Build
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

/** Icon packs installed on the box (Nova / ADW format, the format almost every pack on Play Store uses). */
data class IconPack(val pkg: String, val label: String)

object Icons {
    private const val PX = 160
    private val packMaps = HashMap<String, Map<String, String>>()

    fun installedPacks(ctx: Context): List<IconPack> {
        val pm = ctx.packageManager
        val actions = listOf("org.adw.launcher.THEMES", "com.novalauncher.THEME", "com.gau.go.launcherex.theme", "com.teslacoilsw.launcher.THEME")
        return actions.flatMap { a -> runCatching { pm.queryIntentActivities(Intent(a), 0) }.getOrDefault(emptyList()) }
            .map { IconPack(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .distinctBy { it.pkg }.sortedBy { it.label.lowercase() }
    }

    /** Returns the icon for one app as a square bitmap, styled by the current setting. */
    fun render(ctx: Context, ri: ResolveInfo): Bitmap {
        val pm = ctx.packageManager
        val comp = ComponentName(ri.activityInfo.packageName, ri.activityInfo.name)
        if (Prefs.iconPack.isNotBlank()) packIcon(ctx, Prefs.iconPack, comp)?.let { return square(it, fill = true) }
        val d = ri.loadIcon(pm)
        return if (Prefs.iconStyle == "carplay") carplay(d) else square(d, fill = true)
    }

    /** CarPlay look: every icon becomes a full-bleed rounded square of the same size. */
    private fun carplay(d: Drawable): Bitmap {
        if (Build.VERSION.SDK_INT >= 26 && d is AdaptiveIconDrawable) {
            val bmp = Bitmap.createBitmap(PX, PX, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
            // Adaptive layers are 108 units with a 72-unit visible centre: scale 1.5x so the centre fills the tile.
            val pad = (PX * 0.25f).toInt()
            d.background?.apply { setBounds(-pad, -pad, PX + pad, PX + pad); draw(c) }
            d.foreground?.apply { setBounds(-pad, -pad, PX + pad, PX + pad); draw(c) }
            return bmp
        }
        // Old-style icon: put it on a soft white tile so all icons line up.
        val bmp = Bitmap.createBitmap(PX, PX, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
        c.drawRoundRect(RectF(0f, 0f, PX.toFloat(), PX.toFloat()), PX * 0.24f, PX * 0.24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF2F2F7.toInt() })
        val inset = (PX * 0.16f).toInt()
        d.setBounds(inset, inset, PX - inset, PX - inset); d.draw(c)
        return bmp
    }

    private fun square(d: Drawable, fill: Boolean): Bitmap {
        val bmp = Bitmap.createBitmap(PX, PX, Bitmap.Config.ARGB_8888); val c = Canvas(bmp)
        d.setBounds(0, 0, PX, PX); d.draw(c); return bmp
    }

    private fun packIcon(ctx: Context, pack: String, comp: ComponentName): Drawable? = runCatching {
        val res = ctx.packageManager.getResourcesForApplication(pack)
        val map = packMaps.getOrPut(pack) { readAppFilter(ctx, pack) }
        val name = map["ComponentInfo{${comp.packageName}/${comp.className}}"]
            ?: map.entries.firstOrNull { it.key.startsWith("ComponentInfo{${comp.packageName}/") }?.value
            ?: return null
        val id = res.getIdentifier(name, "drawable", pack)
        if (id == 0) null else res.getDrawable(id, null)
    }.getOrNull()

    private fun readAppFilter(ctx: Context, pack: String): Map<String, String> {
        val out = HashMap<String, String>()
        try {
            val res = ctx.packageManager.getResourcesForApplication(pack)
            val xmlId = res.getIdentifier("appfilter", "xml", pack)
            val parser: XmlPullParser = if (xmlId != 0) res.getXml(xmlId) else {
                XmlPullParserFactory.newInstance().newPullParser().apply { setInput(res.assets.open("appfilter.xml"), "utf-8") }
            }
            var ev = parser.eventType
            while (ev != XmlPullParser.END_DOCUMENT) {
                if (ev == XmlPullParser.START_TAG && parser.name == "item") {
                    val comp = parser.getAttributeValue(null, "component"); val dr = parser.getAttributeValue(null, "drawable")
                    if (comp != null && dr != null) out[comp] = dr
                }
                ev = parser.next()
            }
        } catch (_: Exception) {}
        return out
    }
}
