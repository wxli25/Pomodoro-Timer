package com.pomodoro.timer.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    private val SELECTED_TAG_ID = longPreferencesKey("selected_tag_id")

    val selectedTagId: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[SELECTED_TAG_ID]
    }

    suspend fun setSelectedTagId(id: Long) {
        context.dataStore.edit { prefs ->
            prefs[SELECTED_TAG_ID] = id
        }
    }
}
