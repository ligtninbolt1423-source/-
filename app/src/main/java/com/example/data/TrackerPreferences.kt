package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.TrackerPrefsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.trackerDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "weekly_time_tracker_prefs"
)

class TrackerPreferences(private val context: Context) {

    private object Keys {
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val ACTIVE_PROFILE_ID = longPreferencesKey("active_profile_id")
    }

    val prefsFlow: Flow<TrackerPrefsState> = context.trackerDataStore.data.map { prefs ->
        TrackerPrefsState(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L,
        )
    }

    suspend fun getSnapshot(): TrackerPrefsState {
        val prefs = context.trackerDataStore.data.first()
        return TrackerPrefsState(
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            activeProfileId = prefs[Keys.ACTIVE_PROFILE_ID] ?: 1L,
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.trackerDataStore.edit { prefs ->
            prefs[Keys.IS_DARK_THEME] = isDark
        }
    }

    suspend fun setActiveProfileId(profileId: Long) {
        context.trackerDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_PROFILE_ID] = profileId
        }
    }
}
