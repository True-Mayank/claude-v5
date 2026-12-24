package com.luxe.music.data.repository

import com.luxe.music.data.db.dao.SongDao
import com.luxe.music.data.db.entity.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SongRepositoryImpl @Inject constructor(
    private val dao: SongDao,
    private val scope: kotlinx.coroutines.CoroutineScope
) : SongRepository {

    override suspend fun insertAll(songs: List<Song>): List<Long> = dao.insertAll(songs)

    override suspend fun insert(song: Song): Long = dao.insert(song)

    override suspend fun update(song: Song): Int = dao.update(song)

    override suspend fun deleteById(id: String): Int = dao.deleteById(id)

    override suspend fun deleteByFolderUri(folderUri: String): Int = dao.deleteByFolderUri(folderUri)

    override suspend fun getById(id: String): Song? = dao.getById(id)

    override suspend fun getByFolderUri(folderUri: String): List<Song> = dao.getByFolderUri(folderUri)

    override suspend fun getByFolderUriSorted(folderUri: String, sortOrder: String): List<Song> =
        dao.getByFolderUriSorted(folderUri, SongDao.sortOrderClause(sortOrder))

    override suspend fun getByIds(ids: List<String>): List<Song> = dao.getByIds(ids)

    override suspend fun search(folderUri: String, query: String): List<Song> =
        dao.search(folderUri, "%$query%")

    override suspend fun getFavorites(folderUri: String): List<Song> = dao.getFavoritesByFolderUri(folderUri)

    override suspend fun getRecentlyPlayed(folderUri: String, limit: Int): List<Song> =
        dao.getRecentlyPlayed(folderUri, limit)

    override suspend fun getMostPlayed(folderUri: String, limit: Int): List<Song> =
        dao.getMostPlayed(folderUri, limit)

    override suspend fun getNewestAdded(folderUri: String, limit: Int): List<Song> =
        dao.getNewestAdded(folderUri, limit)

    override suspend fun getAllFavorites(): List<Song> = dao.getAllFavorites()

    override suspend fun countByFolderUri(folderUri: String): Int = dao.countByFolderUri(folderUri)

    override suspend fun countFavorites(folderUri: String): Int = dao.countFavoritesByFolderUri(folderUri)

    override suspend fun getRandomSong(): Song? = dao.getRandomSong()

    override suspend fun getRandomSongFromFolder(folderUri: String): Song? = dao.getRandomSongFromFolder(folderUri)

    override fun observeAllSongs(folderUri: String): Flow<List<Song>> = dao.observeAllSongs(folderUri)

    override fun observeFavorites(folderUri: String): Flow<List<Song>> = dao.observeFavorites(folderUri)

    override fun observeRecentlyPlayed(folderUri: String, limit: Int): Flow<List<Song>> =
        dao.observeRecentlyPlayed(folderUri, limit)
}