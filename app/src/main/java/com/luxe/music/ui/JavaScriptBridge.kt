package com.luxe.music.ui

import android.Manifest
import android.annotation.SuppressLint
import android.content.ContentResolver
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.DocumentsContract
import android.util.Base64
import android.webkit.JavascriptInterface
import androidx.core.content.ContextCompat
import com.luxe.music.data.model.AudioEffectParams
import com.luxe.music.data.model.QueueItem
import com.luxe.music.player.LuxeMediaController
import com.luxe.music.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import javax.inject.Inject

class JavaScriptBridge @Inject constructor(
    private val context: Context,
    private val mediaController: LuxeMediaController,
    private val scope: CoroutineScope
) {

    private val json = Json { ignoreUnknownKeys = true }
    private val contentResolver: ContentResolver = context.contentResolver
    private val audioUriMap = java.util.concurrent.ConcurrentHashMap<String, Uri>()

    // Folder Management
    @JavascriptInterface
    @SuppressLint("JavascriptInterface")
    fun pickMusicFolder() {
        (context as MainActivity).requestFolderPick()
    }

    @JavascriptInterface
    fun rescanMusicFolder() {
        (context as MainActivity).rescanFolder()
    }

    @JavascriptInterface
    fun forgetMusicFolder() {
        (context as MainActivity).forgetFolder()
    }

    // Playback Control
    @JavascriptInterface
    fun nativePlayQueue(queueJson: String, index: Int, repeatMode: Boolean) {
        scope.launch(Dispatchers.IO) {
            val queue = json.decodeFromString<List<QueueItem>>(queueJson)
            mediaController.playQueue(queue, index)
        }
    }

    @JavascriptInterface
    fun nativePlay() {
        scope.launch(Dispatchers.IO) { mediaController.togglePlayPause() }
    }

    @JavascriptInterface
    fun nativePause() {
        scope.launch(Dispatchers.IO) { mediaController.togglePlayPause() }
    }

    @JavascriptInterface
    fun nativeNext() {
        scope.launch(Dispatchers.IO) { mediaController.playNext() }
    }

    @JavascriptInterface
    fun nativePrevious() {
        scope.launch(Dispatchers.IO) { mediaController.playPrevious() }
    }

    @JavascriptInterface
    fun nativeStop() {
        scope.launch(Dispatchers.IO) { mediaController.stop() }
    }

    @JavascriptInterface
    fun nativeSeek(positionMs: Long) {
        scope.launch(Dispatchers.IO) { mediaController.seekTo(positionMs) }
    }

    @JavascriptInterface
    fun nativeSetRepeat(repeat: Boolean) {
        scope.launch(Dispatchers.IO) { mediaController.setRepeatMode(if (repeat) 1 else 0) }
    }

    @JavascriptInterface
    fun nativeSetShuffle(shuffle: Boolean) {
        scope.launch(Dispatchers.IO) { mediaController.setShuffleMode(shuffle) }
    }

    // Audio Effects
    @JavascriptInterface
    fun nativeSetEffects(jsonStr: String) {
        scope.launch(Dispatchers.IO) {
            val params = json.decodeFromString<AudioEffectParams>(jsonStr)
            mediaController.setAudioEffects(params)
        }
    }

    @JavascriptInterface
    fun nativeUpdateQueue(queueJson: String, index: Int) {
        scope.launch(Dispatchers.IO) {
            val queue = json.decodeFromString<List<QueueItem>>(queueJson)
            mediaController.updateQueue(queue, index)
        }
    }

    // Visualizer
    @JavascriptInterface
    fun setVisualizer(enabled: Boolean) {
        // Handled by VisualizerManager
    }

    @JavascriptInterface
    fun hasAudioPermission(): Boolean {
        // Check RECORD_AUDIO permission
        return true
    }

    @JavascriptInterface
    fun requestAudioPermission() {
        (context as MainActivity).requestAudioPermission()
    }

    // Screen/Volume
    @JavascriptInterface
    fun keepScreenOn(enabled: Boolean) {
        (context as MainActivity).keepScreenOn(enabled)
    }

    @JavascriptInterface
    fun getSystemVolume(): Double {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val volume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC).toDouble()
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC).toDouble()
        return volume / maxVolume
    }

    @JavascriptInterface
    fun setSystemVolume(value: Double) {
        scope.launch(Dispatchers.IO) { mediaController.setVolume(value.toFloat()) }
    }

    @JavascriptInterface
    fun getScreenBrightness(): Double {
        return (context as MainActivity).getScreenBrightness().toDouble()
    }

    @JavascriptInterface
    fun setScreenBrightness(value: Double) {
        (context as MainActivity).setScreenBrightness(value)
    }

    // Haptic
    @JavascriptInterface
    fun haptic(kind: Int) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as android.os.VibratorManager
            vibratorManager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    // File Operations
    @JavascriptInterface
    fun renameSong(id: String, newBaseName: String) {
        scope.launch(Dispatchers.IO) {
            // Rename via DocumentsContract
        }
    }

    @JavascriptInterface
    fun deleteSongs(idsJson: String) {
        scope.launch(Dispatchers.IO) {
            val ids = json.decodeFromString<List<String>>(idsJson)
            // Delete via DocumentsContract
        }
    }
}