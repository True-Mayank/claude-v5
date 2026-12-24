package com.luxe.music.player

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import com.luxe.music.data.model.AudioEffectParams
import com.luxe.music.data.model.PlaybackState
import com.luxe.music.data.model.QueueItem
import com.luxe.music.data.model.VisualizerData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LuxeMediaControllerImpl @Inject constructor(
    private val exoPlayerWrapper: ExoPlayerWrapper,
    private val audioEffectsManager: AudioEffectsManager,
    private val visualizerManager: VisualizerManager,
    private val equalizerManager: EqualizerManager,
    private val notificationManager: PlaybackNotificationManager,
    private val scope: CoroutineScope
) : LuxeMediaController {

    // State flows
    override val playbackState: StateFlow<PlaybackState> = exoPlayerWrapper.playerState

    private val _currentQueue = MutableStateFlow<List<QueueItem>>(emptyList())
    override val currentQueue: StateFlow<List<QueueItem>> = _currentQueue

    private val _currentIndex = MutableStateFlow<Int>(-1)
    override val currentIndex: StateFlow<Int> = _currentIndex

    override val currentMediaMetadata: StateFlow<MediaMetadata?> = exoPlayerWrapper.currentMediaMetadata

    private val _playbackSpeed = MutableStateFlow<Float>(1f)
    override val playbackSpeed: StateFlow<Float> = _playbackSpeed

    private val _repeatMode = MutableStateFlow<Int>(Player.REPEAT_MODE_OFF)
    override val repeatMode: StateFlow<Int> = _repeatMode

    private val _shuffleMode = MutableStateFlow<Boolean>(false)
    override val shuffleMode: StateFlow<Boolean> = _shuffleMode

    private val _volume = MutableStateFlow<Float>(1f)
    override val volume: StateFlow<Float> = _volume

    private val _audioEffects = MutableStateFlow<AudioEffectParams>(AudioEffectParams())
    override val audioEffects: StateFlow<AudioEffectParams> = _audioEffects

    override val visualizerData: StateFlow<VisualizerData?> = visualizerManager.visualizerData

    // Playback control
    override suspend fun playMediaItem(uri: String, metadata: MediaMetadata?) = withContext(Dispatchers.IO) {
        exoPlayerWrapper.playMediaItem(uri, metadata)
    }

    override suspend fun playQueue(queue: List<QueueItem>, startIndex: Int) = withContext(Dispatchers.IO) {
        val mediaItems = queue.map { item ->
            MediaItem.fromUri(item.uri).buildUpon().setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(item.title)
                    .setArtist(item.artist)
                    .setAlbumTitle(item.album)
                    .build()
            ).build()
        }
        _currentQueue.value = queue
        _currentIndex.value = startIndex
        exoPlayerWrapper.playQueue(mediaItems, startIndex)
    }

    override suspend fun togglePlayPause() = withContext(Dispatchers.IO) {
        exoPlayerWrapper.togglePlayPause()
    }

    override suspend fun seekTo(position: Long) = withContext(Dispatchers.IO) {
        exoPlayerWrapper.seekTo(position)
    }

    override suspend fun setPlaybackSpeed(speed: Float) = withContext(Dispatchers.IO) {
        _playbackSpeed.value = speed
        exoPlayerWrapper.setPlaybackSpeed(speed)
    }

    override suspend fun setRepeatMode(mode: Int) = withContext(Dispatchers.IO) {
        _repeatMode.value = mode
        exoPlayerWrapper.setRepeatMode(mode)
    }

    override suspend fun setShuffleMode(enabled: Boolean) = withContext(Dispatchers.IO) {
        _shuffleMode.value = enabled
        exoPlayerWrapper.setShuffleMode(enabled)
    }

    override suspend fun playNext() = withContext(Dispatchers.IO) {
        exoPlayerWrapper.playNext()
    }

    override suspend fun playPrevious() = withContext(Dispatchers.IO) {
        exoPlayerWrapper.playPrevious()
    }

    override suspend fun stop() = withContext(Dispatchers.IO) {
        exoPlayerWrapper.stop()
        _currentQueue.value = emptyList()
        _currentIndex.value = -1
    }

    // Audio effects
    override suspend fun setAudioEffects(params: AudioEffectParams) = withContext(Dispatchers.IO) {
        _audioEffects.value = params
        // Apply to audio effects manager
    }

    override suspend fun setSongSpecificEffects(songId: String, params: AudioEffectParams) = withContext(Dispatchers.IO) {
        // Store song-specific effects
    }

    override suspend fun clearSongSpecificEffects(songId: String) = withContext(Dispatchers.IO) {
        // Clear song-specific effects
    }

    // Queue management
    override suspend fun updateQueue(queue: List<QueueItem>, currentIndex: Int) = withContext(Dispatchers.IO) {
        val mediaItems = queue.map { item ->
            MediaItem.fromUri(item.uri).buildUpon().setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(item.title)
                    .setArtist(item.artist)
                    .setAlbumTitle(item.album)
                    .build()
            ).build()
        }
        _currentQueue.value = queue
        _currentIndex.value = currentIndex
        exoPlayerWrapper.updateQueue(mediaItems, currentIndex)
    }

    override suspend fun addToQueue(item: QueueItem, index: Int?) = withContext(Dispatchers.IO) {
        val mediaItem = MediaItem.fromUri(item.uri).buildUpon().setMediaMetadata(
            MediaMetadata.Builder()
                .setTitle(item.title)
                .setArtist(item.artist)
                .setAlbumTitle(item.album)
                .build()
        ).build()
        val insertIndex = index ?: _currentQueue.value.size
        exoPlayerWrapper.addMediaItem(mediaItem, insertIndex)
        _currentQueue.value = _currentQueue.value.toMutableList().also { it.add(insertIndex, item) }
    }

    override suspend fun removeFromQueue(index: Int) = withContext(Dispatchers.IO) {
        exoPlayerWrapper.removeMediaItem(index)
        _currentQueue.value = _currentQueue.value.toMutableList().also { it.removeAt(index) }
        if (_currentIndex.value > index) {
            _currentIndex.value = _currentIndex.value - 1
        }
    }

    override suspend fun moveQueueItem(fromIndex: Int, toIndex: Int) = withContext(Dispatchers.IO) {
        exoPlayerWrapper.moveMediaItem(fromIndex, toIndex)
        _currentQueue.value = _currentQueue.value.toMutableList().also { it.add(toIndex, it.removeAt(fromIndex)) }
        if (_currentIndex.value == fromIndex) {
            _currentIndex.value = toIndex
        } else if (_currentIndex.value > fromIndex && _currentIndex.value <= toIndex) {
            _currentIndex.value = _currentIndex.value - 1
        } else if (_currentIndex.value < fromIndex && _currentIndex.value >= toIndex) {
            _currentIndex.value = _currentIndex.value + 1
        }
    }

    override suspend fun clearQueue() = withContext(Dispatchers.IO) {
        exoPlayerWrapper.stop()
        _currentQueue.value = emptyList()
        _currentIndex.value = -1
    }

    // Volume
    override suspend fun setVolume(volume: Float) = withContext(Dispatchers.IO) {
        _volume.value = volume.coerceIn(0f, 1f)
        exoPlayerWrapper.setVolume(_volume.value)
    }

    // Equalizer
    override suspend fun setEqualizerBands(bands: FloatArray) = withContext(Dispatchers.IO) {
        equalizerManager.setBands(bands)
    }

    override suspend fun setEqualizerPreset(preset: Int) = withContext(Dispatchers.IO) {
        equalizerManager.setPreset(preset)
    }
}
