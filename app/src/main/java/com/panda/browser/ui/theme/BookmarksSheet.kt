package com.panda.browser.ui.theme

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import com.panda.browser.engine.NetworkFilter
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.panda.browser.data.BookmarkItem
import com.panda.browser.data.BrowserDatabaseHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.InputStreamReader

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookmarksSheet(
    visible: Boolean,
    currentUrl: String,
    currentTitle: String,
    dbHelper: BrowserDatabaseHelper,
    onNavigate: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedFolder by remember { mutableStateOf(BrowserDatabaseHelper.FOLDER_MOBILE) }
    val bookmarksList = remember { mutableStateListOf<BookmarkItem>() }
    var isCurrentPageBookmarked by remember { mutableStateOf(false) }

    var pendingImportList by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importTargetFolder by remember { mutableStateOf(BrowserDatabaseHelper.FOLDER_MOBILE) }

    fun refresh() {
        bookmarksList.clear()
        bookmarksList.addAll(dbHelper.getBookmarks(selectedFolder))
        isCurrentPageBookmarked = dbHelper.isBookmarked(currentUrl)
    }

    LaunchedEffect(visible, currentUrl, selectedFolder) {
        refresh()
    }

    // HTML Bookmark Import Launcher
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val parsed = withContext(Dispatchers.IO) {
                    parseNetscapeBookmarks(context, uri)
                }
                if (parsed.isNotEmpty()) {
                    pendingImportList = parsed
                    importTargetFolder = selectedFolder
                    showImportDialog = true
                } else {
                    Toast.makeText(context, "No bookmarks found in selected file", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // HTML Bookmark Export Launcher
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/html")
    ) { uri: Uri? ->
        if (uri != null) {
            coroutineScope.launch {
                val allBookmarks = withContext(Dispatchers.IO) { dbHelper.getBookmarks(null) }
                val htmlContent = buildNetscapeBookmarkHtml(allBookmarks)
                withContext(Dispatchers.IO) {
                    try {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(htmlContent.toByteArray(Charsets.UTF_8))
                        }
                    } catch (_: Exception) {}
                }
                Toast.makeText(context, "Bookmarks exported successfully", Toast.LENGTH_SHORT).show()
            }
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
            // Header with Title & Import/Export actions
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
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Bookmarks",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { importLauncher.launch("*/*") }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Login,
                            contentDescription = "Import Bookmarks HTML",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(
                        onClick = { exportLauncher.launch("panda_bookmarks.html") }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                            contentDescription = "Export Bookmarks HTML",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Folder Switcher: Mobile Bookmarks vs Bookmark Bar (for desktop parity)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val mobileCount = dbHelper.getBookmarkCount(BrowserDatabaseHelper.FOLDER_MOBILE)
                val barCount = dbHelper.getBookmarkCount(BrowserDatabaseHelper.FOLDER_BAR)

                FilterChip(
                    selected = selectedFolder == BrowserDatabaseHelper.FOLDER_MOBILE,
                    onClick = {
                        selectedFolder = BrowserDatabaseHelper.FOLDER_MOBILE
                    },
                    label = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Mobile Bookmarks ($mobileCount)",
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )

                FilterChip(
                    selected = selectedFolder == BrowserDatabaseHelper.FOLDER_BAR,
                    onClick = {
                        selectedFolder = BrowserDatabaseHelper.FOLDER_BAR
                    },
                    label = {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Bookmark Bar ($barCount)",
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quick Bookmark / Unbookmark Current Page Action specifically for active folder
            if (currentUrl.isNotBlank() && currentUrl != "about:blank") {
                val isCurrentPageInThisFolder = bookmarksList.any { it.url == currentUrl }
                FilledTonalButton(
                    onClick = {
                        if (isCurrentPageInThisFolder) {
                            dbHelper.deleteBookmarkByUrl(currentUrl)
                        } else {
                            dbHelper.addBookmark(
                                title = currentTitle.ifBlank { currentUrl },
                                url = currentUrl,
                                folder = selectedFolder
                            )
                        }
                        refresh()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (isCurrentPageInThisFolder) Icons.Rounded.BookmarkRemove else Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCurrentPageInThisFolder) "Remove this tab from $selectedFolder" else "Bookmark this tab into $selectedFolder",
                        style = MaterialTheme.typography.labelLarge
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            if (bookmarksList.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No bookmarks in $selectedFolder yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Use the upload button above to import from Brave or Chrome HTML.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(bookmarksList, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .pointerInput(item.url) {
                                    detectTapGestures(
                                        onPress = {
                                            // Speculative DNS pre-warming on touch-down (ACTION_DOWN) on Dispatchers.IO (Optimization #7)
                                            NetworkFilter.prewarmDns(item.url)
                                            tryAwaitRelease()
                                            onNavigate(item.url)
                                            onDismiss()
                                        }
                                    )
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
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.url,
                                            style = MaterialTheme.typography.bodySmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        dbHelper.deleteBookmark(item.id)
                                        refresh()
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "Delete Bookmark",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog for choosing target folder when importing from HTML
    if (showImportDialog && pendingImportList.isNotEmpty()) {
        AlertDialog(
            onDismissRequest = {
                showImportDialog = false
                pendingImportList = emptyList()
            },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Login,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text("Import Bookmarks", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Found ${pendingImportList.size} bookmarks in the selected file.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Choose destination section:",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = importTargetFolder == BrowserDatabaseHelper.FOLDER_MOBILE,
                            onClick = { importTargetFolder = BrowserDatabaseHelper.FOLDER_MOBILE },
                            label = { Text("Mobile Bookmarks") },
                            modifier = Modifier.weight(1f)
                        )
                        FilterChip(
                            selected = importTargetFolder == BrowserDatabaseHelper.FOLDER_BAR,
                            onClick = { importTargetFolder = BrowserDatabaseHelper.FOLDER_BAR },
                            label = { Text("Bookmark Bar") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val importedCount = dbHelper.addBookmarksBatch(pendingImportList, importTargetFolder)
                        selectedFolder = importTargetFolder
                        refresh()
                        showImportDialog = false
                        pendingImportList = emptyList()
                        Toast.makeText(context, "Successfully imported $importedCount bookmarks into $importTargetFolder", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Import")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showImportDialog = false
                        pendingImportList = emptyList()
                    }
                ) {
                    Text("Cancel")
                }
            },
            shape = RoundedCornerShape(24.dp)
        )
    }
}

/**
 * Parses Netscape Bookmark HTML format exported from Brave, Chrome, Firefox, or Edge.
 */
private fun parseNetscapeBookmarks(context: android.content.Context, uri: Uri): List<Pair<String, String>> {
    val result = mutableListOf<Pair<String, String>>()
    try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8)).use { reader ->
                val linkRegex = """<a\s+[^>]*?href\s*=\s*["']([^"']+)["'][^>]*>(.*?)</a>""".toRegex(RegexOption.IGNORE_CASE)
                var line = reader.readLine()
                while (line != null) {
                    linkRegex.findAll(line).forEach { match ->
                        val url = match.groupValues[1].trim()
                        val rawTitle = match.groupValues[2].trim()
                        val title = rawTitle
                            .replace("&amp;", "&")
                            .replace("&lt;", "<")
                            .replace("&gt;", ">")
                            .replace("&quot;", "\"")
                            .replace("&#39;", "'")
                            .ifBlank { url }

                        if (url.startsWith("http://") || url.startsWith("https://")) {
                            result.add(Pair(title, url))
                        }
                    }
                    line = reader.readLine()
                }
            }
        }
    } catch (_: Exception) {}
    return result
}

/**
 * Generates standard Netscape Bookmark HTML structure compatible with all browsers.
 */
private fun buildNetscapeBookmarkHtml(bookmarks: List<BookmarkItem>): String {
    val sb = StringBuilder()
    sb.append("<!DOCTYPE NETSCAPE-Bookmark-file-1>\n")
    sb.append("<META HTTP-EQUIV=\"Content-Type\" CONTENT=\"text/html; charset=UTF-8\">\n")
    sb.append("<TITLE>Bookmarks</TITLE>\n")
    sb.append("<H1>Bookmarks</H1>\n")
    sb.append("<DL><p>\n")

    val mobileList = bookmarks.filter { it.folder == BrowserDatabaseHelper.FOLDER_MOBILE }
    val barList = bookmarks.filter { it.folder == BrowserDatabaseHelper.FOLDER_BAR }

    sb.append("    <DT><H3>Mobile Bookmarks</H3>\n")
    sb.append("    <DL><p>\n")
    for (item in mobileList) {
        sb.append("        <DT><A HREF=\"${item.url}\" ADD_DATE=\"${item.createdAt / 1000}\">${item.title}</A>\n")
    }
    sb.append("    </DL><p>\n")

    sb.append("    <DT><H3>Bookmark Bar</H3>\n")
    sb.append("    <DL><p>\n")
    for (item in barList) {
        sb.append("        <DT><A HREF=\"${item.url}\" ADD_DATE=\"${item.createdAt / 1000}\">${item.title}</A>\n")
    }
    sb.append("    </DL><p>\n")

    sb.append("</DL><p>\n")
    return sb.toString()
}
