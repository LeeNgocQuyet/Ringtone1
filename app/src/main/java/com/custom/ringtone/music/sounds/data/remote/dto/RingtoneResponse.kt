package com.custom.ringtone.music.sounds.data.remote.dto

import com.custom.ringtone.music.sounds.domain.Ringtone


data class RingtoneResponse(
    val status: Boolean,
    val data: List<Ringtone>,
    val total: Int,
    val page: Int,
    val limit: Int
)

