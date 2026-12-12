package com.example.systemmonitor

import android.app.ActivityManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class MemFragment : Fragment() {

    private lateinit var lowMemoryStatusTextView: TextView
    private lateinit var thresholdMemoryTextView: TextView
    private lateinit var memoryProgressBar: ProgressBar
    private lateinit var memoryUsageTextView: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_mem, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        memoryProgressBar = view.findViewById(R.id.memoryProgressBar)
        memoryUsageTextView = view.findViewById(R.id.memoryUsageText)
        lowMemoryStatusTextView = view.findViewById(R.id.lowMemoryStatus)
        thresholdMemoryTextView = view.findViewById(R.id.thresholdMemory)

        val activityManager = requireContext().getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (isActive) {
                    updateMemoryInfo(activityManager)
                    delay(1000)
                }
            }
        }
    }

    private fun updateMemoryInfo(activityManager: ActivityManager) {
        val memoryInfo = ActivityManager.MemoryInfo()
        activityManager.getMemoryInfo(memoryInfo)

        val totalMem = memoryInfo.totalMem
        val usedMem = totalMem - memoryInfo.availMem
        val usagePercent = if (totalMem > 0) (usedMem * 100.0 / totalMem).roundToInt() else 0
        val gb = 1024.0 * 1024.0 * 1024.0

        memoryProgressBar.progress = usagePercent
        memoryUsageTextView.text = getString(R.string.mem_usage, usedMem / gb, totalMem / gb)
        lowMemoryStatusTextView.text = getString(
            R.string.mem_low,
            getString(if (memoryInfo.lowMemory) R.string.yes else R.string.no)
        )
        thresholdMemoryTextView.text = getString(R.string.mem_threshold, memoryInfo.threshold / (1024 * 1024))
    }
}
