package com.example.callbridge

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestPermissions(
            arrayOf(
                Manifest.permission.BLUETOOTH_CONNECT,
                Manifest.permission.POST_NOTIFICATIONS
            ), 1
        )
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }
        layout.addView(TextView(this).apply {
            text = "1. Connect your phone to the car stereo over Bluetooth.\n" +
                "2. Tap Start.\n" +
                "3. Play music in any app."
            textSize = 16f
        })
        layout.addView(Button(this).apply {
            text = "Start"
            setOnClickListener {
                startForegroundService(Intent(this@MainActivity, BridgeService::class.java))
            }
        })
        layout.addView(Button(this).apply {
            text = "Stop"
            setOnClickListener { stopService(Intent(this@MainActivity, BridgeService::class.java)) }
        })
        setContentView(layout)
    }
}
