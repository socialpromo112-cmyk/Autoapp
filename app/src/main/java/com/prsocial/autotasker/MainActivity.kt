package com.prsocial.autotasker

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private val bg = Color.rgb(13, 17, 23)
    private val panel = Color.rgb(25, 31, 40)
    private val accent = Color.rgb(0, 210, 170)
    private lateinit var status: TextView
    private lateinit var serviceSummary: TextView
    private lateinit var accountsSummary: TextView
    private lateinit var taskList: TextView
    private lateinit var backendInput: EditText\n    private lateinit var accessKeyInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(bg)
        }
        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 9, 0, 9)
            }
        fun card(value: String): TextView = TextView(this).apply {
            text = value
            textSize = 15f
            setTextColor(Color.WHITE)
            setPadding(16, 16, 16, 16)
            setBackgroundColor(panel)
        }

        root.addView(text("PR.SOCIAL", 14f, accent, true))
        root.addView(text("AUTO TASKER PRO", 27f, Color.WHITE, true))
        root.addView(text("Secure account & task monitor", 14f, Color.LTGRAY))
        status = card("●  Backend not connected")
        status.setTextColor(Color.rgb(255, 190, 80))
        root.addView(status, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 14 })

        root.addView(text("Secure backend URL (HTTPS)", 16f, Color.WHITE, true))
        backendInput = EditText(this).apply {
            setSingleLine(true)
            hint = "https://your-service.onrender.com"
            setText(getPreferences(MODE_PRIVATE).getString("backend_url", ""))
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setBackgroundColor(panel)
            setPadding(14, 12, 14, 12)
        }
        root.addView(backendInput, LinearLayout.LayoutParams(-1, -2))
        root.addView(Button(this).apply {
            text = "CONNECT & REFRESH TASKS"
            setOnClickListener { connectAndRefresh() }
        })

        root.addView(text("Dashboard", 20f, Color.WHITE, true))
        serviceSummary = card("Available tasks — Not loaded")
        accountsSummary = card("Linked accounts — Not loaded")
        root.addView(serviceSummary, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })
        root.addView(accountsSummary, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })
        root.addView(text("Available services & tasks", 18f, Color.WHITE, true))
        taskList = card("Connect your secure backend to load the live service list.")
        root.addView(taskList, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })

        root.addView(text("Background monitor", 18f, Color.WHITE, true))
        root.addView(Button(this).apply {
            text = "START BACKGROUND MONITOR"
            setOnClickListener {
                val intent = Intent(this@MainActivity, MonitorService::class.java)
                if (android.os.Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
                status.text = "●  Monitor running — refresh dashboard for current data"
                status.setTextColor(accent)
            }
        })
        root.addView(Button(this).apply {
            text = "STOP MONITOR"
            setOnClickListener {
                stopService(Intent(this@MainActivity, MonitorService::class.java))
                status.text = "●  Monitor stopped"
                status.setTextColor(Color.rgb(255, 190, 80))
            }
        })
        root.addView(text("The PR.SOCIAL API key stays on the backend server. This screen only connects to your HTTPS backend.", 12f, Color.LTGRAY))
        val scroll = ScrollView(this)
        scroll.addView(root)
        setContentView(scroll)
    }

    private fun connectAndRefresh() {
        val base = backendInput.text.toString().trim().trimEnd('/')
        if (!base.startsWith("https://")) {
            status.text = "●  Please enter a valid HTTPS backend URL"
            status.setTextColor(Color.rgb(255, 190, 80))
            return
        }
        val accessKey = accessKeyInput.text.toString().trim()\n        if (accessKey.isBlank()) {\n            status.text = "●  Enter the backend access key first"\n            status.setTextColor(Color.rgb(255, 190, 80))\n            return\n        }\n        getPreferences(MODE_PRIVATE).edit().putString("backend_url", base).putString("app_access_key", accessKey).apply()
        status.text = "●  Connecting securely..."
        status.setTextColor(Color.LTGRAY)
        Thread {
            var connection: HttpURLConnection? = null
            try {
                connection = (URL("$base/api/dashboard").openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 12000
                    readTimeout = 20000
                    setRequestProperty("Accept", "application/json")\n                    setRequestProperty("X-App-Key", accessKey)
                }
                val code = connection.responseCode
                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                val body = stream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                if (code !in 200..299 || !json.optBoolean("ok")) {
                    throw IllegalStateException(json.optString("error", "Backend request failed (HTTP $code)"))
                }
                val services = findArray(json.opt("services"), setOf("services", "data", "items", "results"))
                val accounts = findArray(json.opt("accounts"), setOf("accounts", "data", "items", "results"))
                val lines = ArrayList<String>()
                var availableTotal = 0
                if (services != null) {
                    for (i in 0 until services.length()) {
                        val item = services.optJSONObject(i) ?: continue
                        val name = item.optString("name", "Service " + item.optString("service_id", (i + 1).toString()))
                        val platform = item.optString("platform", "")
                        val action = item.optString("action", "")
                        val available = item.optInt("available", 0)
                        availableTotal += available
                        val reward = item.opt("reward")?.toString()?.takeIf { it != "null" } ?: "—"
                        lines.add("$name  |  $platform")
                        if (action.isNotBlank()) lines.add("Action: $action")
                        lines.add("Available: $available  |  Reward: $reward")
                        lines.add("")
                    }
                }
                val taskText = if (lines.isEmpty()) "No service entries were returned. Check the API response or account permissions." else lines.joinToString("\n").trim()
                val accountCount = accounts?.length() ?: -1
                runOnUiThread {
                    status.text = "●  Connected — live data refreshed"
                    status.setTextColor(accent)
                    serviceSummary.text = "Available tasks: $availableTotal  |  Services: ${services?.length() ?: 0}"
                    accountsSummary.text = if (accountCount >= 0) "Linked accounts: $accountCount" else "Linked accounts: Data returned"
                    taskList.text = taskText
                }
            } catch (e: Exception) {
                runOnUiThread {
                    status.text = "●  Connection error: ${e.message ?: "unknown error"}"
                    status.setTextColor(Color.rgb(255, 190, 80))
                }
            } finally {
                connection?.disconnect()
            }
        }.start()
    }

    private fun findArray(value: Any?, keys: Set<String>): JSONArray? {
        if (value is JSONArray) return value
        if (value is JSONObject) {
            for (key in keys) {
                val candidate = value.opt(key)
                if (candidate is JSONArray) return candidate
            }
            val iterator = value.keys()
            while (iterator.hasNext()) {
                val found = findArray(value.opt(iterator.next()), keys)
                if (found != null) return found
            }
        }
        return null
    }
}
