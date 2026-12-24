package com.luxe.music.data.repository

import com.luxe.music.data.db.dao.PlayHistoryDao
import com.luxe.music.data.db.entity.PlayHistory
import kotlinx.coroutines.flow.Flow

interface PlayHistoryRepository {
    suspend fun insert(history: PlayHistory): Long
    suspend fun insertAll(histories: List<PlayHistory>): List<Long>
    suspend fun deleteBySongId(songId: String): Int
    suspend fun deleteBefore(before: Long): Int
    suspend fun getLastPlayed(songId: String): PlayHistory?
    suspend fun getRecentHistory(limit: Int): List<PlayHistory>
    suspend fun getSessionHistory(sessionId: String): List<PlayHistory>
    suspend fun getTopPlayedSongs(limit: Int): List<PlayHistoryDao.TopPlayedSong>
    fun observeRecentHistory(limit: Int): Flow<List<PlayHistory>>
}