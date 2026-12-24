package com.luxe.music.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "songs",
    indices = [
        Index(value = ["artist"]),
        Index(value = ["album"]),
        Index(value = ["isFavorite"])
    ]
)
@Serializable
data class Song(
    @PrimaryKey val id: String,
    val folderUri: String,
    val name: String,
    val title: String,
    val artist: String,
    val album: String,
    val mimeType: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val artworkPath: String? = null,
    val durationMs: Long = 0,
    val trackNumber: Int? = null,
    val discNumber: Int? = null,
    val genre: String? = null,
    val year: Int? = null,
    val composer: String? = null,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long? = null,
    val playCount: Int = 0,
    val dateAdded: Long = System.currentTimeMillis()
)
