package com.example.systemmonitor.data

import android.os.Build

object DeviceInfo {

    /**
     * Name of the processor. /proc/cpuinfo has no "Hardware" line on most 64-bit
     * phones, so use the SoC fields (Android 12+) and fall back to Build.HARDWARE.
     */
    fun socName(): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val name = listOf(Build.SOC_MANUFACTURER, Build.SOC_MODEL)
                .filter { it.isNotBlank() && it != Build.UNKNOWN }
                .joinToString(" ")
            if (name.isNotBlank()) return name
        }
        return Build.HARDWARE.takeIf { it.isNotBlank() && it != Build.UNKNOWN } ?: "N/A"
    }
}
