package com.example.systemmonitor

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import java.io.File
import java.io.InputStream

class CpuFragment : Fragment() {

    private lateinit var cpuModelTextView: TextView
    private lateinit var cpuCoresTextView: TextView
    private lateinit var cpuUsageProgressBar: ProgressBar
    private lateinit var cpuUsageTextView: TextView
    private lateinit var cpuTempTextView: TextView

    private val handler = Handler(Looper.getMainLooper())
    private var lastCpuTotal: Long = 0
    private var lastCpuIdle: Long = 0


    override fun onCreateView(

        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_cpu, container, false)

        cpuModelTextView = view.findViewById(R.id.cpuModel)
        cpuCoresTextView = view.findViewById(R.id.cpuCores)
        cpuUsageProgressBar = view.findViewById(R.id.cpuUsageProgressBar)
        cpuUsageTextView = view.findViewById(R.id.cpuUsageText)
        cpuTempTextView = view.findViewById(R.id.cpuTemp)


        // Set static info once
        cpuModelTextView.text = "Model: ${getCpuModel()}"
        cpuCoresTextView.text = "Cores: ${getCpuCores()}"

        return view
    }


    private val updateRunnable = object : Runnable {
        override fun run() {
            updateCpuUsage()
            handler.postDelayed(this, 1000) // Update every second
        }
    }

    override fun onResume() {
        super.onResume()

        handler.post(updateRunnable)

    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun getCpuModel(): String {
        return try {
            val inputStream: InputStream = File("/proc/cpuinfo").inputStream()
            val line = inputStream.bufferedReader().use { it.readLines() }
                .find { it.contains("Hardware") }
            line?.substringAfter(":")?.trim() ?: "N/A"
        } catch (e: Exception) {
            "N/A"
        }
    }

    private fun getCpuCores(): Int {
        return Runtime.getRuntime().availableProcessors()
    }


    private fun updateCpuUsage() {
        try {
            val cpuStat = File("/proc/stat").readText().split("\n")[0]
            val fields = cpuStat.split(" ").filter { it.isNotBlank() }

            // user, nice, system, idle, iowait, irq, softirq
            val currentTotal = fields[1].toLong() + fields[2].toLong() + fields[3].toLong() +
                    fields[4].toLong() + fields[5].toLong() + fields[6].toLong() + fields[7].toLong()
            val currentIdle = fields[4].toLong()

            val totalDiff = currentTotal - lastCpuTotal
            val idleDiff = currentIdle - lastCpuIdle

            val cpuUsage = if (totalDiff > 0) {
                100 * (totalDiff - idleDiff) / totalDiff
            } else {
                0
            }

            cpuUsageProgressBar.progress = cpuUsage.toInt()
            cpuUsageTextView.text = "Usage: $cpuUsage%"

            lastCpuTotal = currentTotal
            lastCpuIdle = currentIdle

            updateCpuTemperature()

        } catch (e: Exception) {
            // Handle error, maybe show N/A
        }
    }

    private fun getCpuTemperature(): String {
        try {
            // A common path for CPU temperature. May not work on all devices.
            val tempFile = File("/sys/class/thermal/thermal_zone0/temp")
            val tempString = tempFile.readText()
            // The temperature is often in millidegrees Celsius, so divide by 1000.
            val tempCelsius = tempString.trim().toFloat() / 1000.0f
            return String.format("%.1f°C", tempCelsius)
        } catch (e: Exception) {
            // If the file doesn't exist or can't be read, return N/A
            e.printStackTrace()
            return "N/A"
        }
    }

    // --- ADD THIS HELPER METHOD ---
    private fun updateCpuTemperature() {
        cpuTempTextView.text = "Temp: ${getCpuTemperature()}"
    }

}