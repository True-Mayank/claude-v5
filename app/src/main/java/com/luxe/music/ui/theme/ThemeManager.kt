package com.luxe.music.ui.theme

import android.app.Activity
import android.content.Context
import androidx.core.content.ContextCompat
import com.luxe.music.data.settings.SettingsDataStore
import com.luxe.music.data.settings.SettingsKeys
import com.luxe.music.R
import com.luxe.music.util.CoroutineScopes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeManager @Inject constructor(
    private val settingsDataStore: SettingsDataStore,
    private val coroutineScopes: CoroutineScopes
) {

    fun applyTheme(activity: Activity) {
        // Apply default theme immediately to avoid flash, then update async
        activity.setTheme(R.style.AppTheme)
        applyAccentColors(activity, "deluxe")

        // Load preferences asynchronously and apply if different
        coroutineScopes.ioScope.launch {
            val uiStyle = settingsDataStore.get(SettingsKeys.UI_STYLE, "default") ?: "default"
            val accentTheme = settingsDataStore.get(SettingsKeys.ACCENT_THEME, "deluxe") ?: "deluxe"

            // Apply theme on main thread
            coroutineScopes.mainScope.launch {
                when (uiStyle) {
                    "neumorphism" -> activity.setTheme(R.style.AppTheme_Neumorphism)
                    "glassmorphism" -> activity.setTheme(R.style.AppTheme_Glassmorphism)
                    "liquid-glass" -> activity.setTheme(R.style.AppTheme_LiquidGlass)
                    "spatial" -> activity.setTheme(R.style.AppTheme_Spatial)
                    else -> activity.setTheme(R.style.AppTheme)
                }
                applyAccentColors(activity, accentTheme)
                // Recreate activity to apply theme if needed (but only if it actually changed)
            }
        }
    }

    private fun applyAccentColors(activity: Activity, accentTheme: String) {
        val colors = when (accentTheme) {
            "truck" -> intArrayOf(R.color.accent_truck_primary, R.color.accent_truck_secondary)
            "sport" -> intArrayOf(R.color.accent_sport_primary, R.color.accent_sport_secondary)
            else -> intArrayOf(R.color.accent_deluxe_primary, R.color.accent_deluxe_secondary)
        }

        activity.window.statusBarColor = ContextCompat.getColor(activity, colors[0])
        activity.window.navigationBarColor = ContextCompat.getColor(activity, colors[0])
    }

    fun observeUiStyle() = settingsDataStore.observe(SettingsKeys.UI_STYLE, "default")
    fun observeAccentTheme() = settingsDataStore.observe(SettingsKeys.ACCENT_THEME, "deluxe")
}