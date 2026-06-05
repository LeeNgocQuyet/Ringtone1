package com.custom.ringtone.music.sounds.data.datastore

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray

private val Context.dataStore by preferencesDataStore(name = "app_prefs")

class DataStoreManager(private val context: Context) {
    object PrefKeys {
        val ONBOARDING_SHOWN = booleanPreferencesKey("onboarding_shown")
        val NOTIFICATION_CARD_COUNT = intPreferencesKey("notification_card_count")
        val SEARCH_HISTORY = stringPreferencesKey("search_history")
        val SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
    }

    val onboardingShownFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs ->
            prefs[PrefKeys.ONBOARDING_SHOWN] ?: false
        }
    suspend fun setOnboardingShown() {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.ONBOARDING_SHOWN] = true
        }
    }
    val notificationCardCountFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[PrefKeys.NOTIFICATION_CARD_COUNT] ?: 0
    }
    suspend fun incrementNotificationCardCount() {
        context.dataStore.edit { prefs ->
            val current = prefs[PrefKeys.NOTIFICATION_CARD_COUNT] ?: 0
            prefs[PrefKeys.NOTIFICATION_CARD_COUNT] = current + 1
        }
    }

    val searchHistoryFlow: Flow<List<String>> =
        context.dataStore.data.map { prefs ->
            prefs[PrefKeys.SEARCH_HISTORY]?.let { value ->
                runCatching {
                    val array = JSONArray(value)
                    List(array.length()) { index -> array.getString(index) }
                }.getOrDefault(emptyList())
            } ?: emptyList()
        }

    suspend fun setSearchHistory(history: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.SEARCH_HISTORY] = JSONArray(history).toString()
        }
    }

    suspend fun getSelectedLanguage(): String? {
        return context.dataStore.data.first()[PrefKeys.SELECTED_LANGUAGE]
    }

    suspend fun setSelectedLanguage(languageCode: String) {
        context.dataStore.edit { prefs ->
            prefs[PrefKeys.SELECTED_LANGUAGE] = languageCode
        }
    }
}
