package com.custom.ringtone.music.sounds.di

import com.custom.ringtone.music.sounds.data.repository.RingtoneRepositoryImpl
import com.custom.ringtone.music.sounds.domain.RingtoneRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRingtoneRepository(
        ringtoneRepositoryImpl: RingtoneRepositoryImpl
    ): RingtoneRepository
}