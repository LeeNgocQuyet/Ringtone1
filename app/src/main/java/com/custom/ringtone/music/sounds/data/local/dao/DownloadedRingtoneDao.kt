package com.custom.ringtone.music.sounds.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.custom.ringtone.music.sounds.data.local.entity.DownloadedRingtoneEntity

@Dao
interface DownloadedRingtoneDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDownloadedRingtone(ringtone: DownloadedRingtoneEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveDownloadedRingtones(items: List<DownloadedRingtoneEntity>)

    @Query("UPDATE ringtones SET filePath = :path WHERE id = :id")
    suspend fun updateDownloadedRingtoneFilePath(id: String, path: String)

    @Query("SELECT * FROM ringtones WHERE id = :id LIMIT 1")
    suspend fun getDownloadedRingtoneById(id: String): DownloadedRingtoneEntity?

    @Query("SELECT * FROM ringtones ORDER BY cachedAt DESC")
    fun observeDownloadedRingtones(): kotlinx.coroutines.flow.Flow<List<DownloadedRingtoneEntity>>

    @Query("DELETE FROM ringtones WHERE id = :ringtoneId")
    suspend fun deleteDownloadedRingtoneById(ringtoneId: String)
}
