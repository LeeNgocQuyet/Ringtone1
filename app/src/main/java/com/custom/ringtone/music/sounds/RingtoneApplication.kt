package com.custom.ringtone.music.sounds

import android.app.Application
import com.custom.ringtone.music.sounds.ui.language.LanguageManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RingtoneApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        LanguageManager.restoreSavedLanguage(this)
    }
}