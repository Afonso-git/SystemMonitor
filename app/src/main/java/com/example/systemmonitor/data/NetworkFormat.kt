package com.example.systemmonitor.data

/** Small pure helpers for the network screen, kept apart so they can be unit tested. */
object NetworkFormat {

    enum class ConnectionType { WIFI, CELLULAR, ETHERNET, VPN, OTHER, NONE }

    /** Removes the quotes Android puts around an SSID; null when the SSID is hidden or unknown. */
    fun cleanSsid(raw: String?): String? {
        if (raw.isNullOrBlank()) return null
        if (raw == "<unknown ssid>") return null
        return raw.removeSurrounding("\"")
    }

    /** Formats a link speed; null when Android reports it as unknown (negative). */
    fun formatSpeed(mbps: Int): String? = if (mbps > 0) "$mbps Mbps" else null
}
