package com.example.strictblocker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class DnsFilterVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    @Volatile private var isRunning = false

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundNotification()
        if (!isRunning) {
            isRunning = true
            Thread { runVpnLoop() }.start()
        }
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val channelId = "strict_blocker_vpn"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "StrictBlocker Protection",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
                .setContentTitle("StrictBlocker Active")
                .setContentText("Ivy League & Billionaire Focus Mode Locked")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setContentTitle("StrictBlocker Active")
                .setSmallIcon(android.R.drawable.ic_lock_lock)
                .build()
        }
        startForeground(1, notification)
    }

    private fun runVpnLoop() {
        try {
            val builder = Builder()
                .setSession("StrictBlockerDNS")
                .addAddress("10.0.0.2", 32)
                .addDnsServer("10.0.0.1")
                .addRoute("10.0.0.1", 32)

            vpnInterface = builder.establish() ?: return
            val input = FileInputStream(vpnInterface!!.fileDescriptor)
            val output = FileOutputStream(vpnInterface!!.fileDescriptor)
            val packet = ByteArray(32767)
            val familyDns = InetAddress.getByName("185.228.168.168")

            while (isRunning) {
                val length = input.read(packet)
                if (length > 28) {
                    // Forward UDP DNS payload (after 20-byte IPv4 + 8-byte UDP headers) to CleanBrowsing Family DNS
                    val dnsPayload = packet.copyOfRange(28, length)
                    Thread {
                        try {
                            val socket = DatagramSocket()
                            protect(socket)
                            socket.soTimeout = 3000
                            socket.send(DatagramPacket(dnsPayload, dnsPayload.size, familyDns, 53))
                            val respBuf = ByteArray(4096)
                            val respPacket = DatagramPacket(respBuf, respBuf.size)
                            socket.receive(respPacket)
                            socket.close()

                            val ipResponse = buildUdpIpResponse(packet, respBuf, respPacket.length)
                            synchronized(output) {
                                output.write(ipResponse)
                            }
                        } catch (_: Exception) {}
                    }.start()
                }
            }
        } catch (_: Exception) {
        } finally {
            vpnInterface?.close()
        }
    }

    private fun buildUdpIpResponse(req: ByteArray, dnsResp: ByteArray, dnsLen: Int): ByteArray {
        val totalLen = 28 + dnsLen
        val out = ByteArray(totalLen)
        // IPv4 Header
        out[0] = 0x45
        out[2] = (totalLen shr 8).toByte()
        out[3] = (totalLen and 0xFF).toByte()
        out[8] = 64 // TTL
        out[9] = 17 // UDP
        // Swap Source & Dest IPs
        System.arraycopy(req, 16, out, 12, 4)
        System.arraycopy(req, 12, out, 16, 4)
        // IP Header Checksum
        var sum = 0
        for (i in 0 until 20 step 2) {
            sum += ((out[i].toInt() and 0xFF) shl 8) or (out[i + 1].toInt() and 0xFF)
        }
        while (sum shr 16 != 0) sum = (sum and 0xFFFF) + (sum shr 16)
        val checksum = sum.inv() and 0xFFFF
        out[10] = (checksum shr 8).toByte()
        out[11] = (checksum and 0xFF).toByte()
        // Swap UDP Ports
        out[20] = req[22]; out[21] = req[23]
        out[22] = req[20]; out[23] = req[21]
        val udpLen = 8 + dnsLen
        out[24] = (udpLen shr 8).toByte()
        out[25] = (udpLen and 0xFF).toByte()
        System.arraycopy(dnsResp, 0, out, 28, dnsLen)
        return out
    }

    override fun onDestroy() {
        isRunning = false
        vpnInterface?.close()
        super.onDestroy()
    }
}
