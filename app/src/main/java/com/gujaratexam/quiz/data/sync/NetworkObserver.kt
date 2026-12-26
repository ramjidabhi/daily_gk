package com.gujaratexam.quiz.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest

/**
 * Listens for internet becoming available (Wi-Fi or Mobile Data) so the app
 * can automatically download fresh daily questions into Room without manual taps.
 */
class NetworkObserver(
    context: Context,
    private val onNetworkAvailable: () -> Unit
) {
    private val connectivityManager =
        context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private var registered = false
    private var startedAtMillis = 0L

    private val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Skip initial sticky callback right at startup (AppViewModel.init already syncs)
            if (System.currentTimeMillis() - startedAtMillis < 1_500L) return
            val caps = connectivityManager.getNetworkCapabilities(network)
            val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
            if (hasInternet) {
                onNetworkAvailable()
            }
        }
    }

    fun start() {
        if (registered) return
        startedAtMillis = System.currentTimeMillis()
        runCatching {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager.registerNetworkCallback(request, callback)
            registered = true
        }
    }

    fun stop() {
        if (!registered) return
        runCatching {
            connectivityManager.unregisterNetworkCallback(callback)
        }
        registered = false
    }
}
