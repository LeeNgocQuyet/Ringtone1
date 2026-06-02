package com.custom.ringtone.music.sounds.domain

import com.custom.ringtone.music.sounds.util.AudioSource
import com.google.gson.annotations.SerializedName

data class Ringtone(
    val id: String,
    @SerializedName("category_id")
    val categoryId: Int?,
    val name: String?,
    @SerializedName("watch_count")
    val watchCount: Int?,
    @SerializedName("audio_path")
    val audioPath: String?,
    val image: String?,
    val duration: Long,
    val source: AudioSource? = AudioSource.RINGTONE,
)
