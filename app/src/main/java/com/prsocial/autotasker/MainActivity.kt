package com.prsocial.autotasker

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 17, 23)
    private val panel = Color.rgb(25, 31, 40)
    private val accent = Color.rgb(0, 210, 170)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 36, 24, 24)
            setBackgroundColor(bg)
        }
        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView = TextView(this).apply {
            text = value; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
            setPadding(0, 10, 0, 10)
        }
        root.addView(text("PR.SOCIAL", 14f, accent, true))
        root.addView(text("AUTO TASKER PRO", 27f, Color.WHITE, true))
        root.addView(text("Secure account & task monitor", 14f, Color.LTGRAY))
        val status = TextView(this).apply {
            text = "●  API backend not configured"
            textSize = 15f; setTextColor(Color.rgb(255, 190, 80)); setPadding(16, 18, 16, 18)
            setBackgroundColor(panel)
        }
        root.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24 })
        root.addView(text("Dashboard", 20f, Color.WHITE, true))
        listOf("API connection  —  Not connected", "Linked accounts  —  Not loaded", "Available tasks  —  Not loaded", "Earnings & activity  —  Not loaded").forEach {
            val card = TextView(this).apply {
                text = it; textSize = 15f; setTextColor(Color.WHITE); setPadding(16, 18, 16, 18); setBackgroundColor(panel)
            }
            root.addView(card, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 10 })
        }
        root.addView(text("Background monitor", 18f, Color.WHITE, true))
        val start = Button(this).apply { text = "Start background monitor"; setOnClickListener {
            val intent = Intent(this@MainActivity, MonitorService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
            status.text = "●  Monitor running (backend still required)"
            status.setTextColor(accent)
        } }
        root.addView(start)
        val stop = Button(this).apply { text = "Stop monitor"; setOnClickListener {
            stopService(Intent(this@MainActivity, MonitorService::class.java))
            status.text = "●  Monitor stopped — backend not configured"
            status.setTextColor(Color.rgb(255, 190, 80))
        } }
        root.addView(stop)
        root.addView(text("Setup note: connect a private HTTPS backend before adding your PR.SOCIAL API key. Never put the API key in this app.", 12f, Color.LTGRAY))
        setContentView(root)
    }
}
