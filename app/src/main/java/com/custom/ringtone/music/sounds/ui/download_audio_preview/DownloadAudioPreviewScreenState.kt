package com.custom.ringtone.music.sounds.ui.download_audio_preview

data class DownloadAudioPreviewUiState(
    val title: String = "",
    val audioPath: String = "",
    val duration: Long = 0L,
    val currentPosition: Long = 0L,
    val isPlaying: Boolean = false,
    val isLoading: Boolean = false
)