package com.custom.ringtone.music.sounds.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.data.remote.api.ApiService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject


@HiltViewModel
class CategoryScreenViewModel @Inject constructor(
    private val api: ApiService,
) : ViewModel() {
    private val _categoryState = MutableStateFlow<CategoryState>(CategoryState.Idle)
    val categoryState: StateFlow<CategoryState> = _categoryState


    init {
        loadCategories()
    }

    fun resetCategoryState() {
        _categoryState.value = CategoryState.Idle
    }

    fun reloadInternet() {
        if (_categoryState.value is CategoryState.Loading ||
            _categoryState.value is CategoryState.Success
        ) {
            return
        }

        loadCategories()
    }

    private fun loadCategories() {
        if (_categoryState.value is CategoryState.Loading) return

        _categoryState.value =
            CategoryState.Loading

        viewModelScope.launch {
            try {
                val categoryResponse =
                    api.getCategories()

                if (!categoryResponse.status) {
                    _categoryState.value =
                        CategoryState.Error(R.string.load_category_failed)
                    return@launch
                }

                if (categoryResponse.data.isEmpty()) {
                    _categoryState.value =
                        CategoryState.Error(R.string.category_list_is_empty)
                    return@launch
                }

                _categoryState.value =
                    CategoryState.Success(
                        categoryResponse.data
                    )
            } catch (e: Exception) {
                _categoryState.value =
                    CategoryState.Error(
                        R.string.unknown_error
                    )
            }
        }
    }
}