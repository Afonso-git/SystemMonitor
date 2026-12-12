package com.example.systemmonitor

import android.os.SystemClock
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.systemmonitor.data.SystemFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

data class DeviceLiveState(val uptime: String? = null, val threads: Int? = null)

/** The values on the device screen that change: uptime and this app's thread count. */
class DeviceViewModel : ViewModel() {

    val state: StateFlow<DeviceLiveState> = flow {
        while (true) {
            emit(
                DeviceLiveState(
                    uptime = SystemFormat.formatUptime(SystemClock.elapsedRealtime() / 1000),
                    threads = SystemFormat.threadCount(),
                )
            )
            delay(1000)
        }
    }.flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DeviceLiveState())
}
