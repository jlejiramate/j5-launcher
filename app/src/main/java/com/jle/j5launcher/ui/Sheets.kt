package com.jle.j5launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import com.jle.j5launcher.AppInfo
import com.jle.j5launcher.Apps
import com.jle.j5launcher.Prefs
import com.jle.j5launcher.tr

@Composable
fun Scrim(onClose: () -> Unit, content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)).plainTap(onClose)) { content() }
}

@Composable
private fun SheetHeader(u: U, title: String, sub: String?, onClose: () -> Unit, extra: @Composable () -> Unit = {}) {
    val p = pal()
    Row(verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f)) {
            T(title, u.sp(44), p.text, FontWeight.SemiBold)
            if (sub != null) T(sub, u.sp(24), p.sub)
        }
        extra()
        Spacer(Modifier.width(u(12)))
        Box(Modifier.size(u(68)).clip(RoundedCornerShape(u(34))).background(p.btn).tap(onClose), contentAlignment = Alignment.Center) { Ico(Ic.close, u(30), p.text, 2.2f) }
    }
}

/** Favourite split pairs: navigation app + one other app. */
@Composable
fun SplitSheet(u: U, onClose: () -> Unit, onAdd: () -> Unit) {
    val p = pal(); val ctx = LocalContext.current
    Scrim(onClose) {
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().clip(RoundedCornerShape(topStart = u(36), topEnd = u(36))).background(p.float)
                .plainTap {}.padding(u(36))
        ) {
            val nav = Apps.find(Apps.navPkg())
            SheetHeader(u, tr("แบ่งจอ", "Split screen"), tr("${nav?.label ?: "แผนที่"} ด้านหนึ่ง · แอปที่เลือกอีกด้าน", "${nav?.label ?: "Maps"} on one side · your app on the other"), onClose)
            Spacer(Modifier.height(u(24)))
            T(tr("คู่โปรด", "Favourites"), u.sp(24), p.sub, FontWeight.SemiBold)
            Spacer(Modifier.height(u(12)))
            Prefs.pairs.mapNotNull { Apps.find(it) }.forEach { a ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = u(6)).clip(RoundedCornerShape(u(22))).background(p.btn)
                        .tap { onClose(); Apps.openPair(ctx, a.pkg) }.padding(u(18)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(u(70), u(60))) {
                        nav?.let { AppIcon(u, it, u(50)) }
                        Box(Modifier.align(Alignment.BottomEnd)) { AppIcon(u, a, u(50)) }
                    }
                    Spacer(Modifier.width(u(20)))
                    T("${a.label} + ${nav?.label ?: "Maps"}", u.sp(28), p.text, FontWeight.Medium, modifier = Modifier.weight(1f))
                    Box(Modifier.size(u(44)).tap { Prefs.set { pairs = pairs - a.pkg } }, contentAlignment = Alignment.Center) { Ico(Ic.close, u(22), p.sub) }
                }
            }
            Spacer(Modifier.height(u(10)))
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(u(22))).background(p.btn.copy(alpha = p.btn.alpha * 0.6f)).tap(onAdd).padding(u(22)), verticalAlignment = Alignment.CenterVertically) {
                Ico(Ic.plus, u(28), p.accent); Spacer(Modifier.width(u(14)))
                T(tr("เพิ่มคู่โปรด", "Add a favourite"), u.sp(28), p.text)
            }
            Spacer(Modifier.height(u(10)))
            T(tr("บางแอปอาจไม่ยอมแบ่งจอ ขึ้นกับแอปนั้นเอง", "Some apps may refuse split screen"), u.sp(20), p.sub)
        }
    }
}

/** All installed apps. Long-press an app for its options. [pickPair] = choosing a favourite pair. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AllAppsSheet(u: U, pickPair: Boolean, onClose: () -> Unit) {
    val p = pal(); val ctx = LocalContext.current
    var q by remember { mutableStateOf("") }
    var menu by remember { mutableStateOf<AppInfo?>(null) }
    Box(Modifier.fillMaxSize().background(p.panel).plainTap {}) {
        Column(Modifier.fillMaxSize().padding(u(40))) {
            SheetHeader(u, if (pickPair) tr("เลือกแอปคู่กับแผนที่", "Pick an app to pair") else tr("แอปทั้งหมด", "All apps"),
                tr("${Apps.all.size} แอป · กดค้างที่แอปเพื่อดูตัวเลือก", "${Apps.all.size} apps · long-press for options"), onClose)
            Spacer(Modifier.height(u(20)))
            Row(Modifier.fillMaxWidth().height(u(84)).clip(RoundedCornerShape(u(26))).background(p.float).padding(horizontal = u(28)), verticalAlignment = Alignment.CenterVertically) {
                Ico(Ic.search, u(30), p.sub); Spacer(Modifier.width(u(16)))
                BasicTextField(q, { q = it }, Modifier.weight(1f), singleLine = true,
                    textStyle = TextStyle(color = p.text, fontSize = u.sp(28), fontFamily = Thai), cursorBrush = SolidColor(p.accent),
                    decorationBox = { inner -> if (q.isEmpty()) T(tr("ค้นหาแอป", "Search apps"), u.sp(28), p.sub); inner() })
            }
            Spacer(Modifier.height(u(24)))
            val list = Apps.all.filter { q.isBlank() || it.label.contains(q, true) }
            LazyVerticalGrid(GridCells.Fixed(5), verticalArrangement = Arrangement.spacedBy(u(28))) {
                items(list, key = { it.pkg }) { a ->
                    Column(
                        Modifier.combinedClickable(
                            onClick = {
                                if (pickPair) { Prefs.set { pairs = (pairs + a.pkg).distinct() }; onClose() }
                                else { onClose(); Apps.launch(ctx, a.pkg) }
                            },
                            onLongClick = { menu = a }
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        AppIcon(u, a, u(112))
                        Spacer(Modifier.height(u(10)))
                        T(a.label, u.sp(24), p.text)
                    }
                }
            }
        }
        menu?.let { a ->
            Scrim({ menu = null }) {
                Column(Modifier.align(Alignment.Center).width(u(520)).clip(RoundedCornerShape(u(28))).background(p.float).plainTap {}.padding(vertical = u(10))) {
                    Row(Modifier.padding(u(22)), verticalAlignment = Alignment.CenterVertically) { AppIcon(u, a, u(56)); Spacer(Modifier.width(u(16))); T(a.label, u.sp(30), p.text, FontWeight.SemiBold) }
                    MenuRow(u, Ic.plus, tr("เพิ่มลง dock", "Add to dock")) { Prefs.set { dock = (dock.filter { it != a.pkg } + a.pkg).takeLast(7) }; menu = null }
                    MenuRow(u, Ic.split, tr("เปิดคู่กับแผนที่", "Open next to Maps")) { menu = null; onClose(); Apps.openPair(ctx, a.pkg) }
                    MenuRow(u, Ic.star, tr("เพิ่มเป็นคู่โปรดแบ่งจอ", "Add as split favourite")) { Prefs.set { pairs = (pairs + a.pkg).distinct() }; menu = null }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(u: U, icon: String, label: String, onClick: () -> Unit) {
    val p = pal()
    Row(Modifier.fillMaxWidth().tap(onClick).padding(horizontal = u(28), vertical = u(22)), verticalAlignment = Alignment.CenterVertically) {
        Ico(icon, u(28), p.text); Spacer(Modifier.width(u(20))); T(label, u.sp(28), p.text)
    }
}

/** Simple text input: search a place, or set the home / work address. */
@Composable
fun InputSheet(u: U, title: String, hint: String, initial: String, onClose: () -> Unit, onDone: (String) -> Unit) {
    val p = pal()
    var v by remember { mutableStateOf(initial) }
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { try { fr.requestFocus() } catch (_: Exception) {} }
    Scrim(onClose) {
        Column(Modifier.align(Alignment.TopCenter).padding(top = u(120)).width(u(820)).clip(RoundedCornerShape(u(32))).background(p.float).plainTap {}.padding(u(32))) {
            SheetHeader(u, title, hint, onClose)
            Spacer(Modifier.height(u(24)))
            Row(Modifier.fillMaxWidth().height(u(88)).clip(RoundedCornerShape(u(24))).background(p.btn).padding(horizontal = u(24)), verticalAlignment = Alignment.CenterVertically) {
                BasicTextField(v, { v = it }, Modifier.weight(1f).focusRequester(fr), singleLine = true,
                    textStyle = TextStyle(color = p.text, fontSize = u.sp(30), fontFamily = Thai), cursorBrush = SolidColor(p.accent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done), keyboardActions = KeyboardActions(onDone = { onDone(v.trim()) }))
            }
            Spacer(Modifier.height(u(20)))
            Box(Modifier.fillMaxWidth().height(u(80)).clip(RoundedCornerShape(u(40))).background(p.accent).tap { onDone(v.trim()) }, contentAlignment = Alignment.Center) {
                T(tr("ตกลง", "OK"), u.sp(28), Color.White, FontWeight.SemiBold)
            }
        }
    }
}
