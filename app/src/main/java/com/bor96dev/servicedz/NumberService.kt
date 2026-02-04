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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NumberService : Service() {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var counter = 0
    private val notificationManager by lazy {
        getSystemService(NotificationManager::class.java)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            counter = intent.getIntExtra("NUMBER", 0)
        }
        createChannel()
        val notification = createNotification()
        startForeground(this, 1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)

        scope.launch {
            while (true) {
                delay(1000)
                counter++
                notificationManager.notify(1, createNotification())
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
            .setSilent(true)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .build()
    }

    override fun onBind(p0: Intent?): IBinder? {
        TODO("Not yet implemented")
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}