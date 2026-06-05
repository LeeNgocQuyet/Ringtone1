package com.custom.ringtone.music.sounds.ui.language

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.custom.ringtone.music.sounds.ui.language.model.Language
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
) : ViewModel() {

    val currentLanguage: StateFlow<String> = LanguageManager.currentLanguage
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = LanguageManager.getCurrentLanguage()
        )

    val availableLanguages: List<Language> = LanguageManager.getAvailableLanguages()

    fun changeLanguage(languageCode: String) {
        viewModelScope.launch {
            LanguageManager.setLanguage(appContext, languageCode)
        }
    }
}