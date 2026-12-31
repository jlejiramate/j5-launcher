package com.jle.j5launcher.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.jle.j5launcher.*

@Composable
fun SettingsSheet(u: U, onClose: () -> Unit, onAddr: (String) -> Unit) {
    val p = pal(); val ctx = LocalContext.current
    fun open(action: String) = try { ctx.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
    Box(Modifier.fillMaxSize().background(p.panel).plainTap {}) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(u(40))) {
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    T(tr("ตั้งค่า", "Settings"), u.sp(44), p.text, FontWeight.SemiBold)
                    T("J5 Launcher · ${tr("เวอร์ชัน", "version")} 1.0", u.sp(24), p.sub)
                }
                Box(Modifier.size(u(68)).clip(RoundedCornerShape(u(34))).background(p.btn).tap(onClose), contentAlignment = Alignment.Center) { Ico(Ic.close, u(30), p.text, 2.2f) }
            }
            Group(u, tr("การแสดงผล", "Display")) {
                Item(u, Color(0xFFFF9F0A), Ic.gear, tr("ธีม", "Theme")) {
                    Seg(u, listOf("auto" to tr("อัตโนมัติ", "Auto"), "light" to tr("สว่าง", "Light"), "dark" to tr("มืด", "Dark")), Prefs.themeMode) { v -> Prefs.set { themeMode = v } }
                }
                if (Prefs.themeMode == "auto") {
                    val (rise, set) = Sun.times(Prefs.lastLat, Prefs.lastLon)
                    Item(u, null, null, tr("สลับตาม", "Switch by"),
                        if (Prefs.autoBy == "sun") tr("สว่าง ${Sun.fmt(rise)} · มืด ${Sun.fmt(set)}", "Light ${Sun.fmt(rise)} · dark ${Sun.fmt(set)}")
                        else tr("มืด ${Prefs.darkFrom}–${Prefs.darkTo}", "Dark ${Prefs.darkFrom}–${Prefs.darkTo}")) {
                        Seg(u, listOf("sun" to tr("พระอาทิตย์ขึ้น–ตก", "Sunrise–sunset"), "time" to tr("ตั้งเวลาเอง", "Set times")), Prefs.autoBy) { v -> Prefs.set { autoBy = v } }
                    }
                    if (Prefs.autoBy == "time") Item(u, null, null, tr("มืดตั้งแต่", "Dark from"), "${Prefs.darkFrom} – ${Prefs.darkTo}") {
                        Stepper(u, Prefs.darkFrom.substringBefore(":").toInt()) { h -> Prefs.set { darkFrom = "%02d:00".format((h + 24) % 24) } }
                    }
                }
                Item(u, Color(0xFF5856D6), null, tr("ฉากเคลื่อนไหว", "Moving scene"), tr("ล้อหมุน ถนนและเมืองวิ่งตามความเร็ว", "Wheels, road and city move with speed")) {
                    Toggle(u, Prefs.sceneAnim) { v -> Prefs.set { sceneAnim = v } }
                }
            }
            Group(u, tr("การขับ", "Driving")) {
                Item(u, Color(0xFF34C759), null, tr("แอปนำทาง", "Navigation app")) {
                    Seg(u, listOf("gmaps" to "Google Maps", "waze" to "Waze", "papago" to "papago"), Prefs.navApp) { v -> Prefs.set { navApp = v } }
                }
                Item(u, Color(0xFFFF3B30), null, tr("เตือนเมื่อเกิน (กม./ชม.)", "Warn above (km/h)"), tr("แถบความเร็วเปลี่ยนเป็นสีส้ม", "Speed bar turns orange")) {
                    Stepper(u, Prefs.speedLimit, step = 10) { v -> Prefs.set { speedLimit = v.coerceIn(60, 160) } }
                }
                Item(u, Color(0xFF0A84FF), null, tr("เปิดเครื่องแล้วแบ่งจอแผนที่ทันที", "Start in split screen with map"), tr("แอปนำทางอยู่บน · launcher อยู่ล่าง", "Nav app on top · launcher below")) {
                    Toggle(u, Prefs.startSplit) { v -> Prefs.set { startSplit = v } }
                }
                Item(u, Color(0xFF3E6AE1), null, tr("เข้าโหมดขับเมื่อเริ่มนำทาง", "Split screen when navigating")) {
                    Toggle(u, Prefs.autoDrive) { v -> Prefs.set { autoDrive = v } }
                }
                Item(u, null, Ic.home, tr("ที่อยู่บ้าน", "Home address"), Prefs.homeAddr.ifBlank { tr("ยังไม่ได้ตั้ง", "Not set") }) { Pill(u, tr("แก้ไข", "Edit"), null) { onAddr("home") } }
                Item(u, null, Ic.work, tr("ที่อยู่ที่ทำงาน", "Work address"), Prefs.workAddr.ifBlank { tr("ยังไม่ได้ตั้ง", "Not set") }) { Pill(u, tr("แก้ไข", "Edit"), null) { onAddr("work") } }
            }
            Group(u, tr("ไอคอนแอป", "App icons")) {
                Item(u, Color(0xFFFF9F0A), null, tr("รูปแบบไอคอน", "Icon style"), tr("ไอคอนทุกแอปเป็นสี่เหลี่ยมมนขนาดเท่ากัน", "Every icon as an equal rounded square")) {
                    Seg(u, listOf("carplay" to "CarPlay", "original" to tr("ต้นฉบับ", "Original")), Prefs.iconStyle) { v -> Prefs.set { iconStyle = v }; Apps.load(ctx) }
                }
                val packs = remember { Icons.installedPacks(ctx) }
                Item(u, Color(0xFFBF5AF2), null, tr("Icon pack", "Icon pack"),
                    if (packs.isEmpty()) tr("ยังไม่มี icon pack ในกล่อง · ติดตั้งจาก Play Store ได้", "No icon pack installed · get one from Play Store") else null) {
                    if (packs.isNotEmpty())
                        Seg(u, listOf("" to tr("ไม่ใช้", "None")) + packs.take(3).map { it.pkg to it.label.take(14) }, Prefs.iconPack) { v -> Prefs.set { iconPack = v }; Apps.load(ctx) }
                }
            }
            Group(u, tr("ทั่วไป", "General")) {
                Item(u, Color(0xFF0A84FF), null, tr("ภาษา", "Language")) {
                    Seg(u, listOf("th" to "ไทย", "en" to "English"), Prefs.lang) { v -> Prefs.set { lang = v } }
                }
                Item(u, Color(0xFF30B0C7), null, tr("ตั้งเป็นหน้า Home หลัก", "Set as Home app")) { Pill(u, tr("เปิด", "Open"), null) { open(Settings.ACTION_HOME_SETTINGS) } }
                Item(u, Color(0xFF1F9D55), null, tr("สิทธิ์อ่านเพลงที่เล่นอยู่", "Now-playing access"), if (MediaRepo.hasAccess(ctx)) tr("อนุญาตแล้ว", "Allowed") else tr("ยังไม่อนุญาต", "Not allowed")) {
                    Pill(u, tr("เปิด", "Open"), null) { open(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }
                }
                Item(u, Color(0xFF8E8E93), null, tr("ตั้งค่ากล่อง", "Box settings")) { Pill(u, tr("เปิด", "Open"), null) { open(Settings.ACTION_SETTINGS) } }
            }
            Spacer(Modifier.height(u(20)))
            T(tr("แผนที่หน้า Home: © OpenStreetMap contributors", "Home map: © OpenStreetMap contributors"), u.sp(20), p.sub)
        }
    }
}

@Composable
private fun Group(u: U, title: String, content: @Composable ColumnScope.() -> Unit) {
    val p = pal()
    Spacer(Modifier.height(u(24)))
    T(title, u.sp(23), p.sub, FontWeight.SemiBold, modifier = Modifier.padding(start = u(16), bottom = u(8)))
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(u(22))).background(p.float), content = content)
}

@Composable
private fun Item(u: U, color: Color?, icon: String?, title: String, sub: String? = null, trailing: @Composable () -> Unit) {
    val p = pal()
    Row(Modifier.fillMaxWidth().heightIn(min = u(84)).padding(horizontal = u(24), vertical = u(8)), verticalAlignment = Alignment.CenterVertically) {
        if (color != null) Box(Modifier.size(u(52)).clip(RoundedCornerShape(u(14))).background(color), contentAlignment = Alignment.Center) { if (icon != null) Ico(icon, u(28), Color.White) }
        else if (icon != null) Box(Modifier.size(u(52)), contentAlignment = Alignment.Center) { Ico(icon, u(30), p.accent) }
        else Spacer(Modifier.width(u(52)))
        Spacer(Modifier.width(u(18)))
        Column(Modifier.weight(1f)) {
            T(title, u.sp(27), p.text, FontWeight.Medium)
            if (sub != null) T(sub, u.sp(22), p.sub)
        }
        trailing()
    }
}

@Composable
private fun Stepper(u: U, value: Int, step: Int = 1, onChange: (Int) -> Unit) {
    val p = pal()
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(u(64)).clip(RoundedCornerShape(u(32))).background(p.btn).tap { onChange(value - step) }, contentAlignment = Alignment.Center) { Ico(Ic.minus, u(26), p.text, 2.4f) }
        T("$value", u.sp(30), p.text, FontWeight.SemiBold, Inter, Modifier.padding(horizontal = u(24)))
        Box(Modifier.size(u(64)).clip(RoundedCornerShape(u(32))).background(p.btn).tap { onChange(value + step) }, contentAlignment = Alignment.Center) { Ico(Ic.plus, u(26), p.text, 2.4f) }
    }
}
