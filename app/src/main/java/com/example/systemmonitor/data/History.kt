package com.example.systemmonitor.data

/** Keeps the last [capacity] samples, oldest first. Used for the one-minute graphs. */
class History(private val capacity: Int = 60) {

    init {
        require(capacity > 0) { "capacity must be positive" }
    }

    private val samples = ArrayDeque<Int>(capacity)

    fun add(value: Int) {
        if (samples.size == capacity) samples.removeFirst()
        samples.addLast(value.coerceIn(0, 100))
    }

    fun values(): List<Int> = samples.toList()
}
