package com.example.blocking

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import java.io.FileInputStream
import java.io.FileOutputStream
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Local DNS-intercepting VPN service.
 * Only routes the virtual DNS IP (10.111.222.2/32) through TUN so normal browsing stays at full
 * speed while blocked domains/keywords receive an instant NXDOMAIN response system-wide.
 */
class ClarityVpnService : VpnService() {

    private var vpnInterface: ParcelFileDescriptor? = null
    private val running = AtomicBoolean(false)
    private var workerThread: Thread? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }
        BlockRuleEngine.loadSnapshotAsync(applicationContext)
        startForegroundSafe()
        startVpn()
        return START_STICKY
    }

    private fun startForegroundSafe() {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Clarity Guard Website Shield",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "ক্ষতিকর ওয়েবসাইট ও ডোমেইন ফিল্টারিং চালু রাখে"
            }
            nm.createNotificationChannel(channel)
        }
        val pi = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("Clarity Guard সুরক্ষা চালু")
            .setContentText("ওয়েবসাইট ও কিওয়ার্ড DNS ফিল্টারিং সক্রিয় আছে")
            .setContentIntent(pi)
            .setOngoing(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(NOTIF_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else {
            startForeground(NOTIF_ID, notification)
        }
    }

    private fun startVpn() {
        if (running.get()) return
        val builder = Builder()
            .setSession("Clarity Guard DNS Shield")
            .setMtu(1500)
            .addAddress(VPN_ADDRESS, 32)
            .addDnsServer(VIRTUAL_DNS_IP)
            .addRoute(VIRTUAL_DNS_IP, 32)

        runCatching { builder.addDisallowedApplication(packageName) }

        val pfd = runCatching { builder.establish() }.getOrNull() ?: run {
            stopVpn()
            return
        }
        vpnInterface = pfd
        running.set(true)
        BlockRuleEngine.setVpnRunning(true)

        workerThread = Thread({ runDnsLoop(pfd) }, "ClarityDnsLoop").apply { start() }
    }

    private fun runDnsLoop(pfd: ParcelFileDescriptor) {
        val input = FileInputStream(pfd.fileDescriptor)
        val output = FileOutputStream(pfd.fileDescriptor)
        val buffer = ByteArray(2048)

        while (running.get()) {
            val length = try {
                input.read(buffer)
            } catch (_: Exception) {
                break
            }
            if (length <= 0) continue

            // Verify IPv4 (version 4) and UDP (protocol 17)
            val version = (buffer[0].toInt() ushr 4) and 0x0F
            if (version != 4 || length < 28) continue
            val ipHeaderLen = (buffer[0].toInt() and 0x0F) * 4
            val protocol = buffer[9].toInt() and 0xFF
            if (protocol != 17 || length < ipHeaderLen + 8) continue

            val srcIp = buffer.copyOfRange(12, 16)
            val dstIp = buffer.copyOfRange(16, 20)
            val srcPort = ((buffer[ipHeaderLen].toInt() and 0xFF) shl 8) or (buffer[ipHeaderLen + 1].toInt() and 0xFF)
            val dstPort = ((buffer[ipHeaderLen + 2].toInt() and 0xFF) shl 8) or (buffer[ipHeaderLen + 3].toInt() and 0xFF)
            if (dstPort != 53) continue

            val dnsStart = ipHeaderLen + 8
            val dnsLen = length - dnsStart
            if (dnsLen < 12) continue
            val dnsQuery = buffer.copyOfRange(dnsStart, dnsStart + dnsLen)

            val queriedDomain = parseDnsQueryName(dnsQuery)
            val dnsResponse = if (queriedDomain != null && BlockRuleEngine.checkDomainBlockReason(queriedDomain) != null) {
                BlockRuleEngine.recordBlockedAttempt()
                buildNxDomainResponse(dnsQuery)
            } else {
                forwardDnsQuery(dnsQuery)
            }

            if (dnsResponse != null) {
                val responsePacket = buildIpv4UdpPacket(
                    srcIp = dstIp,
                    dstIp = srcIp,
                    srcPort = dstPort,
                    dstPort = srcPort,
                    payload = dnsResponse,
                )
                try {
                    output.write(responsePacket)
                    output.flush()
                } catch (_: Exception) {
                    break
                }
            }
        }
    }

    private fun forwardDnsQuery(query: ByteArray): ByteArray? {
        val upstreamServers = listOf("8.8.8.8", "1.1.1.1")
        for (server in upstreamServers) {
            var socket: DatagramSocket? = null
            try {
                socket = DatagramSocket()
                protect(socket)
                socket.soTimeout = 2500
                val addr = InetAddress.getByName(server)
                socket.send(DatagramPacket(query, query.size, addr, 53))
                val respBuf = ByteArray(1500)
                val respPacket = DatagramPacket(respBuf, respBuf.size)
                socket.receive(respPacket)
                return respBuf.copyOfRange(0, respPacket.length)
            } catch (_: Exception) {
                // Try next upstream DNS
            } finally {
                socket?.close()
            }
        }
        return null
    }

    private fun parseDnsQueryName(dns: ByteArray): String? {
        var pos = 12
        val labels = mutableListOf<String>()
        while (pos < dns.size) {
            val len = dns[pos].toInt() and 0xFF
            if (len == 0) break
            if (len and 0xC0 == 0xC0 || pos + 1 + len > dns.size) return null
            labels.add(String(dns, pos + 1, len, Charsets.US_ASCII))
            pos += 1 + len
        }
        return if (labels.isEmpty()) null else labels.joinToString(".")
    }

    /**
     * Constructs a valid DNS NXDOMAIN (RCODE=3) packet echoing the original question section.
     */
    private fun buildNxDomainResponse(query: ByteArray): ByteArray {
        val resp = query.copyOf()
        // QR=1 (response), preserve RD bit, RCODE=3 (NXDOMAIN)
        resp[2] = ((query[2].toInt() and 0x01) or 0x80).toByte()
        resp[3] = 0x83.toByte()
        // ANCOUNT = 0, NSCOUNT = 0, ARCOUNT = 0
        resp[6] = 0; resp[7] = 0
        resp[8] = 0; resp[9] = 0
        resp[10] = 0; resp[11] = 0
        return resp
    }

    private fun buildIpv4UdpPacket(
        srcIp: ByteArray,
        dstIp: ByteArray,
        srcPort: Int,
        dstPort: Int,
        payload: ByteArray,
    ): ByteArray {
        val ipHeaderLen = 20
        val udpLen = 8 + payload.size
        val totalLen = ipHeaderLen + udpLen
        val packet = ByteArray(totalLen)
        val bb = ByteBuffer.wrap(packet)

        // IPv4 header
        bb.put(0x45.toByte()) // Version 4, IHL 5
        bb.put(0.toByte())    // TOS
        bb.putShort(totalLen.toShort())
        bb.putShort(0.toShort()) // Identification
        bb.putShort(0.toShort()) // Flags + Offset
        bb.put(64.toByte())      // TTL
        bb.put(17.toByte())      // Protocol UDP
        bb.putShort(0.toShort()) // Header checksum placeholder
        bb.put(srcIp)
        bb.put(dstIp)

        // Compute IPv4 header checksum
        val ipChecksum = computeChecksum(packet, 0, ipHeaderLen)
        packet[10] = ((ipChecksum ushr 8) and 0xFF).toByte()
        packet[11] = (ipChecksum and 0xFF).toByte()

        // UDP header
        bb.putShort(srcPort.toShort())
        bb.putShort(dstPort.toShort())
        bb.putShort(udpLen.toShort())
        bb.putShort(0.toShort()) // Checksum 0 (valid/optional for IPv4 UDP)
        bb.put(payload)
        return packet
    }

    private fun computeChecksum(data: ByteArray, offset: Int, length: Int): Int {
        var sum = 0
        var i = offset
        while (i < offset + length - 1) {
            val word = ((data[i].toInt() and 0xFF) shl 8) or (data[i + 1].toInt() and 0xFF)
            sum += word
            i += 2
        }
        while (sum ushr 16 != 0) {
            sum = (sum and 0xFFFF) + (sum ushr 16)
        }
        return sum.inv() and 0xFFFF
    }

    private fun stopVpn() {
        running.set(false)
        BlockRuleEngine.setVpnRunning(false)
        runCatching { vpnInterface?.close() }
        vpnInterface = null
        workerThread = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onRevoke() {
        stopVpn()
        super.onRevoke()
    }

    override fun onDestroy() {
        stopVpn()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.example.blocking.VPN_START"
        const val ACTION_STOP = "com.example.blocking.VPN_STOP"
        private const val VPN_ADDRESS = "10.111.222.1"
        private const val VIRTUAL_DNS_IP = "10.111.222.2"
        private const val CHANNEL_ID = "clarity_guard_vpn_channel"
        private const val NOTIF_ID = 4070
    }
}
