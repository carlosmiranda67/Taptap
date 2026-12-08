package com.hechoya.taptap

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    private lateinit var estado: TextView
    private lateinit var vel: TextView

    private fun boton(t: String, fondo: String, txt: String = "#FFFFFF", f: () -> Unit) = Button(this).apply {
        text = t; isAllCaps = false; textSize = 16f; setTextColor(Color.parseColor(txt))
        setBackgroundColor(Color.parseColor(fondo)); setOnClickListener { f(); refrescar() }
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = getSharedPreferences("tap", Context.MODE_PRIVATE)
        val col = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 80, 48, 48); setBackgroundColor(Color.parseColor("#F4F6FB")) }
        col.addView(TextView(this).apply { text = "HechoYa Tap Tap"; textSize = 28f; setTextColor(Color.parseColor("#1E3A8A")); setTypeface(null, android.graphics.Typeface.BOLD) })
        col.addView(TextView(this).apply { text = "Toques a tu ritmo para TikTok"; textSize = 15f; setTextColor(Color.GRAY); setPadding(0, 4, 0, 32) })
        estado = TextView(this).apply { textSize = 16f; setTextColor(Color.parseColor("#0F172A")); setPadding(0, 0, 0, 24) }
        col.addView(estado)
        col.addView(boton("Abrir accesibilidad", "#DBEAFE", "#1E40AF") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        vel = TextView(this).apply { textSize = 22f; setTextColor(Color.parseColor("#1D4ED8")); setPadding(0, 40, 0, 8) }
        col.addView(vel)
        val sb = SeekBar(this).apply {
            max = 19; progress = p.getInt("vel", 10) - 1
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, v: Int, u: Boolean) { p.edit().putInt("vel", v + 1).apply(); refrescar() }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        col.addView(sb)
        col.addView(TextView(this).apply { text = "La velocidad real depende de tu teléfono."; textSize = 13f; setTextColor(Color.GRAY); setPadding(0, 8, 0, 24) })
        col.addView(boton("Iniciar toques", "#1D4ED8") { TapService.instance?.iniciar() })
        col.addView(boton("Detener", "#FEE2E2", "#B91C1C") { TapService.instance?.detener() })
        col.addView(TextView(this).apply {
            text = "1. Activa HechoYa Tap Tap en Accesibilidad.\n2. Elige la velocidad y toca Iniciar.\n3. Abre TikTok. Usa el botón azul flotante para iniciar o detener.\n\nSolo toca cuando TikTok está abierto, cerca del centro de la pantalla. Puede activar controles o enlaces: detenlo antes de navegar. Úsalo con moderación: TikTok puede limitar cuentas con actividad automática."
            textSize = 13f; setTextColor(Color.GRAY); setPadding(0, 32, 0, 0)
        })
        setContentView(ScrollView(this).apply { addView(col) })
    }

    override fun onResume() { super.onResume(); refrescar() }

    private fun refrescar() {
        val s = TapService.instance
        estado.text = when { s == null -> "Accesibilidad apagada. Actívala para poder tocar."; s.activo -> "Tocando mientras TikTok esté abierto."; else -> "Accesibilidad activada. Toques detenidos." }
        vel.text = "${getSharedPreferences("tap", Context.MODE_PRIVATE).getInt("vel", 10)} toques / segundo"
    }
}
