package com.example.tripy.ui.places

import androidx.lifecycle.SavedStateHandle
import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceError
import com.example.tripy.domain.model.PlaceType
import com.example.tripy.domain.repository.PlaceRepository
import com.example.tripy.domain.usecase.AddPlaceUseCase
import com.example.tripy.domain.usecase.ObservePlacesUseCase
import com.example.tripy.navigation.Destinations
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
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class PlacesViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository: PlaceRepository = mock()

    private val places = listOf(
        Place(1, 3, "Fushimi Inari", PlaceType.PLACE, null, ""),
        Place(2, 3, "Ichiran", PlaceType.RESTAURANT, null, ""),
    )

    private fun viewModel(): PlacesViewModel {
        whenever(repository.observePlaces(3)).thenReturn(flowOf(places))
        return PlacesViewModel(
            SavedStateHandle(mapOf(Destinations.ARG_TRIP_ID to 3L)),
            ObservePlacesUseCase(repository),
            AddPlaceUseCase(repository),
        )
    }

    @Test
    fun `chargement puis lieux du voyage`() = runTest {
        val vm = viewModel()
        assertTrue(vm.uiState.value.loading)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        assertFalse(vm.uiState.value.loading)
        assertEquals(places, vm.uiState.value.places)
    }

    @Test
    fun `filtre restaurants ne garde que les restaurants dans la liste`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onFilterSelect(PlaceType.RESTAURANT)

        assertEquals(listOf(places[1]), vm.uiState.value.places)
        assertEquals(places, vm.uiState.value.allPlaces)
    }

    @Test
    fun `ajout depuis la carte garde la position et ferme le formulaire`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddPlace(GeoPoint(35.0, 135.7))
        vm.onNameChange("Kayak")
        vm.onTypeChange(PlaceType.ACTIVITY)
        vm.onNoteChange("Super")
        vm.onSubmit()

        verify(repository).addPlace(3, "Kayak", PlaceType.ACTIVITY, GeoPoint(35.0, 135.7), "Super")
        assertNull(vm.uiState.value.form)
    }

    @Test
    fun `nom vide affiche l'erreur et garde le formulaire`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddPlace()
        vm.onSubmit()

        assertEquals(PlaceError.NAME_EMPTY, vm.uiState.value.form?.error)
        verifyBlocking(repository, never()) { addPlace(any(), any(), any(), anyOrNull(), any()) }
    }

    @Test
    fun `fermer le formulaire l'efface`() = runTest {
        val vm = viewModel()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }

        vm.onAddPlace()
        vm.onDismissForm()

        assertNull(vm.uiState.value.form)
    }
}
