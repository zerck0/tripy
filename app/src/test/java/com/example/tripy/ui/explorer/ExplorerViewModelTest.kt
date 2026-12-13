package com.example.tripy.ui.explorer

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.DataError
import com.example.tripy.domain.model.LoadResult
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.usecase.CountryOfTheDay
import com.example.tripy.domain.usecase.LoadCountrySummaryUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.RefreshCountriesUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ExplorerViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val countryRepository: CountryRepository = mock()
    private val statusRepository: CountryStatusRepository = mock()
    private val clock = Clock.fixed(Instant.parse("2026-12-13T10:00:00Z"), ZoneOffset.UTC)

    private val france = Country("FRA", "France", "Paris", Continent.EUROPE, emptyList(), emptyList(), null, "Résumé")
    private val japan = Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, "Résumé")
    private val countries = MutableStateFlow(listOf(france, japan))

    private suspend fun viewModel(refresh: LoadResult = LoadResult.Success): ExplorerViewModel {
        whenever(countryRepository.observeCountries()).thenReturn(countries)
        whenever(statusRepository.observeMarks()).thenReturn(flowOf(mapOf("FRA" to CountryMark(CountryStatus.VISITED))))
        whenever(countryRepository.refreshCountries(any())).thenReturn(refresh)
        return ExplorerViewModel(
            ObserveCountryItemsUseCase(countryRepository, statusRepository),
            RefreshCountriesUseCase(countryRepository),
            LoadCountrySummaryUseCase(countryRepository),
            clock,
        )
    }

    @Test
    fun `affiche les pays avec leur statut et lance un rafraîchissement`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val state = vm.uiState.value
        assertEquals(listOf("FRA", "JPN"), state.countries.map { it.country.code })
        assertEquals(CountryStatus.VISITED, state.countries.first().mark?.status)
        assertFalse(state.cacheEmpty)
        assertFalse(state.refreshing)
        verify(countryRepository).refreshCountries(false)
    }

    @Test
    fun `pays du jour cohérent avec la date`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val expected = CountryOfTheDay.pick(listOf(france, japan), LocalDate.of(2026, 12, 13))
        assertEquals(expected, vm.uiState.value.countryOfTheDay?.country)
    }

    @Test
    fun `recherche et filtre continent`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onContinentSelect(Continent.ASIA)
        assertEquals(listOf("JPN"), vm.uiState.value.countries.map { it.country.code })

        vm.onContinentSelect(null)
        vm.onQueryChange("fra")
        assertEquals(listOf("FRA"), vm.uiState.value.countries.map { it.country.code })
    }

    @Test
    fun `erreur réseau affichée, réessayer force le téléchargement`() = runTest {
        val vm = viewModel(refresh = LoadResult.Failure(DataError.NETWORK))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        assertEquals(DataError.NETWORK, vm.uiState.value.error)

        whenever(countryRepository.refreshCountries(true)).thenReturn(LoadResult.Success)
        vm.retry()

        verify(countryRepository).refreshCountries(true)
        assertEquals(null, vm.uiState.value.error)
    }

    @Test
    fun `cache vide signalé`() = runTest {
        countries.value = emptyList()
        val vm = viewModel(refresh = LoadResult.Failure(DataError.UNAUTHORIZED))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        assertTrue(vm.uiState.value.cacheEmpty)
        assertEquals(DataError.UNAUTHORIZED, vm.uiState.value.error)
    }
}
