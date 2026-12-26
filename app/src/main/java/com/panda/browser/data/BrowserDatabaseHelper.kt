package com.panda.browser.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class HistoryItem(
    val id: Long,
    val title: String,
    val url: String,
    val timestamp: Long
)

data class BookmarkItem(
    val id: Long,
    val title: String,
    val url: String,
    val createdAt: Long,
    val folder: String = BrowserDatabaseHelper.FOLDER_MOBILE
)

data class DownloadItem(
    val id: Long,
    val downloadId: Long,
    val fileName: String,
    val url: String,
    val filePath: String?,
    val fileSize: Long,
    val status: String,
    val timestamp: Long
)

data class ClosedTabItem(
    val id: Long,
    val title: String,
    val url: String,
    val favicon: String? = null,
    val closedAt: Long = System.currentTimeMillis(),
    val batchId: String? = null
)

/**
 * SQLite helper for zero-dependency, high-speed persistent storage of
 * browsing history, bookmarks, and downloads.
 */
class BrowserDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        const val FOLDER_MOBILE = "Mobile Bookmarks"
        const val FOLDER_BAR = "Bookmark Bar"

        private const val DATABASE_NAME = "panda_browser.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_HISTORY = "history"
        private const val TABLE_BOOKMARKS = "bookmarks"
        private const val TABLE_DOWNLOADS = "downloads"
        private const val TABLE_CLOSED_TABS = "closed_tabs"

        @Volatile
        private var instance: BrowserDatabaseHelper? = null

        fun getInstance(context: Context): BrowserDatabaseHelper {
            return instance ?: synchronized(this) {
                instance ?: BrowserDatabaseHelper(context.applicationContext).also { instance = it }
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_HISTORY (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                url TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_BOOKMARKS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                url TEXT NOT NULL UNIQUE,
                created_at INTEGER NOT NULL,
                folder TEXT DEFAULT '$FOLDER_MOBILE'
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE $TABLE_DOWNLOADS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                download_id INTEGER NOT NULL,
                file_name TEXT NOT NULL,
                url TEXT NOT NULL,
                file_path TEXT,
                file_size INTEGER NOT NULL,
                status TEXT NOT NULL,
                timestamp INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS $TABLE_CLOSED_TABS (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                title TEXT NOT NULL,
                url TEXT NOT NULL,
                favicon TEXT,
                closed_at INTEGER NOT NULL,
                batch_id TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE $TABLE_BOOKMARKS ADD COLUMN folder TEXT DEFAULT '$FOLDER_MOBILE'")
            } catch (_: Exception) {}
        }
        try {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS $TABLE_CLOSED_TABS (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    title TEXT NOT NULL,
                    url TEXT NOT NULL,
                    favicon TEXT,
                    closed_at INTEGER NOT NULL,
                    batch_id TEXT
                )
                """.trimIndent()
            )
        } catch (_: Exception) {}
    }

    // --- History Operations ---

    fun addHistory(title: String, url: String) {
        if (url.isBlank() || url == "about:blank") return
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", title.ifBlank { url })
            put("url", url)
            put("timestamp", System.currentTimeMillis())
        }
        db.insert(TABLE_HISTORY, null, values)
    }

    fun getHistory(): List<HistoryItem> {
        val list = mutableListOf<HistoryItem>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_HISTORY,
            arrayOf("id", "title", "url", "timestamp"),
            null,
            null,
            null,
            null,
            "timestamp DESC",
            "300"
        )
        cursor.use {
            val idIndex = it.getColumnIndexOrThrow("id")
            val titleIndex = it.getColumnIndexOrThrow("title")
            val urlIndex = it.getColumnIndexOrThrow("url")
            val timeIndex = it.getColumnIndexOrThrow("timestamp")
            while (it.moveToNext()) {
                list.add(
                    HistoryItem(
                        id = it.getLong(idIndex),
                        title = it.getString(titleIndex),
                        url = it.getString(urlIndex),
                        timestamp = it.getLong(timeIndex)
                    )
                )
            }
        }
        return list
    }

    fun deleteHistoryItem(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_HISTORY, "id = ?", arrayOf(id.toString()))
    }

    fun clearHistory() {
        val db = writableDatabase
        db.delete(TABLE_HISTORY, null, null)
        clearClosedTabs()
    }

    // --- Bookmarks Operations ---

    fun addBookmark(title: String, url: String, folder: String = FOLDER_MOBILE): Boolean {
        if (url.isBlank() || url == "about:blank") return false
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", title.ifBlank { url })
            put("url", url)
            put("created_at", System.currentTimeMillis())
            put("folder", folder)
        }
        val result = db.insertWithOnConflict(TABLE_BOOKMARKS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
        return result != -1L
    }

    /**
     * Batch import bookmarks into a selected folder with ultra-fast SQLite transaction.
     */
    fun addBookmarksBatch(bookmarks: List<Pair<String, String>>, folder: String = FOLDER_MOBILE): Int {
        if (bookmarks.isEmpty()) return 0
        val db = writableDatabase
        var count = 0
        val now = System.currentTimeMillis()
        db.beginTransaction()
        try {
            for ((title, url) in bookmarks) {
                if (url.isNotBlank() && url != "about:blank") {
                    val values = ContentValues().apply {
                        put("title", title.ifBlank { url })
                        put("url", url)
                        put("created_at", now)
                        put("folder", folder)
                    }
                    val result = db.insertWithOnConflict(TABLE_BOOKMARKS, null, values, SQLiteDatabase.CONFLICT_REPLACE)
                    if (result != -1L) count++
                }
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return count
    }

    fun isBookmarked(url: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_BOOKMARKS,
            arrayOf("id"),
            "url = ?",
            arrayOf(url),
            null,
            null,
            null,
            "1"
        )
        val exists = cursor.use { it.count > 0 }
        return exists
    }

    fun getBookmarks(folder: String? = null): List<BookmarkItem> {
        val list = mutableListOf<BookmarkItem>()
        val db = readableDatabase
        val selection = if (folder != null) "folder = ?" else null
        val selectionArgs = if (folder != null) arrayOf(folder) else null
        val cursor = db.query(
            TABLE_BOOKMARKS,
            arrayOf("id", "title", "url", "created_at", "folder"),
            selection,
            selectionArgs,
            null,
            null,
            "created_at DESC"
        )
        cursor.use {
            val idIndex = it.getColumnIndexOrThrow("id")
            val titleIndex = it.getColumnIndexOrThrow("title")
            val urlIndex = it.getColumnIndexOrThrow("url")
            val timeIndex = it.getColumnIndexOrThrow("created_at")
            val folderIndex = it.getColumnIndex("folder")
            while (it.moveToNext()) {
                val fld = if (folderIndex >= 0) it.getString(folderIndex) ?: FOLDER_MOBILE else FOLDER_MOBILE
                list.add(
                    BookmarkItem(
                        id = it.getLong(idIndex),
                        title = it.getString(titleIndex),
                        url = it.getString(urlIndex),
                        createdAt = it.getLong(timeIndex),
                        folder = fld
                    )
                )
            }
        }
        return list
    }

    fun getBookmarkCount(folder: String): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE_BOOKMARKS WHERE folder = ?", arrayOf(folder))
        return cursor.use {
            if (it.moveToFirst()) it.getInt(0) else 0
        }
    }

    fun deleteBookmark(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_BOOKMARKS, "id = ?", arrayOf(id.toString()))
    }

    fun deleteBookmarkByUrl(url: String) {
        val db = writableDatabase
        db.delete(TABLE_BOOKMARKS, "url = ?", arrayOf(url))
    }

    // --- Downloads Operations ---

    fun addDownload(downloadId: Long, fileName: String, url: String, filePath: String?, fileSize: Long, status: String = "Downloading"): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("download_id", downloadId)
            put("file_name", fileName)
            put("url", url)
            put("file_path", filePath)
            put("file_size", fileSize)
            put("status", status)
            put("timestamp", System.currentTimeMillis())
        }
        return db.insert(TABLE_DOWNLOADS, null, values)
    }

    fun getDownloads(): List<DownloadItem> {
        val list = mutableListOf<DownloadItem>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_DOWNLOADS,
            arrayOf("id", "download_id", "file_name", "url", "file_path", "file_size", "status", "timestamp"),
            null,
            null,
            null,
            null,
            "timestamp DESC"
        )
        cursor.use {
            val idIndex = it.getColumnIndexOrThrow("id")
            val dlIndex = it.getColumnIndexOrThrow("download_id")
            val fnIndex = it.getColumnIndexOrThrow("file_name")
            val urlIndex = it.getColumnIndexOrThrow("url")
            val fpIndex = it.getColumnIndexOrThrow("file_path")
            val fsIndex = it.getColumnIndexOrThrow("file_size")
            val stIndex = it.getColumnIndexOrThrow("status")
            val timeIndex = it.getColumnIndexOrThrow("timestamp")
            while (it.moveToNext()) {
                list.add(
                    DownloadItem(
                        id = it.getLong(idIndex),
                        downloadId = it.getLong(dlIndex),
                        fileName = it.getString(fnIndex),
                        url = it.getString(urlIndex),
                        filePath = it.getString(fpIndex),
                        fileSize = it.getLong(fsIndex),
                        status = it.getString(stIndex),
                        timestamp = it.getLong(timeIndex)
                    )
                )
            }
        }
        return list
    }

    fun updateDownloadStatus(id: Long, status: String, newDownloadId: Long = 0L) {
        val db = writableDatabase
        val values = android.content.ContentValues().apply {
            put("status", status)
            if (newDownloadId > 0) {
                put("download_id", newDownloadId)
            }
        }
        db.update(TABLE_DOWNLOADS, values, "id = ?", arrayOf(id.toString()))
    }

    fun updateDownloadFilePath(id: Long, filePath: String) {
        val db = writableDatabase
        val values = android.content.ContentValues().apply {
            put("file_path", filePath)
        }
        db.update(TABLE_DOWNLOADS, values, "id = ?", arrayOf(id.toString()))
    }

    fun deleteDownload(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_DOWNLOADS, "id = ?", arrayOf(id.toString()))
    }

    fun clearDownloads() {
        val db = writableDatabase
        db.delete(TABLE_DOWNLOADS, null, null)
    }

    fun reconcileDownloads(context: Context) {
        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? android.app.DownloadManager
        val downloads = getDownloads()
        for (item in downloads) {
            val statusUpper = item.status.uppercase(java.util.Locale.ROOT)
            if (statusUpper.contains("DOWNLOADING") || statusUpper.contains("QUEUED") || statusUpper.contains("RUNNING")) {
                var isCompleted = false
                if (item.downloadId > 0 && dm != null) {
                    val query = android.app.DownloadManager.Query().setFilterById(item.downloadId)
                    val cursor = try { dm.query(query) } catch (_: Exception) { null }
                    cursor?.use {
                        if (it.moveToFirst()) {
                            val stCol = it.getColumnIndex(android.app.DownloadManager.COLUMN_STATUS)
                            if (stCol >= 0 && it.getInt(stCol) == android.app.DownloadManager.STATUS_SUCCESSFUL) {
                                isCompleted = true
                            }
                        }
                    }
                }
                if (!isCompleted && !item.filePath.isNullOrBlank()) {
                    val file = java.io.File(item.filePath)
                    if (file.exists() && file.length() > 0 && (item.fileSize <= 0 || file.length() >= item.fileSize)) {
                        isCompleted = true
                    }
                }
                if (isCompleted) {
                    updateDownloadStatus(item.id, "Completed")
                } else {
                    updateDownloadStatus(item.id, "Paused")
                }
            }
        }
    }

    // --- Recently Closed Tabs Operations ---

    fun addClosedTab(title: String, url: String, favicon: String? = null, batchId: String? = null) {
        if (url.isBlank() || url == "about:blank" || url == "panda://home") return
        val db = writableDatabase
        val values = ContentValues().apply {
            put("title", title.ifBlank { url })
            put("url", url)
            put("favicon", favicon)
            put("closed_at", System.currentTimeMillis())
            put("batch_id", batchId)
        }
        db.insert(TABLE_CLOSED_TABS, null, values)

        // Enforce max 25 entries limit
        db.execSQL("DELETE FROM $TABLE_CLOSED_TABS WHERE id NOT IN (SELECT id FROM $TABLE_CLOSED_TABS ORDER BY closed_at DESC LIMIT 25)")
    }

    fun getClosedTabs(): List<ClosedTabItem> {
        val list = mutableListOf<ClosedTabItem>()
        val db = readableDatabase
        val cursor = try {
            db.query(
                TABLE_CLOSED_TABS,
                arrayOf("id", "title", "url", "favicon", "closed_at", "batch_id"),
                null, null, null, null,
                "closed_at DESC"
            )
        } catch (_: Exception) { null }

        cursor?.use {
            val idIdx = it.getColumnIndexOrThrow("id")
            val titleIdx = it.getColumnIndexOrThrow("title")
            val urlIdx = it.getColumnIndexOrThrow("url")
            val favIdx = it.getColumnIndexOrThrow("favicon")
            val timeIdx = it.getColumnIndexOrThrow("closed_at")
            val batchIdx = it.getColumnIndexOrThrow("batch_id")
            while (it.moveToNext()) {
                list.add(
                    ClosedTabItem(
                        id = it.getLong(idIdx),
                        title = it.getString(titleIdx),
                        url = it.getString(urlIdx),
                        favicon = it.getString(favIdx),
                        closedAt = it.getLong(timeIdx),
                        batchId = it.getString(batchIdx)
                    )
                )
            }
        }
        return list
    }

    fun deleteClosedTab(id: Long) {
        val db = writableDatabase
        db.delete(TABLE_CLOSED_TABS, "id = ?", arrayOf(id.toString()))
    }

    fun deleteClosedTabsByBatch(batchId: String) {
        val db = writableDatabase
        db.delete(TABLE_CLOSED_TABS, "batch_id = ?", arrayOf(batchId))
    }

    fun clearClosedTabs() {
        val db = writableDatabase
        db.delete(TABLE_CLOSED_TABS, null, null)
    }
}
