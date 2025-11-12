package com.example.systemmonitor

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import kotlin.math.roundToInt

class MemFragment : Fragment() {

    private lateinit var lowMemoryStatusTextView: TextView
    private lateinit var thresholdMemoryTextView: TextView
    private lateinit var memoryProgressBar: ProgressBar
    private lateinit var memoryUsageTextView: TextView
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_mem, container, false)
        memoryProgressBar = view.findViewById(R.id.memoryProgressBar)
        memoryUsageTextView = view.findViewById(R.id.memoryUsageText)
        lowMemoryStatusTextView = view.findViewById(R.id.lowMemoryStatus)
        thresholdMemoryTextView = view.findViewById(R.id.thresholdMemory)


        return view
    }

    private val updateRunnable = object : Runnable {
        override fun run() {
            updateMemoryInfo()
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

    private fun updateMemoryInfo() {
        // ActivityManager for a more modern and reliable way to get memory info
        val activityManager = requireActivity().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalMem = memoryInfo.totalMem
        val availMem = memoryInfo.availMem
        val usedMem = totalMem - availMem
        val isLowMemory = memoryInfo.lowMemory
        val thresholdMB = memoryInfo.threshold / (1024 * 1024)

        lowMemoryStatusTextView.text = "Low Memory: ${if (isLowMemory) "Yes" else "No"}"
        thresholdMemoryTextView.text = "Threshold: ${thresholdMB} MB"

        // Calculate usage percentage
        val usagePercent = if (totalMem > 0) {
            (usedMem * 100.0 / totalMem).roundToInt()
        } else {
            0
        }

        // Convert bytes to gigabytes for display
        val usedMemGB = usedMem / (1024.0 * 1024.0 * 1024.0)
        val totalMemGB = totalMem / (1024.0 * 1024.0 * 1024.0)

        // Update the UI
        memoryProgressBar.progress = usagePercent
        memoryUsageTextView.text = String.format("%.2f GB / %.2f GB", usedMemGB, totalMemGB)
    }
}