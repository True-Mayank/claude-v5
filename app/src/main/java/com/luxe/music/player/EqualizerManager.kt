package com.luxe.music.player

import android.content.Context
import android.media.audiofx.Equalizer
import com.luxe.music.util.Logger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EqualizerManager @Inject constructor(
    private val context: Context
) {

    private var equalizer: Equalizer? = null
    private var audioSessionId: Int = -1

    fun attachToPlayer(audioSessionId: Int) {
        release()
        this.audioSessionId = audioSessionId
        setupEqualizer()
    }

    private fun setupEqualizer() {
        try {
            equalizer = Equalizer(0, audioSessionId)
            equalizer?.setEnabled(true)
        } catch (e: Exception) {
            Logger.w("Equalizer not available", e)
        }
    }

    fun setBands(bands: FloatArray) {
        equalizer?.let { eq ->
            bands.forEachIndexed { index, gain ->
                eq.setBandLevel(index.toShort(), (gain * 100).toInt().toShort())
            }
        }
    }

    fun setPreset(preset: Int) {
        equalizer?.let { eq ->
            try {
                eq.usePreset(preset.toShort())
            } catch (e: Exception) {
                Logger.w("Failed to set equalizer preset", e)
            }
        }
    }

    fun getBandLevel(band: Int): Short {
        return equalizer?.getBandLevel(band.toShort()) ?: 0
    }

    fun getNumberOfBands(): Int {
        return equalizer?.numberOfBands?.toInt() ?: 0
    }

    fun getBandFreqRange(band: Int): IntArray {
        return equalizer?.getBandFreqRange(band.toShort()) ?: intArrayOf(0, 0)
    }

    fun getPresetNames(): Array<String> {
        val eq = equalizer
        if (eq == null) return arrayOf()
        val count = eq.numberOfPresets.toInt()
        if (count <= 0) return arrayOf()
        return Array(count) { i -> eq.getPresetName(i.toShort()) ?: "Preset $i" }
    }

    fun release() {
        equalizer?.setEnabled(false)
        equalizer?.release()
        equalizer = null
        audioSessionId = -1
    }
}
