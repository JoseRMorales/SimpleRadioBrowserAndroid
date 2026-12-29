package dev.josermorales.simpleradiobrowser.playback

import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/** @return whether the current network really reaches the internet, as checked by Android. */
fun ConnectivityManager.isOnline(): Boolean =
    getNetworkCapabilities(activeNetwork)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
