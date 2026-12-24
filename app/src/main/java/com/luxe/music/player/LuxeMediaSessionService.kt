package com.luxe.music.player

import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Media session service exposing the app's ExoPlayer to system media controls
 * (lock screen, notification, Bluetooth, Android Auto / MediaBrowser clients).
 *
 * Media3 1.5.1 API notes:
 *  - [MediaSession.Callback] exposes only onAddMediaItems / onSetMediaItems for
 *    queue manipulation. Play/pause/seek/speed/repeat/shuffle are handled by
 *    Media3 internally against the session's Player; there are no per-command
 *    callback methods (onPlay, onPause, ...) in this version.
 *  - onSetMediaItems must return a ListenableFuture<MediaItemsWithStartPosition>.
 */
@OptIn(UnstableApi::class)
@AndroidEntryPoint
class LuxeMediaSessionService : MediaSessionService() {

    @Inject
    lateinit var exoPlayer: androidx.media3.exoplayer.ExoPlayer

    private var mediaSession: MediaSession? = null

    override fun onCreate() {
        super.onCreate()
        mediaSession = MediaSession.Builder(this, exoPlayer)
            .setCallback(CustomMediaSessionCallback())
            .build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return super.onStartCommand(intent, flags, startId)
    }

    private inner class CustomMediaSessionCallback : MediaSession.Callback {

        override fun onAddMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: List<MediaItem>
        ): ListenableFuture<List<MediaItem>> {
            exoPlayer.addMediaItems(mediaItems)
            return Futures.immediateFuture(mediaItems)
        }

        override fun onSetMediaItems(
            mediaSession: MediaSession,
            controller: MediaSession.ControllerInfo,
            mediaItems: List<MediaItem>,
            startIndex: Int,
            startPosition: Long
        ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> {
            exoPlayer.setMediaItems(mediaItems, startIndex, startPosition)
            exoPlayer.prepare()
            return Futures.immediateFuture(
                MediaSession.MediaItemsWithStartPosition(mediaItems, startIndex, startPosition)
            )
        }
    }

    override fun onDestroy() {
        // Release only the session. The ExoPlayer is an app-wide singleton
        // shared with ExoPlayerWrapper — releasing it here would kill playback
        // for the whole process when the service stops.
        mediaSession?.release()
        mediaSession = null
        super.onDestroy()
    }
}
