package com.luxe.music.data.db.dao

import androidx.room.*
import com.luxe.music.data.db.entity.Setting
import kotlinx.coroutines.flow.Flow

@Dao
interface SettingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(setting: Setting): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(settings: List<Setting>): List<Long>

    @Query("SELECT * FROM settings WHERE key = :key")
    suspend fun get(key: String): Setting?

    @Query("SELECT * FROM settings")
    suspend fun getAll(): List<Setting>

    @Query("DELETE FROM settings WHERE key = :key")
    suspend fun delete(key: String): Int

    @Query("SELECT * FROM settings WHERE key = :key")
    fun observe(key: String): Flow<Setting?>
}