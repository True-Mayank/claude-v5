package com.luxe.music.data.db.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString

object ListConverter {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    @JvmStatic
    fun listToJson(list: List<String>?): String? =
        list?.let { json.encodeToString(list) }

    @TypeConverter
    @JvmStatic
    fun jsonToList(jsonString: String?): List<String>? =
        jsonString?.let { json.decodeFromString(it) }
}
