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
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level >= 0 && scale > 0) level * 100 / scale else 0
        batteryProgressBar.progress = batteryPct
        batteryLevelText.text = getString(R.string.bat_level, batteryPct)

        val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0
        batteryTemperatureText.text = getString(R.string.bat_temp, temp)

        val health = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
        batteryHealthText.text = getString(R.string.bat_health, getString(healthString(health)))

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        batteryStatusText.text = getString(R.string.bat_status, getString(statusString(status)))
    }

    private fun healthString(health: Int): Int = when (health) {
        BatteryManager.BATTERY_HEALTH_GOOD -> R.string.bat_health_good
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> R.string.bat_health_overheat
        BatteryManager.BATTERY_HEALTH_DEAD -> R.string.bat_health_dead
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> R.string.bat_health_over_voltage
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> R.string.bat_health_failure
        BatteryManager.BATTERY_HEALTH_COLD -> R.string.bat_health_cold
        else -> R.string.unknown
    }

    private fun statusString(status: Int): Int = when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING -> R.string.bat_status_charging
        BatteryManager.BATTERY_STATUS_DISCHARGING -> R.string.bat_status_discharging
        BatteryManager.BATTERY_STATUS_FULL -> R.string.bat_status_full
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> R.string.bat_status_not_charging
        else -> R.string.unknown
    }
}
