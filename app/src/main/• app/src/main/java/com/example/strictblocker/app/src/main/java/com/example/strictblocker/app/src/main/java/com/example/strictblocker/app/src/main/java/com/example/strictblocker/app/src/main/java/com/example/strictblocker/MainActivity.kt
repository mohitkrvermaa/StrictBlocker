package com.example.strictblocker

import android.app.Activity
import android.app.admin.DevicePolicyManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.VpnService
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#0D1117"))
            setPadding(48, 48, 48, 48)
        }

        val title = TextView(this).apply {
            text = "StrictBlocker Setup"
            textSize = 26f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 24)
        }

        statusText = TextView(this).apply {
            textSize = 15f
            setTextColor(Color.parseColor("#58A6FF"))
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 48)
        }

        val btnAccessibility = Button(this).apply {
            text = "1. Enable Motivation Screen Detector"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val btnVpn = Button(this).apply {
            text = "2. Start DNS Blocker VPN"
            setOnClickListener {
                val vpnIntent = VpnService.prepare(this@MainActivity)
                if (vpnIntent != null) {
                    startActivityForResult(vpnIntent, 100)
                } else {
                    startService(Intent(this@MainActivity, DnsFilterVpnService::class.java))
                    Toast.makeText(this@MainActivity, "DNS Filter Running!", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val btnLock = Button(this).apply {
            text = "3. ACTIVATE PERMANENT LOCK"
            setBackgroundColor(Color.parseColor("#DA3633"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
                if (dpm.isDeviceOwnerApp(packageName)) {
                    MyDeviceAdminReceiver.lockDownDevice(this@MainActivity)
                    updateStatus()
                    Toast.makeText(this@MainActivity, "LOCKED PERMANENTLY!", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this@MainActivity, "Run ADB Device Owner command first!", Toast.LENGTH_LONG).show()
                }
            }
        }

        layout.addView(title)
        layout.addView(statusText)
        layout.addView(btnAccessibility)
        layout.addView(btnVpn)
        layout.addView(btnLock)
        setContentView(layout)
    }

    override fun onResume() {
        super.onResume()
        updateStatus()
    }

    private fun updateStatus() {
        val dpm = getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
        val isOwner = dpm.isDeviceOwnerApp(packageName)
        statusText.text = if (isOwner) {
            "STATUS: DEVICE OWNER ACTIVE (UNBREAKABLE LOCK READY)"
        } else {
            "STATUS: Waiting for ADB Device Owner command"
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == Activity.RESULT_OK) {
            startService(Intent(this, DnsFilterVpnService::class.java))
        }
    }
}
