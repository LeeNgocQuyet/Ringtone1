package com.custom.ringtone.music.sounds.ui.download

import com.custom.ringtone.music.sounds.data.remote.dto.TikTokData

sealed class AudioState {
    object Idle : AudioState()
    object Loading : AudioState()
    data class Success(val data: TikTokData) : AudioState()
    data class Error(val message: Any) : AudioState()
}