package com.custom.ringtone.music.sounds.ui.playlist
import com.custom.ringtone.music.sounds.domain.Ringtone

data class PlaylistState(
    val isLoading: Boolean = false,
    val selectedTab: PlaylistTab = PlaylistTab.Downloads,
    val downloads: List<Ringtone> = emptyList(),
    val favorites: List<Ringtone> = emptyList()
)