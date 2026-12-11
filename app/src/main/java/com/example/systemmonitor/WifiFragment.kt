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
        val typeName = when (snapshot.type) {
            ConnectionType.WIFI -> "Wi-Fi"
            ConnectionType.CELLULAR -> "Mobile data"
            ConnectionType.ETHERNET -> "Ethernet"
            ConnectionType.VPN -> "VPN"
            ConnectionType.OTHER -> "Other"
            ConnectionType.NONE -> "Not connected"
        }
        val internet = if (snapshot.type != ConnectionType.NONE && !snapshot.hasInternet) " (no internet)" else ""
        val name = when {
            snapshot.type != ConnectionType.WIFI -> ""
            snapshot.ssid != null -> "\nNetwork: ${snapshot.ssid}"
            else -> "\nNetwork name hidden by Android (needs location permission)"
        }
        connectionText.text = "Connection: $typeName$internet$name"

        val linkSpeed = snapshot.wifiLinkSpeedMbps?.let(NetworkFormat::formatSpeed)
        val estimate = snapshot.downstreamKbps?.let { "~${it / 1000} Mbps download (estimate)" }
        speedText.text = "Speed: ${linkSpeed ?: estimate ?: "N/A"}"

        ipAddressText.text = "IP: ${snapshot.ipv4 ?: "N/A"}"
    }
}
