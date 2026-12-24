package com.luxe.music.player

import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioEffectsManager @Inject constructor(
    private val context: Context
) {
    fun release() {}
}
