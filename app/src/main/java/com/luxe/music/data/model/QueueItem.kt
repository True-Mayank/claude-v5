package com.luxe.music.data.model

import kotlinx.serialization.Serializable

@Serializable
data class QueueItem(
    val id: String = "",
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val uri: String = "",
    val durationMs: Long = 0L
)
