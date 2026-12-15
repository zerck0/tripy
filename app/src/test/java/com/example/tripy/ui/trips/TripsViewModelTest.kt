package com.example.tripy.ui.trips

import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.TripRepository
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.ToggleTripFavoriteUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class TripsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val tripRepository: TripRepository = mock()
    private val countryRepository: CountryRepository = mock()

    private fun trip(id: Long, favorite: Boolean) =
        Trip(id, "Voyage $id", "JPN", LocalDate.of(2025, 10, 3), null, favorite)

    private fun viewModel(trips: List<Trip>): TripsViewModel {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(trips))
        whenever(countryRepository.observeCountries()).thenReturn(flowOf(emptyList()))
        return TripsViewModel(ObserveTripsUseCase(tripRepository, countryRepository), ToggleTripFavoriteUseCase(tripRepository))
    }

    @Test
    fun `chargement puis liste et compteur de vitrine`() = runTest {
        val vm = viewModel(listOf(trip(1, true), trip(2, false)))
        assertTrue(vm.uiState.value.loading)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val state = vm.uiState.value
        assertFalse(state.loading)
        assertEquals(2, state.trips.size)
        assertEquals(1, state.showcaseCount)
        assertEquals(3, state.showcaseMax)
    }

    @Test
    fun `étoile ajoutée sans erreur`() = runTest {
        val vm = viewModel(listOf(trip(1, false)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onToggleFavorite(1)

        verify(tripRepository).setFavorite(1, true)
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `vitrine pleine signalée puis effacée`() = runTest {
        val vm = viewModel(listOf(trip(1, true), trip(2, true), trip(3, true), trip(4, false)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onToggleFavorite(4)
        assertEquals(TripError.SHOWCASE_FULL, vm.uiState.value.error)

        vm.onErrorShown()
        assertNull(vm.uiState.value.error)
    }
}
