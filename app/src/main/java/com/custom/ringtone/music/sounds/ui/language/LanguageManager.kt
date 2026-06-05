package com.custom.ringtone.music.sounds.ui.language

import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.LocaleList
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.custom.ringtone.music.sounds.R
import com.custom.ringtone.music.sounds.data.datastore.DataStoreManager
import com.custom.ringtone.music.sounds.ui.language.model.Language
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import java.util.Locale

object LanguageManager {

    private val _currentLanguage = MutableStateFlow(getCurrentLanguage())
    val currentLanguage: StateFlow<String> = _currentLanguage.asStateFlow()

    fun getCurrentLanguage(): String {
        val appLocale = AppCompatDelegate.getApplicationLocales().get(0)
        return appLocale?.language ?: Locale.getDefault().language
    }

    fun restoreSavedLanguage(context: Context) {
        runBlocking {
            val savedLanguage = DataStoreManager(context).getSelectedLanguage()
            if (!savedLanguage.isNullOrBlank()) {
                setLanguage(context, savedLanguage)
            }
        }
    }

    suspend fun setLanguage(context: Context, languageCode: String) {
        DataStoreManager(context).setSelectedLanguage(languageCode)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                LocaleList.forLanguageTags(languageCode)
        } else {
            AppCompatDelegate.setApplicationLocales(
                LocaleListCompat.forLanguageTags(languageCode)
            )
        }
        _currentLanguage.value = languageCode
    }

    fun getAvailableLanguages(): List<Language> = listOf(
        Language("en", "English", "English", R.drawable.ic_en),
        Language("es", "Spanish", "Español", R.drawable.ic_flag_es),
        Language("pt", "Portuguese", "Português", R.drawable.ic_flag_pt),
        Language("tr", "Turkish", "Türkçe", R.drawable.ic_flag_tr),
        Language("ja", "Japanese", "日本語", R.drawable.ic_flag_ja),
        Language("id", "Indonesian", "Bahasa Indonesia", R.drawable.ic_flag_id),
        Language("it", "Italian", "Italiano", R.drawable.ic_flag_it),
        Language("vi", "Vietnamese", "Tiếng Việt", R.drawable.ic_vi),
        Language("th", "Thai", "ภาษาไทย", R.drawable.ic_flag_th),
        Language("ms", "Malay", "Bahasa Melayu", R.drawable.ic_flag_ms),
        Language("fr", "French", "Français", R.drawable.ic_flag_fr),
        Language("de", "German", "Deutsch", R.drawable.ic_flag_de),
    )

    fun getLanguageName(code: String): String {
        return getAvailableLanguages().find { it.code == code }?.nativeName ?: "English"
    }
}
