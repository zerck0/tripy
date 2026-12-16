package com.example.tripy.ui.journal

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.JournalEntry
import com.example.tripy.domain.model.JournalError
import com.example.tripy.domain.model.JournalResult
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.model.TripResult
import com.example.tripy.domain.usecase.AddJournalEntryUseCase
import com.example.tripy.domain.usecase.ObserveJournalUseCase
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.ToggleTripFavoriteUseCase
import com.example.tripy.navigation.Destinations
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

enum class JournalTab { JOURNAL, PLACES }

data class NewEntryForm(
    val date: LocalDate,
    val text: String = "",
    val error: JournalError? = null,
    val saving: Boolean = false,
)

data class TripJournalUiState(
    val trip: TripItem? = null,
    val entries: List<JournalEntry> = emptyList(),
    val loading: Boolean = true,
    val tab: JournalTab = JournalTab.JOURNAL,
    val form: NewEntryForm? = null,
    val error: TripError? = null,
)

@HiltViewModel
class TripJournalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeTrips: ObserveTripsUseCase,
    observeJournal: ObserveJournalUseCase,
    private val addEntry: AddJournalEntryUseCase,
    private val toggleFavorite: ToggleTripFavoriteUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val tripId: Long = checkNotNull(savedStateHandle[Destinations.ARG_TRIP_ID])
    private val tab = MutableStateFlow(JournalTab.JOURNAL)
    private val form = MutableStateFlow<NewEntryForm?>(null)
    private val error = MutableStateFlow<TripError?>(null)

    val uiState: StateFlow<TripJournalUiState> =
        combine(observeTrips(), observeJournal(tripId), tab, form, error) { trips, entries, currentTab, currentForm, currentError ->
            TripJournalUiState(
                trip = trips.firstOrNull { it.trip.id == tripId },
                entries = entries,
                loading = false,
                tab = currentTab,
                form = currentForm,
                error = currentError,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TripJournalUiState())

    fun onTabSelect(value: JournalTab) {
        tab.value = value
    }

    fun onToggleFavorite() {
        viewModelScope.launch {
            val result = toggleFavorite(tripId)
            if (result is TripResult.Failure) error.value = result.error
        }
    }

    fun onErrorShown() {
        error.value = null
    }

    fun onAddEntry() {
        form.value = NewEntryForm(date = LocalDate.now(clock))
    }

    fun onDismissForm() {
        form.value = null
    }

    fun onDateChange(date: LocalDate) = form.update { it?.copy(date = date) }

    fun onTextChange(value: String) = form.update { it?.copy(text = value, error = null) }

    fun onSubmit() {
        val current = form.value ?: return
        if (current.saving) return
        form.value = current.copy(saving = true, error = null)
        viewModelScope.launch {
            when (val result = addEntry(tripId, current.date, current.text)) {
                is JournalResult.Success -> form.value = null
                is JournalResult.Failure -> form.update { it?.copy(saving = false, error = result.error) }
            }
        }
    }
}
