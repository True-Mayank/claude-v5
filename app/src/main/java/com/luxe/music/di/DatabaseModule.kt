package com.luxe.music.di

import androidx.room.TypeConverters
import com.luxe.music.data.db.converter.Converters
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @TypeConverters(Converters::class)
    fun provideTypeConverters(): Converters = Converters()
}