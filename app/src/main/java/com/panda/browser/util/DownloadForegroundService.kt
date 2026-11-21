package com.panda.browser.util

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.panda.browser.MainActivity

/**
 * DownloadForegroundService — Dedicated foreground service for active downloads.
 * Conforms to Android 14–17 FOREGROUND_SERVICE_TYPE_DATA_SYNC specifications.
 * Implements Android 16/17 Live Updates API (requestPromotedOngoing, shortCriticalText, ProgressStyle)
 * for the dynamic pill and status-bar chip.
 */
class DownloadForegroundService : Service() {

    companion object {
        const val CHANNEL_ID = "panda_downloads_live"
        const val CHANNEL_NAME = "Active Downloads"
        const val NOTIFICATION_ID = 9001

        const val ACTION_START_DOWNLOAD = "com.panda.browser.START_DOWNLOAD"
        const val ACTION_UPDATE_PROGRESS = "com.panda.browser.UPDATE_PROGRESS"
        const val ACTION_STOP_SERVICE = "com.panda.browser.STOP_SERVICE"

        const val EXTRA_FILE_NAME = "extra_file_name"
        const val EXTRA_PROGRESS = "extra_progress"
        const val EXTRA_SPEED = "extra_speed"
        const val EXTRA_SIZE = "extra_size"

        fun start(context: Context, fileName: String) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_START_DOWNLOAD
                putExtra(EXTRA_FILE_NAME, fileName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun updateProgress(context: Context, fileName: String, progress: Int, speed: String, sizeText: String) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_UPDATE_PROGRESS
                putExtra(EXTRA_FILE_NAME, fileName)
                putExtra(EXTRA_PROGRESS, progress)
                putExtra(EXTRA_SPEED, speed)
                putExtra(EXTRA_SIZE, sizeText)
            }
            context.startService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, DownloadForegroundService::class.java).apply {
                action = ACTION_STOP_SERVICE
            }
            context.startService(intent)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        initChannel()
    }

    private fun initChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Live Updates on Android 16/17 require IMPORTANCE_DEFAULT channel to qualify for promotion
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows active download progress in status bar and dynamic pill"
                setShowBadge(false)
                enableVibration(false)
                enableLights(false)
                setSound(null, null)
            }
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action ?: return START_NOT_STICKY

        when (action) {
            ACTION_START_DOWNLOAD -> {
                val fileName = intent.getStringExtra(EXTRA_FILE_NAME) ?: "Downloading file"
                val notif = buildOngoingNotification(fileName, 0, "Starting...", "")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    startForeground(
                        NOTIFICATION_ID,
                        notif,
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC
                    )
                } else {
                    startForeground(NOTIFICATION_ID, notif)
                }
            }

            ACTION_UPDATE_PROGRESS -> {
                val fileName = intent.getStringExtra(EXTRA_FILE_NAME) ?: "Downloading"
                val progress = intent.getIntExtra(EXTRA_PROGRESS, 0)
                val speed = intent.getStringExtra(EXTRA_SPEED) ?: ""
                val sizeText = intent.getStringExtra(EXTRA_SIZE) ?: ""
                val notif = buildOngoingNotification(fileName, progress, speed, sizeText)
                try {
                    NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notif)
                } catch (_: SecurityException) {}
            }

            ACTION_STOP_SERVICE -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    stopForeground(STOP_FOREGROUND_REMOVE)
                } else {
                    @Suppress("DEPRECATION")
                    stopForeground(true)
                }
                stopSelf()
            }
        }

        return START_NOT_STICKY
    }

    private fun buildOngoingNotification(
        fileName: String,
        progressPercent: Int,
        speedText: String,
        sizeText: String
    ): Notification {
        val content = if (speedText.isNotBlank()) {
            "$progressPercent% • $speedText • $sizeText"
        } else {
            "$progressPercent%"
        }

        // Tap action: explicit PendingIntent opening in-app Downloads sheet
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(MainActivity.EXTRA_OPEN_DOWNLOADS, true)
        }
        val contentPendingIntent = PendingIntent.getActivity(
            this,
            NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val criticalText = "${progressPercent.coerceIn(0, 100)}%" // Strictly <= 7 chars for Android 16/17 dynamic pill

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_download)
            .setContentTitle(fileName)
            .setContentText(content)
            .setSubText(criticalText)
            .setContentIntent(contentPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setShowWhen(false)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setProgress(100, progressPercent.coerceIn(0, 100), progressPercent <= 0)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        val notif = builder.build()

        // Android 16/17 Live Updates promotion extras & ProgressStyle (API 36+)
        if (Build.VERSION.SDK_INT >= 36) {
            notif.extras.putBoolean("android.requestPromotedOngoing", true)
            notif.extras.putCharSequence("android.shortCriticalText", criticalText)
            try {
                val progressStyle = Notification.ProgressStyle()
                    .setProgress(progressPercent.coerceIn(0, 100))
                val method = Notification.ProgressStyle::class.java.getMethod("buildStyledNotification", Notification::class.java)
                method.invoke(progressStyle, notif)
            } catch (_: Throwable) {}
        }

        return notif
    }
}
