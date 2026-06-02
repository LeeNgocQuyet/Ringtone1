package com.custom.ringtone.music.sounds.ui.playlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import com.custom.ringtone.music.sounds.util.AudioSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlaylistScreenViewModel @Inject constructor(
    private val repository: RingtoneRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow<PlaylistTab>(PlaylistTab.Downloads)

    private val downloadedRingtones = repository.observeDownloadedRingtones()
        .map { downloads ->
            downloads.filter { ringtone ->
                ringtone.source == AudioSource.TIKTOK
            }
        }
        .catch {
            emit(emptyList())
        }

    private val favorites = repository.observeFavorites()
        .catch {
            emit(emptyList())
        }

    val uiState: StateFlow<PlaylistState> =
        combine(
            selectedTab,
            downloadedRingtones,
            favorites
        ) { tab, downloads, favorites ->
            PlaylistState(
                isLoading = false,
                selectedTab = tab,
                downloads = downloads,
                favorites = favorites
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PlaylistState(isLoading = true)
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

    fun selectTab(tab: PlaylistTab) {
        if (selectedTab.value != tab) {
            stopPlayback()
        }
        selectedTab.value = tab
    }
    //https://dwork.dmobin.studio/l/1630?view=7299&task_code=rhcq0zkdr
    fun onPlaybackCompleted() {
        _isPlaying.value = false
    }
    fun stopPlayback() {
        _isPlaying.value = false
        _currentPlayingId.value = null
        _playingAudioUrl.value = null
    }

    fun togglePlaying(ringtone: Ringtone) {
        if (_currentPlayingId.value == ringtone.id) {
            _isPlaying.value = !_isPlaying.value
        } else {
            _currentPlayingId.value = ringtone.id
            _playingAudioUrl.value = ringtone.audioPath
            _isPlaying.value = true
        }
    }

    fun toggleFavorite(ringtone: Ringtone) {
        viewModelScope.launch {
            repository.toggleFavorite(ringtone)
        }
    }
}
