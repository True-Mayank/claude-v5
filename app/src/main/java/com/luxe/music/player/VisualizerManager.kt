package com.luxe.music.player

import android.content.Context
import android.media.audiofx.Visualizer
import com.luxe.music.data.model.VisualizerData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.sqrt

@Singleton
class VisualizerManager @Inject constructor(
    private val context: Context,
    private val scope: CoroutineScope
) {

    private var visualizer: Visualizer? = null
    private var audioSessionId: Int = -1
    private var enabled = false

    private val _visualizerData = MutableStateFlow<VisualizerData?>(null)
    val visualizerData: StateFlow<VisualizerData?> = _visualizerData

    private val vizEdges = IntArray(33)
    private var vizEdgesInitialized = false

    fun attachToPlayer(audioSessionId: Int) {
        release()
        this.audioSessionId = audioSessionId
        if (enabled) setupVisualizer()
    }

    fun setEnabled(enabled: Boolean) {
        this.enabled = enabled
        if (enabled && audioSessionId != -1) {
            setupVisualizer()
        } else {
            release()
        }
    }

    private fun setupVisualizer() {
        try {
            visualizer = Visualizer(audioSessionId)
            visualizer?.captureSize = Visualizer.getCaptureSizeRange()[1].coerceAtMost(1024)
            visualizer?.setDataCaptureListener(
                object : Visualizer.OnDataCaptureListener {
                    override fun onWaveFormDataCapture(visualizer: Visualizer?, waveform: ByteArray?, samplingRate: Int) {}

                    override fun onFftDataCapture(visualizer: Visualizer?, fft: ByteArray?, samplingRate: Int) {
                        fft?.let { processFFT(it) }
                    }
                },
                Visualizer.getMaxCaptureRate(),
                false,
                true
            )
            visualizer?.enabled = true
        } catch (e: Exception) {
            // Visualizer not available
        }
    }

    private fun processFFT(fft: ByteArray) {
        val bins = fft.size / 2
        if (!vizEdgesInitialized || vizEdges[32] != bins) {
            for (b in 0..32) {
                vizEdges[b] = max(1, min(bins - 1, (bins - 1.0).pow(b / 32.0).toInt()))
            }
            vizEdges[32] = bins
            vizEdgesInitialized = true
        }

        val magnitudes = FloatArray(bins)
        for (k in 1 until bins) {
            val re = fft[2 * k].toFloat()
            val im = fft[2 * k + 1].toFloat()
            magnitudes[k] = hypot(re, im)
        }

        val levels = IntArray(32)
        for (b in 0 until 32) {
            val from = vizEdges[b]
            val to = max(from + 1, vizEdges[b + 1])
            var peak = 0f
            for (k in from until to) {
                peak = max(peak, magnitudes[k])
            }
            val level = sqrt(min(1f, peak / 110f))
            levels[b] = (level * 100).coerceIn(0f, 100f).toInt()
        }

        _visualizerData.value = VisualizerData(levels)
    }

    fun release() {
        visualizer?.enabled = false
        visualizer?.release()
        visualizer = null
        audioSessionId = -1
        _visualizerData.value = null
    }
}
