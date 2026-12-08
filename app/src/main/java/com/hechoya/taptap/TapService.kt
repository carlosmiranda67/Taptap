package com.hechoya.taptap

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Context
import android.graphics.Color
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.TextView
import kotlin.random.Random

/** Toca cerca del centro de la pantalla, solo cuando TikTok está al frente y tú lo iniciaste. */
class TapService : AccessibilityService() {
    companion object {
        var instance: TapService? = null
        val TIKTOK = setOf("com.zhiliaoapp.musically", "com.ss.android.ugc.trill")
    }

    private val h = Handler(Looper.getMainLooper())
    private var running = false
    private var inTikTok = false
    private var boton: TextView? = null

    val activo get() = running

    override fun onServiceConnected() {
        instance = this
        crearBoton()
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val p = e?.packageName?.toString() ?: return
        if (e.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && !p.startsWith("com.hechoya")) {
            inTikTok = p in TIKTOK
            pintar()
        }
    }

    override fun onInterrupt() { detener() }
    override fun onDestroy() { detener(); quitarBoton(); instance = null; super.onDestroy() }

    fun iniciar() { if (running) return; running = true; pintar(); h.post(tick) }
    fun detener() { running = false; h.removeCallbacks(tick); pintar() }

    private val tick = object : Runnable {
        override fun run() {
            if (!running) return
            val t0 = SystemClock.uptimeMillis()
            val porSeg = getSharedPreferences("tap", Context.MODE_PRIVATE).getInt("vel", 10).coerceIn(1, 20)
            val intervalo = 1000L / porSeg
            if (inTikTok) tocar()
            val resto = (intervalo - (SystemClock.uptimeMillis() - t0)).coerceAtLeast(1)
            h.postDelayed(this, resto)
        }
    }

    private fun tocar() {
        val m = resources.displayMetrics
        val x = m.widthPixels * (0.5f + Random.nextFloat() * 0.2f - 0.1f)
        val y = m.heightPixels * (0.5f + Random.nextFloat() * 0.2f - 0.1f)
        val path = Path().apply { moveTo(x, y) }
        val g = GestureDescription.Builder().addStroke(GestureDescription.StrokeDescription(path, 0, 20)).build()
        dispatchGesture(g, null, null)
    }

    private fun crearBoton() {
        if (boton != null) return
        val tv = TextView(this).apply {
            textSize = 15f; setTextColor(Color.WHITE); setPadding(34, 22, 34, 22)
            setBackgroundColor(Color.parseColor("#CC1D4ED8")); gravity = Gravity.CENTER
            setOnClickListener { if (running) detener() else iniciar() }
        }
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE, PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.END; x = 16; y = 260 }
        (getSystemService(WINDOW_SERVICE) as WindowManager).addView(tv, lp)
        boton = tv; pintar()
    }

    private fun quitarBoton() { boton?.let { try { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it) } catch (_: Exception) {} }; boton = null }

    private fun pintar() {
        boton?.text = if (running) (if (inTikTok) "⏸ Detener" else "⏸ Esperando TikTok") else "▶ Iniciar"
    }
}
