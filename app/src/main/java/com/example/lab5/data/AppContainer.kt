package com.example.lab5.data

import android.content.Context
import com.example.lab5.data.local.FlightSearchDatabase
import com.example.lab5.data.preferences.SearchPreferencesRepository
import com.example.lab5.data.repository.OfflineFlightSearchRepository
import com.example.lab5.domain.repository.FlightSearchRepository

object AppContainer {
    @Volatile
    private var repository: FlightSearchRepository? = null

    fun provideRepository(context: Context): FlightSearchRepository {
        return repository ?: synchronized(this) {
            repository ?: buildRepository(context.applicationContext).also { repository = it }
        }
    }

    private fun buildRepository(context: Context): FlightSearchRepository {
        val database = FlightSearchDatabase.getInstance(context)
        val preferencesRepository = SearchPreferencesRepository(context)
        return OfflineFlightSearchRepository(
            dao = database.flightSearchDao(),
            preferencesRepository = preferencesRepository
        )
    }
}
