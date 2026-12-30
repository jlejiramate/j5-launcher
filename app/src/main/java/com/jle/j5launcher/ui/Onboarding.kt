package com.jle.j5launcher.ui

import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.jle.j5launcher.*
import kotlinx.coroutines.delay

/** First run: ask for the three things the launcher needs, one at a time, saying what each is for. */
@Composable
fun Onboarding(u: U) {
    val p = pal(); val ctx = LocalContext.current
    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) { while (true) { delay(1500); tick++ } }   // re-check after the user comes back from Settings
    val isHome = remember(tick) {
        val i = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        ctx.packageManager.resolveActivity(i, 0)?.activityInfo?.packageName == ctx.packageName
    }
    val loc = remember(tick) { LocationRepo.hasPermission(ctx) }
    val media = remember(tick) { MediaRepo.hasAccess(ctx) }
    val perm = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { tick++; LocationRepo.start(ctx) }
    fun open(a: String) = try { ctx.startActivity(Intent(a).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}

    Box(Modifier.fillMaxSize().background(p.panel).plainTap {}) {
        Column(Modifier.fillMaxSize().padding(u(40)), verticalArrangement = Arrangement.spacedBy(u(16))) {
            T(tr("ยินดีต้อนรับ", "Welcome"), u.sp(26), p.accent, FontWeight.SemiBold)
            T(tr("ตั้งค่าหน้าจอครั้งแรก", "First-time setup"), u.sp(52), p.text, FontWeight.Bold)
            T(tr("3 ขั้นตอนที่จำเป็น · ไม่ถึง 1 นาที", "3 steps · under a minute"), u.sp(26), p.sub)
            Spacer(Modifier.height(u(10)))
            Step(u, 1, isHome, tr("ตั้งเป็นหน้า Home หลัก", "Set as Home app"), tr("กดปุ่ม Home เมื่อไหร่ก็กลับมาหน้านี้", "The Home button always comes back here")) { open(Settings.ACTION_HOME_SETTINGS) }
            Step(u, 2, loc, tr("ตำแหน่ง (GPS)", "Location (GPS)"), tr("ใช้แสดงความเร็วและตำแหน่งรถบนแผนที่", "For speed and the car on the map")) {
                perm.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }
            Step(u, 3, media, tr("อ่านการแจ้งเตือน", "Notification access"), tr("ดึงเพลงที่กำลังเล่นจากแอปต่างๆ", "Shows what's playing in any app")) { open(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS) }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(u(22))).background(p.float).padding(u(22)), verticalAlignment = Alignment.CenterVertically) {
                T(tr("แอปนำทาง", "Navigation app"), u.sp(28), p.text, FontWeight.Medium, modifier = Modifier.weight(1f))
                Seg(u, listOf("gmaps" to "Google Maps", "waze" to "Waze", "papago" to "papago"), Prefs.navApp) { v -> Prefs.set { navApp = v } }
            }
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(u(22))).background(p.float).padding(u(22)), verticalAlignment = Alignment.CenterVertically) {
                T(tr("ภาษา", "Language"), u.sp(28), p.text, FontWeight.Medium, modifier = Modifier.weight(1f))
                Seg(u, listOf("th" to "ไทย", "en" to "English"), Prefs.lang) { v -> Prefs.set { lang = v } }
            }
            Spacer(Modifier.weight(1f))
            val left = listOf(isHome, loc, media).count { !it }
            Box(
                Modifier.fillMaxWidth().height(u(92)).clip(RoundedCornerShape(u(46))).background(if (left == 0) p.accent else p.btn)
                    .tap { Prefs.set { onboarded = true }; LocationRepo.start(ctx); MediaRepo.start(ctx) },
                contentAlignment = Alignment.Center
            ) {
                T(if (left == 0) tr("เริ่มใช้งาน", "Start") else tr("ข้ามไปก่อน · เหลืออีก $left ขั้น", "Skip for now · $left left"), u.sp(30), if (left == 0) Color.White else p.sub, FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun Step(u: U, n: Int, done: Boolean, title: String, sub: String, onClick: () -> Unit) {
    val p = pal()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(u(22))).background(p.float).padding(u(22)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(u(56)).clip(RoundedCornerShape(u(28))).background(if (done) Color(0x221F9D55) else p.btn), contentAlignment = Alignment.Center) {
            if (done) Ico(Ic.check, u(28), Color(0xFF1F9D55), 2.6f) else T("$n", u.sp(26), p.text, FontWeight.SemiBold, Inter)
        }
        Spacer(Modifier.width(u(20)))
        Column(Modifier.weight(1f)) { T(title, u.sp(28), p.text, FontWeight.SemiBold); T(sub, u.sp(22), p.sub, maxLines = 2) }
        if (done) T(tr("เรียบร้อย", "Done"), u.sp(24), Color(0xFF1F9D55), FontWeight.SemiBold)
        else Box(Modifier.height(u(64)).clip(RoundedCornerShape(u(32))).background(p.accent).tap(onClick).padding(horizontal = u(28)), contentAlignment = Alignment.Center) {
            T(tr("อนุญาต", "Allow"), u.sp(26), Color.White, FontWeight.SemiBold)
        }
    }
}
