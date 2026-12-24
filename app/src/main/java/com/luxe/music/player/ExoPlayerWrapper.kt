package com.luxe.music.player

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.luxe.music.data.model.PlaybackState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExoPlayerWrapper @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) {

    private val exoPlayer = ExoPlayer.Builder(context)
        .setHandleAudioBecomingNoisy(true)
        .build()

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(state: Int) {
            val position = exoPlayer.currentPosition
            val duration = exoPlayer.duration
            _playerState.value = when (state) {
                Player.STATE_IDLE -> PlaybackState.Idle
                Player.STATE_BUFFERING -> PlaybackState.Buffering
                Player.STATE_READY -> if (exoPlayer.playWhenReady) PlaybackState.Playing(position, duration) else PlaybackState.Paused(position, duration)
                Player.STATE_ENDED -> PlaybackState.Ended
                else -> PlaybackState.Idle
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            val position = exoPlayer.currentPosition
            val duration = exoPlayer.duration
            if (isPlaying) {
                _playerState.value = PlaybackState.Playing(position, duration)
            } else if (_playerState.value !is PlaybackState.Buffering) {
                _playerState.value = PlaybackState.Paused(position, duration)
            }
        }

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            _currentMediaItemIndex.value = exoPlayer.currentMediaItemIndex
            _currentMediaMetadata.value = exoPlayer.currentMediaItem?.mediaMetadata
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            _playerState.value = PlaybackState.Error(error.message ?: "Unknown error")
        }
    }

    init {
        exoPlayer.addListener(playerListener)
    }

    val exoPlayerInstance: ExoPlayer = exoPlayer

    private val _playerState = MutableStateFlow<PlaybackState>(PlaybackState.Idle)
    val playerState: StateFlow<PlaybackState> = _playerState

    private val _currentMediaItemIndex = MutableStateFlow(-1)
    val currentMediaItemIndex: StateFlow<Int> = _currentMediaItemIndex

    private val _currentMediaMetadata = MutableStateFlow<MediaMetadata?>(null)
    val currentMediaMetadata: StateFlow<MediaMetadata?> = _currentMediaMetadata

    fun playMediaItem(uri: String, metadata: MediaMetadata?) {
        val mediaItem = MediaItem.fromUri(uri)
        val mediaItemWithMetadata = metadata?.let {
            mediaItem.buildUpon().setMediaMetadata(it).build()
        } ?: mediaItem
        exoPlayer.setMediaItem(mediaItemWithMetadata)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun playQueue(queue: List<MediaItem>, startIndex: Int) {
        exoPlayer.setMediaItems(queue, startIndex, 0L)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    fun togglePlayPause() {
        exoPlayer.playWhenReady = !exoPlayer.playWhenReady
    }

    fun seekTo(position: Long) {
        exoPlayer.seekTo(position)
    }

    fun setPlaybackSpeed(speed: Float) {
        exoPlayer.playbackParameters = PlaybackParameters(speed)
    }

    fun setRepeatMode(mode: Int) {
        exoPlayer.repeatMode = mode
    }

    fun setShuffleMode(enabled: Boolean) {
        exoPlayer.shuffleModeEnabled = enabled
    }

    fun playNext() {
        exoPlayer.seekToNext()
    }

    fun playPrevious() {
        exoPlayer.seekToPrevious()
    }

    fun stop() {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
    }

    fun setVolume(volume: Float) {
        exoPlayer.volume = volume
    }

    fun updateQueue(queue: List<MediaItem>, currentIndex: Int) {
        exoPlayer.setMediaItems(queue, currentIndex, 0L)
        exoPlayer.prepare()
    }

    fun addMediaItem(item: MediaItem, index: Int) {
        exoPlayer.addMediaItem(index, item)
    }

    fun removeMediaItem(index: Int) {
        exoPlayer.removeMediaItem(index)
    }

    fun moveMediaItem(fromIndex: Int, toIndex: Int) {
        exoPlayer.moveMediaItem(fromIndex, toIndex)
    }

    fun release() {
        exoPlayer.release()
    }
}
