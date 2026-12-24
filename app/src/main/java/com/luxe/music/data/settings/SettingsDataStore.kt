package com.luxe.music.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.luxe.music.util.CoroutineScopes
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsDataStore @Inject constructor(
    @dagger.hilt.android.qualifiers.ApplicationContext context: Context,
    private val coroutineScopes: CoroutineScopes
) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "luxe_settings")
    private val dataStore = context.dataStore

    // Synchronous-ish read (must be in coroutine)
    suspend fun <T> get(key: Preferences.Key<T>, defaultValue: T): T =
        dataStore.data.first()[key] ?: defaultValue

    // Reactive read
    fun <T> observe(key: Preferences.Key<T>, defaultValue: T): Flow<T> =
        dataStore.data
            .map { it[key] ?: defaultValue }
            .distinctUntilChanged()

    // Writes
    suspend fun update(block: (MutablePreferences) -> Unit) {
        dataStore.edit { preferences ->
            block(preferences)
        }
    }

    // Clear all
    suspend fun clear() {
        dataStore.edit { it.clear() }
    }

    companion object {
        fun booleanKey(name: String): Preferences.Key<Boolean> = booleanPreferencesKey(name)
        fun intKey(name: String): Preferences.Key<Int> = intPreferencesKey(name)
        fun longKey(name: String): Preferences.Key<Long> = longPreferencesKey(name)
        fun floatKey(name: String): Preferences.Key<Float> = floatPreferencesKey(name)
        fun stringKey(name: String): Preferences.Key<String> = stringPreferencesKey(name)
    }
}
