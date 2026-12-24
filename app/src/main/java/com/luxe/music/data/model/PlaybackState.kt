package com.luxe.music.data.model

import androidx.media3.common.Player
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
sealed interface PlaybackState {
    @Serializable
    data object Idle : PlaybackState
    @Serializable
    data object Buffering : PlaybackState
    @Serializable
    data class Ready(val posMs: Long, val durMs: Long) : PlaybackState
    @Serializable
    data class Playing(val posMs: Long, val durMs: Long) : PlaybackState
    @Serializable
    data class Paused(val posMs: Long, val durMs: Long) : PlaybackState
    @Serializable
    data object Ended : PlaybackState
    @Serializable
    data class Error(val message: String) : PlaybackState

    companion object {
        val IDLE = Idle
        val BUFFERING = Buffering
        val READY = Ready(0L, 0L)
        val PLAYING = Playing(0L, 0L)
        val PAUSED = Paused(0L, 0L)
        val ENDED = Ended
        val ERROR = Error("")
    }

    fun toJson(): String {
        return Json {
            ignoreUnknownKeys = true
        }.encodeToString(this)
    }

    fun isPlaying(): Boolean = this is Playing

    fun isBuffering(): Boolean = this is Buffering

    fun isError(): Boolean = this is Error

    fun getPositionMs(): Long = when (this) {
        is Ready -> posMs
        is Playing -> posMs
        is Paused -> posMs
        else -> 0L
    }

    fun getDurationMs(): Long = when (this) {
        is Ready -> durMs
        is Playing -> durMs
        is Paused -> durMs
        else -> 0L
    }

    fun toPlayerState(): Int = when (this) {
        is Idle -> Player.STATE_IDLE
        is Buffering -> Player.STATE_BUFFERING
        is Ready, is Playing, is Paused -> Player.STATE_READY
        is Ended -> Player.STATE_ENDED
        is Error -> Player.STATE_ENDED
    }
}
