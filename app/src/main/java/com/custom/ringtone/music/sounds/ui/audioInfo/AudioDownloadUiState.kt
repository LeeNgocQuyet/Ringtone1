package com.custom.ringtone.music.sounds.ui.audioInfo

sealed interface AudioDownloadUiState {
    data object Idle : AudioDownloadUiState
    data class Downloading(val progress: Float) : AudioDownloadUiState
    data class Success(val savedPath: String) : AudioDownloadUiState
    data object Error : AudioDownloadUiState
}
