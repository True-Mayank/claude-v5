package com.luxe.music.di

import com.luxe.music.data.settings.SettingsDataStore
import com.luxe.music.ui.theme.ThemeManager
import com.luxe.music.util.CoroutineScopes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SettingsModule {

    @Provides
    @Singleton
    fun provideThemeManager(settingsDataStore: SettingsDataStore, coroutineScopes: CoroutineScopes): ThemeManager =
        ThemeManager(settingsDataStore, coroutineScopes)
}