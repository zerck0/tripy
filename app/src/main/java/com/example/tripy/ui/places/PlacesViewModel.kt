package com.example.tripy.ui.places

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceError
import com.example.tripy.domain.model.PlaceType
import com.example.tripy.domain.usecase.AddPlaceUseCase
import com.example.tripy.domain.usecase.ObservePlacesUseCase
import com.example.tripy.domain.usecase.PlaceFilter
import com.example.tripy.navigation.Destinations
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Formulaire d'ajout. La position vient de l'appui long sur la carte, sinon elle reste vide. */
data class NewPlaceForm(
    val name: String = "",
    val type: PlaceType = PlaceType.PLACE,
    val note: String = "",
    val position: GeoPoint? = null,
    val error: PlaceError? = null,
)

data class PlacesUiState(
    /** Tous les lieux du voyage (pour la carte et l'état vide). */
    val allPlaces: List<Place> = emptyList(),
    /** Lieux affichés dans la liste, selon le filtre. */
    val places: List<Place> = emptyList(),
    val filter: PlaceType? = null,
    val loading: Boolean = true,
    val form: NewPlaceForm? = null,
)

@HiltViewModel
class PlacesViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observePlaces: ObservePlacesUseCase,
    private val addPlace: AddPlaceUseCase,
) : ViewModel() {

    // Même argument de navigation que l'écran Journal du voyage, dont cet onglet fait partie.
    private val tripId: Long = checkNotNull(savedStateHandle[Destinations.ARG_TRIP_ID])
    private val filter = MutableStateFlow<PlaceType?>(null)
    private val form = MutableStateFlow<NewPlaceForm?>(null)

    val uiState: StateFlow<PlacesUiState> =
        combine(observePlaces(tripId), filter, form) { places, currentFilter, currentForm ->
            PlacesUiState(
                allPlaces = places,
                places = PlaceFilter.apply(places, currentFilter),
                filter = currentFilter,
                loading = false,
                form = currentForm,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlacesUiState())

    fun onFilterSelect(type: PlaceType?) {
        filter.value = type
    }

    /** Bouton « Ajouter un lieu » (sans position) ou appui long sur la carte (avec position). */
    fun onAddPlace(position: GeoPoint? = null) {
        form.value = NewPlaceForm(position = position)
    }

    fun onDismissForm() {
        form.value = null
    }

    fun onNameChange(value: String) = form.update { it?.copy(name = value, error = null) }

    fun onTypeChange(value: PlaceType) = form.update { it?.copy(type = value) }

    fun onNoteChange(value: String) = form.update { it?.copy(note = value) }

    fun onSubmit() {
        val current = form.value ?: return
        viewModelScope.launch {
            val error = addPlace(tripId, current.name, current.type, current.position, current.note)
            if (error == null) form.value = null else form.update { it?.copy(error = error) }
        }
    }
}
