package com.example.lab5.data.preferences

import android.content.Context
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

private const val SEARCH_PREFERENCES = "search_preferences"
private val Context.dataStore by preferencesDataStore(name = SEARCH_PREFERENCES)

class SearchPreferencesRepository(private val context: Context) {
    private companion object {
        val SELECTED_AIRPORT_CODE = stringPreferencesKey("selected_airport_code")
    }

    val selectedAirportCode: Flow<String> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[SELECTED_AIRPORT_CODE].orEmpty()
        }

    suspend fun saveSelectedAirportCode(iataCode: String) {
        context.dataStore.edit { preferences ->
            preferences[SELECTED_AIRPORT_CODE] = iataCode
        }
    }

    suspend fun clearSelectedAirportCode() {
        context.dataStore.edit { preferences ->
            preferences.remove(SELECTED_AIRPORT_CODE)
        }
    }
}
