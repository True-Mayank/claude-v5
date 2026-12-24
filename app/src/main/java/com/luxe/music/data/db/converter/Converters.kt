package com.luxe.music.data.db.converter

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString

class Converters {

    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun stringListToJson(list: List<String>?): String? =
        list?.let { json.encodeToString(it) }

    @TypeConverter
    fun jsonToStringList(jsonString: String?): List<String>? =
        jsonString?.let { json.decodeFromString(it) }

    @TypeConverter
    fun longListToJson(list: List<Long>?): String? =
        list?.let { json.encodeToString(it) }

    @TypeConverter
    fun jsonToLongList(jsonString: String?): List<Long>? =
        jsonString?.let { json.decodeFromString(it) }

    @TypeConverter
    fun mapToJson(map: Map<String, String>?): String? =
        map?.let { json.encodeToString(it) }

    @TypeConverter
    fun jsonToMap(jsonString: String?): Map<String, String>? =
        jsonString?.let { json.decodeFromString(it) }
}