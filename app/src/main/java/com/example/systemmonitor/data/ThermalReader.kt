package com.example.systemmonitor.data

import java.io.File

/**
 * Finds a readable CPU temperature under /sys/class/thermal.
 *
 * Many phones block these files for apps; in that case [cpuTemperatureCelsius]
 * returns null and the UI falls back to the battery temperature.
 */
class ThermalReader(
    private val thermalDir: File = File("/sys/class/thermal"),
) {

    fun cpuTemperatureCelsius(): Float? {
        val zones = thermalDir.listFiles { file -> file.name.startsWith("thermal_zone") }
            ?.sortedBy { it.name.removePrefix("thermal_zone").toIntOrNull() ?: Int.MAX_VALUE }
            ?: return null

        val readings = zones.mapNotNull { zone ->
            val type = readText(File(zone, "type")) ?: ""
            val temp = readText(File(zone, "temp"))?.let(::parseTemperature) ?: return@mapNotNull null
            type to temp
        }
        // Prefer a zone named after the CPU, otherwise the first plausible reading
        return readings.firstOrNull { (type, _) -> CPU_ZONE_NAMES.any { type.contains(it, ignoreCase = true) } }?.second
            ?: readings.firstOrNull()?.second
    }

    private fun readText(file: File): String? =
        try {
            file.readText().trim()
        } catch (e: Exception) {
            null
        }

    companion object {
        private val CPU_ZONE_NAMES = listOf("cpu", "soc", "tsens", "apc", "mtktscpu")

        /**
         * Parses a thermal zone value. Most kernels report millidegrees (e.g. "41500"),
         * some report whole degrees ("41"). Returns null for values that are not a
         * plausible temperature.
         */
        fun parseTemperature(raw: String): Float? {
            val value = raw.trim().toFloatOrNull() ?: return null
            val celsius = if (value > 1000f || value < -1000f) value / 1000f else value
            return celsius.takeIf { it in -40f..150f }
        }
    }
}
