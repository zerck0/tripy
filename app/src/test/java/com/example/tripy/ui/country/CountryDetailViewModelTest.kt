package com.example.tripy.ui.country

import androidx.lifecycle.SavedStateHandle
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.DataError
import com.example.tripy.domain.model.LoadResult
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.usecase.LoadCountrySummaryUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemUseCase
import com.example.tripy.domain.usecase.ToggleCountryStatusUseCase
import com.example.tripy.navigation.Destinations
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class CountryDetailViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val countryRepository: CountryRepository = mock()
    private val statusRepository: CountryStatusRepository = mock()
    private val japan = Country("JPN", "Japon", "Tokyo", Continent.ASIA, listOf("Japonais"), emptyList(), null, null)
    private val marks = MutableStateFlow<Map<String, CountryMark>>(emptyMap())

    private suspend fun viewModel(summary: LoadResult = LoadResult.Success): CountryDetailViewModel {
        whenever(countryRepository.observeCountry("JPN")).thenReturn(flowOf(japan))
        whenever(statusRepository.observeMarks()).thenReturn(marks)
        whenever(countryRepository.loadSummary("JPN")).thenReturn(summary)
        return CountryDetailViewModel(
            SavedStateHandle(mapOf(Destinations.ARG_COUNTRY_CODE to "JPN")),
            ObserveCountryItemUseCase(countryRepository, statusRepository),
            LoadCountrySummaryUseCase(countryRepository),
            ToggleCountryStatusUseCase(statusRepository),
        )
    }

    @Test
    fun `affiche le pays et charge son résumé`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        assertEquals(japan, vm.uiState.value.item?.country)
        assertFalse(vm.uiState.value.summaryLoading)
        verify(countryRepository).loadSummary("JPN")
    }

    @Test
    fun `résumé hors ligne signalé`() = runTest {
        val vm = viewModel(summary = LoadResult.Failure(DataError.NETWORK))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        assertEquals(DataError.NETWORK, vm.uiState.value.summaryError)
    }

    @Test
    fun `bouton Visité pose puis retire le statut`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onToggle(CountryStatus.VISITED)
        verify(statusRepository).setStatus("JPN", CountryStatus.VISITED)

        marks.value = mapOf("JPN" to CountryMark(CountryStatus.VISITED))
        assertEquals(CountryStatus.VISITED, vm.uiState.value.item?.mark?.status)
        vm.onToggle(CountryStatus.VISITED)
        verify(statusRepository).setStatus("JPN", null)
    }
}
