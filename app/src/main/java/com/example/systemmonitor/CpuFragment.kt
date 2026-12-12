package com.example.systemmonitor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.systemmonitor.databinding.FragmentCpuBinding
import com.example.systemmonitor.ui.collectWhileStarted

class CpuFragment : Fragment() {

    private var _binding: FragmentCpuBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CpuViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentCpuBinding.inflate(inflater, container, false)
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

    private fun render(state: CpuUiState) = with(binding) {
        cpuModel.text = getString(R.string.cpu_model, state.socName)
        cpuCores.text = getString(R.string.cpu_cores, state.coreCount)
        cpuUsageProgressBar.progress = state.appCpuPercent
        cpuUsageText.text = getString(R.string.cpu_app_usage, state.appCpuPercent)

        cpuTemp.text = when {
            state.cpuTempCelsius != null -> getString(R.string.cpu_temp, state.cpuTempCelsius)
            state.batteryTempCelsius != null -> getString(R.string.cpu_temp_battery, state.batteryTempCelsius)
            else -> getString(R.string.cpu_temp_unavailable)
        }

        cpuFreqText.text = state.frequenciesMhz.mapIndexed { core, mhz ->
            val max = state.maxFrequenciesMhz.getOrNull(core)
            when {
                mhz == null -> getString(R.string.cpu_core_unavailable, core)
                max != null -> getString(R.string.cpu_core_freq_max, core, mhz, max)
                else -> getString(R.string.cpu_core_freq, core, mhz)
            }
        }.joinToString("\n")

        cpuGraphLabel.setText(if (state.historyIsCoreSpeed) R.string.cpu_graph_speed else R.string.cpu_graph_app)
        cpuGraph.setValues(state.history)
    }
}
