package com.example.systemmonitor

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment

class WifiFragment : Fragment() {

    private lateinit var wifiSsidText: TextView
    private lateinit var wifiSpeedText: TextView
    private lateinit var wifiManager: WifiManager
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var wifiIpAddressText: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_wifi, container, false)
        wifiIpAddressText = view.findViewById(R.id.wifiIpAddressText)
        wifiSsidText = view.findViewById(R.id.wifiSsidText)
        wifiSpeedText = view.findViewById(R.id.wifiSpeedText)
        wifiManager =
            requireActivity().applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        return view
        wifiIpAddressText = view.findViewById(R.id.wifiIpAddressText)
    }

    private val updateRunnable = object : Runnable {
        override fun run() {
            updateWifiInfo()
            handler.postDelayed(this, 2000) // Update every 2 seconds
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun updateWifiInfo() {
        val info = wifiManager.connectionInfo
        val ssid = if (info.ssid.startsWith("<")) "Not Connected" else info.ssid.replace("\"", "")
        val speed = info.linkSpeed // Mbps


        val ipAddressInt = info.ipAddress

        val ipAddress = if (ipAddressInt == 0) {
            "N/A"
        } else {
            String.format(
                "%d.%d.%d.%d",
                (ipAddressInt and 0xff),
                (ipAddressInt shr 8 and 0xff),
                (ipAddressInt shr 16 and 0xff),
                (ipAddressInt shr 24 and 0xff)
            )
        }

        wifiSsidText.text = "Network state: $ssid"
        wifiSpeedText.text = "Connection Speed: $speed Mbps"
        wifiIpAddressText.text = "IP: $ipAddress"
    }
}
