package com.jle.j5launcher.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.jle.j5launcher.Apps
import com.jle.j5launcher.Prefs

/** Seven apps plus the all-apps button. Long-press an app to take it out of the dock. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Dock(u: U, onApps: () -> Unit, modifier: Modifier) {
    val p = pal()
    val ctx = LocalContext.current
    var editing by remember { mutableStateOf(false) }
    Row(modifier.padding(horizontal = u(28)), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        val apps = Prefs.dock.mapNotNull { Apps.find(it) }.take(7)
        apps.forEach { a ->
            Box {
                Box(Modifier.combinedClickable(onClick = { if (editing) editing = false else Apps.launch(ctx, a.pkg) }, onLongClick = { editing = true })) {
                    AppIcon(u, a, u(80))
                }
                if (editing) Box(
                    Modifier.align(Alignment.TopStart).offset(u(-10), u(-10)).size(u(34)).clip(RoundedCornerShape(u(17)))
                        .background(Color(0xFF8E9096)).tap { Prefs.set { dock = dock - a.pkg } },
                    contentAlignment = Alignment.Center
                ) { Ico(Ic.minus, u(20), Color.White, 3f) }
            }
        }
        repeat(7 - apps.size) {
            Box(Modifier.size(u(80)).clip(RoundedCornerShape(u(20))).border(u(2), p.line, RoundedCornerShape(u(20))).tap(onApps), contentAlignment = Alignment.Center) {
                Ico(Ic.plus, u(30), p.sub)
            }
        }
        Box(
            Modifier.size(u(80)).clip(RoundedCornerShape(u(20))).border(u(2), p.line, RoundedCornerShape(u(20))).tap { editing = false; onApps() },
            contentAlignment = Alignment.Center
        ) { Ico(Ic.grid, u(36), p.text, 1.8f) }
    }
}
