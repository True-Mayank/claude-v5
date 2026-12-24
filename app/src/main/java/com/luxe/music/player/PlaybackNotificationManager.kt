package com.luxe.music.player

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.MediaSession
import com.luxe.music.R
import com.luxe.music.data.model.PlaybackState
import com.luxe.music.ui.MainActivity
import com.luxe.music.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@UnstableApi
@Singleton
class PlaybackNotificationManager @Inject constructor(
    private val context: Context,
    private val mediaSession: MediaSession,
    private val exoPlayerWrapper: ExoPlayerWrapper
) {
    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private val channelId = "luxe_music_playback"
    private val notificationId = 1201
    private var notification: Notification? = null
    private var isServiceStarted = false
    private val scope: CoroutineScope = CoroutineScope(kotlinx.coroutines.Dispatchers.Main + kotlinx.coroutines.SupervisorJob())

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "LUXE Music Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Playback controls for LUXE Music"
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    fun startObserving() {
        scope.launch {
            exoPlayerWrapper.playerState.collect { state ->
                updateNotification(state.isPlaying())
            }
        }
    }

    private fun updateNotification(isPlaying: Boolean) {
        val currentMediaItem = exoPlayerWrapper.exoPlayerInstance.currentMediaItem
        val metadata = exoPlayerWrapper.currentMediaMetadata.value

        val title = metadata?.title ?: currentMediaItem?.mediaMetadata?.title ?: "Unknown Track"
        val artist = metadata?.artist ?: currentMediaItem?.mediaMetadata?.artist ?: "Unknown Artist"
        val artwork = metadata?.artworkUri?.toString() ?: currentMediaItem?.mediaMetadata?.artworkUri?.toString()

        val notificationBuilder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notification_music)
            .setContentTitle(title)
            .setContentText(artist)
            .setSubText("LUXE Music")
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setStyle(androidx.media.app.NotificationCompat.MediaStyle()
                .setShowActionsInCompactView(0, 1, 2))
            .addAction(R.drawable.ic_previous, "Previous", createActionPendingIntent("previous"))
            .addAction(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play,
                if (isPlaying) "Pause" else "Play", createActionPendingIntent("play_pause"))
            .addAction(R.drawable.ic_next, "Next", createActionPendingIntent("next"))

        loadArtwork(artwork)?.let { bitmap ->
            notificationBuilder.setLargeIcon(bitmap)
        }

        notification = notificationBuilder.build()

        if (isPlaying) {
            if (!isServiceStarted) {
                isServiceStarted = true
            }
            notificationManager.notify(notificationId, notification!!)
        } else {
            notificationManager.notify(notificationId, notification!!)
        }
    }

    private fun createActionPendingIntent(action: String): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction("NOTIFICATION_$action")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        return PendingIntent.getActivity(
            context,
            action.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun loadArtwork(artworkUrl: String?): Bitmap? {
        return if (artworkUrl != null && artworkUrl.isNotEmpty()) {
            try {
                if (artworkUrl.startsWith("http")) {
                    android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.ic_default_artwork)
                } else {
                    android.graphics.BitmapFactory.decodeFile(artworkUrl)
                }
            } catch (e: Exception) {
                android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.ic_default_artwork)
            }
        } else {
            android.graphics.BitmapFactory.decodeResource(context.resources, R.drawable.ic_default_artwork)
        }
    }

    private fun handleError(message: String) {
        Logger.e("Playback error: $message")
    }

    private fun stopForegroundService() {
        val intent = Intent(context, LuxeMediaSessionService::class.java)
        context.stopService(intent)
        isServiceStarted = false
    }

    fun updateNotificationWithMetadata(metadata: MediaMetadata) {
        updateNotification(exoPlayerWrapper.playerState.value.isPlaying())
    }

    fun cancelNotification() {
        notificationManager.cancel(notificationId)
    }
}
