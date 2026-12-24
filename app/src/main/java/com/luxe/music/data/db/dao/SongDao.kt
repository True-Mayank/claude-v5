package com.luxe.music.data.db.dao

import androidx.room.*
import com.luxe.music.data.db.entity.Song
import kotlinx.coroutines.flow.Flow

@Dao
interface SongDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(songs: List<Song>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(song: Song): Long

    @Update
    suspend fun update(song: Song): Int

    @Update
    suspend fun updateAll(songs: List<Song>): Int

    @Delete
    suspend fun delete(song: Song): Int

    @Query("DELETE FROM songs WHERE id = :id")
    suspend fun deleteById(id: String): Int

    @Query("DELETE FROM songs WHERE folderUri = :folderUri")
    suspend fun deleteByFolderUri(folderUri: String): Int

    @Query("SELECT * FROM songs WHERE id = :id")
    suspend fun getById(id: String): Song?

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY title ASC")
    suspend fun getByFolderUri(folderUri: String): List<Song>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri AND isFavorite = 1 ORDER BY title ASC")
    suspend fun getFavoritesByFolderUri(folderUri: String): List<Song>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY :sortOrder")
    suspend fun getByFolderUriSorted(folderUri: String, sortOrder: String): List<Song>

    @Query("SELECT * FROM songs WHERE id IN (:ids)")
    suspend fun getByIds(ids: List<String>): List<Song>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri AND (title LIKE :query OR artist LIKE :query OR album LIKE :query) ORDER BY title ASC")
    suspend fun search(folderUri: String, query: String): List<Song>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY lastPlayedAt DESC LIMIT :limit")
    suspend fun getRecentlyPlayed(folderUri: String, limit: Int): List<Song>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY playCount DESC LIMIT :limit")
    suspend fun getMostPlayed(folderUri: String, limit: Int): List<Song>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY dateAdded DESC LIMIT :limit")
    suspend fun getNewestAdded(folderUri: String, limit: Int): List<Song>

    @Query("SELECT * FROM songs WHERE isFavorite = 1 ORDER BY title ASC")
    suspend fun getAllFavorites(): List<Song>

    @Query("SELECT COUNT(*) FROM songs WHERE folderUri = :folderUri")
    suspend fun countByFolderUri(folderUri: String): Int

    @Query("SELECT COUNT(*) FROM songs WHERE folderUri = :folderUri AND isFavorite = 1")
    suspend fun countFavoritesByFolderUri(folderUri: String): Int

    @Query("SELECT * FROM songs ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomSong(): Song?

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandomSongFromFolder(folderUri: String): Song?

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY title ASC")
    fun observeAllSongs(folderUri: String): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri AND isFavorite = 1 ORDER BY title ASC")
    fun observeFavorites(folderUri: String): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE folderUri = :folderUri ORDER BY lastPlayedAt DESC LIMIT :limit")
    fun observeRecentlyPlayed(folderUri: String, limit: Int): Flow<List<Song>>

    companion object {
        fun sortOrderClause(sortOrder: String): String = when (sortOrder) {
            "title-za" -> "title DESC"
            "added-new" -> "dateAdded DESC"
            "added-old" -> "dateAdded ASC"
            "recent" -> "lastPlayedAt DESC"
            "most-played" -> "playCount DESC"
            else -> "title ASC"
        }
    }
}