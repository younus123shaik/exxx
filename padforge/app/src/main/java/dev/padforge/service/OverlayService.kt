package dev.padforge.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import androidx.core.app.NotificationCompat
import dev.padforge.engine.KeyMapperEngine
import dev.padforge.model.KeymapProfile
import dev.padforge.storage.ProfileRepository
import dev.padforge.ui.overlay.OverlayCanvasView

/**
 * OverlayService
 * Foreground service hosting the floating in-game HUD and mapping canvas.
 */
class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private var overlayCanvas: OverlayCanvasView? = null
    private var floatingHandleView: View? = null
    private lateinit var keyMapperEngine: KeyMapperEngine
    private var activeProfile: KeymapProfile? = null

    companion object {
        const val CHANNEL_ID = "PadForge_Overlay_Channel"
        const val NOTIFICATION_ID = 1001
        const val EXTRA_GAME_PKG = "extra_game_pkg"
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildForegroundNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val gamePkg = intent?.getStringExtra(EXTRA_GAME_PKG) ?: "default_game"
        val repository = ProfileRepository(this)
        activeProfile = repository.loadProfile(gamePkg)

        keyMapperEngine = KeyMapperEngine(activeProfile)

        setupFloatingOverlay()
        return START_STICKY
    }

    private fun setupFloatingOverlay() {
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        // 1. Fullscreen Touch Canvas
        val canvasParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
            PixelFormat.TRANSLUCENT
        )

        activeProfile?.let { profile ->
            overlayCanvas = OverlayCanvasView(this, profile, keyMapperEngine)
            windowManager.addView(overlayCanvas, canvasParams)
        }

        // 2. Floating Pill Toggle Handle
        val pillParams = WindowManager.LayoutParams(
            120, 120,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 20
            y = 300
        }

        val pillButton = ImageButton(this).apply {
            setImageResource(android.R.drawable.ic_menu_preferences)
            setBackgroundColor(android.graphics.Color.parseColor("#B3161B22"))
            setOnClickListener {
                overlayCanvas?.let { canvas ->
                    canvas.isEditMode = !canvas.isEditMode
                }
            }
        }
        floatingHandleView = pillButton
        windowManager.addView(floatingHandleView, pillParams)
    }

    private fun buildForegroundNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("PadForge Active")
            .setContentText("Hardware controller touch mapping is running")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "PadForge Overlay Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        overlayCanvas?.let { windowManager.removeView(it) }
        floatingHandleView?.let { windowManager.removeView(it) }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
