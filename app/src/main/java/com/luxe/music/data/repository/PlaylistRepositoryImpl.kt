package com.luxe.music.data.repository

import com.luxe.music.data.db.dao.PlaylistDao
import com.luxe.music.data.db.entity.Playlist
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlaylistRepositoryImpl @Inject constructor(
    private val playlistDao: PlaylistDao,
    private val songDao: com.luxe.music.data.db.dao.SongDao,
    private val scope: kotlinx.coroutines.CoroutineScope
) : PlaylistRepository {

    override suspend fun insert(playlist: Playlist): Long = playlistDao.insert(playlist)

    override suspend fun update(playlist: Playlist): Int = playlistDao.update(playlist)

    override suspend fun deleteById(id: String): Int = playlistDao.deleteById(id)

    override suspend fun getById(id: String): Playlist? = playlistDao.getById(id)

    override suspend fun getAll(): List<Playlist> = playlistDao.getAll()

    override suspend fun getUserPlaylists(): List<Playlist> = playlistDao.getUserPlaylists()

    override suspend fun getSmartPlaylists(): List<Playlist> = playlistDao.getSmartPlaylists()

    override fun observeAll(): Flow<List<Playlist>> = playlistDao.observeAll()

    override fun observeUserPlaylists(): Flow<List<Playlist>> = playlistDao.observeUserPlaylists()
}