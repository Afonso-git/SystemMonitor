package com.example.systemmonitor

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.example.systemmonitor.data.NetworkFormat
import com.example.systemmonitor.data.NetworkFormat.ConnectionType
import com.example.systemmonitor.data.NetworkSnapshot
import com.example.systemmonitor.databinding.FragmentWifiBinding
import com.example.systemmonitor.ui.collectWhileStarted

class WifiFragment : Fragment() {

    private var _binding: FragmentWifiBinding? = null
    private val binding get() = _binding!!
    private val viewModel: WifiViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentWifiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        collectWhileStarted(viewModel.state) { snapshot -> snapshot?.let(::render) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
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
        binding.wifiSsidText.text = lines.joinToString("\n")

        val linkSpeed = snapshot.wifiLinkSpeedMbps?.let(NetworkFormat::formatSpeed)
        val estimate = snapshot.downstreamKbps?.let { getString(R.string.net_speed_estimate, it / 1000) }
        binding.wifiSpeedText.text = getString(R.string.net_speed, linkSpeed ?: estimate ?: getString(R.string.not_available))

        binding.wifiIpAddressText.text = getString(R.string.net_ip, snapshot.ipv4 ?: getString(R.string.not_available))
    }
}
