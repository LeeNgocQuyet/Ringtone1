package com.custom.ringtone.music.sounds.ui.ringtone_preview

import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneAudioPreview

sealed class RingtoneAudioPreviewState {
    object Idle : RingtoneAudioPreviewState()
    object Loading : RingtoneAudioPreviewState()

    data class Success(
        val data: RingtoneAudioPreview,
        val ringtone: Ringtone
    ) : RingtoneAudioPreviewState()

    data class Error(val message: Any) : RingtoneAudioPreviewState()
}