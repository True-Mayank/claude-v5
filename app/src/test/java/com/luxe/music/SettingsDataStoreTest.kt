package com.luxe.music

import com.luxe.music.data.settings.SettingsDataStore
import com.luxe.music.util.CoroutineScopes
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
class SettingsDataStoreTest {

    @Test
    fun `type-safe key creators return correct key types`() = runTest {
        val coroutineScopes = mockk<CoroutineScopes>(relaxed = true)
        val store = SettingsDataStore(androidx.appcompat.app.AppCompatDelegate.createWrapper(null).context, coroutineScopes)

        val boolKey = SettingsDataStore.booleanKey("dark_mode")
        val intKey = SettingsDataStore.intKey("volume")
        val longKey = SettingsDataStore.longKey("last_update")
        val floatKey = SettingsDataStore.floatKey("balance")
        val stringKey = SettingsDataStore.stringKey("user_id")

        assertEquals("dark_mode", boolKey.name)
        assertEquals("volume", intKey.name)
        assertEquals("last_update", longKey.name)
        assertEquals("balance", floatKey.name)
        assertEquals("user_id", stringKey.name)
    }

    @Test
    fun `default value used when key not present`() = runTest {
        val coroutineScopes = mockk<CoroutineScopes>(relaxed = true)
        val store = SettingsDataStore(androidx.appcompat.app.AppCompatDelegate.createWrapper(null).context, coroutineScopes)

        val key = SettingsDataStore.intKey("missing_key")
        val default = store.observe(key).first()

        assertEquals(0, default)
    }

    @Test
    fun `update persists a value`() = runTest {
        val coroutineScopes = mockk<CoroutineScopes>(relaxed = true)
        val store = SettingsDataStore(androidx.appcompat.app.AppCompatDelegate.createWrapper(null).context, coroutineScopes)

        store.update {
            it[SettingsDataStore.stringKey("test_key")] = "test_value"
        }

        val value = store.get(SettingsDataStore.stringKey("test_key"))
        assertEquals("test_value", value)

        store.clear()
        val cleared = store.get(SettingsDataStore.stringKey("test_key"))
        assertEquals("", cleared)
    }
}
