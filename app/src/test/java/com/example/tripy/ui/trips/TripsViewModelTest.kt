package com.example.tripy.ui.trips

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.JournalRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.repository.TripRepository
import com.example.tripy.domain.usecase.CreateTripUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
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
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class TripsViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val tripRepository: TripRepository = mock()
    private val countryRepository: CountryRepository = mock()
    private val journalRepository: JournalRepository = mock()
    private val statusRepository: CountryStatusRepository = mock()
    private val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 12, 15)

    private val japan = Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, null)
    private val italy = Country("ITA", "Italie", "Rome", Continent.EUROPE, emptyList(), emptyList(), null, null)

    private fun trip(id: Long, favorite: Boolean) =
        Trip(id, "Voyage $id", "JPN", LocalDate.of(2025, 10, 3), null, favorite)

    private fun viewModel(trips: List<Trip>): TripsViewModel {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(trips))
        whenever(countryRepository.observeCountries()).thenReturn(flowOf(listOf(japan, italy)))
        whenever(statusRepository.observeMarks()).thenReturn(flowOf(emptyMap()))
        whenever(journalRepository.observeEntryCounts()).thenReturn(flowOf(emptyMap()))
        return TripsViewModel(
            ObserveTripsUseCase(tripRepository, countryRepository, journalRepository),
            ObserveCountryItemsUseCase(countryRepository, statusRepository),
            ToggleTripFavoriteUseCase(tripRepository),
            CreateTripUseCase(tripRepository),
            clock,
        )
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

    @Test
    fun `formulaire ouvert à la date du jour avec tous les pays`() = runTest {
        val vm = viewModel(emptyList())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddTrip()

        assertEquals(today, vm.uiState.value.form?.startDate)
        assertEquals(listOf(japan, italy), vm.uiState.value.countryResults)
    }

    @Test
    fun `recherche puis choix du pays`() = runTest {
        val vm = viewModel(emptyList())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddTrip()
        vm.onQueryChange("ital")
        assertEquals(listOf(italy), vm.uiState.value.countryResults)

        vm.onCountrySelect(italy)
        assertEquals(italy, vm.uiState.value.form?.country)
        assertEquals(emptyList<Country>(), vm.uiState.value.countryResults)
    }

    @Test
    fun `erreur affichée dans le formulaire sans créer`() = runTest {
        val vm = viewModel(emptyList())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddTrip()
        vm.onSubmit()

        assertEquals(TripError.TITLE_EMPTY, vm.uiState.value.form?.error)
        assertFalse(vm.uiState.value.form!!.saving)
        verifyBlocking(tripRepository, never()) { createTrip(any(), any(), any(), anyOrNull()) }
    }

    @Test
    fun `création réussie ferme le formulaire`() = runTest {
        val vm = viewModel(emptyList())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        whenever(tripRepository.createTrip("Rome", "ITA", today, today.plusDays(2))).thenReturn(5L)

        vm.onAddTrip()
        vm.onTitleChange("Rome")
        vm.onCountrySelect(italy)
        vm.onEndDateChange(today.plusDays(2))
        vm.onSubmit()

        assertNull(vm.uiState.value.form)
        verify(tripRepository).createTrip("Rome", "ITA", today, today.plusDays(2))
    }

    @Test
    fun `fermer le formulaire l'efface`() = runTest {
        val vm = viewModel(emptyList())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddTrip()
        vm.onTitleChange("Rome")
        vm.onDismissForm()

        assertNull(vm.uiState.value.form)
    }
}
