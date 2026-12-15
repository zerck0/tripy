package com.example.tripy.ui.journal

import androidx.lifecycle.SavedStateHandle
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.JournalEntry
import com.example.tripy.domain.model.JournalError
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.JournalRepository
import com.example.tripy.domain.repository.TripRepository
import com.example.tripy.domain.usecase.AddJournalEntryUseCase
import com.example.tripy.domain.usecase.ObserveJournalUseCase
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.ToggleTripFavoriteUseCase
import com.example.tripy.navigation.Destinations
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class TripJournalViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val tripRepository: TripRepository = mock()
    private val countryRepository: CountryRepository = mock()
    private val journalRepository: JournalRepository = mock()
    private val clock = Clock.fixed(Instant.parse("2026-12-15T10:00:00Z"), ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 12, 15)

    private val japan = Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, null)
    private val entry = JournalEntry(5, 1, LocalDate.of(2025, 10, 4), "Shibuya")

    private fun trip(id: Long, favorite: Boolean = false) = Trip(id, "Voyage $id", "JPN", LocalDate.of(2025, 10, 3), null, favorite)

    private fun viewModel(trips: List<Trip> = listOf(trip(1), trip(2))): TripJournalViewModel {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(trips))
        whenever(countryRepository.observeCountries()).thenReturn(flowOf(listOf(japan)))
        whenever(journalRepository.observeEntryCounts()).thenReturn(flowOf(mapOf(1L to 1)))
        whenever(journalRepository.observeEntries(1)).thenReturn(flowOf(listOf(entry)))
        return TripJournalViewModel(
            SavedStateHandle(mapOf(Destinations.ARG_TRIP_ID to 1L)),
            ObserveTripsUseCase(tripRepository, countryRepository, journalRepository),
            ObserveJournalUseCase(journalRepository),
            AddJournalEntryUseCase(journalRepository),
            ToggleTripFavoriteUseCase(tripRepository),
            clock,
        )
    }

    private fun TestScope.collect(vm: TripJournalViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun `affiche le voyage et ses entrées`() = runTest {
        val vm = viewModel()
        assertTrue(vm.uiState.value.loading)
        collect(vm)

        val state = vm.uiState.value
        assertFalse(state.loading)
        assertEquals(1L, state.trip?.trip?.id)
        assertEquals(japan, state.trip?.country)
        assertEquals(1, state.trip?.entryCount)
        assertEquals(listOf(entry), state.entries)
        assertEquals(JournalTab.JOURNAL, state.tab)
    }

    @Test
    fun `changement d'onglet`() = runTest {
        val vm = viewModel()
        collect(vm)

        vm.onTabSelect(JournalTab.PLACES)

        assertEquals(JournalTab.PLACES, vm.uiState.value.tab)
    }

    @Test
    fun `formulaire ouvert à la date du jour puis fermé`() = runTest {
        val vm = viewModel()
        collect(vm)

        vm.onAddEntry()
        assertEquals(NewEntryForm(date = today), vm.uiState.value.form)

        vm.onDismissForm()
        assertNull(vm.uiState.value.form)
    }

    @Test
    fun `entrée vide refusée avec message`() = runTest {
        val vm = viewModel()
        collect(vm)

        vm.onAddEntry()
        vm.onTextChange("   ")
        vm.onSubmit()

        val form = vm.uiState.value.form
        assertEquals(JournalError.TEXT_EMPTY, form?.error)
        assertFalse(form!!.saving)
        verifyBlocking(journalRepository, never()) { addEntry(any(), any(), any()) }
    }

    @Test
    fun `entrée ajoutée à la date choisie puis formulaire fermé`() = runTest {
        val vm = viewModel()
        collect(vm)
        val day = LocalDate.of(2025, 10, 5)
        whenever(journalRepository.addEntry(1, day, "Kyoto")).thenReturn(6L)

        vm.onAddEntry()
        vm.onDateChange(day)
        vm.onTextChange("Kyoto")
        vm.onSubmit()

        verify(journalRepository).addEntry(1, day, "Kyoto")
        assertNull(vm.uiState.value.form)
    }

    @Test
    fun `étoile refusée quand la vitrine est pleine`() = runTest {
        val vm = viewModel(listOf(trip(1), trip(2, true), trip(3, true), trip(4, true)))
        collect(vm)

        vm.onToggleFavorite()
        assertEquals(TripError.SHOWCASE_FULL, vm.uiState.value.error)
        verifyBlocking(tripRepository, never()) { setFavorite(any(), any()) }

        vm.onErrorShown()
        assertNull(vm.uiState.value.error)
    }

    @Test
    fun `étoile ajoutée au voyage ouvert`() = runTest {
        val vm = viewModel()
        collect(vm)

        vm.onToggleFavorite()

        verify(tripRepository).setFavorite(1, true)
    }
}
