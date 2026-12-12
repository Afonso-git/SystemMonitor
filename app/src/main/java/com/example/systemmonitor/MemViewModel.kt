package com.example.systemmonitor

import android.app.ActivityManager
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.systemmonitor.data.History
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlin.math.roundToInt

data class MemUiState(
    val usedBytes: Long = 0,
    val totalBytes: Long = 0,
    val lowMemory: Boolean = false,
    val thresholdBytes: Long = 0,
    val history: List<Int> = emptyList(),
) {
    val usedPercent: Int get() = if (totalBytes > 0) (usedBytes * 100.0 / totalBytes).roundToInt() else 0
}

class MemViewModel(application: Application) : AndroidViewModel(application) {

    private val activityManager = application.getSystemService(ActivityManager::class.java)
    private val history = History()

    val state: StateFlow<MemUiState> = flow {
        while (true) {
            val info = ActivityManager.MemoryInfo()
            activityManager.getMemoryInfo(info)
            val snapshot = MemUiState(
                usedBytes = info.totalMem - info.availMem,
                totalBytes = info.totalMem,
                lowMemory = info.lowMemory,
                thresholdBytes = info.threshold,
            )
            history.add(snapshot.usedPercent)
            emit(snapshot.copy(history = history.values()))
            delay(1000)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MemUiState())
}
