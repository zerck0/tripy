package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.model.TripResult
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.JournalRepository
import com.example.tripy.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

object TripRules {
    const val SHOWCASE_MAX = 3
}

class ObserveTripsUseCase @Inject constructor(
    private val trips: TripRepository,
    private val countries: CountryRepository,
    private val journal: JournalRepository,
) {
    operator fun invoke(): Flow<List<TripItem>> =
        combine(trips.observeTrips(), countries.observeCountries(), journal.observeEntryCounts()) { tripList, countryList, counts ->
            val byCode = countryList.associateBy { it.code }
            tripList.map { TripItem(it, byCode[it.countryCode], counts[it.id] ?: 0) }
        }
}

class CreateTripUseCase @Inject constructor(private val repository: TripRepository) {
    suspend operator fun invoke(title: String, countryCode: String?, startDate: LocalDate, endDate: LocalDate?): TripResult {
        val cleanTitle = title.trim()
        return when {
            cleanTitle.isEmpty() -> TripResult.Failure(TripError.TITLE_EMPTY)
            countryCode.isNullOrBlank() -> TripResult.Failure(TripError.COUNTRY_MISSING)
            endDate != null && endDate.isBefore(startDate) -> TripResult.Failure(TripError.END_BEFORE_START)
            else -> repository.createTrip(cleanTitle, countryCode, startDate, endDate)
                ?.let { TripResult.Success(it) }
                ?: TripResult.Failure(TripError.NO_SESSION)
        }
    }
}

class ToggleTripFavoriteUseCase @Inject constructor(private val repository: TripRepository) {
    suspend operator fun invoke(tripId: Long): TripResult {
        val trips = repository.observeTrips().first()
        val trip = trips.firstOrNull { it.id == tripId } ?: return TripResult.Failure(TripError.NO_SESSION)
        if (!trip.favorite && trips.count { it.favorite } >= TripRules.SHOWCASE_MAX) {
            return TripResult.Failure(TripError.SHOWCASE_FULL)
        }
        repository.setFavorite(tripId, !trip.favorite)
        return TripResult.Success(tripId)
    }
}
