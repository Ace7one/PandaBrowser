package com.panda.browser.util

import android.content.Context
import com.panda.browser.data.BrowserDatabaseHelper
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
        numThreads: Int = 4
    ) {
        val job = scope.launch {
            DownloadToastManager.post(DownloadToastEvent.Started(fileName))
            try {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
                    connectTimeout = 10000
                    readTimeout = 10000
                    requestMethod = "HEAD"
                }
                val responseCode = conn.responseCode
                val contentLength = conn.contentLengthLong
                val acceptsRanges = conn.getHeaderField("Accept-Ranges")?.equals("bytes", ignoreCase = true) == true
                conn.disconnect()

                if (responseCode == 200 && contentLength > 1024 * 1024 && acceptsRanges) {
                    val tempDir = File(context.cacheDir, "dl_chunks_$dbRecordId")
                    if (!tempDir.exists()) tempDir.mkdirs()

                    val chunkSize = contentLength / numThreads
                    val chunkFiles = mutableListOf<File>()

                    val tasks = (0 until numThreads).map { threadIdx ->
                        val startByte = threadIdx * chunkSize
                        val endByte = if (threadIdx == numThreads - 1) contentLength - 1 else (startByte + chunkSize - 1)
                        val chunkFile = File(tempDir, "chunk_$threadIdx.tmp")
                        chunkFiles.add(chunkFile)

                        async {
                            downloadChunk(urlStr, userAgent, startByte, endByte, chunkFile)
                        }
                    }

                    tasks.awaitAll()

                    // Merge chunks
                    val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
                    if (!downloadsDir.exists()) downloadsDir.mkdirs()
                    val targetFile = File(downloadsDir, fileName)

                    RandomAccessFile(targetFile, "rw").use { raf ->
                        for (chunkFile in chunkFiles) {
                            chunkFile.inputStream().use { input ->
                                val buffer = ByteArray(16 * 1024)
                                var bytesRead: Int
                                while (input.read(buffer).also { bytesRead = it } != -1) {
                                    raf.write(buffer, 0, bytesRead)
                                }
                            }
                        }
                    }
                    tempDir.deleteRecursively()

                    // Atomic status update in NonCancellable context
                    withContext(NonCancellable) {
                        dbHelper.updateDownloadStatus(dbRecordId, "Completed")
                        DownloadToastManager.post(DownloadToastEvent.Completed(fileName))
                    }
                } else {
                    // Fallback single connection download
                    downloadSingleConnection(context, dbHelper, dbRecordId, urlStr, fileName, userAgent)
                }
            } catch (e: Exception) {
                withContext(NonCancellable) {
                    dbHelper.updateDownloadStatus(dbRecordId, "Failed")
                    DownloadToastManager.post(DownloadToastEvent.Failed(fileName, e.message))
                }
            } finally {
                activeDownloadJobs.remove(dbRecordId)
            }
        }

        activeDownloadJobs[dbRecordId] = job
    }

    private fun downloadChunk(
        urlStr: String,
        userAgent: String,
        startByte: Long,
        endByte: Long,
        targetFile: File
    ) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
            setRequestProperty("Range", "bytes=$startByte-$endByte")
            connectTimeout = 15000
            readTimeout = 15000
        }
        conn.inputStream.use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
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
        userAgent: String
    ) {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            if (userAgent.isNotBlank()) setRequestProperty("User-Agent", userAgent)
            connectTimeout = 15000
            readTimeout = 15000
        }
        val downloadsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOWNLOADS)
        if (!downloadsDir.exists()) downloadsDir.mkdirs()
        val targetFile = File(downloadsDir, fileName)

        conn.inputStream.use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        conn.disconnect()

        withContext(NonCancellable) {
            dbHelper.updateDownloadStatus(dbRecordId, "Completed")
            DownloadToastManager.post(DownloadToastEvent.Completed(fileName))
        }
    }

    fun cancelDownload(dbRecordId: Long) {
        activeDownloadJobs.remove(dbRecordId)?.cancel()
    }
}
