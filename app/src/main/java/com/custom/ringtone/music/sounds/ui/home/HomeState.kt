package com.custom.ringtone.music.sounds.ui.home

import com.custom.ringtone.music.sounds.domain.Category


sealed interface HomeState {

    data object Idle : HomeState

    data object Loading : HomeState

    data class Success(
        val categories: List<Category>,
        val selectedCategoryId: Int?
    ) : HomeState

    data class Error(
        val message: Any
    ) : HomeState
}