package com.custom.ringtone.music.sounds.di

import android.content.Context
import androidx.room.Room
import com.custom.ringtone.music.sounds.data.local.AppDatabase
import com.custom.ringtone.music.sounds.data.local.dao.FavoriteDao
import com.custom.ringtone.music.sounds.data.local.dao.DownloadedRingtoneDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.NAME
        ).build()
    }

    @Provides
    fun provideFavoriteDao(
        database: AppDatabase
    ): FavoriteDao {
        return database.favoriteDao()
    }

    @Provides
    fun provideDownloadedRingtoneDao(
        database: AppDatabase
    ): DownloadedRingtoneDao {
        return database.downloadedRingtoneDao()
    }
}
