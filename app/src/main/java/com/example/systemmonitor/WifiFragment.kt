package com.example.systemmonitor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.systemmonitor.data.NetworkFormat
import com.example.systemmonitor.data.NetworkFormat.ConnectionType
import com.example.systemmonitor.data.NetworkReader
import com.example.systemmonitor.data.NetworkSnapshot
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class WifiFragment : Fragment() {

    private lateinit var connectionText: TextView
    private lateinit var speedText: TextView
    private lateinit var ipAddressText: TextView
    private lateinit var networkReader: NetworkReader

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_wifi, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        connectionText = view.findViewById(R.id.wifiSsidText)
        speedText = view.findViewById(R.id.wifiSpeedText)
        ipAddressText = view.findViewById(R.id.wifiIpAddressText)
        networkReader = NetworkReader(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                while (isActive) {
                    render(networkReader.read())
                    delay(2000)
                }
            }
        }
    }

    private fun render(snapshot: NetworkSnapshot) {
        val typeName = getString(
            when (snapshot.type) {
                ConnectionType.WIFI -> R.string.net_type_wifi
                ConnectionType.CELLULAR -> R.string.net_type_cellular
                ConnectionType.ETHERNET -> R.string.net_type_ethernet
                ConnectionType.VPN -> R.string.net_type_vpn
                ConnectionType.OTHER -> R.string.net_type_other
                ConnectionType.NONE -> R.string.net_type_none
            }
        )
        val connection = if (snapshot.type != ConnectionType.NONE && !snapshot.hasInternet) {
            getString(R.string.net_no_internet, typeName)
        } else {
            typeName
        }
        val lines = mutableListOf(getString(R.string.net_connection, connection))
        if (snapshot.type == ConnectionType.WIFI) {
            lines += snapshot.ssid?.let { getString(R.string.net_ssid, it) } ?: getString(R.string.net_ssid_hidden)
        }
        connectionText.text = lines.joinToString("\n")

        val linkSpeed = snapshot.wifiLinkSpeedMbps?.let(NetworkFormat::formatSpeed)
        val estimate = snapshot.downstreamKbps?.let { getString(R.string.net_speed_estimate, it / 1000) }
        speedText.text = getString(R.string.net_speed, linkSpeed ?: estimate ?: getString(R.string.not_available))

        ipAddressText.text = getString(R.string.net_ip, snapshot.ipv4 ?: getString(R.string.not_available))
    }
}
