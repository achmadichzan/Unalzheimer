package com.achmadichzan.unalzheimer.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "game_settings")

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {
    private val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
    private val HIGH_SCORE = intPreferencesKey("high_score")
    private val IS_SOUND_ON = booleanPreferencesKey("is_sound_on")

    val isDarkMode: Flow<Boolean> = dataStore.data
        .map { preferences ->
            preferences[IS_DARK_MODE] ?: false
        }
    val highScore: Flow<Int> = dataStore.data.map { it[HIGH_SCORE] ?: 3 }
    val isSoundOn: Flow<Boolean> = dataStore.data.map { it[IS_SOUND_ON] ?: true }

    suspend fun saveThemePreference(isDarkMode: Boolean) {
        dataStore.edit { preferences ->
            preferences[IS_DARK_MODE] = isDarkMode
        }
    }

    suspend fun updateHighScore(newLevel: Int) {
        dataStore.edit { preferences ->
            val currentHigh = preferences[HIGH_SCORE] ?: 3
            if (newLevel > currentHigh) {
                preferences[HIGH_SCORE] = newLevel
            }
        }
    }

    suspend fun saveSoundPreference(isSoundOn: Boolean) {
        dataStore.edit { it[IS_SOUND_ON] = isSoundOn }
    }
}