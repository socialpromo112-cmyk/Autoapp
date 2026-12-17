package com.prsocial.autotasker

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

class MonitorService : Service() {
    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("prsocial_monitor", "PR.SOCIAL monitor", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "prsocial_monitor") else Notification.Builder(this)
        notification.setContentTitle("PR.SOCIAL Auto Tasker Pro")
            .setContentText("Background monitor active — waiting for secure backend")
            .setSmallIcon(android.R.drawable.ic_popup_sync)
            .setOngoing(true)
        startForeground(1001, notification.build())
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null
}
