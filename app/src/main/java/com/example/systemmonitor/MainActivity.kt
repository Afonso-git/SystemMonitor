package com.example.systemmonitor


import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.os.Debug
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.example.systemmonitor.R
import com.google.android.material.switchmaterial.SwitchMaterial

class MainActivity : AppCompatActivity() {
    private lateinit var cpuInfo: TextView
    private lateinit var memoryInfo: TextView
    private lateinit var batteryInfo: TextView
    private lateinit var batteryReceiver: BatteryReceiver
    private lateinit var themeSwitch: SwitchMaterial

    private val handler = Handler(Looper.getMainLooper())
    private lateinit var infoUpdateRunnable: Runnable
    private val UPDATE_DELAY_MS = 1000L



    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        cpuInfo = findViewById(R.id.cpuInfo)
        memoryInfo = findViewById(R.id.memoryInfo)
        batteryInfo = findViewById(R.id.batteryInfo)
        themeSwitch = findViewById(R.id.themeSwitch)

        // Registrar receiver para bateria
        batteryReceiver = BatteryReceiver(batteryInfo)
        val intentFilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        registerReceiver(batteryReceiver, intentFilter)

        // --- Phase 2: Set up theme switch listener ---
        themeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                // The switch is on, so set the theme to Dark
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
            } else {
                // The switch is off, so set the theme to Light
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO)
            }
        }

        val isNightMode = resources.configuration.uiMode and
                android.content.res.Configuration.UI_MODE_NIGHT_MASK ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
        themeSwitch.isChecked = isNightMode

        // --- Phase 1: Set up runnable ---
        infoUpdateRunnable = Runnable {
            updateSystemInfo() // Call our existing update function
            handler.postDelayed(infoUpdateRunnable, UPDATE_DELAY_MS) // Schedule it to run again
    }
    }
    private fun updateSystemInfo() {
        cpuInfo.text = "Process ID: ${Process.myPid()}"

        val nativeHeapAllocatedKiB = Debug.getNativeHeapAllocatedSize() / 1024
        memoryInfo.text = "Native Heap Allocated: $nativeHeapAllocatedKiB KB"
    }

    override fun onResume() {
        super.onResume()
        // --- Phase 1: Start the updates when the app is visible ---
        handler.post(infoUpdateRunnable)
    }

    override fun onPause() {
        super.onPause()
        // --- Phase 1: Stop the updates when the app is not visible to save power ---
        handler.removeCallbacks(infoUpdateRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister the battery receiver
        unregisterReceiver(batteryReceiver)
        // Defensive coding: ensure the handler callbacks are removed when the app is destroyed.
        handler.removeCallbacks(infoUpdateRunnable)
    }
}

