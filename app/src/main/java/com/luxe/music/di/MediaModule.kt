package com.luxe.music.di

import android.content.Context
import androidx.media3.exoplayer.ExoPlayer
import com.luxe.music.player.*
import com.luxe.music.util.CoroutineScopes
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object MediaModule {

    @Provides
    @Singleton
    fun provideExoPlayer(@ApplicationContext context: Context): ExoPlayer =
        ExoPlayer.Builder(context)
            .setHandleAudioBecomingNoisy(true)
            .build()

    @Provides
    @Singleton
    fun provideExoPlayerWrapper(@ApplicationContext context: Context, exoPlayer: ExoPlayer, coroutineScopes: CoroutineScopes): ExoPlayerWrapper =
        ExoPlayerWrapper(context, coroutineScopes.ioScope)

    @Provides
    @Singleton
    fun provideAudioEffectsManager(@ApplicationContext context: Context): AudioEffectsManager =
        AudioEffectsManager(context)

    @Provides
    @Singleton
    fun provideVisualizerManager(
        @ApplicationContext context: Context,
        coroutineScopes: CoroutineScopes
    ): VisualizerManager =
        VisualizerManager(context, coroutineScopes.ioScope)

    @Provides
    @Singleton
    fun provideEqualizerManager(@ApplicationContext context: Context): EqualizerManager =
        EqualizerManager(context)

    @Provides
    @Singleton
    fun provideMediaSession(
        @ApplicationContext context: Context,
        exoPlayer: ExoPlayer
    ): androidx.media3.session.MediaSession =
        androidx.media3.session.MediaSession.Builder(context, exoPlayer)
            .build()

    @Provides
    @Singleton
    fun providePlaybackNotificationManager(
        @ApplicationContext context: Context,
        mediaSession: androidx.media3.session.MediaSession,
        exoPlayerWrapper: ExoPlayerWrapper
    ): PlaybackNotificationManager =
        PlaybackNotificationManager(context, mediaSession, exoPlayerWrapper)

    @Provides
    @Singleton
    fun provideLuxeMediaController(
        exoPlayerWrapper: ExoPlayerWrapper,
        audioEffectsManager: AudioEffectsManager,
        visualizerManager: VisualizerManager,
        equalizerManager: EqualizerManager,
        notificationManager: PlaybackNotificationManager,
        coroutineScopes: CoroutineScopes
    ): LuxeMediaController = LuxeMediaControllerImpl(
        exoPlayerWrapper,
        audioEffectsManager,
        visualizerManager,
        equalizerManager,
        notificationManager,
        coroutineScopes.ioScope
    )
}
