package com.example.systemmonitor

import android.os.BatteryManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.systemmonitor.databinding.FragmentBatBinding
import com.example.systemmonitor.ui.collectWhileStarted

class BatFragment : Fragment() {

    private var _binding: FragmentBatBinding? = null
    private val binding get() = _binding!!
    private val viewModel: BatViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectWhileStarted(viewModel.state, ::render)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun render(state: BatUiState) = with(binding) {
        batteryProgressBar.progress = state.percent
        batteryLevelText.text = getString(R.string.bat_level, state.percent)
        batteryTemperatureText.text = getString(R.string.bat_temp, state.temperatureCelsius)
        batteryHealthText.text = getString(R.string.bat_health, getString(healthString(state.health)))
        batteryStatusText.text = getString(R.string.bat_status, getString(statusString(state.status)))
    }

    @StringRes
    private fun healthString(health: Int): Int = when (health) {
        BatteryManager.BATTERY_HEALTH_GOOD -> R.string.bat_health_good
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> R.string.bat_health_overheat
        BatteryManager.BATTERY_HEALTH_DEAD -> R.string.bat_health_dead
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> R.string.bat_health_over_voltage
        BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> R.string.bat_health_failure
        BatteryManager.BATTERY_HEALTH_COLD -> R.string.bat_health_cold
        else -> R.string.unknown
    }

    @StringRes
    private fun statusString(status: Int): Int = when (status) {
        BatteryManager.BATTERY_STATUS_CHARGING -> R.string.bat_status_charging
        BatteryManager.BATTERY_STATUS_DISCHARGING -> R.string.bat_status_discharging
        BatteryManager.BATTERY_STATUS_FULL -> R.string.bat_status_full
        BatteryManager.BATTERY_STATUS_NOT_CHARGING -> R.string.bat_status_not_charging
        else -> R.string.unknown
    }
}
