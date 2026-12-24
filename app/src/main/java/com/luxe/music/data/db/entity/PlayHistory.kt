package com.luxe.music.data.db.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(
    tableName = "play_history",
    indices = [
        Index(value = ["songId"]),
        Index(value = ["playedAt"]),
        Index(value = ["sessionId"])
    ],
    foreignKeys = [
        ForeignKey(
            entity = Song::class,
            parentColumns = ["id"],
            childColumns = ["songId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
@Serializable
data class PlayHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val songId: String,
    val playedAt: Long = System.currentTimeMillis(),
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val completed: Boolean = false,
    val sessionId: String = "",
    val source: String = "library"  // library, playlist, search, roulette, etc.
)