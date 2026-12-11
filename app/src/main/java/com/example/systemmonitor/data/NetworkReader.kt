package com.example.systemmonitor.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import com.example.systemmonitor.data.NetworkFormat.ConnectionType
import java.net.Inet4Address

data class NetworkSnapshot(
    val type: ConnectionType,
    val hasInternet: Boolean,
    val ipv4: String?,
    /** Null when not on Wi-Fi or when Android hides it (needs location permission). */
    val ssid: String?,
    val wifiLinkSpeedMbps: Int?,
    /** Android's estimate of the download bandwidth, for any connection type. */
    val downstreamKbps: Int?,
)

/** Reads the active connection with ConnectivityManager (works for Wi-Fi, mobile data, Ethernet and VPN). */
class NetworkReader(context: Context) {

    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val wifi: WifiManager? = context.applicationContext.getSystemService(WifiManager::class.java)

    fun read(): NetworkSnapshot {
        val network = connectivity?.activeNetwork
        val caps = network?.let { connectivity.getNetworkCapabilities(it) }

        val type = when {
            caps == null -> ConnectionType.NONE
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN) -> ConnectionType.VPN
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> ConnectionType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> ConnectionType.CELLULAR
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> ConnectionType.ETHERNET
            else -> ConnectionType.OTHER
        }

        val ipv4 = network
            ?.let { connectivity.getLinkProperties(it) }
            ?.linkAddresses
            ?.map { it.address }
            ?.firstOrNull { it is Inet4Address }
            ?.hostAddress

        var ssid: String? = null
        var speed: Int? = null
        if (type == ConnectionType.WIFI) {
            // Deprecated, but still the simplest way to get the SSID and link speed on API 24+
            @Suppress("DEPRECATION")
            val info = wifi?.connectionInfo
            ssid = NetworkFormat.cleanSsid(info?.ssid)
            speed = info?.linkSpeed?.takeIf { it > 0 }
        }

        return NetworkSnapshot(
            type = type,
            hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true,
            ipv4 = ipv4,
            ssid = ssid,
            wifiLinkSpeedMbps = speed,
            downstreamKbps = caps?.linkDownstreamBandwidthKbps?.takeIf { it > 0 },
        )
    }
}
