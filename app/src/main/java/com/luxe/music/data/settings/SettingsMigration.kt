package com.luxe.music.data.settings

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.luxe.music.util.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object SettingsMigration {

    private const val LEGACY_PREFS_NAME = "luxe_native_storage"

    fun migrateIfNeeded(context: Context, scope: CoroutineScope, dataStore: SettingsDataStore) {
        val sharedPrefs = context.getSharedPreferences(LEGACY_PREFS_NAME, Context.MODE_PRIVATE)
        val hasMigrated = sharedPrefs.getBoolean("migrated_to_datastore", false)

        if (!hasMigrated && sharedPrefs.contains("music_tree_uri")) {
            scope.launch(Dispatchers.IO) {
                try {
                    performMigration(sharedPrefs, dataStore)
                    sharedPrefs.edit().putBoolean("migrated_to_datastore", true).apply()
                    Logger.i("Settings migration completed successfully")
                } catch (e: Exception) {
                    Logger.e("Settings migration failed", e)
                }
            }
        }
    }

    private suspend fun performMigration(sharedPrefs: SharedPreferences, dataStore: SettingsDataStore) {
        dataStore.update { mutablePrefs ->
            // Migrate folder URI
            sharedPrefs.getString("music_tree_uri", null)?.let { uri ->
                mutablePrefs[SettingsKeys.LAST_FOLDER_URI] = uri
            }

            // Migrate favorites
            val favoritesJson = sharedPrefs.getString("luxe_favorites", "[]")
            mutablePrefs[SettingsKeys.FAVORITES] = favoritesJson ?: "[]"

            // Migrate recent
            val recentJson = sharedPrefs.getString("luxe_recent", "[]")
            mutablePrefs[SettingsKeys.RECENT_SONGS] = recentJson ?: "[]"

            // Migrate play counts
            val playCountsJson = sharedPrefs.getString("luxe_play_counts", "{}")
            mutablePrefs[SettingsKeys.PLAY_COUNTS] = playCountsJson ?: "{}"

            // Migrate added at
            val addedAtJson = sharedPrefs.getString("luxe_added_at", "{}")
            mutablePrefs[SettingsKeys.ADDED_AT] = addedAtJson ?: "{}"

            // Migrate playlists
            val playlistsJson = sharedPrefs.getString("luxe_playlists", "[]")
            mutablePrefs[SettingsKeys.PLAYLISTS] = playlistsJson ?: "[]"

            // Migrate playlist preferences
            val playlistPrefsJson = sharedPrefs.getString("luxe_playlist_preferences", "{}")
            mutablePrefs[SettingsKeys.PLAYLIST_PREFERENCES] = playlistPrefsJson ?: "{}"

            // Migrate name overrides
            val nameOverridesJson = sharedPrefs.getString("luxe_name_overrides", "{}")
            mutablePrefs[SettingsKeys.SONG_NAME_OVERRIDES] = nameOverridesJson ?: "{}"

            // Migrate song effects
            val songFxJson = sharedPrefs.getString("luxe_song_fx", "{}")
            mutablePrefs[SettingsKeys.SONG_SPEED_OVERRIDES] = songFxJson ?: "{}"
            mutablePrefs[SettingsKeys.SONG_SLOW_REVERB_OVERRIDES] = songFxJson ?: "{}"

            // Migrate custom presets
            val customPresetsJson = sharedPrefs.getString("luxe_slow_presets", "[]")
            mutablePrefs[stringPreferencesKey("luxe_custom_presets")] = customPresetsJson ?: "[]"

            // Migrate UI style
            sharedPrefs.getString("luxe_ui_style", "default")?.let { style ->
                mutablePrefs[SettingsKeys.UI_STYLE] = style
            }

            // Migrate theme
            sharedPrefs.getString("luxe_theme", "deluxe")?.let { theme ->
                mutablePrefs[SettingsKeys.ACCENT_THEME] = theme
            }

            // Migrate font
            sharedPrefs.getString("luxe_font", "sans-serif")?.let { font ->
                mutablePrefs[SettingsKeys.FONT_FAMILY] = font
            }

            // Migrate wallpaper
            sharedPrefs.getString("luxe_wallpaper", "wall1")?.let { wallpaper ->
                mutablePrefs[SettingsKeys.WALLPAPER] = wallpaper
            }

            // Migrate crossfade
            mutablePrefs[SettingsKeys.CROSSFADE_ENABLED] = sharedPrefs.getBoolean("luxe_crossfade_on", false)
            mutablePrefs[SettingsKeys.CROSSFADE_DURATION_MS] = sharedPrefs.getInt("luxe_crossfade_sec", 4) * 1000

            // Migrate gestures
            mutablePrefs[SettingsKeys.GESTURES_ENABLED] = sharedPrefs.getBoolean("luxe_gestures", true)

            // Migrate dynamic art
            mutablePrefs[SettingsKeys.DYNAMIC_COLORS] = sharedPrefs.getBoolean("luxe_dyn_art", false)

            // Migrate visualizer style
            mutablePrefs[SettingsKeys.VISUALIZER_STYLE] = sharedPrefs.getString("luxe_viz_style", "bars") ?: "bars"

            // Migrate playing order
            mutablePrefs[SettingsKeys.PLAYING_ORDER] = sharedPrefs.getString("luxe_playing_order", "consecutive") ?: "consecutive"
        }
    }
}