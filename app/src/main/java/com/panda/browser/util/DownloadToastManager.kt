package com.panda.browser.util

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed class DownloadToastEvent {
    data class Started(val fileName: String) : DownloadToastEvent()
    data class Completed(val fileName: String) : DownloadToastEvent()
    data class Failed(val fileName: String, val reason: String? = null) : DownloadToastEvent()
}

object DownloadToastManager {
    private val _events = MutableSharedFlow<DownloadToastEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<DownloadToastEvent> = _events.asSharedFlow()

    fun post(event: DownloadToastEvent) {
        _events.tryEmit(event)
    }
}
