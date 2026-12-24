package com.luxe.music.data.repository

import com.luxe.music.data.db.entity.Playlist
import kotlinx.coroutines.flow.Flow

interface PlaylistRepository {
    suspend fun insert(playlist: Playlist): Long
    suspend fun update(playlist: Playlist): Int
    suspend fun deleteById(id: String): Int
    suspend fun getById(id: String): Playlist?
    suspend fun getAll(): List<Playlist>
    suspend fun getUserPlaylists(): List<Playlist>
    suspend fun getSmartPlaylists(): List<Playlist>
    fun observeAll(): Flow<List<Playlist>>
    fun observeUserPlaylists(): Flow<List<Playlist>>
}