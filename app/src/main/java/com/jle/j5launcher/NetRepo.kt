package com.jle.j5launcher

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Internet, Wi-Fi and mobile data status for the floating status text. */
object NetRepo {
    var online by mutableStateOf(true)
    var wifi by mutableStateOf(false)
    var cellular by mutableStateOf(false)
    private var started = false

    fun start(ctx: Context) {
        if (started) return
        started = true
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        fun refresh() {
            var anyWifi = false; var anyCell = false; var any = false
            for (n in cm.allNetworks) {
                val c = cm.getNetworkCapabilities(n) ?: continue
                if (c.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) anyWifi = true
                if (c.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) anyCell = true
                if (c.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) any = true
            }
            wifi = anyWifi; cellular = anyCell; online = any
        }
        refresh()
        val cb = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = refresh()
            override fun onLost(network: Network) = refresh()
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) = refresh()
        }
        try { cm.registerNetworkCallback(NetworkRequest.Builder().build(), cb) } catch (_: Exception) { }
    }
}
