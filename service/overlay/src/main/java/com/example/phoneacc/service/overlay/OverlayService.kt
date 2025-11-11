package com.example.phoneacc.service.overlay

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import androidx.compose.ui.platform.ComposeView
import androidx.core.app.NotificationCompat
import com.example.phoneacc.core.design.PhoneAccTheme
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class OverlayService : Service() {

    private val windowManager by lazy { getSystemService(WindowManager::class.java) }
    private var composeView: ComposeView? = null

    private val _micClicks = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val micClicks = _micClicks.asSharedFlow()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForegroundService()
        showOverlay()
    }

    override fun onDestroy() {
        removeOverlay()
        super.onDestroy()
    }

    private fun startForegroundService() {
        val channelId = "overlay"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.getNotificationChannel(channelId) == null) {
            manager.createNotificationChannel(NotificationChannel(channelId, "Overlay", NotificationManager.IMPORTANCE_MIN))
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("PhoneAcc")
            .setContentText("Overlay active")
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .build()
        startForeground(1, notification)
    }

    private fun showOverlay() {
        if (composeView != null) return
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 48
            y = 200
        }
        composeView = ComposeView(this).apply {
            setContent {
                PhoneAccTheme {
                    OverlayView(onMicClicked = { _micClicks.tryEmit(Unit) })
                }
            }
        }
        windowManager?.addView(composeView, params)
    }

    private fun removeOverlay() {
        composeView?.let { windowManager?.removeView(it) }
        composeView = null
        stopForeground(STOP_FOREGROUND_REMOVE)
    }
}
