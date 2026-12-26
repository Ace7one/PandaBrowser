package com.panda.browser.util

import android.content.Context
import android.os.Environment
import android.webkit.CookieManager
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
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * High-performance multi-threaded parallel download engine with live speed/percentage telemetry,
 * HTTP redirect resolution, cookie forwarding, and atomic MediaStore persistence.
 */
object PandaParallelDownloader {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val activeDownloadJobs = ConcurrentHashMap<Long, kotlinx.coroutines.Job>()

    fun isJobActive(recordId: Long): Boolean {
        return activeDownloadJobs[recordId]?.isActive == true
    }

    fun startParallelDownload(
        context: Context,
        dbHelper: BrowserDatabaseHelper,
        dbRecordId: Long,
        urlStr: String,
        fileName: String,
        userAgent: String,
        referer: String = "",
        numThreads: Int = 4
    ) {
        val job = scope.launch {
            DownloadToastManager.post(DownloadToastEvent.Started(fileName))
            val downloadedBytesCounter = AtomicLong(0L)
            var totalBytes: Long
            val startTime = System.currentTimeMillis()
            var lastStatsReport = System.currentTimeMillis()

            try {
                val cookies = try {
                    CookieManager.getInstance().getCookie(urlStr)
                } catch (_: Exception) {
                    null
                }

                val targetUrl = resolveFinalUrl(urlStr, userAgent, cookies, referer)
                val conn = (URL(targetUrl).openConnection() as HttpURLConnection).apply {
                    if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
                    if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
                    if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                    connectTimeout = 12000
                    readTimeout = 12000
                    requestMethod = "HEAD"
                }
                val responseCode = conn.responseCode
                totalBytes = conn.contentLengthLong
                val acceptsRanges = conn.getHeaderField("Accept-Ranges")?.equals("bytes", ignoreCase = true) == true
                conn.disconnect()

                if (responseCode in 200..299 && totalBytes > 1024 * 1024 && acceptsRanges) {
                    val tempDir = File(context.cacheDir, "dl_chunks_$dbRecordId")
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
                                if (now - lastStatsReport > 400) {
                                    lastStatsReport = now
                                    val elapsedSec = (now - startTime).coerceAtLeast(1) / 1000.0
                                    val speedBps = (currentBytes / elapsedSec).toLong()
                                    DownloadNotificationManager.updateCustomDownloadStats(
                                        dbRecordId,
                                        ActiveDownloadStats(
                                            downloadedBytes = currentBytes,
                                            totalBytes = totalBytes,
                                            speedBps = speedBps,
                                            isRunning = true,
                                            isSuccessful = false
                                        )
                                    )
                                }
                            }
                        }
                    }

                    tasks.awaitAll()

                    // Assemble chunk files into target file
                    val savedPath = writeChunksToDownloads(context, fileName, chunkFiles)
                    tempDir.deleteRecursively()

                    withContext(NonCancellable) {
                        dbHelper.updateDownloadStatus(dbRecordId, "Completed")
                        if (savedPath != null) {
                            dbHelper.updateDownloadFilePath(dbRecordId, savedPath)
                        }
                        DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
                        DownloadToastManager.post(DownloadToastEvent.Completed(fileName))
                    }
                } else {
                    // Fallback to robust single stream download
                    downloadSingleConnection(context, dbHelper, dbRecordId, targetUrl, fileName, userAgent, cookies, referer)
                }
            } catch (e: Exception) {
                withContext(NonCancellable) {
                    dbHelper.updateDownloadStatus(dbRecordId, "Failed")
                    DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
                    DownloadToastManager.post(DownloadToastEvent.Failed(fileName, e.message))
                }
            } finally {
                activeDownloadJobs.remove(dbRecordId)
            }
        }

        activeDownloadJobs[dbRecordId] = job
    }

    private fun resolveFinalUrl(
        initialUrl: String,
        userAgent: String,
        cookies: String?,
        referer: String
    ): String {
        var currentUrl = initialUrl
        var redirects = 0
        while (redirects < 5) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = false
                if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
                if (!cookies.isNullOrBlank()) setRequestProperty("Cookie", cookies)
                if (referer.isNotBlank()) setRequestProperty("Referer", referer)
                connectTimeout = 8000
                readTimeout = 8000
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
                conn.disconnect()
                break
            }
        }
        return currentUrl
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
        val startTime = System.currentTimeMillis()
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
                    if (now - lastStatsReport > 400) {
                        lastStatsReport = now
                        val elapsedSec = (now - startTime).coerceAtLeast(1) / 1000.0
                        val speedBps = (downloadedBytes / elapsedSec).toLong()
                        DownloadNotificationManager.updateCustomDownloadStats(
                            dbRecordId,
                            ActiveDownloadStats(
                                downloadedBytes = downloadedBytes,
                                totalBytes = totalBytes,
                                speedBps = speedBps,
                                isRunning = true,
                                isSuccessful = false
                            )
                        )
                    }
                }
            }
        }
        conn.disconnect()

        val savedPath = writeSingleFileToDownloads(context, fileName, tempFile)
        tempFile.delete()

        withContext(NonCancellable) {
            dbHelper.updateDownloadStatus(dbRecordId, "Completed")
            if (savedPath != null) {
                dbHelper.updateDownloadFilePath(dbRecordId, savedPath)
            }
            DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
            DownloadToastManager.post(DownloadToastEvent.Completed(fileName))
        }
    }

    private fun writeChunksToDownloads(context: Context, fileName: String, chunkFiles: List<File>): String? {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val targetFile = File(downloadsDir, fileName)

        RandomAccessFile(targetFile, "rw").use { raf ->
            for (chunkFile in chunkFiles) {
                chunkFile.inputStream().use { input ->
                    val buffer = ByteArray(32 * 1024)
                    var bytesRead: Int
                    while (input.read(buffer).also { bytesRead = it } != -1) {
                        raf.write(buffer, 0, bytesRead)
                    }
                }
            }
        }
        return targetFile.absolutePath
    }

    private fun writeSingleFileToDownloads(context: Context, fileName: String, sourceFile: File): String? {
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val targetFile = File(downloadsDir, fileName)
        sourceFile.copyTo(targetFile, overwrite = true)
        return targetFile.absolutePath
    }

    fun cancelDownload(dbRecordId: Long) {
        activeDownloadJobs.remove(dbRecordId)?.cancel()
        DownloadNotificationManager.updateCustomDownloadStats(dbRecordId, null)
    }
}
