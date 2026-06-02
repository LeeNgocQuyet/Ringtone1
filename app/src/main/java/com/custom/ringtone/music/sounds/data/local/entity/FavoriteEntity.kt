package com.custom.ringtone.music.sounds.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.custom.ringtone.music.sounds.util.AudioSource

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val ringtoneId: String,
    val duration: Long,
    val title: String,
    val audioUrl: String,
    val categoryId: Int,
    @ColumnInfo(defaultValue = "'RINGTONE'")
    val source: AudioSource = AudioSource.RINGTONE,
)
