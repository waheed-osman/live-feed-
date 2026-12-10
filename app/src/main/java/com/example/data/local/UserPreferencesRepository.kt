package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.QualityPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nile_live_prefs")

data class UserPreferences(
    val defaultQuality: QualityPreset = QualityPreset.AUTO,
    val privatePin: String = "",
    val isPrivateLockEnabled: Boolean = false,
    val isDarkTheme: Boolean = true
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val DEFAULT_QUALITY = stringPreferencesKey("default_quality")
        val PRIVATE_PIN = stringPreferencesKey("private_pin")
        val PRIVATE_LOCK_ENABLED = booleanPreferencesKey("private_lock_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            defaultQuality = QualityPreset.fromString(prefs[Keys.DEFAULT_QUALITY]),
            privatePin = prefs[Keys.PRIVATE_PIN] ?: "",
            isPrivateLockEnabled = prefs[Keys.PRIVATE_LOCK_ENABLED] ?: false,
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true
        )
    }

    suspend fun setDefaultQuality(preset: QualityPreset) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DEFAULT_QUALITY] = preset.name
        }
    }

    suspend fun setPrivatePin(pin: String, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.PRIVATE_PIN] = pin
            prefs[Keys.PRIVATE_LOCK_ENABLED] = enabled && pin.length == 4
        }
    }

    suspend fun disablePrivateLock() {
        context.dataStore.edit { prefs ->
            prefs[Keys.PRIVATE_LOCK_ENABLED] = false
        }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DARK_THEME] = enabled
        }
    }
}
