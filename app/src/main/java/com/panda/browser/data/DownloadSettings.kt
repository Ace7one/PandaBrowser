package com.panda.browser.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Operational settings for file downloads, storage destinations, and network acceleration.
 */
class DownloadSettings {
    // 1. Download location (human-readable label and optional custom path)
    var downloadLocation by mutableStateOf("Internal Storage / Downloads")
    var customDownloadPath by mutableStateOf("")

    // 2. Ask me where to save files toggle (off by default)
    var askWhereToSaveFiles by mutableStateOf(false)

    // 3. Automatically open files when possible toggle (on by default)
    var autoOpenFiles by mutableStateOf(true)

    // 4. Show download progress notification toggle (on by default)
    var showProgressNotification by mutableStateOf(true)

    // 5. Parallel Downloading acceleration toggle (on by default)
    var parallelDownloading by mutableStateOf(true)
}
