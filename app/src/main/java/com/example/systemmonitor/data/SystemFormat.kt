package com.example.systemmonitor.data

import java.io.File

/** Pure helpers for the device screen, kept free of Android classes so they run in JVM tests. */
object SystemFormat {

    /** "3d 04:05:06", or "04:05:06" when under a day. */
    fun formatUptime(totalSeconds: Long): String {
        val seconds = totalSeconds.coerceAtLeast(0)
        val days = seconds / 86_400
        val hours = (seconds % 86_400) / 3_600
        val minutes = (seconds % 3_600) / 60
        val secs = seconds % 60
        val clock = "%02d:%02d:%02d".format(hours, minutes, secs)
        return if (days > 0) "${days}d $clock" else clock
    }

    /** Number of threads from a /proc/<pid>/status file, or null if it cannot be read. */
    fun threadCount(statusFile: File = File("/proc/self/status")): Int? = try {
        statusFile.useLines { lines ->
            lines.firstOrNull { it.startsWith("Threads:") }
                ?.substringAfter(':')
                ?.trim()
                ?.toIntOrNull()
        }
    } catch (e: java.io.IOException) {
        null
    }
}
