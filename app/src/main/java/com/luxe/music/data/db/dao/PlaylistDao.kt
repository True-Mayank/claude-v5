package com.luxe.music.data.db.dao

import androidx.room.*
import com.luxe.music.data.db.entity.Playlist
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(playlist: Playlist): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(playlists: List<Playlist>): List<Long>

    @Update
    suspend fun update(playlist: Playlist): Int

    @Delete
    suspend fun delete(playlist: Playlist): Int

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("SELECT * FROM playlists WHERE id = :id")
    suspend fun getById(id: String): Playlist?

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    suspend fun getAll(): List<Playlist>

    @Query("SELECT * FROM playlists WHERE isSmart = 1")
    suspend fun getSmartPlaylists(): List<Playlist>

    @Query("SELECT * FROM playlists WHERE isSmart = 0 ORDER BY name ASC")
    suspend fun getUserPlaylists(): List<Playlist>

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<Playlist>>

    @Query("SELECT * FROM playlists WHERE isSmart = 0 ORDER BY name ASC")
    fun observeUserPlaylists(): Flow<List<Playlist>>
}