package com.custom.ringtone.music.sounds.ui.language.model

import androidx.annotation.DrawableRes

data class Language(
    val code: String,
    val name: String,
    val nativeName: String,
    @param:DrawableRes val flagRes: Int
)