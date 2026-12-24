package com.luxe.music.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "playlists",
    indices = [Index(value = ["name"])]
)
@Serializable
data class Playlist(
    @PrimaryKey(autoGenerate = false) val id: String,  // "pl-" + timestamp + random
    val name: String,
    val description: String = "",
    val artworkUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val songIds: String = "",  // JSON array of song IDs (order matters)
    val sortOrder: String = "manual",  // manual, title-az, title-za, added-new, added-old, recent, most-played
    val viewMode: String = "list",     // list, grid, waterfall
    val playingOrder: String = "consecutive",  // consecutive, random
    val isSmart: Boolean = false,      // Smart playlist (auto-updated)
    val smartQuery: String? = null     // JSON query for smart playlists
) {
    fun copyWith(
        name: String = this.name,
        description: String = this.description,
        artworkUrl: String? = this.artworkUrl,
        songIds: String = this.songIds,
        sortOrder: String = this.sortOrder,
        viewMode: String = this.viewMode,
        playingOrder: String = this.playingOrder
    ): Playlist = copy(
        name = name,
        description = description,
        artworkUrl = artworkUrl,
        songIds = songIds,
        sortOrder = sortOrder,
        viewMode = viewMode,
        playingOrder = playingOrder,
        updatedAt = System.currentTimeMillis()
    )
}