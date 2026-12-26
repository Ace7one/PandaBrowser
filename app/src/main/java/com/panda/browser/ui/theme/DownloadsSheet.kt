package com.panda.browser.ui.theme

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.unit.dp
import com.panda.browser.data.BrowserDatabaseHelper
import com.panda.browser.data.DownloadItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ActiveDownloadStats(
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speedBps: Long = 0L,
    val isRunning: Boolean = false,
    val isSuccessful: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadsSheet(
    visible: Boolean,
    dbHelper: BrowserDatabaseHelper,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val downloadManager = remember { context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val downloadsList = remember { mutableStateListOf<DownloadItem>() }
    val activeStats = remember { mutableStateMapOf<Long, ActiveDownloadStats>() }

    val liveServiceStats by com.panda.browser.util.DownloadNotificationManager.liveStatsMap.collectAsState()

    fun refresh() {
        downloadsList.clear()
        downloadsList.addAll(dbHelper.getDownloads())
    }

    LaunchedEffect(visible) {
        refresh()
    }

    // Live polling of active download speed & progress with IO execution & EMA smoothing
    LaunchedEffect(visible) {
        var lastPollTime = System.currentTimeMillis()
        while (isActive) {
            val now = System.currentTimeMillis()
            val timeDeltaSec = (now - lastPollTime).coerceAtLeast(1) / 1000.0
            lastPollTime = now

            withContext(Dispatchers.IO) {
                for (item in downloadsList) {
                    if (item.downloadId > 0) {
                        val query = DownloadManager.Query().setFilterById(item.downloadId)
                        val cursor = try {
                            downloadManager.query(query)
                        } catch (_: Exception) {
                            null
                        }

                        cursor?.use {
                            if (it.moveToFirst()) {
                                val bytesCol = it.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                                val totalCol = it.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                                val statusCol = it.getColumnIndex(DownloadManager.COLUMN_STATUS)

                                val bytes = if (bytesCol >= 0) it.getLong(bytesCol) else 0L
                                val total = if (totalCol >= 0) it.getLong(totalCol).takeIf { t -> t > 0 } ?: item.fileSize else item.fileSize
                                val status = if (statusCol >= 0) it.getInt(statusCol) else 0

                                val prevStats = activeStats[item.downloadId] ?: liveServiceStats[item.downloadId]
                                val prevBytes = prevStats?.downloadedBytes ?: 0L
                                val prevSpeed = prevStats?.speedBps ?: 0L

                                val deltaBytes = (bytes - prevBytes).coerceAtLeast(0)
                                val rawSpeed = if (deltaBytes > 0) (deltaBytes / timeDeltaSec).toLong() else 0L
                                val smoothedSpeed = if (rawSpeed > 0) {
                                    if (prevSpeed > 0) (prevSpeed * 0.6 + rawSpeed * 0.4).toLong() else rawSpeed
                                } else {
                                    if (status == DownloadManager.STATUS_RUNNING) (prevSpeed * 0.65).toLong() else 0L
                                }

                                withContext(Dispatchers.Main) {
                                    activeStats[item.downloadId] = ActiveDownloadStats(
                                        downloadedBytes = bytes,
                                        totalBytes = total,
                                        speedBps = smoothedSpeed,
                                        isRunning = status == DownloadManager.STATUS_RUNNING,
                                        isSuccessful = status == DownloadManager.STATUS_SUCCESSFUL
                                    )
                                }
                            }
                        }
                    }
                }
            }
            delay(1200)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.outlineVariant
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Downloads",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    BouncyIconButton(onClick = {
                        try {
                            val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(intent)
                        } catch (_: Exception) {}
                    }) {
                        Icon(
                            imageVector = Icons.Rounded.Folder,
                            contentDescription = "Open Downloads App",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    BouncyIconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (downloadsList.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No files downloaded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                val dateFormat = remember { SimpleDateFormat("MMM d, yyyy h:mm a", Locale.getDefault()) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(downloadsList, key = { it.id }) { item ->
                        val stats = liveServiceStats[item.id] ?: liveServiceStats[item.downloadId] ?: activeStats[item.id] ?: activeStats[item.downloadId]
                        val isActivelyDownloading = stats?.isRunning == true || item.status.startsWith("Downloading") || com.panda.browser.util.PandaParallelDownloader.isJobActive(item.id)
                        val progressFraction = if (stats != null && stats.totalBytes > 0) {
                            (stats.downloadedBytes.toFloat() / stats.totalBytes).coerceIn(0.05f, 1f)
                        } else 0.25f

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .bouncyClick {
                                    try {
                                        val intent = Intent(DownloadManager.ACTION_VIEW_DOWNLOADS).apply {
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                        context.startActivity(intent)
                                    } catch (_: Exception) {}
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    // Play Store style Circular Squiggly progress ring around the icon
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.size(52.dp)
                                    ) {
                                        if (isActivelyDownloading && stats?.isSuccessful != true) {
                                            PlayStoreSquigglyProgress(
                                                progressFraction = progressFraction,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }

                                        Icon(
                                            imageVector = Icons.Rounded.FileOpen,
                                            contentDescription = null,
                                            modifier = Modifier.size(24.dp),
                                            tint = if (isActivelyDownloading) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.fileName,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        if (isActivelyDownloading && stats != null && stats.isSuccessful != true) {
                                            val percent = if (stats.totalBytes > 0) ((stats.downloadedBytes * 100) / stats.totalBytes).toInt().coerceIn(0, 100) else -1
                                            val remainingBytes = (stats.totalBytes - stats.downloadedBytes).coerceAtLeast(0L)
                                            val etaStr = if (stats.speedBps > 0 && remainingBytes > 0) {
                                                formatEta(remainingBytes / stats.speedBps)
                                            } else if (remainingBytes == 0L && stats.downloadedBytes > 0) {
                                                "Finishing..."
                                            } else {
                                                "Calculating..."
                                            }

                                            val statusText = if (percent >= 0) {
                                                "$percent% • ${formatSpeed(stats.speedBps)} • ${formatFileSize(stats.downloadedBytes)} / ${formatFileSize(stats.totalBytes)} • ETA: $etaStr"
                                            } else {
                                                "${formatSpeed(stats.speedBps)} • ${formatFileSize(stats.downloadedBytes)}"
                                            }

                                            Text(
                                                text = statusText,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Spacer(modifier = Modifier.height(4.dp))
                                            androidx.compose.material3.LinearProgressIndicator(
                                                progress = { progressFraction },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        } else {
                                            Text(
                                                text = "${formatFileSize(item.fileSize)} • ${if (stats?.isSuccessful == true) "Completed" else item.status}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = dateFormat.format(Date(item.timestamp)),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    val isPaused = item.status == "Paused"
                                    val canPauseOrResume = (isActivelyDownloading || isPaused) && stats?.isSuccessful != true && !item.status.startsWith("Completed")
                                    if (canPauseOrResume) {
                                        BouncyIconButton(
                                            onClick = {
                                                if (isPaused) {
                                                    // Resume download
                                                    try {
                                                        val req = DownloadManager.Request(android.net.Uri.parse(item.url)).apply {
                                                            setNotificationVisibility(DownloadManager.Request.VISIBILITY_HIDDEN)
                                                            setDestinationInExternalPublicDir(android.os.Environment.DIRECTORY_DOWNLOADS, item.fileName)
                                                        }
                                                        val newId = downloadManager.enqueue(req)
                                                        com.panda.browser.util.DownloadNotificationManager.trackDownload(context, newId, item.fileName, item.fileSize)
                                                        dbHelper.updateDownloadStatus(item.id, "Downloading...", newId)
                                                    } catch (_: Exception) {}
                                                } else {
                                                    // Pause / Halt active download
                                                    if (item.downloadId > 0) {
                                                        com.panda.browser.util.DownloadNotificationManager.cancelNotification(context, item.downloadId)
                                                        try {
                                                            downloadManager.remove(item.downloadId)
                                                        } catch (_: Exception) {}
                                                    }
                                                    dbHelper.updateDownloadStatus(item.id, "Paused", 0L)
                                                }
                                                refresh()
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                                contentDescription = if (isPaused) "Resume" else "Pause",
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    BouncyIconButton(
                                        onClick = {
                                            if (item.downloadId > 0) {
                                                com.panda.browser.util.DownloadNotificationManager.cancelNotification(context, item.downloadId)
                                                try {
                                                    downloadManager.remove(item.downloadId)
                                                } catch (_: Exception) {}
                                            }
                                            if (!item.filePath.isNullOrBlank()) {
                                                try {
                                                    val f = java.io.File(item.filePath)
                                                    if (f.exists()) f.delete()
                                                } catch (_: Exception) {}
                                            }
                                            dbHelper.deleteDownload(item.id)
                                            refresh()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = "Delete Record",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatEta(seconds: Long): String {
    return when {
        seconds <= 0L -> "Finishing..."
        seconds < 60L -> "${seconds}s left"
        seconds < 3600L -> "${seconds / 60L}m ${seconds % 60L}s left"
        else -> "${seconds / 3600L}h ${(seconds % 3600L) / 60L}m left"
    }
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

private fun formatFileSize(size: Long): String {
    if (size <= 0) return "Unknown size"
    val kb = size / 1024.0
    val mb = kb / 1024.0
    val gb = mb / 1024.0
    return when {
        gb >= 1.0 -> String.format(Locale.US, "%.2f GB", gb)
        mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
        else -> String.format(Locale.US, "%.0f KB", kb)
    }
}
