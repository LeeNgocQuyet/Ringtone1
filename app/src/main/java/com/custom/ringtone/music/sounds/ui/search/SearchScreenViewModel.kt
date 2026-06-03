package com.custom.ringtone.music.sounds.ui.search

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.custom.ringtone.music.sounds.data.datastore.DataStoreManager
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import com.custom.ringtone.music.sounds.data.repository.RingtonePagingSource
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class SearchScreenViewModel @Inject constructor(
    private val repository: RingtoneRepository,
    private val api: ApiService,
    @ApplicationContext appContext: Context
) : ViewModel() {

    private val dataStoreManager = DataStoreManager(appContext)

    private val _uiState = MutableStateFlow(SearchScreenState())
    val uiState = _uiState.asStateFlow()

    private val _currentPlayingId = MutableStateFlow<String?>(null)
    val currentPlayingId = _currentPlayingId.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying = _isPlaying.asStateFlow()

    private val _submittedQuery = MutableStateFlow("")

    val suggestions = Pager(
        config = PagingConfig(
            pageSize = 25,
            prefetchDistance = 5,
            enablePlaceholders = false,
            initialLoadSize = 25
        ),
        pagingSourceFactory = { RingtonePagingSource(api, query = null) }
    ).flow.cachedIn(viewModelScope)

    val ringtones = _submittedQuery
        .debounce(300L)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            Pager(
                config = PagingConfig(
                    pageSize = 25,
                    prefetchDistance = 5,
                    enablePlaceholders = false,
                    initialLoadSize = 25
                ),
                pagingSourceFactory = { RingtonePagingSource(api, query = query.ifBlank { null }) }
            ).flow
        }
        .cachedIn(viewModelScope)

    val favoriteIds = repository.observeFavorites()
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

    init {
        viewModelScope.launch {
            dataStoreManager.searchHistoryFlow.collect { history ->
                _uiState.update { it.copy(history = history) }
            }
        }
        viewModelScope.launch {
            uiState
                .map { it.query.trim() }
                .debounce(400L)
                .distinctUntilChanged()
                .collect { query ->
                    _submittedQuery.value = query
                    _uiState.update { it.copy(submittedQuery = query) }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onClear() {
        _uiState.update { it.copy(query = "", submittedQuery = "") }
        _submittedQuery.value = ""
    }

    fun submitSearch() {
        val query = _uiState.value.query.trim()
        if (query.isBlank()) return

        _submittedQuery.value = query
        _uiState.update { it.copy(submittedQuery = query) }
        saveHistory(query)
    }

    fun useHistoryItem(value: String) {
        _uiState.update { it.copy(query = value) }
        _submittedQuery.value = value
        _uiState.update { it.copy(submittedQuery = value) }
        saveHistory(value)
    }

    fun removeHistoryItem(value: String) {
        val updated = _uiState.value.history.filter { it != value }
        _uiState.update { it.copy(history = updated) }
        viewModelScope.launch { dataStoreManager.setSearchHistory(updated) }
    }

    fun togglePlaying(ringtoneId: String) {
        if (_currentPlayingId.value == ringtoneId) {
            _isPlaying.update { !it }
        } else {
            _currentPlayingId.value = ringtoneId
            _isPlaying.value = true
        }
    }

    fun onPlaybackCompleted() {
        _isPlaying.value = false
    }

    fun toggleFavorite(ringtone: Ringtone) {
        viewModelScope.launch { repository.toggleFavorite(ringtone) }
    }


    private fun saveHistory(query: String) {
        val updated = buildList {
            add(query)
            addAll(_uiState.value.history.filterNot { it.equals(query, ignoreCase = true) })
        }.take(MAX_HISTORY_SIZE)
        _uiState.update { it.copy(history = updated) }
        viewModelScope.launch { dataStoreManager.setSearchHistory(updated) }
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 12
    }
}
