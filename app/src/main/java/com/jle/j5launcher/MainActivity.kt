package com.jle.j5launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay
import com.jle.j5launcher.ui.Launcher

class MainActivity : ComponentActivity() {
    companion object { private var autoOpened = false }

    private val pkgReceiver = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) = Apps.load(c)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Prefs.init(this)
        Apps.load(this)
        NetRepo.start(this)
        LocationRepo.start(this)
        MediaRepo.start(this)
        ContextCompat.registerReceiver(this, pkgReceiver, IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED); addAction(Intent.ACTION_PACKAGE_REMOVED); addAction(Intent.ACTION_PACKAGE_CHANGED); addDataScheme("package")
        }, ContextCompat.RECEIVER_EXPORTED)
        setContent {
            Launcher()
            // Start straight in split screen: nav app on one side, launcher on the other (once per box start).
            LaunchedEffect(Prefs.onboarded) {
                if (Prefs.onboarded && Prefs.startSplit && !autoOpened && !isInMultiWindowMode) {
                    autoOpened = true
                    delay(1200)
                    Apps.launch(this@MainActivity, Apps.navPkg(), adjacent = true)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        LocationRepo.start(this)
        MediaRepo.start(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        try { unregisterReceiver(pkgReceiver) } catch (_: Exception) {}
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() { /* launcher: back does nothing */ }
}
