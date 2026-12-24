package com.luxe.music.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.luxe.music.data.db.converter.Converters
import com.luxe.music.data.db.dao.*
import com.luxe.music.data.db.entity.*

@Database(
    entities = [
        Song::class,
        Playlist::class,
        PlayHistory::class,
        Setting::class
    ],
    version = 2,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun songDao(): SongDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun playHistoryDao(): PlayHistoryDao
    abstract fun settingDao(): SettingDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                // Add new columns for v2 (using IF NOT EXISTS for safety on fresh installs)
                database.execSQL("ALTER TABLE songs ADD COLUMN artworkPath TEXT")
                database.execSQL("ALTER TABLE songs ADD COLUMN durationMs INTEGER NOT NULL DEFAULT 0")
                database.execSQL("ALTER TABLE songs ADD COLUMN trackNumber INTEGER")
                database.execSQL("ALTER TABLE songs ADD COLUMN discNumber INTEGER")
                database.execSQL("ALTER TABLE songs ADD COLUMN genre TEXT")
                database.execSQL("ALTER TABLE songs ADD COLUMN year INTEGER")
                database.execSQL("ALTER TABLE songs ADD COLUMN composer TEXT")
                database.execSQL("ALTER TABLE songs ADD COLUMN isFavorite INTEGER NOT NULL DEFAULT 0")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_songs_artist ON songs(artist)")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_songs_album ON songs(album)")
                database.execSQL("CREATE INDEX IF NOT EXISTS idx_songs_isFavorite ON songs(isFavorite)")
            }
        }
    }
}