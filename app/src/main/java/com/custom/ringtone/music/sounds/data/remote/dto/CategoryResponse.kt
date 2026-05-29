package com.custom.ringtone.music.sounds.data.remote.dto

import com.custom.ringtone.music.sounds.domain.Category

data class CategoryResponse(

    val status: Boolean,
    val data: List<Category>,
    val total: Int
)