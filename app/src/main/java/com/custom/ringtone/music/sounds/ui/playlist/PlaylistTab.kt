package com.custom.ringtone.music.sounds.ui.playlist

sealed class PlaylistTab {
    data object Downloads : PlaylistTab()
    data object Favorites : PlaylistTab()
}