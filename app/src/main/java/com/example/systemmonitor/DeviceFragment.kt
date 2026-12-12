package com.example.systemmonitor

import android.os.Build
import android.os.Bundle
import android.os.Process
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.systemmonitor.data.DeviceInfo
import com.example.systemmonitor.databinding.FragmentDeviceBinding
import com.example.systemmonitor.databinding.ItemDeviceRowBinding
import com.example.systemmonitor.ui.collectWhileStarted

/** Static device and system details, plus a few values about this app's own process. */
class DeviceFragment : Fragment() {

    private var _binding: FragmentDeviceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DeviceViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDeviceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val na = getString(R.string.not_available)

        addRow(R.string.device_manufacturer, Build.MANUFACTURER.replaceFirstChar { it.uppercase() })
        addRow(R.string.device_model, Build.MODEL)
        addRow(R.string.device_android, getString(R.string.device_android_value, Build.VERSION.RELEASE, Build.VERSION.SDK_INT))
        addRow(R.string.device_soc, DeviceInfo.socName())
        addRow(R.string.device_abis, Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { na })
        addRow(R.string.device_kernel, System.getProperty("os.version") ?: na)
        val uptime = addRow(R.string.device_uptime, getString(R.string.loading))
        addRow(R.string.device_app_pid, Process.myPid().toString())
        val threads = addRow(R.string.device_app_threads, getString(R.string.loading))

        collectWhileStarted(viewModel.state) { state ->
            uptime.text = state.uptime ?: getString(R.string.loading)
            threads.text = state.threads?.toString() ?: na
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    /** Adds a label/value row and returns the value view so it can be updated later. */
    private fun addRow(@StringRes label: Int, value: String): TextView {
        val row = ItemDeviceRowBinding.inflate(layoutInflater, binding.deviceRows, true)
        row.rowLabel.setText(label)
        row.rowValue.text = value
        return row.rowValue
    }
}
