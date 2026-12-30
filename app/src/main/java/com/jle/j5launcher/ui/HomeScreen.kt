package com.jle.j5launcher.ui

import android.content.Intent
import android.os.SystemClock
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jle.j5launcher.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class Sheet { None, Split, AllApps, Settings, Search, Address }

@Composable
fun Launcher() {
    val ctx = LocalContext.current
    var sheet by remember { mutableStateOf(Sheet.None) }
    var addrFor by remember { mutableStateOf("home") }
    var pickPair by remember { mutableStateOf(false) }
    var night by remember { mutableStateOf(Sun.isNight()) }
    LaunchedEffect(Prefs.themeMode, Prefs.autoBy, Prefs.darkFrom, Prefs.darkTo) {
        while (true) { night = Sun.isNight(); delay(30_000) }
    }
    val voice = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        val text = r.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!text.isNullOrBlank()) Apps.search(ctx, text)
    }
    fun startVoice() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (Prefs.lang == "en") "en-US" else "th-TH")
            .putExtra(RecognizerIntent.EXTRA_PROMPT, tr("ไปไหนดี", "Where to?"))
        try { voice.launch(i) } catch (_: Exception) { sheet = Sheet.Search }
    }
    fun place(which: String) {
        val addr = when (which) { "home" -> Prefs.homeAddr; "work" -> Prefs.workAddr; else -> Prefs.recent }
        if (addr.isBlank()) { if (which != "recent") { addrFor = which; sheet = Sheet.Address } }
        else Apps.navigate(ctx, addr)
    }

    CompositionLocalProvider(LocalPal provides if (night) NightPal else DayPal) {
        val p = pal()
        BoxWithConstraints(Modifier.fillMaxSize().background(p.panel).safeDrawingPadding()) {
            val u = U(maxWidth / 900f)
            val compact = maxHeight < maxWidth * 0.95f
            if (compact) DrivePanel(u, onCar = { sheet = Sheet.Split }, onApps = { sheet = Sheet.AllApps })
            else HomeFull(
                u, onCar = { sheet = Sheet.Split }, onLongCar = { sheet = Sheet.Settings },
                onSearch = { sheet = Sheet.Search }, onVoice = ::startVoice, onSettings = { sheet = Sheet.Settings },
                onPlace = ::place, onLongPlace = { addrFor = it; sheet = Sheet.Address }, onApps = { sheet = Sheet.AllApps }
            )
            when (sheet) {
                Sheet.Split -> SplitSheet(u, onClose = { sheet = Sheet.None }, onAdd = { pickPair = true; sheet = Sheet.AllApps })
                Sheet.AllApps -> AllAppsSheet(u, pickPair, onClose = { pickPair = false; sheet = Sheet.None })
                Sheet.Settings -> SettingsSheet(u, onClose = { sheet = Sheet.None }, onAddr = { addrFor = it; sheet = Sheet.Address })
                Sheet.Search -> InputSheet(u, tr("ไปไหนดี", "Where to?"), tr("พิมพ์ชื่อสถานที่ แล้วกดค้นหา", "Type a place, then search"), "", { sheet = Sheet.None }) {
                    sheet = Sheet.None; Apps.search(ctx, it)
                }
                Sheet.Address -> InputSheet(
                    u, if (addrFor == "home") tr("ตั้งที่อยู่บ้าน", "Set home") else tr("ตั้งที่อยู่ที่ทำงาน", "Set work"),
                    tr("ชื่อสถานที่หรือที่อยู่ แบบที่พิมพ์ค้นใน Google Maps", "Place or address, as you'd search it in Maps"),
                    if (addrFor == "home") Prefs.homeAddr else Prefs.workAddr, { sheet = Sheet.None }
                ) { v -> Prefs.set { if (addrFor == "home") homeAddr = v else workAddr = v }; sheet = Sheet.None }
                Sheet.None -> {}
            }
            if (!Prefs.onboarded) Onboarding(u)
        }
    }
}

@Composable
private fun HomeFull(
    u: U, onCar: () -> Unit, onLongCar: () -> Unit, onSearch: () -> Unit, onVoice: () -> Unit, onSettings: () -> Unit,
    onPlace: (String) -> Unit, onLongPlace: (String) -> Unit, onApps: () -> Unit
) {
    val p = pal()
    Column(Modifier.fillMaxSize()) {
        // ---- hero
        Box(Modifier.fillMaxWidth().height(u(340)).background(p.hero)
            .pointerInput(Unit) { detectTapGestures(onTap = { onCar() }, onLongPress = { onLongCar() }) }) {
            CarScene(Modifier.fillMaxSize(), compact = false)
            SpeedBlock(u, Modifier.padding(start = u(40), top = u(70)), big = true)
            StatusText(u, Modifier.align(Alignment.TopCenter).padding(top = u(22)))
        }
        // ---- map with floating controls
        Box(Modifier.fillMaxWidth().weight(1f)) {
            val ctx = LocalContext.current
            MapCard(Modifier.fillMaxSize(), u)
            Box(Modifier.fillMaxSize().plainTap { Apps.launch(ctx, Apps.navPkg(), adjacent = Prefs.autoDrive) })
            Column(Modifier.padding(start = u(32), end = u(20), top = u(44))) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SearchBar(u, Modifier.weight(1f), onSearch, onVoice)
                    Spacer(Modifier.width(u(16)))
                    Box(
                        Modifier.size(u(84)).shadow(u(8), RoundedCornerShape(u(42))).clip(RoundedCornerShape(u(42))).background(p.float).tap(onSettings),
                        contentAlignment = Alignment.Center
                    ) { Ico(Ic.gear, u(34), p.text, 1.8f) }
                }
                Spacer(Modifier.height(u(14)))
                Row(horizontalArrangement = Arrangement.spacedBy(u(14))) {
                    PlaceChip(u, tr("กลับบ้าน", "Home"), Ic.home, { onPlace("home") }, { onLongPlace("home") })
                    PlaceChip(u, tr("ที่ทำงาน", "Work"), Ic.work, { onPlace("work") }, { onLongPlace("work") })
                    if (Prefs.recent.isNotBlank()) PlaceChip(u, Prefs.recent.take(14), Ic.clock, { onPlace("recent") }, {})
                }
            }
            T("© OpenStreetMap contributors", u.sp(13), p.sub.copy(alpha = 0.8f), family = Inter,
                modifier = Modifier.align(Alignment.BottomEnd).padding(end = u(16), bottom = u(146)))
            MediaCard(u, Modifier.align(Alignment.BottomCenter).padding(start = u(32), end = u(32), bottom = u(20)).fillMaxWidth())
        }
        Dock(u, onApps, Modifier.fillMaxWidth().height(u(140)).background(p.dock))
    }
}

/** Drive mode: the launcher sits under the navigation app in split screen. */
@Composable
private fun DrivePanel(u: U, onCar: () -> Unit, onApps: () -> Unit) {
    val p = pal()
    Column(Modifier.fillMaxSize().padding(horizontal = u(24), vertical = u(16)), verticalArrangement = Arrangement.spacedBy(u(14))) {
        Box(Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(u(26))).background(p.hero)
            .pointerInput(Unit) { detectTapGestures(onTap = { onCar() }) }) {
            CarScene(Modifier.fillMaxSize(), compact = true)
            SpeedBlock(u, Modifier.padding(start = u(26), top = u(16)), big = false)
            StatusText(u, Modifier.align(Alignment.TopCenter).padding(top = u(14)))
        }
        MediaCard(u, Modifier.fillMaxWidth(), compact = true)
        Dock(u, onApps, Modifier.fillMaxWidth().height(u(100)))
    }
}

@Composable
private fun SpeedBlock(u: U, modifier: Modifier, big: Boolean) {
    val p = pal()
    val kmh = LocationRepo.kmh.toInt()
    val over = kmh > Prefs.speedLimit
    var now by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    LaunchedEffect(Unit) { while (true) { now = SystemClock.elapsedRealtime(); delay(15_000) } }
    Column(modifier) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text("$kmh", color = p.text, fontSize = u.sp(if (big) 120 else 96), fontFamily = Inter, fontWeight = FontWeight.SemiBold, lineHeight = u.sp(if (big) 120 else 96))
            Spacer(Modifier.width(u(10)))
            T(tr("กม./ชม.", "km/h"), u.sp(if (big) 28 else 24), p.text, FontWeight.Medium, modifier = Modifier.padding(bottom = u(if (big) 18 else 14)))
        }
        Spacer(Modifier.height(u(10)))
        Canvas(Modifier.width(u(240)).height(u(8))) {
            drawRoundRect(p.track, cornerRadius = CornerRadius(size.height / 2))
            val f = (kmh / 160f).coerceIn(0f, 1f)
            if (f > 0f) drawRoundRect(if (over) p.warn else p.accent, size = Size(size.width * f, size.height), cornerRadius = CornerRadius(size.height / 2))
        }
        Spacer(Modifier.height(u(12)))
        val label = when {
            over -> tr("เกิน ${Prefs.speedLimit} กม./ชม. ที่ตั้งไว้", "Over your ${Prefs.speedLimit} km/h limit")
            LocationRepo.driveStart != 0L -> tr("ขับมาแล้ว ${((now - LocationRepo.driveStart) / 60000).coerceAtLeast(1)} นาที", "Driving ${((now - LocationRepo.driveStart) / 60000).coerceAtLeast(1)} min")
            !LocationRepo.hasFix -> tr("กำลังหาสัญญาณ GPS", "Finding GPS")
            else -> tr("จอดอยู่", "Parked")
        }
        T(label, u.sp(if (big) 26 else 22), if (over) p.warn else p.sub, if (over) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
private fun StatusText(u: U, modifier: Modifier) {
    val p = pal()
    var clock by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { while (true) { clock = SimpleDateFormat("HH:mm", Locale.US).format(Date()); delay(5_000) } }
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(u(10))) {
        T(clock, u.sp(30), p.text.copy(alpha = 0.5f), FontWeight.SemiBold, Inter)
        if (!NetRepo.online) T(tr("ไม่มีเน็ต", "Offline"), u.sp(24), Color(0xFFC25E00), FontWeight.SemiBold)
        else {
            if (NetRepo.cellular) Canvas(Modifier.size(u(22), u(18)).alpha(0.5f)) {
                val bw = size.width / 6f
                for (i in 0..3) {
                    val hh = size.height * (0.33f + i * 0.22f)
                    drawRoundRect(p.text, Offset(i * bw * 1.6f, size.height - hh), Size(bw, hh), CornerRadius(bw / 3))
                }
            }
            Ico(if (NetRepo.wifi) Ic.wifi else Ic.wifiOff, u(22), p.text.copy(alpha = 0.5f), 2.2f)
        }
    }
}

@Composable
private fun SearchBar(u: U, modifier: Modifier, onSearch: () -> Unit, onVoice: () -> Unit) {
    val p = pal()
    val online = NetRepo.online
    Row(
        modifier.height(u(84)).shadow(u(8), RoundedCornerShape(u(26))).clip(RoundedCornerShape(u(26))).background(p.float).tap(onSearch).padding(start = u(28), end = u(10)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Ico(Ic.search, u(30), p.text.copy(alpha = if (online) 0.8f else 0.35f))
        Spacer(Modifier.width(u(18)))
        T(if (online) tr("ไปไหนดี", "Where to?") else tr("ค้นหาต้องใช้อินเทอร์เน็ต", "Search needs internet"), u.sp(28), if (online) p.text else p.sub.copy(alpha = 0.6f), modifier = Modifier.weight(1f))
        Box(Modifier.size(u(64)).clip(RoundedCornerShape(u(32))).background(p.accent.copy(alpha = if (online) 1f else 0.45f)).tap(onVoice), contentAlignment = Alignment.Center) {
            Ico(Ic.mic, u(30), Color.White)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PlaceChip(u: U, label: String, icon: String, onClick: () -> Unit, onLong: () -> Unit) {
    val p = pal()
    Row(
        Modifier.height(u(68)).shadow(u(6), RoundedCornerShape(u(34))).clip(RoundedCornerShape(u(34))).background(p.float)
            .combinedClickable(onClick = onClick, onLongClick = onLong).padding(horizontal = u(24)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(u(12))
    ) {
        Ico(icon, u(28), p.accent)
        T(label, u.sp(26), p.text, FontWeight.Medium)
    }
}
