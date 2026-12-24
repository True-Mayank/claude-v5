package com.luxe.music.util

import android.content.Context
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

fun String.toMediaItem(): MediaItem = MediaItem.fromUri(this)

fun Context.getStringRes(@androidx.annotation.StringRes id: Int): String = getString(id)

fun Uri.toMediaItem(metadata: MediaMetadata?): MediaItem {
    var item = MediaItem.fromUri(this)
    metadata?.let {
        item = item.buildUpon().setMediaMetadata(it).build()
    }
    return item
}

inline suspend fun <T> withIO(crossinline block: () -> T): T = withContext(Dispatchers.IO) { block() }

inline suspend fun <T> withMain(crossinline block: () -> T): T = withContext(Dispatchers.Main) { block() }