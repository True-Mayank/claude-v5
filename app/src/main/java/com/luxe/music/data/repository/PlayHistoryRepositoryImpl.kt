package com.luxe.music.data.repository

import com.luxe.music.data.db.dao.PlayHistoryDao
import com.luxe.music.data.db.entity.PlayHistory
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlayHistoryRepositoryImpl @Inject constructor(
    private val dao: PlayHistoryDao,
    private val scope: kotlinx.coroutines.CoroutineScope
) : PlayHistoryRepository {

    override suspend fun insert(history: PlayHistory): Long = dao.insert(history)

    override suspend fun insertAll(histories: List<PlayHistory>): List<Long> = dao.insertAll(histories)

    override suspend fun deleteBySongId(songId: String): Int = dao.deleteBySongId(songId)

    override suspend fun deleteBefore(before: Long): Int = dao.deleteBefore(before)

    override suspend fun getLastPlayed(songId: String): PlayHistory? = dao.getLastPlayed(songId)

    override suspend fun getRecentHistory(limit: Int): List<PlayHistory> = dao.getRecentHistory(limit)

    override suspend fun getSessionHistory(sessionId: String): List<PlayHistory> = dao.getSessionHistory(sessionId)

    override suspend fun getTopPlayedSongs(limit: Int): List<PlayHistoryDao.TopPlayedSong> = dao.getTopPlayedSongs(limit)

    override fun observeRecentHistory(limit: Int): Flow<List<PlayHistory>> = dao.observeRecentHistory(limit)
}