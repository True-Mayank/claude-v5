package com.luxe.music.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "settings")
@Serializable
data class Setting(
    @PrimaryKey val key: String,
    val value: String,  // JSON serialized
    val updatedAt: Long = System.currentTimeMillis()
)