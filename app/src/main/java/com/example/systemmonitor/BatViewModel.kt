package com.example.systemmonitor

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.stateIn

data class BatUiState(
    val percent: Int = 0,
    val temperatureCelsius: Double = 0.0,
    val health: Int = -1,
    val status: Int = -1,
)

class BatViewModel(application: Application) : AndroidViewModel(application) {

    /** Listens to ACTION_BATTERY_CHANGED only while someone collects (the screen is visible). */
    val state: StateFlow<BatUiState> = callbackFlow {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let { trySend(it.toState()) }
            }
        }
        // The broadcast is sticky, so registering returns the current value straight away
        val app = getApplication<Application>()
        app.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))?.let { trySend(it.toState()) }
        awaitClose { app.unregisterReceiver(receiver) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BatUiState())

    private fun Intent.toState(): BatUiState {
        val level = getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        return BatUiState(
            percent = if (level >= 0 && scale > 0) level * 100 / scale else 0,
            temperatureCelsius = getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0,
            health = getIntExtra(BatteryManager.EXTRA_HEALTH, -1),
            status = getIntExtra(BatteryManager.EXTRA_STATUS, -1),
        )
    }
}
