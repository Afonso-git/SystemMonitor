package com.example.systemmonitor.data

import java.io.File

/**
 * Reads CPU data that apps may still access on Android 8+.
 *
 * Since Android 8 (API 26) apps cannot read /proc/stat, so the device-wide CPU
 * usage is not available. What is still readable: the current frequency of each
 * core under /sys/devices/system/cpu and the CPU time used by this app.
 */
class CpuReader(
    private val cpuDir: File = File("/sys/devices/system/cpu"),
) {

    /** Current frequency of each core in MHz, or null when it cannot be read (core offline, no cpufreq, or 0). */
    fun coreFrequenciesMhz(coreCount: Int): List<Int?> =
        (0 until coreCount).map { core ->
            readMhz(File(cpuDir, "cpu$core/cpufreq/scaling_cur_freq"))
        }

    /** Highest frequency each core can reach, in MHz. */
    fun coreMaxFrequenciesMhz(coreCount: Int): List<Int?> =
        (0 until coreCount).map { core ->
            readMhz(File(cpuDir, "cpu$core/cpufreq/cpuinfo_max_freq"))
        }

    /** Reads a kHz value and returns MHz; null when unreadable or below 1 MHz (emulators report tiny or 0 values). */
    private fun readMhz(file: File): Int? =
        try {
            file.readText().trim().toIntOrNull()?.div(1000)?.takeIf { it > 0 }
        } catch (e: Exception) {
            null
        }

    companion object {
        /**
         * Average speed of the cores as a percentage of their maximum, a rough measure of how
         * busy the CPU is (cores slow down when idle). Null when no core reports both values.
         */
        fun averageSpeedPercent(current: List<Int?>, max: List<Int?>): Int? {
            val ratios = current.zip(max).mapNotNull { (cur, top) ->
                if (cur != null && top != null && top > 0) cur.toDouble() / top else null
            }
            if (ratios.isEmpty()) return null
            return (ratios.average() * 100).toInt().coerceIn(0, 100)
        }

        /**
         * CPU used by this app between two samples, as a percentage of all cores.
         *
         * @param cpuTimeDeltaMs CPU time the process used between samples (Process.getElapsedCpuTime)
         * @param wallTimeDeltaMs real time between samples (SystemClock.elapsedRealtime)
         */
        fun appCpuPercent(cpuTimeDeltaMs: Long, wallTimeDeltaMs: Long, coreCount: Int): Int {
            if (wallTimeDeltaMs <= 0 || coreCount <= 0 || cpuTimeDeltaMs < 0) return 0
            val percent = cpuTimeDeltaMs * 100.0 / (wallTimeDeltaMs * coreCount)
            return percent.toInt().coerceIn(0, 100)
        }
    }
}
