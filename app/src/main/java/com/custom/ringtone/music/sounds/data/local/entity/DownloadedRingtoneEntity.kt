package com.custom.ringtone.music.sounds.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import com.custom.ringtone.music.sounds.util.AudioSource

@Entity(
    tableName = "ringtones",
    primaryKeys = ["id"],
)
data class DownloadedRingtoneEntity(
    val id: String,
    val position: Int,
    val title: String,
    val artist: String,
    val category: String,
    val duration: Long,
    val coverUrl: String,
    val audioUrl: String,
    val plays: Int,
    val cachedAt: Long,
    val filePath: String?,
    @ColumnInfo(defaultValue = "'RINGTONE'")
    val source: AudioSource = AudioSource.RINGTONE,
)
