package com.example.systemmonitor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.systemmonitor.data.NetworkReader
import com.example.systemmonitor.data.NetworkSnapshot
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn

class WifiViewModel(application: Application) : AndroidViewModel(application) {

    private val reader = NetworkReader(application)

    /** Null until the first reading. */
    val state: StateFlow<NetworkSnapshot?> = flow {
        while (true) {
            emit(reader.read())
            delay(2000)
        }
    }.flowOn(Dispatchers.IO)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
