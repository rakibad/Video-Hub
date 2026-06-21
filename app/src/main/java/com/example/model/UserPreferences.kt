package com.example.model

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class UserPreferences(private val context: Context) {

    companion object {
        val CSV_URL = stringPreferencesKey("csv_url")
    }

    val csvUrlFlow: Flow<String?> = context.dataStore.data
        .map { preferences ->
            preferences[CSV_URL]
        }

    suspend fun saveCsvUrl(url: String) {
        context.dataStore.edit { preferences ->
            preferences[CSV_URL] = url
        }
    }
}
