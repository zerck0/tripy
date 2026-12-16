package com.example.tripy.ui.trips

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.model.TripResult
import com.example.tripy.domain.usecase.CountryFilter
import com.example.tripy.domain.usecase.CreateTripUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.ToggleTripFavoriteUseCase
import com.example.tripy.domain.usecase.TripRules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class NewTripForm(
    val title: String = "",
    val query: String = "",
    val country: Country? = null,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val error: TripError? = null,
    val saving: Boolean = false,
)

data class TripsUiState(
    val trips: List<TripItem> = emptyList(),
    val loading: Boolean = true,
    val error: TripError? = null,
    val form: NewTripForm? = null,
    val countryResults: List<Country> = emptyList(),
) {
    val showcaseCount: Int get() = trips.count { it.trip.favorite }
    val showcaseMax: Int get() = TripRules.SHOWCASE_MAX
}

@HiltViewModel
class TripsViewModel @Inject constructor(
    observeTrips: ObserveTripsUseCase,
    observeCountryItems: ObserveCountryItemsUseCase,
    private val toggleFavorite: ToggleTripFavoriteUseCase,
    private val createTrip: CreateTripUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val error = MutableStateFlow<TripError?>(null)
    private val form = MutableStateFlow<NewTripForm?>(null)

    val uiState: StateFlow<TripsUiState> =
        combine(observeTrips(), observeCountryItems(), error, form) { trips, countries, currentError, currentForm ->
            TripsUiState(
                trips = trips,
                loading = false,
                error = currentError,
                form = currentForm,
                countryResults = if (currentForm == null || currentForm.country != null) {
                    emptyList()
                } else {
                    CountryFilter.apply(countries, currentForm.query, null).map { it.country }
                },
            )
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

    fun onAddTrip() {
        form.value = NewTripForm(startDate = LocalDate.now(clock))
    }

    fun onDismissForm() {
        form.value = null
    }

    fun onTitleChange(value: String) = form.update { it?.copy(title = value, error = null) }

    fun onQueryChange(value: String) = form.update { it?.copy(query = value) }

    fun onCountrySelect(country: Country) = form.update { it?.copy(country = country, query = "", error = null) }

    fun onCountryClear() = form.update { it?.copy(country = null) }

    fun onStartDateChange(date: LocalDate) = form.update { it?.copy(startDate = date, error = null) }

    fun onEndDateChange(date: LocalDate?) = form.update { it?.copy(endDate = date, error = null) }

    fun onSubmit() {
        val current = form.value ?: return
        if (current.saving) return
        form.value = current.copy(saving = true, error = null)
        viewModelScope.launch {
            when (val result = createTrip(current.title, current.country?.code, current.startDate, current.endDate)) {
                is TripResult.Success -> form.value = null
                is TripResult.Failure -> form.update { it?.copy(saving = false, error = result.error) }
            }
        }
    }
}
