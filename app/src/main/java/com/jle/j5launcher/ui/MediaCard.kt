package com.jle.j5launcher.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import com.jle.j5launcher.Apps
import com.jle.j5launcher.MediaRepo
import com.jle.j5launcher.tr
import kotlinx.coroutines.delay

@Composable
fun MediaCard(u: U, modifier: Modifier = Modifier, compact: Boolean = false) {
    val p = pal()
    val ctx = LocalContext.current
    LaunchedEffect(Unit) { while (true) { MediaRepo.tick(); delay(1000) } }
    val shape = RoundedCornerShape(u(26))
    Row(
        modifier.shadow(u(10), shape, ambientColor = Color.Black.copy(alpha = 0.2f)).clip(shape).background(p.float)
            .padding(horizontal = u(16), vertical = u(14)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!MediaRepo.hasAccess(ctx)) {
            Column(Modifier.weight(1f).padding(start = u(8))) {
                T(tr("ยังอ่านเพลงที่กำลังเล่นไม่ได้", "Can't read what's playing yet"), u.sp(26), p.text, FontWeight.SemiBold)
                T(tr("แตะเพื่ออนุญาต \"อ่านการแจ้งเตือน\"", "Tap to allow notification access"), u.sp(22), p.sub)
            }
            Pill(u, tr("อนุญาต", "Allow"), null) {
                ctx.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            }
            return@Row
        }
        if (MediaRepo.title.isEmpty()) {
            Column(Modifier.weight(1f).padding(start = u(8))) {
                T(tr("ไม่มีอะไรเล่นอยู่", "Nothing playing") + if (MediaRepo.lastTitle.isNotEmpty()) tr(" · ล่าสุด", " · last") else "", u.sp(24), p.sub)
                if (MediaRepo.lastTitle.isNotEmpty())
                    T(MediaRepo.lastTitle + if (MediaRepo.lastArtist.isNotEmpty()) " · " + MediaRepo.lastArtist else "", u.sp(28), p.text, FontWeight.SemiBold)
            }
            Row(
                Modifier.height(u(72)).clip(RoundedCornerShape(u(36))).background(if (p.night) Color.White else Color(0xFF171A20))
                    .tap {
                        if (MediaRepo.hasSession) MediaRepo.resume()
                        else Prefs_firstMusic()?.let { Apps.launch(ctx, it) }
                    }.padding(horizontal = u(30)),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(u(12))
            ) {
                Ico(Ic.play, u(24), if (p.night) Color(0xFF171A20) else Color.White, filled = true)
                T(tr("เล่นต่อ", "Resume"), u.sp(26), if (p.night) Color(0xFF171A20) else Color.White, FontWeight.SemiBold)
            }
            return@Row
        }
        val artSize = if (compact) u(76) else u(84)
        Box(Modifier.size(artSize)) {
            val art = MediaRepo.art
            if (art != null) Image(art.asImageBitmap(), null, Modifier.fillMaxSize().clip(RoundedCornerShape(u(14))), contentScale = ContentScale.Crop)
            else Box(Modifier.fillMaxSize().clip(RoundedCornerShape(u(14))).background(Brush.linearGradient(listOf(Color(0xFFFF6B9A), Color(0xFF7A3FE0), Color(0xFF2C1A5A)))))
            Apps.find(MediaRepo.pkg)?.let { Box(Modifier.align(Alignment.BottomEnd)) { AppIcon(u, it, u(30)) } }
        }
        Column(Modifier.weight(1f).padding(horizontal = u(20))) {
            T(MediaRepo.title, u.sp(28), p.text, FontWeight.SemiBold)
            T(MediaRepo.artist, u.sp(23), p.sub)
            Spacer(Modifier.height(u(10)))
            val frac = if (MediaRepo.duration > 0) (MediaRepo.position.toFloat() / MediaRepo.duration).coerceIn(0f, 1f) else 0f
            Box(Modifier.fillMaxWidth(0.85f).height(u(5)).clip(RoundedCornerShape(u(3))).background(p.track)) {
                Box(Modifier.fillMaxWidth(frac).fillMaxHeight().background(p.text))
            }
        }
        Box(Modifier.size(u(64)).clip(RoundedCornerShape(u(32))).tap { MediaRepo.prev() }, contentAlignment = Alignment.Center) { Ico(Ic.prev, u(28), p.text, filled = true) }
        Box(
            Modifier.padding(horizontal = u(6)).size(u(84)).clip(RoundedCornerShape(u(42))).background(if (p.night) Color.White else Color(0xFF171A20)).tap { MediaRepo.playPause() },
            contentAlignment = Alignment.Center
        ) { Ico(if (MediaRepo.playing) Ic.pause else Ic.play, u(32), if (p.night) Color(0xFF171A20) else Color.White, filled = true) }
        Box(Modifier.size(u(64)).clip(RoundedCornerShape(u(32))).tap { MediaRepo.next() }, contentAlignment = Alignment.Center) { Ico(Ic.next, u(28), p.text, filled = true) }
    }
}

private val MUSIC = listOf("com.spotify.music", "com.google.android.apps.youtube.music", "com.apple.android.music", "com.joox")
private fun Prefs_firstMusic(): String? = MUSIC.firstOrNull { Apps.find(it) != null }
