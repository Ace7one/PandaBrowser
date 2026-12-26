package com.panda.browser.util

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.webkit.CookieManager
import android.webkit.MimeTypeMap
import com.panda.browser.data.BrowserDatabaseHelper
import com.panda.browser.ui.theme.ActiveDownloadStats
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLDecoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.regex.Pattern

/**
 * High-performance multi-threaded parallel download engine with Android 11+ Scoped Storage
 * MediaStore writing, thread-safe live rolling speed/percentage telemetry, and RFC 5987 filename parsing.
 */
object PandaParallelDownloader {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeDownloadJobs = ConcurrentHashMap<Long, kotlinx.coroutines.Job>()
    private val statsLock = Any()

    fun isJobActive(recordId: Long): Boolean {
        return activeDownloadJobs[recordId]?.isActive == true
    }

    fun startParallelDownload(
        context: Context,
        dbHelper: BrowserDatabaseHelper,
        dbRecordId: Long,
        urlStr: String,
        rawFileName: String,
        userAgent: String,
        referer: String = "",
        numThreads: Int = 4
    ) {
        val appContext = context.applicationContext
        val job = scope.launch {
            DownloadToastManager.post(DownloadToastEvent.Started(rawFileName))
            DownloadForegroundService.start(appContext, rawFileName)

            val downloadedBytesCounter = AtomicLong(0L)
            var totalBytes: Long
            var lastStatsReport = System.currentTimeMillis()

            var windowStart = System.currentTimeMillis()
            var lastDownloadedSnap = 0L

            try {
                val cookies = try {
                    CookieManager.getInstance().getCookie(urlStr)
                } catch (_: Exception) {
                    null
                }

                val connInfo = resolveConnectionInfo(urlStr, userAgent, cookies, referer)
                val targetUrl = connInfo.finalUrl
                val parsedFileName = parseFilename(connInfo.contentDisposition, targetUrl, rawFileName)
                val mimeType = connInfo.contentType.ifBlank { getMimeType(parsedFileName) }
                totalBytes = connInfo.contentLength

                val responseCode = connInfo.responseCode
                val acceptsRanges = connInfo.acceptsRanges

                if (responseCode in 200..299 && totalBytes > 1024 * 1024 && acceptsRanges) {
                    val tempDir = File(appContext.cacheDir, "dl_chunks_$dbRecordId")
                    if (!tempDir.exists()) tempDir.mkdirs()

                    val chunkSize = totalBytes / numThreads
                    val chunkFiles = mutableListOf<File>()

                    val tasks = (0 until numThreads).map { threadIdx ->
                        val startByte = threadIdx * chunkSize
                        val endByte = if (threadIdx == numThreads - 1) totalBytes - 1 else (startByte + chunkSize - 1)
                        val chunkFile = File(tempDir, "chunk_$threadIdx.tmp")
                        chunkFiles.add(chunkFile)

                        async {
                            downloadChunk(
                                targetUrl,
                                userAgent,
                                cookies,
                                referer,
                                startByte,
                                endByte,
                                chunkFile,
                                downloadedBytesCounter
                            ) { currentBytes ->
                                val now = System.currentTimeMillis()
                                if (now - lastStatsReport > 350) {
                                    lastStatsReport = now

                                    val currentSpeedBps = synchronized(statsLock) {
                                        val winDeltaTime = (now - windowStart).coerceAtLeast(1) / 1000.0
                                        val winDeltaBytes = (currentBytes - lastDownloadedSnap).coerceAtLeast(0)
                                        val speed = (winDeltaBytes / winDeltaTime).toLong()
                                        if (now - windowStart > 1000) {
                                            windowStart = now
                                            lastDownloadedSnap = currentBytes
                                        }
                                        speed
                                    }

                                    val stats = ActiveDownloadStats(
                                        downloadedBytes = currentBytes,
                                        totalBytes = totalBytes,
                                        speedBps = currentSpeedBps,
                                        isRunning = true,
                                        isSuccessful = false
                                    )
                                    DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, stats)

                                    val progressPercent = if (totalBytes > 0) ((currentBytes * 100) / totalBytes).toInt().coerceIn(0, 100) else 0
                                    val speedText = formatSpeed(currentSpeedBps)
                                    val sizeText = if (totalBytes > 0) "${formatSize(currentBytes)} / ${formatSize(totalBytes)}" else formatSize(currentBytes)
                                    DownloadForegroundService.updateProgress(appContext, parsedFileName, progressPercent, speedText, sizeText)
                                }
                            }
                        }
                    }

                    tasks.awaitAll()

                    // Assemble chunk files cleanly into MediaStore.Downloads
                    val savedPath = writeChunksToMediaStoreDownloads(appContext, parsedFileName, mimeType, chunkFiles)
                    tempDir.deleteRecursively()

                    withContext(NonCancellable) {
                        dbHelper.updateDownloadStatus(dbRecordId, "Completed")
                        if (savedPath != null) {
                            dbHelper.updateDownloadFilePath(dbRecordId, savedPath)
                        }
                        DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
                        DownloadForegroundService.stop(appContext)
                        DownloadToastManager.post(DownloadToastEvent.Completed(parsedFileName))
                    }
                } else {
                    // Single connection fallback
                    downloadSingleConnection(appContext, dbHelper, dbRecordId, targetUrl, parsedFileName, mimeType, userAgent, cookies, referer)
                }
            } catch (e: Exception) {
                withContext(NonCancellable) {
                    dbHelper.updateDownloadStatus(dbRecordId, "Failed")
                    DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
                    DownloadForegroundService.stop(appContext)
                    DownloadToastManager.post(DownloadToastEvent.Failed(rawFileName, e.message))
                }
            } finally {
                activeDownloadJobs.remove(dbRecordId)
            }
        }

        activeDownloadJobs[dbRecordId] = job
    }

    private data class ConnInfo(
        val finalUrl: String,
        val responseCode: Int,
        val contentLength: Long,
        val contentType: String,
        val contentDisposition: String,
        val acceptsRanges: Boolean
    )

    private fun resolveConnectionInfo(
        initialUrl: String,
        userAgent: String,
        cookies: String?,
        referer: String
    ): ConnInfo {
        var currentUrl = initialUrl
        var redirects = 0
        var finalConn: HttpURLConnection? = null

        while (redirects < 5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                connectTimeout = 10000
                readTimeout = 10000
                requestMethod = "HEAD"
            }
            val code = conn.responseCode
            if (code in 300..308) {
                val loc = conn.getHeaderField("Location")
                conn.disconnect()
                if (!loc.isNullOrBlank()) {
                    currentUrl = if (loc.startsWith("http")) loc else URL(URL(currentUrl), loc).toString()
                    redirects++
                } else break
            } else {
                finalConn = conn
                break
            }
        }

        val conn = finalConn ?: (URL(currentUrl).openConnection() as HttpURLConnection)
        val code = conn.responseCode
        val len = conn.contentLengthLong
        val type = conn.contentType ?: ""
        val disp = conn.getHeaderField("Content-Disposition") ?: ""
        val ranges = conn.getHeaderField("Accept-Ranges")?.equals("bytes", ignoreCase = true) == true
        conn.disconnect()

        return ConnInfo(currentUrl, code, len, type, disp, ranges)
    }

    private fun parseFilename(disposition: String, urlStr: String, defaultName: String): String {
        try {
            if (disposition.isNotBlank()) {
                // RFC 5987 filename*=UTF-8''filename.ext
                val rfcMatch = Pattern.compile("filename\\*\\s*=\\s*UTF-8''([^;\\s]+)", Pattern.CASE_INSENSITIVE).matcher(disposition)
                if (rfcMatch.find()) {
                    val group = rfcMatch.group(1)
                    if (group != null) return URLDecoder.decode(group, StandardCharsets.UTF_8.name())
                }
                // Quoted or simple filename="filename.ext"
                val simpleMatch = Pattern.compile("filename\\s*=\\s*\"?([^\";\\s]+)\"?", Pattern.CASE_INSENSITIVE).matcher(disposition)
                if (simpleMatch.find()) {
                    val group = simpleMatch.group(1)
                    if (group != null) return group
                }
            }
            val urlPath = URL(urlStr).path
            val lastSegment = urlPath.substringAfterLast("/")
            if (lastSegment.isNotBlank() && lastSegment.contains(".")) {
                return URLDecoder.decode(lastSegment, StandardCharsets.UTF_8.name())
            }
        } catch (_: Exception) {}
        return defaultName.ifBlank { "download_${System.currentTimeMillis()}" }
    }

    private fun getMimeType(fileName: String): String {
        val ext = fileName.substringAfterLast('.', "")
        return if (ext.isNotBlank()) {
            MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext.lowercase(Locale.ROOT)) ?: "application/octet-stream"
        } else {
            "application/octet-stream"
        }
    }

    private fun downloadChunk(
        urlStr: String,
        userAgent: String,
        cookies: String?,
        referer: String,
        startByte: Long,
        endByte: Long,
        targetFile: File,
        downloadedCounter: AtomicLong,
        onProgress: (Long) -> Unit
    ) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
            if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            if (referer.isNotBlank()) setRequestProperty("Referer", referer)
            setRequestProperty("Range", "bytes=$startByte-$endByte")
            connectTimeout = 15000
            readTimeout = 15000
        }
        conn.inputStream.use { input ->
            targetFile.outputStream().use { output ->
                val buffer = ByteArray(32 * 1024)
                var bytesRead: Int
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    val current = downloadedCounter.addAndGet(bytesRead.toLong())
                    onProgress(current)
                }
            }
        }
        conn.disconnect()
    }

    private suspend fun downloadSingleConnection(
        context: Context,
        dbHelper: BrowserDatabaseHelper,
        dbRecordId: Long,
        urlStr: String,
        fileName: String,
        mimeType: String,
        userAgent: String,
        cookies: String?,
        referer: String
    ) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
            if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
            if (referer.isNotBlank()) setRequestProperty("Referer", referer)
            connectTimeout = 15000
            readTimeout = 15000
        }
        val totalBytes = conn.contentLengthLong
        var downloadedBytes = 0L

        var windowStart = System.currentTimeMillis()
        var lastDownloadedSnap = 0L
        var lastStatsReport = System.currentTimeMillis()

        val tempFile = File(context.cacheDir, "single_$dbRecordId.tmp")
        conn.inputStream.use { input ->
            tempFile.outputStream().use { output ->
                val buffer = ByteArray(64 * 1024)
                var bytesRead: Int
                while (input.read(buffer).also { bytesRead = it } != -1) {
                    output.write(buffer, 0, bytesRead)
                    downloadedBytes += bytesRead

                    val now = System.currentTimeMillis()
                    if (now - lastStatsReport > 350) {
                        lastStatsReport = now
                        val winDeltaTime = (now - windowStart).coerceAtLeast(1) / 1000.0
                        val winDeltaBytes = (downloadedBytes - lastDownloadedSnap).coerceAtLeast(0)
                        val currentSpeedBps = (winDeltaBytes / winDeltaTime).toLong()

                        if (now - windowStart > 1000) {
                            windowStart = now
                            lastDownloadedSnap = downloadedBytes
                        }

                        val stats = ActiveDownloadStats(
                            downloadedBytes = downloadedBytes,
                            totalBytes = totalBytes,
                            speedBps = currentSpeedBps,
                            isRunning = true,
                            isSuccessful = false
                        )
                        DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, stats)

                        val progressPercent = if (totalBytes > 0) ((downloadedBytes * 100) / totalBytes).toInt().coerceIn(0, 100) else 0
                        val speedText = formatSpeed(currentSpeedBps)
                        val sizeText = if (totalBytes > 0) "${formatSize(downloadedBytes)} / ${formatSize(totalBytes)}" else formatSize(downloadedBytes)
                        DownloadForegroundService.updateProgress(context, fileName, progressPercent, speedText, sizeText)
                    }
                }
            }
        }
        conn.disconnect()

        val savedPath = writeSingleFileToMediaStoreDownloads(context, fileName, mimeType, tempFile)
        tempFile.delete()

        withContext(NonCancellable) {
            dbHelper.updateDownloadStatus(dbRecordId, "Completed")
            if (savedPath != null) {
                dbHelper.updateDownloadFilePath(dbRecordId, savedPath)
            }
            DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
            DownloadForegroundService.stop(context)
            DownloadToastManager.post(DownloadToastEvent.Completed(fileName))
        }
    }

    private fun writeChunksToMediaStoreDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        chunkFiles: List<File>
    ): String? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri: Uri? = try {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        } catch (_: Exception) {
            null
        }

        var savedPath: String? = null
        if (uri != null) {
            try {
                resolver.openOutputStream(uri)?.use { os ->
                    val buffer = ByteArray(64 * 1024)
                    for (chunkFile in chunkFiles) {
                        chunkFile.inputStream().use { input ->
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                os.write(buffer, 0, bytesRead)
                            }
                        }
                    }
                    os.flush()
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val proj = arrayOf(MediaStore.MediaColumns.DATA)
                resolver.query(uri, proj, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                        if (idx >= 0) savedPath = cursor.getString(idx)
                    }
                }
            } catch (_: Exception) {
                try { resolver.delete(uri, null, null) } catch (_: Exception) {}
            }
        }

        if (savedPath.isNullOrBlank()) {
            try {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val targetFile = File(downloadsDir, fileName)
                targetFile.outputStream().use { os ->
                    val buffer = ByteArray(64 * 1024)
                    for (chunkFile in chunkFiles) {
                        chunkFile.inputStream().use { input ->
                            var bytesRead: Int
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                os.write(buffer, 0, bytesRead)
                            }
                        }
                    }
                }
                savedPath = targetFile.absolutePath
            } catch (_: Exception) {}
        }

        return savedPath
    }

    private fun writeSingleFileToMediaStoreDownloads(
        context: Context,
        fileName: String,
        mimeType: String,
        sourceFile: File
    ): String? {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }

        val uri: Uri? = try {
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
        } catch (_: Exception) {
            null
        }

        var savedPath: String? = null
        if (uri != null) {
            try {
                resolver.openOutputStream(uri)?.use { os ->
                    sourceFile.inputStream().use { input ->
                        input.copyTo(os)
                    }
                    os.flush()
                }

                contentValues.clear()
                contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, contentValues, null, null)

                val proj = arrayOf(MediaStore.MediaColumns.DATA)
                resolver.query(uri, proj, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                        if (idx >= 0) savedPath = cursor.getString(idx)
                    }
                }
            } catch (_: Exception) {
                try { resolver.delete(uri, null, null) } catch (_: Exception) {}
            }
        }

        if (savedPath.isNullOrBlank()) {
            try {
                val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                if (!downloadsDir.exists()) downloadsDir.mkdirs()
                val targetFile = File(downloadsDir, fileName)
                sourceFile.copyTo(targetFile, overwrite = true)
                savedPath = targetFile.absolutePath
            } catch (_: Exception) {}
        }

        return savedPath
    }

    fun cancelDownload(dbRecordId: Long) {
        activeDownloadJobs.remove(dbRecordId)?.cancel()
        DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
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
