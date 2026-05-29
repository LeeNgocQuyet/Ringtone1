package com.custom.ringtone.music.sounds.domain

import com.custom.ringtone.music.sounds.data.local.entity.DownloadedRingtoneEntity

import kotlinx.coroutines.flow.Flow

interface RingtoneRepository {
    fun observeDownloadedRingtones(): Flow<List<Ringtone>>

    fun observeFavorites(): Flow<List<Ringtone>>

    fun isFavorite(
        ringtoneId: String
    ): Flow<Boolean>

    suspend fun addFavorite(
        ringtone: Ringtone
    )

    suspend fun removeFavorite(
        ringtoneId: String
    )

    suspend fun toggleFavorite(
        ringtone: Ringtone
    )
    suspend fun saveDownloadedRingtone(
        ringtoneEntity: DownloadedRingtoneEntity
    )
    suspend fun updateDownloadedRingtoneFilePath(
        ringtoneId: String, filePath: String
    )
    suspend fun getDownloadedRingtoneById(
        id: String): DownloadedRingtoneEntity?

    suspend fun deleteDownloadedRingtoneById(
        ringtoneId: String)
}
