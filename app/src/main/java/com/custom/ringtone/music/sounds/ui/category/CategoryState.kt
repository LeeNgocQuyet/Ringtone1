package com.custom.ringtone.music.sounds.ui.category

import com.custom.ringtone.music.sounds.domain.Category

sealed class CategoryState {
    object Idle : CategoryState()
    object Loading : CategoryState()
    data class Success(val list: List<Category>) : CategoryState()
    data class Error(val message: Any) : CategoryState()
}