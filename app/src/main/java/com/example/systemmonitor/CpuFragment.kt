package com.example.systemmonitor

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.systemmonitor.data.CpuReader
import com.example.systemmonitor.data.DeviceInfo
import com.example.systemmonitor.data.ThermalReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class CpuFragment : Fragment() {

    private lateinit var cpuModelTextView: TextView
    private lateinit var cpuCoresTextView: TextView
    private lateinit var cpuUsageProgressBar: ProgressBar
    private lateinit var cpuUsageTextView: TextView
    private lateinit var cpuTempTextView: TextView
    private lateinit var cpuFreqTextView: TextView

    private val cpuReader = CpuReader()
    private val thermalReader = ThermalReader()
    private val coreCount = Runtime.getRuntime().availableProcessors()

    private data class Sample(
        val frequenciesMhz: List<Int?>,
        val maxFrequenciesMhz: List<Int?>,
        val cpuTempCelsius: Float?,
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_cpu, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        cpuModelTextView = view.findViewById(R.id.cpuModel)
        cpuCoresTextView = view.findViewById(R.id.cpuCores)
        cpuUsageProgressBar = view.findViewById(R.id.cpuUsageProgressBar)
        cpuUsageTextView = view.findViewById(R.id.cpuUsageText)
        cpuTempTextView = view.findViewById(R.id.cpuTemp)
        cpuFreqTextView = view.findViewById(R.id.cpuFreqText)

        cpuModelTextView.text = getString(R.string.cpu_model, DeviceInfo.socName())
        cpuCoresTextView.text = getString(R.string.cpu_cores, coreCount)

        // Runs only while the screen is visible and stops by itself when it is not
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                val maxFrequencies = withContext(Dispatchers.IO) { cpuReader.coreMaxFrequenciesMhz(coreCount) }
                var lastCpuMs = Process.getElapsedCpuTime()
                var lastWallMs = SystemClock.elapsedRealtime()
                while (isActive) {
                    val sample = withContext(Dispatchers.IO) {
                        Sample(
                            frequenciesMhz = cpuReader.coreFrequenciesMhz(coreCount),
                            maxFrequenciesMhz = maxFrequencies,
                            cpuTempCelsius = thermalReader.cpuTemperatureCelsius(),
                        )
                    }
                    val cpuMs = Process.getElapsedCpuTime()
                    val wallMs = SystemClock.elapsedRealtime()
                    val appPercent = CpuReader.appCpuPercent(cpuMs - lastCpuMs, wallMs - lastWallMs, coreCount)
                    lastCpuMs = cpuMs
                    lastWallMs = wallMs

                    render(sample, appPercent)
                    delay(1000)
                }
            }
        }
    }

    private fun render(sample: Sample, appPercent: Int) {
        cpuUsageProgressBar.progress = appPercent
        cpuUsageTextView.text = getString(R.string.cpu_app_usage, appPercent)

        cpuTempTextView.text = when (val temp = sample.cpuTempCelsius) {
            null -> batteryTemperature()?.let { getString(R.string.cpu_temp_battery, it) }
                ?: getString(R.string.cpu_temp_unavailable)
            else -> getString(R.string.cpu_temp, temp)
        }

        cpuFreqTextView.text = sample.frequenciesMhz.mapIndexed { core, mhz ->
            val max = sample.maxFrequenciesMhz.getOrNull(core)
            when {
                mhz == null -> getString(R.string.cpu_core_unavailable, core)
                max != null -> getString(R.string.cpu_core_freq_max, core, mhz, max)
                else -> getString(R.string.cpu_core_freq, core, mhz)
            }
        }.joinToString("\n")
    }

    /** Battery temperature from the sticky ACTION_BATTERY_CHANGED broadcast, in °C. */
    private fun batteryTemperature(): Float? {
        val intent: Intent = requireContext().registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: return null
        val tenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        return if (tenths == Int.MIN_VALUE) null else tenths / 10f
    }
}
