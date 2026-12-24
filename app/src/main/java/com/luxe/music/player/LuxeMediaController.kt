package com.luxe.music.player

import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.luxe.music.data.model.AudioEffectParams
import com.luxe.music.data.model.PlaybackState
import com.luxe.music.data.model.QueueItem
import com.luxe.music.data.model.VisualizerData
import kotlinx.coroutines.flow.StateFlow

interface LuxeMediaController {

    // State flows
    val playbackState: StateFlow<PlaybackState>
    val currentQueue: StateFlow<List<QueueItem>>
    val currentIndex: StateFlow<Int>
    val currentMediaMetadata: StateFlow<MediaMetadata?>
    val playbackSpeed: StateFlow<Float>
    val repeatMode: StateFlow<Int>
    val shuffleMode: StateFlow<Boolean>
    val volume: StateFlow<Float>
    val audioEffects: StateFlow<AudioEffectParams>

    // Playback control
    suspend fun playMediaItem(uri: String, metadata: MediaMetadata?)
    suspend fun playQueue(queue: List<QueueItem>, startIndex: Int)
    suspend fun togglePlayPause()
    suspend fun seekTo(position: Long)
    suspend fun setPlaybackSpeed(speed: Float)
    suspend fun setRepeatMode(mode: Int)
    suspend fun setShuffleMode(enabled: Boolean)
    suspend fun playNext()
    suspend fun playPrevious()
    suspend fun stop()

    // Audio effects
    suspend fun setAudioEffects(params: AudioEffectParams)
    suspend fun setSongSpecificEffects(songId: String, params: AudioEffectParams)
    suspend fun clearSongSpecificEffects(songId: String)

    // Queue management
    suspend fun updateQueue(queue: List<QueueItem>, currentIndex: Int)
    suspend fun addToQueue(item: QueueItem, index: Int?)
    suspend fun removeFromQueue(index: Int)
    suspend fun moveQueueItem(fromIndex: Int, toIndex: Int)
    suspend fun clearQueue()

    // Volume
    suspend fun setVolume(volume: Float)

    // Visualizer
    val visualizerData: StateFlow<VisualizerData?>

    // Equalizer
    suspend fun setEqualizerBands(bands: FloatArray)
    suspend fun setEqualizerPreset(preset: Int)
}
