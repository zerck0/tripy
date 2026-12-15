package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.ContinentStat
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Stats
import com.example.tripy.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

object StatsCalculator {
    fun compute(items: List<CountryItem>, tripCount: Int): Stats {
        val visited = items.filter { it.mark?.status == CountryStatus.VISITED }
        return Stats(
            visited = visited.size,
            trips = tripCount,
            wishlist = items.count { it.mark?.status == CountryStatus.WISHLIST },
            worldPercent = if (items.isEmpty()) 0 else visited.size * 100 / items.size,
            continents = Continent.entries.map { continent ->
                ContinentStat(
                    continent = continent,
                    visited = visited.count { it.country.continent == continent },
                    total = items.count { it.country.continent == continent },
                )
            },
        )
    }
}

class ObserveStatsUseCase @Inject constructor(
    private val countryItems: ObserveCountryItemsUseCase,
    private val trips: TripRepository,
) {
    operator fun invoke(): Flow<Stats> =
        combine(countryItems(), trips.observeTrips()) { items, tripList -> StatsCalculator.compute(items, tripList.size) }
}
