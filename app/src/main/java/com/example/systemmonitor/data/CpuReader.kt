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
            readKhz(File(cpuDir, "cpu$core/cpufreq/scaling_cur_freq"))?.let { it / 1000 }
        }

    /** Highest frequency each core can reach, in MHz. */
    fun coreMaxFrequenciesMhz(coreCount: Int): List<Int?> =
        (0 until coreCount).map { core ->
            readKhz(File(cpuDir, "cpu$core/cpufreq/cpuinfo_max_freq"))?.let { it / 1000 }
        }

    /** Frequency in kHz; null when unreadable or 0 (emulators and some kernels report 0). */
    private fun readKhz(file: File): Int? =
        try {
            file.readText().trim().toIntOrNull()?.takeIf { it > 0 }
        } catch (e: Exception) {
            null
        }

    companion object {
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
