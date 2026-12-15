package com.example.tripy.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.model.TripResult
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.ToggleTripFavoriteUseCase
import com.example.tripy.domain.usecase.TripRules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TripsUiState(
    val trips: List<TripItem> = emptyList(),
    val loading: Boolean = true,
    val error: TripError? = null,
) {
    val showcaseCount: Int get() = trips.count { it.trip.favorite }
    val showcaseMax: Int get() = TripRules.SHOWCASE_MAX
}

@HiltViewModel
class TripsViewModel @Inject constructor(
    observeTrips: ObserveTripsUseCase,
    private val toggleFavorite: ToggleTripFavoriteUseCase,
) : ViewModel() {

    private val error = MutableStateFlow<TripError?>(null)

    val uiState: StateFlow<TripsUiState> =
        combine(observeTrips(), error) { trips, currentError ->
            TripsUiState(trips = trips, loading = false, error = currentError)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripsUiState())

    fun onToggleFavorite(tripId: Long) {
        viewModelScope.launch {
            val result = toggleFavorite(tripId)
            if (result is TripResult.Failure) error.value = result.error
        }
    }

    fun onErrorShown() {
        error.value = null
    }
}
