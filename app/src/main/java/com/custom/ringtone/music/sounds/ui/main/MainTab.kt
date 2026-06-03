package com.custom.ringtone.music.sounds.ui.main

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.custom.ringtone.music.sounds.R

enum class MainTab(@StringRes val titleRes: Int, @DrawableRes val icon: Int) {
    Home(R.string.main_tab_home, R.drawable.home),
    Download(R.string.main_tab_download, R.drawable.download),
    Category(R.string.main_tab_category, R.drawable.category),
    Playlist(R.string.main_tab_playlist, R.drawable.playlist),
}