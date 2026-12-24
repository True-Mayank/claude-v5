package com.luxe.music.data.settings

import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey

object SettingsKeys {

    // Appearance
    val UI_STYLE = stringPreferencesKey("ui_style")           // default, neumorphism, glassmorphism, liquid-glass, spatial
    val ACCENT_THEME = stringPreferencesKey("accent_theme")   // deluxe, truck, sport
    val FONT_FAMILY = stringPreferencesKey("font_family")     // sans-serif, serif, monospace, etc.
    val WALLPAPER = stringPreferencesKey("wallpaper")         // wall1, wall2, wall3, wall4
    val DYNAMIC_COLORS = booleanPreferencesKey("dynamic_colors")

    // Playback
    val CROSSFADE_ENABLED = booleanPreferencesKey("crossfade_enabled")
    val CROSSFADE_DURATION_MS = intPreferencesKey("crossfade_duration_ms")
    val GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
    val PLAYING_ORDER = stringPreferencesKey("playing_order") // consecutive, random
    val REPEAT_MODE = intPreferencesKey("repeat_mode")        // 0=off, 1=one, 2=all
    val VOLUME_LEVEL = floatPreferencesKey("volume_level")    // 0.0-1.0
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")

    // Audio Effects
    val GLOBAL_SPEED = floatPreferencesKey("global_speed")
    val SLOW_REVERB_ENABLED = booleanPreferencesKey("slow_reverb_enabled")
    val SLOW_REVERB_RATE = floatPreferencesKey("slow_reverb_rate")
    val SLOW_REVERB_AMOUNT = intPreferencesKey("slow_reverb_amount")
    val SLOW_REVERB_ROOM = intPreferencesKey("slow_reverb_room")
    val SLOW_REVERB_PRESET = stringPreferencesKey("slow_reverb_preset")

    // Visualizer
    val VISUALIZER_STYLE = stringPreferencesKey("visualizer_style") // bars, wave, circle

    // Library
    val SORT_MODE = stringPreferencesKey("sort_mode")
    val VIEW_MODE = stringPreferencesKey("view_mode")
    val LAST_FOLDER_URI = stringPreferencesKey("last_folder_uri")

    // Per-song settings (JSON)
    val SONG_SPEED_OVERRIDES = stringPreferencesKey("song_speed_overrides")
    val SONG_SLOW_REVERB_OVERRIDES = stringPreferencesKey("song_slow_reverb_overrides")
    val SONG_NAME_OVERRIDES = stringPreferencesKey("song_name_overrides")

    // Playlist preferences (JSON)
    val PLAYLIST_PREFERENCES = stringPreferencesKey("playlist_preferences")

    // Play history
    val RECENT_SONGS = stringPreferencesKey("recent_songs")
    val PLAY_COUNTS = stringPreferencesKey("play_counts")
    val ADDED_AT = stringPreferencesKey("added_at")

    // Favorites
    val FAVORITES = stringPreferencesKey("favorites")

    // Playlists
    val PLAYLISTS = stringPreferencesKey("playlists")

    // Advanced
    val AUDIO_FOCUS_DUCKING = booleanPreferencesKey("audio_focus_ducking")
    val NOTIFICATION_CONTROLS = booleanPreferencesKey("notification_controls")
    val LOCK_SCREEN_CONTROLS = booleanPreferencesKey("lock_screen_controls")
}