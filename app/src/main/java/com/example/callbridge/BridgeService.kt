package com.example.callbridge

import android.app.*
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.*
import android.os.IBinder

class BridgeService : Service() {

    private lateinit var am: AudioManager
    private var track: AudioTrack? = null
    private var worker: Thread? = null
    @Volatile private var running = false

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

        // Silent call-audio stream that keeps the link from timing out.
        val rate = 16000
        val min = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(rate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(min * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track?.setPreferredDevice(sco)
        track?.play()

        running = true
        worker = Thread {
            val silence = ShortArray(min)
            while (running) track?.write(silence, 0, silence.size)
        }.also { it.start() }

        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = false
        worker?.join(500)
        track?.stop(); track?.release()
        if (::am.isInitialized) {
            am.clearCommunicationDevice()
            am.mode = AudioManager.MODE_NORMAL
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
