package com.example.systemmonitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment

class BatFragment : Fragment() {

    private lateinit var batteryProgressBar: ProgressBar
    private lateinit var batteryLevelText: TextView
    private lateinit var batteryHealthText: TextView
    private lateinit var batteryTemperatureText: TextView
    private lateinit var batteryStatusText: TextView

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent != null) {
                updateBatteryInfo(intent)
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_bat, container, false)
        batteryProgressBar = view.findViewById(R.id.batteryProgressBar)
        batteryLevelText = view.findViewById(R.id.batteryLevelText)
        batteryHealthText = view.findViewById(R.id.batteryHealthText)
        batteryTemperatureText = view.findViewById(R.id.batteryTemperatureText)
        batteryStatusText = view.findViewById(R.id.batteryStatusText)
        return view
    }

    override fun onResume() {
        super.onResume()
        // Register the receiver to listen for battery change events
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        requireActivity().registerReceiver(batteryReceiver, filter)
    }

    override fun onPause() {
        super.onPause()
        // Unregister the receiver to save resources when the fragment is not visible
        requireActivity().unregisterReceiver(batteryReceiver)
    }

    private fun updateBatteryInfo(intent: Intent) {
        // Level
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level != -1 && scale != -1) (level * 100 / scale.toFloat()).toInt() else 0
        batteryProgressBar.progress = batteryPct
        batteryLevelText.text = "$batteryPct%"

        // Temperature
        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0
        batteryTemperatureText.text = "Temperature: $temp°C"

        // Health
        val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
        batteryHealthText.text = "Health: ${getHealthString(health)}"

        // Status (Charging/Discharging)
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        batteryStatusText.text = "Status: ${getStatusString(status)}"
    }

    private fun getHealthString(health: Int): String {
        return when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> "Failure"
            else -> "Unknown"
        }
    }

    private fun getStatusString(status: Int): String {
        return when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }
    }
}