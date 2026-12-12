package com.example.systemmonitor.data

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class CpuReaderTest {

    @get:Rule
    val tmp = TemporaryFolder()

    private fun writeFreq(core: Int, name: String, khz: String) {
        val dir = File(tmp.root, "cpu$core/cpufreq").apply { mkdirs() }
        File(dir, name).writeText(khz)
    }

    @Test
    fun `reads current frequency of each core in MHz`() {
        writeFreq(0, "scaling_cur_freq", "1804800\n")
        writeFreq(1, "scaling_cur_freq", "300000\n")

        val reader = CpuReader(tmp.root)

        assertEquals(listOf(1804, 300), reader.coreFrequenciesMhz(2))
    }

    @Test
    fun `offline or unreadable core gives null`() {
        writeFreq(0, "scaling_cur_freq", "1000000")
        writeFreq(2, "scaling_cur_freq", "garbage")

        val reader = CpuReader(tmp.root)

        assertEquals(listOf(1000, null, null), reader.coreFrequenciesMhz(3))
    }

    @Test
    fun `zero frequency counts as not available`() {
        writeFreq(0, "scaling_cur_freq", "0")
        writeFreq(0, "cpuinfo_max_freq", "500")
        val reader = CpuReader(tmp.root)
        assertEquals(listOf(null), reader.coreFrequenciesMhz(1))
        assertEquals(listOf(null), reader.coreMaxFrequenciesMhz(1))
    }

    @Test
    fun `reads max frequency`() {
        writeFreq(0, "cpuinfo_max_freq", "2016000")

        assertEquals(listOf(2016), CpuReader(tmp.root).coreMaxFrequenciesMhz(1))
    }

    @Test
    fun `app cpu percent is spread over all cores`() {
        // 500 ms of CPU in 1 s on 4 cores = 12.5% of the whole CPU
        assertEquals(12, CpuReader.appCpuPercent(500, 1000, 4))
    }

    @Test
    fun `app cpu percent handles bad input`() {
        assertEquals(0, CpuReader.appCpuPercent(100, 0, 4))
        assertEquals(0, CpuReader.appCpuPercent(-5, 1000, 4))
        assertEquals(0, CpuReader.appCpuPercent(100, 1000, 0))
        assertEquals(100, CpuReader.appCpuPercent(9000, 1000, 1))
    }

    @Test
    fun `average speed is the mean of cur over max`() {
        assertEquals(50, CpuReader.averageSpeedPercent(listOf(1000, 500), listOf(2000, 1000)))
        assertEquals(25, CpuReader.averageSpeedPercent(listOf(500, null), listOf(2000, 2000)))
    }

    @Test
    fun `average speed is null without data`() {
        assertEquals(null, CpuReader.averageSpeedPercent(listOf(null, null), listOf(2000, 2000)))
        assertEquals(null, CpuReader.averageSpeedPercent(emptyList(), emptyList()))
    }
}
