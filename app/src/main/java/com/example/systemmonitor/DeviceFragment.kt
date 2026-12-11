package com.example.systemmonitor

import android.os.Build
import android.os.Bundle
import android.os.Process
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.systemmonitor.data.DeviceInfo
import com.example.systemmonitor.data.SystemFormat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Static device and system details, plus a few values about this app's own process. */
class DeviceFragment : Fragment() {

    private lateinit var uptimeValue: TextView
    private lateinit var threadsValue: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_device, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val rows: LinearLayout = view.findViewById(R.id.deviceRows)
        val na = getString(R.string.not_available)

        addRow(rows, R.string.device_manufacturer, Build.MANUFACTURER.replaceFirstChar { it.uppercase() })
        addRow(rows, R.string.device_model, Build.MODEL)
        addRow(rows, R.string.device_android, getString(R.string.device_android_value, Build.VERSION.RELEASE, Build.VERSION.SDK_INT))
        addRow(rows, R.string.device_soc, DeviceInfo.socName())
        addRow(rows, R.string.device_abis, Build.SUPPORTED_ABIS.joinToString(", ").ifBlank { na })
        addRow(rows, R.string.device_kernel, System.getProperty("os.version") ?: na)
        uptimeValue = addRow(rows, R.string.device_uptime, getString(R.string.loading))
        addRow(rows, R.string.device_app_pid, Process.myPid().toString())
        threadsValue = addRow(rows, R.string.device_app_threads, getString(R.string.loading))

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (isActive) {
                    uptimeValue.text = SystemFormat.formatUptime(SystemClock.elapsedRealtime() / 1000)
                    val threads = withContext(Dispatchers.IO) { SystemFormat.threadCount() }
                    threadsValue.text = threads?.toString() ?: na
                    delay(1000)
                }
            }
        }
    }

    /** Adds a label/value row and returns the value view so it can be updated later. */
    private fun addRow(parent: LinearLayout, @StringRes label: Int, value: String): TextView {
        val row = layoutInflater.inflate(R.layout.item_device_row, parent, false)
        row.findViewById<TextView>(R.id.rowLabel).setText(label)
        val valueView = row.findViewById<TextView>(R.id.rowValue)
        valueView.text = value
        parent.addView(row)
        return valueView
    }
}
