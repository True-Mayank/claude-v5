package com.luxe.music.data.db.converter

import android.net.Uri
import androidx.room.TypeConverter

object UriConverter {
    @TypeConverter
    @JvmStatic
    fun uriToString(uri: Uri?): String? = uri?.toString()

    @TypeConverter
    @JvmStatic
    fun stringToUri(str: String?): Uri? = str?.let { Uri.parse(it) }
}