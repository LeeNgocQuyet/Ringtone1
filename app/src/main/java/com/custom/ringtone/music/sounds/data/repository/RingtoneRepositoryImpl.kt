package com.custom.ringtone.music.sounds.data.repository

import androidx.paging.ExperimentalPagingApi
import com.custom.ringtone.music.sounds.data.local.dao.FavoriteDao
import com.custom.ringtone.music.sounds.data.local.dao.DownloadedRingtoneDao
import com.custom.ringtone.music.sounds.data.local.entity.DownloadedRingtoneEntity
import com.custom.ringtone.music.sounds.domain.Ringtone
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import com.custom.ringtone.music.sounds.data.mapper.toDomain
import com.custom.ringtone.music.sounds.data.mapper.toFavoriteEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class RingtoneRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val downloadedRingtoneDao: DownloadedRingtoneDao

) : RingtoneRepository {

    override fun observeDownloadedRingtones(): Flow<List<Ringtone>> {
        return downloadedRingtoneDao.observeDownloadedRingtones()
            .map { list ->
                list.map { it.toDomain() }
            }
    }

    override fun observeFavorites(): Flow<List<Ringtone>> {
        return favoriteDao.getFavorites()
            .map { entities ->
                entities.map { entity ->
                    entity.toDomain()
                }
            }
    }

    override fun isFavorite(
        ringtoneId: String
    ): Flow<Boolean> {
        return favoriteDao.isFavorite(ringtoneId)
    }

    override suspend fun addFavorite(
        ringtone: Ringtone
    ) {
        favoriteDao.insertFavorite(
            ringtone.toFavoriteEntity()
        )
    }

    override suspend fun removeFavorite(
        ringtoneId: String
    ) {
        favoriteDao.deleteFavoriteById(ringtoneId)
    }

    override suspend fun toggleFavorite(
        ringtone: Ringtone
    ) {
        val ringtoneId = ringtone.id

        val existing =
            favoriteDao.getFavoriteById(
                ringtoneId
            )

        if (existing == null) {
            favoriteDao.insertFavorite(
                ringtone.toFavoriteEntity()
            )
        } else {
            favoriteDao.deleteFavoriteById(
                ringtoneId
            )
        }
    }

    override suspend fun getDownloadedRingtoneById(id: String): DownloadedRingtoneEntity? {
        return downloadedRingtoneDao.getDownloadedRingtoneById(id)
    }

    override suspend fun updateDownloadedRingtoneFilePath(ringtoneId: String, filePath: String) {
        downloadedRingtoneDao.updateDownloadedRingtoneFilePath(ringtoneId, filePath)
    }

    override suspend fun saveDownloadedRingtone(ringtoneEntity: DownloadedRingtoneEntity) {
        downloadedRingtoneDao.saveDownloadedRingtone(ringtoneEntity)
    }
    override suspend fun deleteDownloadedRingtoneById(ringtoneId: String) {
        downloadedRingtoneDao.deleteDownloadedRingtoneById(ringtoneId)
    }
}
