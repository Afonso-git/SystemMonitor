package com.example.systemmonitor.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HistoryTest {

    @Test
    fun keepsOnlyTheLastSamples() {
        val history = History(capacity = 3)
        listOf(10, 20, 30, 40).forEach(history::add)
        assertEquals(listOf(20, 30, 40), history.values())
    }

    @Test
    fun clampsValuesToPercentRange() {
        val history = History(capacity = 2)
        history.add(-5)
        history.add(150)
        assertEquals(listOf(0, 100), history.values())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsZeroCapacity() {
        History(capacity = 0)
    }
}
