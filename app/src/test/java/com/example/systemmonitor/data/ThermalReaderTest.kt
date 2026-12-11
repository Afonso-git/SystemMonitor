package com.example.systemmonitor.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class ThermalReaderTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun zone(index: Int, type: String, temp: String?) {
        val dir = File(tmp.root, "thermal_zone$index").apply { mkdirs() }
        File(dir, "type").writeText("$type\n")
        if (temp != null) File(dir, "temp").writeText("$temp\n")
    }

    @Test
    fun `parses millidegrees and whole degrees`() {
        assertEquals(41.5f, ThermalReader.parseTemperature("41500")!!, 0.001f)
        assertEquals(38f, ThermalReader.parseTemperature("38")!!, 0.001f)
    }

    @Test
    fun `rejects values that are not a temperature`() {
        assertNull(ThermalReader.parseTemperature("abc"))
        assertNull(ThermalReader.parseTemperature("-273000"))
        assertNull(ThermalReader.parseTemperature("999"))
    }

    @Test
    fun `prefers a zone named after the cpu`() {
        zone(0, "battery", "30000")
        zone(1, "cpu-0-0-usr", "52000")

        assertEquals(52f, ThermalReader(tmp.root).cpuTemperatureCelsius()!!, 0.001f)
    }

    @Test
    fun `falls back to the first readable zone`() {
        zone(0, "skin", null) // unreadable
        zone(1, "skin", "35000")

        assertEquals(35f, ThermalReader(tmp.root).cpuTemperatureCelsius()!!, 0.001f)
    }

    @Test
    fun `returns null when nothing is readable`() {
        assertNull(ThermalReader(File(tmp.root, "missing")).cpuTemperatureCelsius())
    }
}
