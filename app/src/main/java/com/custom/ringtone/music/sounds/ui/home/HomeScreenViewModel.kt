package com.custom.ringtone.music.sounds.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import com.custom.ringtone.music.sounds.data.repository.RingtonePagingSource
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val api: ApiService,
    private val repository: RingtoneRepository
) : ViewModel() {

    private val _homeState = MutableStateFlow<HomeState>(HomeState.Idle)
    val homeState = _homeState.asStateFlow()

    private val categoryPagingFlows = mutableMapOf<Int, Flow<PagingData<Ringtone>>>()

    fun ringtonesForCategory(categoryId: Int): Flow<PagingData<Ringtone>> {
        return categoryPagingFlows.getOrPut(categoryId) {
            Pager(
                config = PagingConfig(
                    pageSize = 25,
                    enablePlaceholders = false
                ),
                pagingSourceFactory = {
                    RingtonePagingSource(api, categoryId = categoryId.toString())
                }
            ).flow.cachedIn(viewModelScope)
        }
    }

    private val _currentPlayingId = MutableStateFlow<String?>(null)
    val currentPlayingId = _currentPlayingId.asStateFlow()

    private val _playingAudioUrl = MutableStateFlow<String?>(null)
    val playingAudioUrl = _playingAudioUrl.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    val favoriteIds =
        repository.observeFavorites()
            .map { list ->
                list.map {
                    it.id
                }.toSet()
            }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptySet()
            )
    init {
        loadCategories()
    }

    fun reloadInternet() {
        _homeState.value = HomeState.Loading
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                _homeState.value = HomeState.Loading

                val response = api.getCategories()

                if (!response.status || response.data.isEmpty()) {
                    _homeState.value = HomeState.Error(R.string.category_not_found)
                    return@launch
                }

                val categories = response.data
                val firstCategoryId = categories.first().id

                _homeState.value = HomeState.Success(
                    categories = categories,
                    selectedCategoryId = firstCategoryId
                )

            } catch (e: Exception) {
                _homeState.value = HomeState.Error(e.message ?: R.string.unknown_error)
            }
        }
    }

    fun selectCategory(id: Int?) {
        val current = _homeState.value as? HomeState.Success ?: return
        _homeState.value = current.copy(selectedCategoryId = id)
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

    fun onPlaybackCompleted(){
        _isPlaying.value = false
    }
    //https://dwork.dmobin.studio/l/1630?view=7299&task_code=gc5zs8kau
    fun stopPlayback() {
        _isPlaying.value = false
        _currentPlayingId.value = null
        _playingAudioUrl.value = null
    }

    fun toggleFavorite(
        ringtone: Ringtone
    ) {

        viewModelScope.launch {

            repository
                .toggleFavorite(ringtone)
        }
    }

    fun isFavorite(
        ringtoneId: String
    ): Flow<Boolean> {

        return repository
            .isFavorite(ringtoneId)
    }
}
