package com.example.systemmonitor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.systemmonitor.databinding.FragmentMemBinding
import com.example.systemmonitor.ui.collectWhileStarted

class MemFragment : Fragment() {

    private var _binding: FragmentMemBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MemViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMemBinding.inflate(inflater, container, false)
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

    private fun render(state: MemUiState) = with(binding) {
        val gb = 1024.0 * 1024.0 * 1024.0
        memoryProgressBar.progress = state.usedPercent
        memoryUsageText.text = getString(R.string.mem_usage, state.usedBytes / gb, state.totalBytes / gb)
        lowMemoryStatus.text = getString(R.string.mem_low, getString(if (state.lowMemory) R.string.yes else R.string.no))
        thresholdMemory.text = getString(R.string.mem_threshold, state.thresholdBytes / (1024 * 1024))
        memoryGraph.setValues(state.history)
    }
}
