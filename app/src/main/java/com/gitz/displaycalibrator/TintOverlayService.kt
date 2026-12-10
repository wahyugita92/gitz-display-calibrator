package com.gitz.displaycalibrator

import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager

class TintOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var overlay: View? = null

    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            applyTint()
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        registerReceiver(updateReceiver, IntentFilter(ACTION_UPDATE))
        val tintView = View(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        overlay = tintView
        windowManager.addView(tintView, params)
        applyTint()
    }

    private fun applyTint() {
        val view = overlay ?: return
        val alpha = (strength.coerceIn(0, 20) * 2.55f).toInt().coerceIn(0, 51)
        val t = ((warmth - 50) / 50f).coerceIn(-1f, 1f)
        val red = 255
        val green = (255 - 24 * t.coerceAtLeast(0f)).toInt().coerceIn(231, 255)
        val blue = (255 - 105 * t.coerceAtLeast(0f)).toInt().coerceIn(150, 255)
        view.setBackgroundColor(Color.argb(alpha, red, green, blue))
    }

    override fun onDestroy() {
        try { unregisterReceiver(updateReceiver) } catch (_: Exception) {}
        overlay?.let { try { windowManager.removeView(it) } catch (_: Exception) {} }
        overlay = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_UPDATE = "com.gitz.displaycalibrator.UPDATE"
        @Volatile var warmth: Int = 65
        @Volatile var strength: Int = 10
    }
}
