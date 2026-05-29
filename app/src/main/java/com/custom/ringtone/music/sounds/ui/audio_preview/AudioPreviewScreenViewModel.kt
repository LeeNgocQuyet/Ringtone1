package com.custom.ringtone.music.sounds.ui.audio_preview

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.custom.ringtone.music.sounds.util.RingtoneType
import com.custom.ringtone.music.sounds.util.SystemRingtoneHelper
import javax.inject.Inject

@HiltViewModel
class AudioPreviewScreenViewModel @Inject constructor(
    private val repository: RingtoneRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AudioPreviewUiState())
    val uiState = _uiState.asStateFlow()

    val favoriteIds =
        repository.observeFavorites()
            .map { list ->
                list.map { it.id }.toSet()
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptySet()
            )

    fun load(audioId: String) {
        viewModelScope.launch {

            val audio = repository.getDownloadedRingtoneById(audioId)

            _uiState.value = _uiState.value.copy(
                title = audio?.title ?: "",
                duration = audio?.duration ?: 0L,
                audioPath = audio?.filePath ?: ""
            )
        }
    }

    fun toggleFavorite(ringtoneId: String) {
        viewModelScope.launch {
            val ringtoneEntity = repository.getDownloadedRingtoneById(ringtoneId)

            ringtoneEntity ?: return@launch

            val ringtone = Ringtone(
                id = ringtoneEntity.id,
                categoryId = ringtoneEntity.category.toIntOrNull(),
                name = ringtoneEntity.title,
                duration = ringtoneEntity.duration,
                audioPath = ringtoneEntity.audioUrl,
                watchCount = ringtoneEntity.plays,
                image = ringtoneEntity.coverUrl,
            )

            repository.toggleFavorite(ringtone)
        }
    }

    fun seekTo(position: Long) {
        _uiState.value = _uiState.value.copy(
            currentPosition = position
        )
    }

    fun setPlaying(isPlaying: Boolean) {
        _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
    }

    fun setAsSystemSound(context: Context, type: RingtoneType, onSuccess: () -> Unit) {
        val state = _uiState.value
        viewModelScope.launch {
            val success = SystemRingtoneHelper.setAsSystemSound(
                context = context,
                audioPath = state.audioPath,
                title = state.title,
                type = type,
            )
            if (success) onSuccess()
        }
    }
}
