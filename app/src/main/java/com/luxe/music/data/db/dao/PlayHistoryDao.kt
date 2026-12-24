package com.luxe.music.data.db.dao

import androidx.room.*
import com.luxe.music.data.db.entity.PlayHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayHistoryDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(history: PlayHistory): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(histories: List<PlayHistory>): List<Long>

    @Query("DELETE FROM play_history WHERE id = :id")
    suspend fun deleteById(id: Long): Int

    @Query("DELETE FROM play_history WHERE songId = :songId")
    suspend fun deleteBySongId(songId: String): Int

    @Query("DELETE FROM play_history WHERE playedAt < :before")
    suspend fun deleteBefore(before: Long): Int

    @Query("SELECT * FROM play_history WHERE songId = :songId ORDER BY playedAt DESC LIMIT 1")
    suspend fun getLastPlayed(songId: String): PlayHistory?

    @Query("SELECT * FROM play_history ORDER BY playedAt DESC LIMIT :limit")
    suspend fun getRecentHistory(limit: Int): List<PlayHistory>

    @Query("SELECT * FROM play_history WHERE sessionId = :sessionId ORDER BY playedAt ASC")
    suspend fun getSessionHistory(sessionId: String): List<PlayHistory>

    @Query("SELECT songId, COUNT(*) as playCount FROM play_history GROUP BY songId ORDER BY playCount DESC LIMIT :limit")
    suspend fun getTopPlayedSongs(limit: Int): List<TopPlayedSong>

    @Query("SELECT * FROM play_history ORDER BY playedAt DESC LIMIT :limit")
    fun observeRecentHistory(limit: Int): Flow<List<PlayHistory>>

    data class TopPlayedSong(
        val songId: String,
        val playCount: Long
    )
}