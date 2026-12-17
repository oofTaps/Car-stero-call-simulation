package com.example.callbridge

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.os.IBinder

class BridgeService : Service() {

    private lateinit var am: AudioManager

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("bridge", "Bridge", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, "bridge")
            .setContentTitle("Call audio link active")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
        startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)

        am = getSystemService(AudioManager::class.java)
        val sco = am.availableCommunicationDevices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BLUETOOTH_SCO }
        if (sco == null) { stopSelf(); return START_NOT_STICKY }

        am.mode = AudioManager.MODE_IN_COMMUNICATION
        am.setCommunicationDevice(sco)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        if (::am.isInitialized) {
            am.clearCommunicationDevice()
            am.mode = AudioManager.MODE_NORMAL
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
