package com.example.tripy.data.repository

import com.example.tripy.data.local.place.PlaceDao
import com.example.tripy.data.local.place.PlaceEntity
import com.example.tripy.data.local.place.toDomain
import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceType
import com.example.tripy.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class PlaceRepositoryImpl @Inject constructor(private val placeDao: PlaceDao) : PlaceRepository {

    override fun observePlaces(tripId: Long): Flow<List<Place>> =
        placeDao.observeForTrip(tripId).map { rows -> rows.map { it.toDomain() } }

    override suspend fun addPlace(tripId: Long, name: String, type: PlaceType, position: GeoPoint?, note: String) {
        placeDao.insert(
            PlaceEntity(
                tripId = tripId,
                name = name,
                type = type.name,
                latitude = position?.latitude,
                longitude = position?.longitude,
                note = note,
            ),
        )
    }
}
