package com.example.systemmonitor.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class SystemFormatTest {

    @get:Rule
    val tmp = TemporaryFolder()

    @Test
    fun uptimeUnderADay() {
        assertEquals("00:00:00", SystemFormat.formatUptime(0))
        assertEquals("01:02:03", SystemFormat.formatUptime(3_723))
    }

    @Test
    fun uptimeWithDays() {
        assertEquals("2d 00:00:05", SystemFormat.formatUptime(2 * 86_400L + 5))
    }

    @Test
    fun negativeUptimeIsZero() {
        assertEquals("00:00:00", SystemFormat.formatUptime(-10))
    }

    @Test
    fun threadCountFromStatusFile() {
        val status = tmp.newFile("status").apply {
            writeText("Name:\tsystemmonitor\nState:\tS (sleeping)\nThreads:\t27\nSigQ:\t0/1000\n")
        }
        assertEquals(27, SystemFormat.threadCount(status))
    }

    @Test
    fun threadCountMissingLineOrFile() {
        val status = tmp.newFile("status").apply { writeText("Name:\tx\n") }
        assertNull(SystemFormat.threadCount(status))
        assertNull(SystemFormat.threadCount(File(tmp.root, "missing")))
    }
}
