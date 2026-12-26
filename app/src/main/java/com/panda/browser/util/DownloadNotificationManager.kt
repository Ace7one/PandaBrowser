package com.panda.browser.util

import android.app.DownloadManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.panda.browser.MainActivity
import com.panda.browser.ui.theme.ActiveDownloadStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Manages native ongoing progress notifications and live activity indicators for active downloads.
 * Implements Exponential Moving Average (EMA) speed smoothing and zero-lock IPC polling off the main thread.
 * Consolidates notifications onto single shared Notification ID to eliminate duplicate status bar cards.
 */
object DownloadNotificationManager {

    private const val CHANNEL_ID = "panda_downloads_live"
    private const val CHANNEL_NAME = "Active Downloads"

    private val trackingJobs = ConcurrentHashMap<Long, Job>()
    private val scope = CoroutineScope(Dispatchers.IO + Job())

    private val _liveStatsMap = MutableStateFlow<Map<Long, ActiveDownloadStats>>(emptyMap())
    val liveStatsMap: StateFlow<Map<Long, ActiveDownloadStats>> = _liveStatsMap.asStateFlow()

    fun updateCustomDownloadStats(id: Long, stats: ActiveDownloadStats?) {
        _liveStatsMap.value = _liveStatsMap.value.toMutableMap().apply {
            if (stats != null) put(id, stats) else remove(id)
        }
    }

    fun initChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Shows live download progress and speed"
                setShowBadge(false)
                enableVibration(false)
                enableLights(false)
                setSound(null, null)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            nm?.createNotificationChannel(channel)
        }
    }

    fun trackDownload(
        context: Context,
        downloadId: Long,
        fileName: String,
        initialTotalBytes: Long
    ) {
        initChannel(context)
        if (trackingJobs.containsKey(downloadId)) return

        val appContext = context.applicationContext
        val dm = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return
        val notifManager = NotificationManagerCompat.from(appContext)

        val job = scope.launch {
            var lastBytes = 0L
            var lastTime = System.currentTimeMillis()
            var smoothedSpeed = 0L

            while (isActive) {
                delay(1200)

                val query = DownloadManager.Query().setFilterById(downloadId)
                val cursor = try {
                    dm.query(query)
                } catch (_: Exception) {
                    null
                }

                if (cursor == null || !cursor.moveToFirst()) {
                    cursor?.close()
                    break
                }

                val bytesCol = cursor.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                val totalCol = cursor.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                val statusCol = cursor.getColumnIndex(DownloadManager.COLUMN_STATUS)

                val bytes = if (bytesCol >= 0) cursor.getLong(bytesCol) else 0L
                val total = if (totalCol >= 0) cursor.getLong(totalCol).takeIf { it > 0 } ?: initialTotalBytes else initialTotalBytes
                val status = if (statusCol >= 0) cursor.getInt(statusCol) else 0
                cursor.close()

                val now = System.currentTimeMillis()
                val deltaSec = (now - lastTime).coerceAtLeast(1) / 1000.0
                lastTime = now

                val deltaBytes = (bytes - lastBytes).coerceAtLeast(0)
                lastBytes = bytes

                val rawSpeed = if (deltaBytes > 0) (deltaBytes / deltaSec).toLong() else 0L
                smoothedSpeed = if (rawSpeed > 0) {
                    if (smoothedSpeed > 0) (smoothedSpeed * 0.6 + rawSpeed * 0.4).toLong() else rawSpeed
                } else {
                    (smoothedSpeed * 0.65).toLong()
                }

                val stats = ActiveDownloadStats(
                    downloadedBytes = bytes,
                    totalBytes = total,
                    speedBps = smoothedSpeed,
                    isRunning = status == DownloadManager.STATUS_RUNNING,
                    isSuccessful = status == DownloadManager.STATUS_SUCCESSFUL
                )
                _liveStatsMap.value = _liveStatsMap.value.toMutableMap().apply { put(downloadId, stats) }

                if (status == DownloadManager.STATUS_SUCCESSFUL) {
                    DownloadForegroundService.stop(appContext)

                    val openDownloadsIntent = Intent(appContext, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                        putExtra(MainActivity.EXTRA_OPEN_DOWNLOADS, true)
                    }
                    val pendingIntent = PendingIntent.getActivity(
                        appContext,
                        DownloadForegroundService.NOTIFICATION_ID,
                        openDownloadsIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
                    )

                    val doneNotif = NotificationCompat.Builder(appContext, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.stat_sys_download_done)
                        .setContentTitle(fileName)
                        .setContentText("Download complete • ${formatSize(bytes)}")
                        .setContentIntent(pendingIntent)
                        .setOngoing(false)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .build()

                    try {
                        notifManager.notify(DownloadForegroundService.NOTIFICATION_ID, doneNotif)
                    } catch (_: SecurityException) {}
                    break
                } else if (status == DownloadManager.STATUS_FAILED) {
                    DownloadForegroundService.stop(appContext)
                    val failNotif = NotificationCompat.Builder(appContext, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.stat_sys_download_done)
                        .setContentTitle(fileName)
                        .setContentText("Download failed")
                        .setOngoing(false)
                        .setAutoCancel(true)
                        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                        .build()

                    try {
                        notifManager.notify(DownloadForegroundService.NOTIFICATION_ID, failNotif)
                    } catch (_: SecurityException) {}
                    break
                } else {
                    val progressPercent = if (total > 0) ((bytes * 100) / total).toInt().coerceIn(0, 100) else 0
                    val speedText = formatSpeed(smoothedSpeed)
                    val sizeText = if (total > 0) "${formatSize(bytes)} / ${formatSize(total)}" else formatSize(bytes)

                    DownloadForegroundService.updateProgress(appContext, fileName, progressPercent, speedText, sizeText)
                }
            }
            DownloadForegroundService.stop(appContext)
            trackingJobs.remove(downloadId)
            _liveStatsMap.value = _liveStatsMap.value.toMutableMap().apply { remove(downloadId) }
        }
        DownloadForegroundService.start(appContext, fileName)
        trackingJobs[downloadId] = job
    }

    fun cancelNotification(context: Context, downloadId: Long) {
        trackingJobs.remove(downloadId)?.cancel()
        _liveStatsMap.value = _liveStatsMap.value.toMutableMap().apply { remove(downloadId) }
        DownloadForegroundService.stop(context.applicationContext)
        try {
            NotificationManagerCompat.from(context).cancel(DownloadForegroundService.NOTIFICATION_ID)
        } catch (_: Exception) {}
    }

    private fun formatSpeed(bytesPerSec: Long): String {
        if (bytesPerSec <= 0) return "0 KB/s"
        val kb = bytesPerSec / 1024.0
        val mb = kb / 1024.0
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB/s", mb)
        } else {
            String.format(Locale.US, "%.0f KB/s", kb)
        }
    }

    private fun formatSize(size: Long): String {
        if (size <= 0) return "0 B"
        val kb = size / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
            mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kb)
        }
    }
}
