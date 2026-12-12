package com.example.systemmonitor

import android.app.Application
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Process
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.systemmonitor.data.CpuReader
import com.example.systemmonitor.data.DeviceInfo
import com.example.systemmonitor.data.History
import com.example.systemmonitor.data.ThermalReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class CpuUiState(
    val socName: String,
    val coreCount: Int,
    val appCpuPercent: Int = 0,
    val frequenciesMhz: List<Int?> = emptyList(),
    val maxFrequenciesMhz: List<Int?> = emptyList(),
    val cpuTempCelsius: Float? = null,
    val batteryTempCelsius: Float? = null,
    /** Last minute of average core speed (% of max), or of this app's CPU use when speeds are unknown. */
    val history: List<Int> = emptyList(),
    val historyIsCoreSpeed: Boolean = true,
)

class CpuViewModel(application: Application) : AndroidViewModel(application) {

    private val cpuReader = CpuReader()
    private val thermalReader = ThermalReader()
    private val coreCount = Runtime.getRuntime().availableProcessors()
    private val history = History()

    /** Samples every second while the screen is visible, and for 5 s after (survives rotation). */
    val state: StateFlow<CpuUiState> = flow {
        val maxFrequencies = cpuReader.coreMaxFrequenciesMhz(coreCount)
        var lastCpuMs = Process.getElapsedCpuTime()
        var lastWallMs = SystemClock.elapsedRealtime()
        while (true) {
            delay(1000)
            val cpuMs = Process.getElapsedCpuTime()
            val wallMs = SystemClock.elapsedRealtime()
            val appPercent = CpuReader.appCpuPercent(cpuMs - lastCpuMs, wallMs - lastWallMs, coreCount)
            lastCpuMs = cpuMs
            lastWallMs = wallMs

            val frequencies = cpuReader.coreFrequenciesMhz(coreCount)
            val speed = CpuReader.averageSpeedPercent(frequencies, maxFrequencies)
            history.add(speed ?: appPercent)

            val cpuTemp = thermalReader.cpuTemperatureCelsius()
            emit(
                CpuUiState(
                    socName = DeviceInfo.socName(),
                    coreCount = coreCount,
                    appCpuPercent = appPercent,
                    frequenciesMhz = frequencies,
                    maxFrequenciesMhz = maxFrequencies,
                    cpuTempCelsius = cpuTemp,
                    batteryTempCelsius = if (cpuTemp == null) batteryTemperature() else null,
                    history = history.values(),
                    historyIsCoreSpeed = speed != null,
                )
            )
        }
    }.flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CpuUiState(DeviceInfo.socName(), coreCount))

    /** Battery temperature from the sticky ACTION_BATTERY_CHANGED broadcast, in °C. */
    private fun batteryTemperature(): Float? {
        val intent: Intent = getApplication<Application>()
            .registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return null
        val tenths = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, Int.MIN_VALUE)
        return if (tenths == Int.MIN_VALUE) null else tenths / 10f
    }
}
