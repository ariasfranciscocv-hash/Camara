package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.core.app.NotificationCompat
import java.io.File

class MonitoringService : Service() {

    private var wakeLock: PowerManager.WakeLock? = null
    private var batteryReceiver: BroadcastReceiver? = null
    private var isVideoAllowed = true

    companion object {
        const val CHANNEL_ID = "TecladoMonitoringChannel"
        const val NOTIFICATION_ID = 999
        var isRunning = false
            private set
        var currentBatteryLevel = 100
            private set
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        acquireWakeLock()
        registerBatteryReceiver()
        startForeground(NOTIFICATION_ID, buildNotification("Teclado Active"))
        isRunning = true
        Log.d("MonitoringService", "Service started")
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == "STOP_SERVICE") {
            stopSelf()
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Teclado Service",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Background streaming and monitoring"
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Teclado")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .build()
    }

    private fun acquireWakeLock() {
        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Teclado::WedgeLock").apply {
            acquire(10 * 60 * 60 * 1000L) // 10 hours max
        }
    }

    private fun registerBatteryReceiver() {
        batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                intent?.let {
                    val level = it.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                    val scale = it.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                    if (level >= 0 && scale > 0) {
                        currentBatteryLevel = (level * 100) / scale
                        // Battery threshold < 15%
                        isVideoAllowed = currentBatteryLevel > 15
                        Log.d("MonitoringService", "Battery level: $currentBatteryLevel%, Video allowed: $isVideoAllowed")
                    }
                }
            }
        }
        registerReceiver(batteryReceiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
    }

    fun getPrivateStorageDir(subDir: String): File {
        val dir = File(getExternalFilesDir(null), subDir)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    fun checkStorageLimit(): Boolean {
        val rootDir = getExternalFilesDir(null) ?: return false
        val totalSize = rootDir.walkTopDown().sumOf { it.length() }
        val maxBytes = 50L * 1024L * 1024L * 1024L // 50 GB limit
        return totalSize < maxBytes
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        try {
            batteryReceiver?.let { unregisterReceiver(it) }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        try {
            wakeLock?.let {
                if (it.isHeld) it.release()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        Log.d("MonitoringService", "Service destroyed")
    }
}
