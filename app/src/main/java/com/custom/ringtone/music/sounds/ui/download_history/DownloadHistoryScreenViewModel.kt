package com.custom.ringtone.music.sounds.ui.download_history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import com.custom.ringtone.music.sounds.util.AudioSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.collections.filter

@HiltViewModel
class DownloadHistoryScreenViewModel @Inject constructor(
    private val repository: RingtoneRepository
) : ViewModel() {

    val downloadHistoryState = repository.observeDownloadedRingtones()
        .map { downloads ->
            downloads.filter { ringtone ->
                ringtone.source == AudioSource.TIKTOK
            }
        }
        .map<List<Ringtone>, DownloadHistoryState> { downloads ->
            DownloadHistoryState.Success(downloads)
        }
        .catch {
            emit(DownloadHistoryState.Error(R.string.unknown_error))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DownloadHistoryState.Loading
        )

    private val _currentPlayingId = MutableStateFlow<String?>(null)
    val currentPlayingId = _currentPlayingId.asStateFlow()

    private val _playingAudioUrl = MutableStateFlow<String?>(null)
    val playingAudioUrl = _playingAudioUrl.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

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

    fun togglePlaying(ringtone: Ringtone) {
        if (_currentPlayingId.value == ringtone.id) {
            _isPlaying.value = !_isPlaying.value
        } else {
            _currentPlayingId.value = ringtone.id
            _playingAudioUrl.value = ringtone.audioPath
            _isPlaying.value = true
        }
    }

    fun onPlaybackCompleted() {
        _isPlaying.value = false
    }

    fun toggleFavorite(ringtone: Ringtone) {
        viewModelScope.launch {
            repository.toggleFavorite(ringtone)
        }
    }
}
