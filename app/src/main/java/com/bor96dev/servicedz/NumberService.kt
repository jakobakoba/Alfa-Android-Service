package com.bor96dev.servicedz

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat.startForeground
import androidx.core.content.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NumberService : Service() {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var counter = 0
    private val notificationManager by lazy {
        getSystemService(NotificationManager::class.java)
    }
    private var job: Job? = null

    override fun onCreate() {
        super.onCreate()
        println("GTA5: Service created")
        createChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification()
        startForeground(this, 1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)

        val prefs = getSharedPreferences("counter", MODE_PRIVATE)
        println("GTA5: Service started with intent: $intent")

        if (intent == null) {
            counter = prefs.getInt("last_value", 0)
        } else {
            counter = intent.getIntExtra("NUMBER", 0)
        }

        if (job == null) {
            job = scope.launch {
                while (true) {
                    delay(1000)
                    counter++
                    prefs.edit { putInt("last_value", counter) }
                    notificationManager.notify(1, createNotification())
                }
            }
        }
        return START_STICKY
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            "CHANNEL_ID",
            "NumberChannel",
            NotificationManager.IMPORTANCE_LOW
        )
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(
            this,
            "CHANNEL_ID"
        )
            .setContentTitle("Счетчик")
            .setContentText("Значение: $counter")
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setSilent(true)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    override fun onBind(p0: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}