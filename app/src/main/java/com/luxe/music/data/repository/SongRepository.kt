package com.luxe.music.data.repository

import com.luxe.music.data.db.entity.Song
import kotlinx.coroutines.flow.Flow

interface SongRepository {
    suspend fun insertAll(songs: List<Song>): List<Long>
    suspend fun insert(song: Song): Long
    suspend fun update(song: Song): Int
    suspend fun deleteById(id: String): Int
    suspend fun deleteByFolderUri(folderUri: String): Int
    suspend fun getById(id: String): Song?
    suspend fun getByFolderUri(folderUri: String): List<Song>
    suspend fun getByFolderUriSorted(folderUri: String, sortOrder: String): List<Song>
    suspend fun getByIds(ids: List<String>): List<Song>
    suspend fun search(folderUri: String, query: String): List<Song>
    suspend fun getFavorites(folderUri: String): List<Song>
    suspend fun getRecentlyPlayed(folderUri: String, limit: Int): List<Song>
    suspend fun getMostPlayed(folderUri: String, limit: Int): List<Song>
    suspend fun getNewestAdded(folderUri: String, limit: Int): List<Song>
    suspend fun getAllFavorites(): List<Song>
    suspend fun countByFolderUri(folderUri: String): Int
    suspend fun countFavorites(folderUri: String): Int
    suspend fun getRandomSong(): Song?
    suspend fun getRandomSongFromFolder(folderUri: String): Song?
    fun observeAllSongs(folderUri: String): Flow<List<Song>>
    fun observeFavorites(folderUri: String): Flow<List<Song>>
    fun observeRecentlyPlayed(folderUri: String, limit: Int): Flow<List<Song>>
}