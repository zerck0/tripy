package com.example.tripy.ui.bucketlist

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.usecase.ObserveBucketListUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.SetCountryPriorityUseCase
import com.example.tripy.domain.usecase.SetCountryStatusUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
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
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class BucketListViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val countryRepository: CountryRepository = mock()
    private val statusRepository: CountryStatusRepository = mock()

    private val germany = Country("DEU", "Allemagne", "Berlin", Continent.EUROPE, emptyList(), emptyList(), null, null)
    private val netherlands = Country("NLD", "Pays-Bas", "Amsterdam", Continent.EUROPE, emptyList(), emptyList(), null, null)
    private val marks = MutableStateFlow(
        mapOf(
            "DEU" to CountryMark(CountryStatus.WISHLIST, Priority.MEDIUM),
            "NLD" to CountryMark(CountryStatus.WISHLIST, Priority.HIGH),
        ),
    )

    private fun viewModel(): BucketListViewModel {
        whenever(countryRepository.observeCountries()).thenReturn(flowOf(listOf(germany, netherlands)))
        whenever(statusRepository.observeMarks()).thenReturn(marks)
        return BucketListViewModel(
            ObserveBucketListUseCase(ObserveCountryItemsUseCase(countryRepository, statusRepository)),
            SetCountryStatusUseCase(statusRepository),
            SetCountryPriorityUseCase(statusRepository),
        )
    }

    @Test
    fun `chargement tant que Room n'a pas répondu`() {
        assertTrue(viewModel().uiState.value.loading)
    }

    @Test
    fun `affiche les pays à visiter triés par priorité`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        val state = vm.uiState.value
        assertFalse(state.loading)
        assertEquals(listOf("NLD", "DEU"), state.countries.map { it.country.code })
        assertNull(state.justVisited)
    }

    @Test
    fun `la liste suit Room`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        marks.value = mapOf("DEU" to CountryMark(CountryStatus.VISITED))
        assertTrue(vm.uiState.value.countries.isEmpty())
    }

    @Test
    fun `marquer comme visité pose le statut et propose l'annulation`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onMarkVisited(netherlands)

        verify(statusRepository).setStatus("NLD", CountryStatus.VISITED)
        assertEquals(netherlands, vm.uiState.value.justVisited)
    }

    @Test
    fun `annuler remet le pays à visiter`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onMarkVisited(netherlands)
        vm.onUndo()

        verify(statusRepository).setStatus("NLD", CountryStatus.WISHLIST)
        assertNull(vm.uiState.value.justVisited)
    }

    @Test
    fun `snackbar fermé sans annuler - le pays reste visité`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onMarkVisited(netherlands)
        vm.onUndoDismissed()
        vm.onUndo()

        verify(statusRepository, never()).setStatus("NLD", CountryStatus.WISHLIST)
        assertNull(vm.uiState.value.justVisited)
    }

    @Test
    fun `annuler sans pays récent ne fait rien`() = runTest {
        val vm = viewModel()
        vm.onUndo()
        verify(statusRepository, never()).setStatus(any(), any())
    }

    @Test
    fun `changer la priorité passe par le repository`() = runTest {
        val vm = viewModel()
        vm.onPriorityChange("DEU", Priority.HIGH)
        verify(statusRepository).setPriority("DEU", Priority.HIGH)
    }
}
