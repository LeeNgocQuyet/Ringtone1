package com.custom.ringtone.music.sounds.ui.category_list

import com.custom.ringtone.music.sounds.domain.Category

sealed class CategoryState {
    data object Idle : CategoryState()
    data object Loading : CategoryState()
    data class Success(
        val categories: List<Category>,
        val selectedCategoryId: Int?,
        val categoryName: String?
    ) : CategoryState()
    data class Error(val message: Any) : CategoryState()
}