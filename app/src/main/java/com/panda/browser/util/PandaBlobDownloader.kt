package com.panda.browser.util

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import android.webkit.JavascriptInterface
import com.panda.browser.data.BrowserDatabaseHelper
import java.io.File
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

class PandaBlobDownloader(
    private val context: Context,
    private val dbHelper: BrowserDatabaseHelper
) {

    @JavascriptInterface
    fun processBlobData(fileName: String, mimeType: String, base64Data: String) {
        try {
            val cleanBase64 = if (base64Data.contains(",")) {
                base64Data.substringAfter(",")
            } else {
                base64Data
            }
            val bytes = Base64.decode(cleanBase64, Base64.DEFAULT)
            val nameToUse = fileName.ifBlank { "blob_download_${System.currentTimeMillis()}" }

            DownloadToastManager.post(DownloadToastEvent.Started(nameToUse))

            val savedPath = saveBytesToDownloads(context, nameToUse, mimeType, bytes)
            dbHelper.addDownload(
                downloadId = -System.currentTimeMillis(),
                fileName = nameToUse,
                url = "blob:$nameToUse",
                filePath = savedPath ?: "",
                fileSize = bytes.size.toLong(),
                status = "Completed"
            )
            DownloadToastManager.post(DownloadToastEvent.Completed(nameToUse))
        } catch (e: Exception) {
            val nameToUse = fileName.ifBlank { "blob_download" }
            DownloadToastManager.post(DownloadToastEvent.Failed(nameToUse, e.message))
        }
    }

    companion object {
        fun processDataUri(
            context: Context,
            dbHelper: BrowserDatabaseHelper,
            dataUri: String,
            suggestedFileName: String? = null
        ) {
            try {
                // Format: data:[<mediatype>][;base64],<data>
                val schemeEnd = dataUri.indexOf(":")
                if (schemeEnd < 0) return
                val afterScheme = dataUri.substring(schemeEnd + 1)
                val commaIndex = afterScheme.indexOf(",")
                if (commaIndex < 0) return

                val metadata = afterScheme.substring(0, commaIndex)
                val rawPayload = afterScheme.substring(commaIndex + 1)

                val isBase64 = metadata.contains(";base64", ignoreCase = true)
                val mimeType = metadata.substringBefore(";").takeIf { it.isNotBlank() } ?: "application/octet-stream"

                val bytes = if (isBase64) {
                    Base64.decode(rawPayload, Base64.DEFAULT)
                } else {
                    URLDecoder.decode(rawPayload, StandardCharsets.UTF_8.name()).toByteArray(StandardCharsets.UTF_8)
                }

                val ext = when {
                    mimeType.contains("png") -> "png"
                    mimeType.contains("jpeg") || mimeType.contains("jpg") -> "jpg"
                    mimeType.contains("json") -> "json"
                    mimeType.contains("text/html") -> "html"
                    mimeType.contains("pdf") -> "pdf"
                    else -> "bin"
                }

                val fileName = suggestedFileName?.takeIf { it.isNotBlank() }
                    ?: "data_download_${System.currentTimeMillis()}.$ext"

                DownloadToastManager.post(DownloadToastEvent.Started(fileName))

                val savedPath = saveBytesToDownloads(context, fileName, mimeType, bytes)
                dbHelper.addDownload(
                    downloadId = -System.currentTimeMillis(),
                    fileName = fileName,
                    url = dataUri.take(100),
                    filePath = savedPath ?: "",
                    fileSize = bytes.size.toLong(),
                    status = "Completed"
                )
                DownloadToastManager.post(DownloadToastEvent.Completed(fileName))
            } catch (e: Exception) {
                val fileName = suggestedFileName ?: "data_download"
                DownloadToastManager.post(DownloadToastEvent.Failed(fileName, e.message))
            }
        }

        fun saveBytesToDownloads(
            context: Context,
            fileName: String,
            mimeType: String,
            bytes: ByteArray
        ): String? {
            val resolver = context.contentResolver
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType.ifBlank { "application/octet-stream" })
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val uri = try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues)
                } else {
                    resolver.insert(MediaStore.Files.getContentUri("external"), contentValues)
                }
            } catch (_: Exception) {
                null
            }

            var filePath: String? = null
            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { os ->
                        os.write(bytes)
                        os.flush()
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        contentValues.clear()
                        contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                        resolver.update(uri, contentValues, null, null)
                    }
                    val proj = arrayOf(MediaStore.MediaColumns.DATA)
                    resolver.query(uri, proj, null, null, null)?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            val idx = cursor.getColumnIndex(MediaStore.MediaColumns.DATA)
                            if (idx >= 0) filePath = cursor.getString(idx)
                        }
                    }
                } catch (_: Exception) {}
            }

            if (filePath.isNullOrBlank()) {
                try {
                    val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    if (!downloadsDir.exists()) downloadsDir.mkdirs()
                    val targetFile = File(downloadsDir, fileName)
                    targetFile.writeBytes(bytes)
                    filePath = targetFile.absolutePath
                } catch (_: Exception) {}
            }

            return filePath
        }

        const val BLOB_INJECTION_JS = """
            (function() {
                if (window.__pandaBlobInjected) return;
                window.__pandaBlobInjected = true;

                var originalCreateObjectURL = URL.createObjectURL;
                URL.createObjectURL = function(blob) {
                    var url = originalCreateObjectURL.apply(this, arguments);
                    return url;
                };

                window.__pandaFetchBlob = function(blobUrl, fileName, mimeType) {
                    fetch(blobUrl)
                        .then(function(res) { return res.blob(); })
                        .then(function(blob) {
                            var reader = new FileReader();
                            reader.onloadend = function() {
                                if (window.PandaBlobDownloader) {
                                    window.PandaBlobDownloader.processBlobData(fileName || 'download', mimeType || blob.type || 'application/octet-stream', reader.result);
                                }
                            };
                            reader.readAsDataURL(blob);
                        })
                        .catch(function(err) {
                            console.error('Panda blob fetch failed', err);
                        });
                };
            })();
        """
    }
}
