package com.luxe.music.data.model

import kotlinx.serialization.Serializable

@Serializable
data class VisualizerData(
    val levels: IntArray = IntArray(32)
)