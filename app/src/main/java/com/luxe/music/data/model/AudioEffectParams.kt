package com.luxe.music.data.model

import kotlinx.serialization.Serializable

@Serializable
data class AudioEffectParams(
    val bassBoost: Float = 0f,
    val virtualizer: Float = 0f,
    val equalizerBands: FloatArray = floatArrayOf(),
    val reverb: Float = 0f,
    val pitch: Float = 1f,
    val speed: Float = 1f
)
