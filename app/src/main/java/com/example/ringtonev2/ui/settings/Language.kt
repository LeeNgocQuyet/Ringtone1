package com.example.ringtonev2.ui.settings

import androidx.annotation.DrawableRes

data class Language(
    val code: String,
    val name: String,
    val nativeName: String,
    @DrawableRes val flagRes: Int
)