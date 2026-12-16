package com.example.tripy.domain.repository

import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceType
import kotlinx.coroutines.flow.Flow

interface PlaceRepository {
    fun observePlaces(tripId: Long): Flow<List<Place>>

    suspend fun addPlace(tripId: Long, name: String, type: PlaceType, position: GeoPoint?, note: String)
}
