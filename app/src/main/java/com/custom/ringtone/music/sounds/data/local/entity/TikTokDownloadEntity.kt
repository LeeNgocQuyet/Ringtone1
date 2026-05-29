package com.custom.ringtone.music.sounds.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class TikTokDownloadEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val ringtoneId: String,
    val title: String,
    val artist: String,
    val filePath: String,
    val downloadedAt: Long,
    val duration: Long
)
