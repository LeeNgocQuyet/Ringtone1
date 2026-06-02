package com.custom.ringtone.music.sounds.ui.download_history

import com.custom.ringtone.music.sounds.data.local.entity.TikTokDownloadEntity
import com.custom.ringtone.music.sounds.domain.Ringtone

sealed class DownloadHistoryState {
    data object Idle : DownloadHistoryState()
    data object Loading : DownloadHistoryState()
    data class Success(
        val downloads: List<Ringtone>
    ) : DownloadHistoryState()
    data class Error(val message: Any) : DownloadHistoryState()
}