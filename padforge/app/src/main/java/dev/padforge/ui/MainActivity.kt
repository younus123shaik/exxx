package dev.padforge.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import dev.padforge.input.HardwareInputManager
import dev.padforge.model.ConnectedDevice
import dev.padforge.service.OverlayService
import dev.padforge.service.ShizukuTouchBridge

class MainActivity : AppCompatActivity(), ShizukuTouchBridge.ActivationListener, HardwareInputManager.DeviceChangeListener {

    private lateinit var statusText: TextView
    private lateinit var deviceText: TextView
    private lateinit var activateButton: Button
    private lateinit var launchOverlayButton: Button
    private lateinit var inputManager: HardwareInputManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Simple layout setup programmatically or with layout inflater
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setPadding(48, 80, 48, 48)
            setBackgroundColor(android.graphics.Color.parseColor("#0E1117"))
        }

        val title = TextView(this).apply {
            text = "PadForge Gamepad Mapper"
            textSize = 24f
            setTextColor(android.graphics.Color.parseColor("#F0F6FC"))
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 0, 0, 32)
        }
        layout.addView(title)

        statusText = TextView(this).apply {
            text = "Status: Checking Shizuku..."
            textSize = 16f
            setTextColor(android.graphics.Color.parseColor("#8B949E"))
            setPadding(0, 0, 0, 24)
        }
        layout.addView(statusText)

        deviceText = TextView(this).apply {
            text = "Connected: No gamepad detected"
            textSize = 16f
            setTextColor(android.graphics.Color.parseColor("#8B949E"))
            setPadding(0, 0, 0, 48)
        }
        layout.addView(deviceText)

        activateButton = Button(this).apply {
            text = "Authorize Shizuku Touch"
            setBackgroundColor(android.graphics.Color.parseColor("#161B22"))
            setTextColor(android.graphics.Color.parseColor("#58A6FF"))
            setOnClickListener {
                ShizukuTouchBridge.requestPermission(101)
            }
        }
        layout.addView(activateButton)

        launchOverlayButton = Button(this).apply {
            text = "Start In-Game Mapping Overlay"
            setBackgroundColor(android.graphics.Color.parseColor("#58A6FF"))
            setTextColor(android.graphics.Color.parseColor("#0D1117"))
            setOnClickListener {
                checkOverlayPermissionAndStart()
            }
        }
        layout.addView(launchOverlayButton)

        setContentView(layout)

        // Initialize Shizuku Bridge and Hardware listener
        ShizukuTouchBridge.setActivationListener(this)
        ShizukuTouchBridge.init()

        inputManager = HardwareInputManager(this)
        inputManager.listener = this
    }

    private fun checkOverlayPermissionAndStart() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
            Toast.makeText(this, "Please grant Overlay Permission", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, OverlayService::class.java).apply {
            putExtra(OverlayService.EXTRA_GAME_PKG, "com.example.game")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        Toast.makeText(this, "PadForge Overlay Started!", Toast.LENGTH_SHORT).show()
    }

    override fun onStatusChanged(isActivated: Boolean, message: String) {
        runOnUiThread {
            statusText.text = "Status: $message"
            statusText.setTextColor(
                if (isActivated) android.graphics.Color.parseColor("#3FB950")
                else android.graphics.Color.parseColor("#F85149")
            )
        }
    }

    override fun onDevicesUpdated(devices: List<ConnectedDevice>) {
        runOnUiThread {
            if (devices.isEmpty()) {
                deviceText.text = "Connected: No gamepad detected"
            } else {
                val names = devices.joinToString { it.name }
                deviceText.text = "Connected: $names"
                deviceText.setTextColor(android.graphics.Color.parseColor("#3FB950"))
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        inputManager.destroy()
        ShizukuTouchBridge.setActivationListener(null)
    }
}
