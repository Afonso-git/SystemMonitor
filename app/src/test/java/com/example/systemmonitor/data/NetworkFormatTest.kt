package com.example.systemmonitor.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkFormatTest {

    @Test
    fun `removes quotes around the ssid`() {
        assertEquals("Casa", NetworkFormat.cleanSsid("\"Casa\""))
    }

    @Test
    fun `hidden ssid gives null instead of not connected`() {
        assertNull(NetworkFormat.cleanSsid("<unknown ssid>"))
        assertNull(NetworkFormat.cleanSsid(null))
        assertNull(NetworkFormat.cleanSsid(""))
    }

    @Test
    fun `unknown link speed gives null`() {
        assertEquals("866 Mbps", NetworkFormat.formatSpeed(866))
        assertNull(NetworkFormat.formatSpeed(-1))
    }
}
