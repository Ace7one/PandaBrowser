package com.panda.browser.ui.theme

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Comment
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class ReaderTheme(val bg: Color, val text: Color, val label: String) {
    LIGHT(Color(0xFFFFFFFF), Color(0xFF1E1E1E), "Light"),
    SEPIA(Color(0xFFFBF0D9), Color(0xFF5F4B32), "Sepia"),
    DARK(Color(0xFF222428), Color(0xFFE4E4E6), "Dark"),
    AMOLED(Color(0xFF000000), Color(0xFFCCCCCC), "Black")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderModeSheet(
    visible: Boolean,
    title: String,
    url: String,
    extractedContent: String,
    onSaveArticle: ((String, String) -> Unit)? = null,
    onReadLater: ((String, String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var fontSize by remember { mutableFloatStateOf(18f) }
    var isSerif by remember { mutableStateOf(false) }
    var currentTheme by remember { mutableStateOf(ReaderTheme.SEPIA) }
    var isArticleSaved by remember { mutableStateOf(false) }
    var isReadLaterSaved by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = currentTheme.bg,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Surface(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(width = 36.dp, height = 4.dp),
                shape = CircleShape,
                color = currentTheme.text.copy(alpha = 0.3f)
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
        ) {
            // Header Bar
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
                        imageVector = Icons.Rounded.AutoStories,
                        contentDescription = null,
                        tint = currentTheme.text,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Reading Mode",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = currentTheme.text
                    )
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = currentTheme.text
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Reader Controls Bar (Font Size, Font Family, Theme)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = currentTheme.text.copy(alpha = 0.08f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Font size controls
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilledTonalIconButton(
                            onClick = { if (fontSize > 14f) fontSize -= 2f },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Text("A-", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                        Text(
                            text = "${fontSize.toInt()}sp",
                            style = MaterialTheme.typography.labelMedium,
                            color = currentTheme.text
                        )
                        FilledTonalIconButton(
                            onClick = { if (fontSize < 30f) fontSize += 2f },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Text("A+", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }

                    // Font Family toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { isSerif = !isSerif }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (isSerif) "Serif" else "Sans",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = currentTheme.text
                        )
                    }

                    // Theme selector dots
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ReaderTheme.entries.forEach { theme ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(theme.bg)
                                    .border(
                                        width = if (currentTheme == theme) 2.5.dp else 1.dp,
                                        color = if (currentTheme == theme) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                                        shape = CircleShape
                                    )
                                    .clickable { currentTheme = theme }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons: Save Article, Read Later, Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Save Article
                FilledTonalButton(
                    onClick = {
                        isArticleSaved = true
                        onSaveArticle?.invoke(title, url)
                        Toast.makeText(context, "Article saved offline", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isArticleSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isArticleSaved) "Saved" else "Save Article",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }

                // Read Later
                FilledTonalButton(
                    onClick = {
                        isReadLaterSaved = true
                        onReadLater?.invoke(title, url)
                        Toast.makeText(context, "Added to Read Later", Toast.LENGTH_SHORT).show()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bookmark,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isReadLaterSaved) "In List" else "Read Later",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }

                // Share
                FilledTonalButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, title)
                            putExtra(Intent.EXTRA_TEXT, "$title\n$url")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Article"))
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Article Body
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = title.ifBlank { "Article" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    fontFamily = if (isSerif) FontFamily.Serif else FontFamily.SansSerif,
                    color = currentTheme.text,
                    lineHeight = 32.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = url,
                    style = MaterialTheme.typography.labelSmall,
                    color = currentTheme.text.copy(alpha = 0.5f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                val content = extractedContent.ifBlank {
                    "No article body detected on this page. Reading mode works best on news sites, blogs, and documentation pages."
                }

                Text(
                    text = content,
                    fontSize = fontSize.sp,
                    lineHeight = (fontSize * 1.6f).sp,
                    fontFamily = if (isSerif) FontFamily.Serif else FontFamily.SansSerif,
                    color = currentTheme.text
                )

                Spacer(modifier = Modifier.height(36.dp))
            }
        }
    }
}
