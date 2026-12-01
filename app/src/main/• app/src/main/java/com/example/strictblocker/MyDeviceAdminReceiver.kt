package com.example.strictblocker

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.os.UserManager

class MyDeviceAdminReceiver : DeviceAdminReceiver() {
    companion object {
        fun lockDownDevice(context: Context) {
            val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
            val admin = ComponentName(context, MyDeviceAdminReceiver::class.java)

            if (dpm.isDeviceOwnerApp(context.packageName)) {
                // Force VPN always-on with internet kill-switch
                dpm.setAlwaysOnVpnPackage(admin, context.packageName, true)
                // Prevent creating secondary/guest accounts to bypass the filter
                dpm.addUserRestriction(admin, UserManager.DISALLOW_ADD_USER)
                // Keep Accessibility Service locked on
                dpm.setPermittedAccessibilityServices(admin, listOf(context.packageName))
            }
        }
    }
}
