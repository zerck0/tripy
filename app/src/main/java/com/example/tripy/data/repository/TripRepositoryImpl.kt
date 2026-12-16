package com.example.tripy.data.repository

import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.local.trip.TripDao
import com.example.tripy.data.local.trip.TripEntity
import com.example.tripy.data.local.trip.toDomain
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.repository.TripRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class TripRepositoryImpl @Inject constructor(
    private val tripDao: TripDao,
    private val sessionStore: SessionStore,
    private val clock: Clock,
) : TripRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override fun observeTrips(): Flow<List<Trip>> = sessionStore.userId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyList()) else tripDao.observeForUser(userId).map { rows -> rows.map { it.toDomain() } }
    }

    override suspend fun createTrip(title: String, countryCode: String, startDate: LocalDate, endDate: LocalDate?): Long? {
        val userId = sessionStore.userId.first() ?: return null
        return tripDao.insert(
            TripEntity(
                userId = userId,
                title = title,
                countryCode = countryCode,
                startDate = startDate.toEpochDay(),
                endDate = endDate?.toEpochDay(),
                createdAt = clock.millis(),
            ),
        )
    }

    override suspend fun setFavorite(id: Long, favorite: Boolean) {
        val userId = sessionStore.userId.first() ?: return
        tripDao.setFavorite(userId, id, favorite)
    }
}
