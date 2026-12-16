package com.example.tripy.domain.repository

import com.example.tripy.domain.model.Trip
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface TripRepository {
    fun observeTrips(): Flow<List<Trip>>

    suspend fun createTrip(title: String, countryCode: String, startDate: LocalDate, endDate: LocalDate?): Long?

    suspend fun setFavorite(id: Long, favorite: Boolean)
}
