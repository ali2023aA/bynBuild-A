package com.arabscore.board

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.FrameLayout
import org.json.JSONObject

class OverlayService : Service() {
    private val windows = mutableListOf<View>()
    private val wm by lazy { getSystemService(WINDOW_SERVICE) as WindowManager }
    private var config = "{}"

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "stop") { stopSelf(); return START_NOT_STICKY }
        notifyRunning()
        config = intent?.getStringExtra("config") ?: config
        show()
        return START_REDELIVER_INTENT
    }

    private fun notifyRunning() {
        val builder = if (Build.VERSION.SDK_INT >= 26) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel("board", "السكوربورد", NotificationManager.IMPORTANCE_LOW))
            Notification.Builder(this, "board")
        } else @Suppress("DEPRECATION") Notification.Builder(this)
        val stop = PendingIntent.getService(this, 0,
            Intent(this, OverlayService::class.java).setAction("stop"), PendingIntent.FLAG_IMMUTABLE)
        @Suppress("DEPRECATION")
        builder.setSmallIcon(R.drawable.icon).setContentTitle("السكوربورد يعمل")
            .addAction(0, "إيقاف", stop)
        startForeground(1, builder.build())
    }

    private fun show() {
        clear()
        val c = JSONObject(config)
        val dm = resources.displayMetrics
        val screenW = dm.widthPixels / dm.density
        val screenH = dm.heightPixels / dm.density
        // the board is about 42% of the long screen edge at size 1, never wider than the screen
        val scale = minOf(maxOf(screenW, screenH) * 0.42f / 600f * c.optDouble("scale", 1.0).toFloat(), screenW / 600f)
        c.put("scale", scale.toDouble())
        // x and y are percentages of the screen
        add("score.html", c, 600, 92, scale, c.optDouble("x", 5.0), c.optDouble("y", 6.0))
        if (c.optString("stats") != "off") add("stats.html", c, 360, 200, scale, 5.0, 62.0)
    }

    @SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
    private fun add(page: String, c: JSONObject, w: Int, h: Int, scale: Float, xPct: Double, yPct: Double) {
        val dm = resources.displayMetrics
        val box = FrameLayout(this)
        val web = WebView(this)
        val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
        val width = (w * scale * dm.density).toInt()
        val height = (h * scale * dm.density).toInt()
        val lp = WindowManager.LayoutParams(width, height, type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT)
        lp.gravity = Gravity.TOP or Gravity.LEFT
        lp.x = (dm.widthPixels * xPct / 100).toInt()
        lp.y = (dm.heightPixels * yPct / 100).toInt()

        web.setBackgroundColor(Color.TRANSPARENT)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        @Suppress("DEPRECATION")
        web.settings.allowUniversalAccessFromFileURLs = true
        web.addJavascriptInterface(object {
            @JavascriptInterface fun config() = c.toString()
            @JavascriptInterface fun visible(v: Boolean) {
                box.post { box.visibility = if (v) View.VISIBLE else View.INVISIBLE }
            }
        }, "Android")

        var downX = 0f; var downY = 0f; var startX = 0; var startY = 0
        web.setOnTouchListener { _, e ->
            if (e.action == MotionEvent.ACTION_DOWN) {
                downX = e.rawX; downY = e.rawY; startX = lp.x; startY = lp.y
            } else if (e.action == MotionEvent.ACTION_MOVE && box.isAttachedToWindow) {
                lp.x = startX + (e.rawX - downX).toInt()
                lp.y = startY + (e.rawY - downY).toInt()
                wm.updateViewLayout(box, lp)
            }
            true
        }
        web.loadUrl("file:///android_asset/$page")
        box.addView(web)
        wm.addView(box, lp)
        windows.add(box)
    }

    private fun clear() {
        windows.forEach {
            wm.removeView(it)
            ((it as FrameLayout).getChildAt(0) as WebView).destroy()
        }
        windows.clear()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (windows.isNotEmpty()) show()
    }

    override fun onDestroy() { clear(); super.onDestroy() }
}
