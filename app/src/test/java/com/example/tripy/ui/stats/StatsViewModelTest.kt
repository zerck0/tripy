package com.example.tripy.ui.stats

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.repository.TripRepository
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.ObserveStatsUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class StatsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `statistiques exposées une fois chargées`() = runTest {
        val countries: CountryRepository = mock()
        val statuses: CountryStatusRepository = mock()
        val trips: TripRepository = mock()
        whenever(countries.observeCountries()).thenReturn(
            flowOf(listOf(Country("FRA", "France", null, Continent.EUROPE, emptyList(), emptyList(), null, null))),
        )
        whenever(statuses.observeMarks()).thenReturn(flowOf(mapOf("FRA" to CountryMark(CountryStatus.WISHLIST))))
        whenever(trips.observeTrips()).thenReturn(flowOf(emptyList()))

        val vm = StatsViewModel(ObserveStatsUseCase(ObserveCountryItemsUseCase(countries, statuses), trips))
        assertNull(vm.uiState.value.stats)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val stats = vm.uiState.value.stats!!
        assertEquals(0, stats.visited)
        assertEquals(1, stats.wishlist)
        assertEquals(0, stats.worldPercent)
    }
}
