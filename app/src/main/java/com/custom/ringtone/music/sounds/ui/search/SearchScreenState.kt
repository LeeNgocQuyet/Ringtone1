package com.custom.ringtone.music.sounds.ui.search

data class SearchScreenState(
    val query: String = "",
    val submittedQuery: String = "",
    val history: List<String> = listOf("Lo-fi", "Chill", "Techno", "Drake", "Anime Opening", "Chill")
)
