package com.custom.ringtone.music.sounds.ui.settings

import androidx.annotation.DrawableRes

data class Language(
    val code: String,
    val name: String,
    val nativeName: String,
    @DrawableRes val flagRes: Int
)