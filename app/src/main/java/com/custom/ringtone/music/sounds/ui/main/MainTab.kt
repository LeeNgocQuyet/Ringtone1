package com.custom.ringtone.music.sounds.ui.main

import androidx.annotation.DrawableRes
import com.custom.ringtone.music.sounds.R

enum class MainTab(val title: String, @DrawableRes val icon: Int) {
    Home("Home", R.drawable.home),
    Download("Download", R.drawable.download),
    Category("Category", R.drawable.category),
    Playlist("Playlist", R.drawable.playlist),
}