package com.example.tripy.ui.country

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.DataError
import com.example.tripy.domain.model.LoadResult
import com.example.tripy.domain.usecase.LoadCountrySummaryUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemUseCase
import com.example.tripy.domain.usecase.ToggleCountryStatusUseCase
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

data class CountryDetailUiState(
    val item: CountryItem? = null,
    val summaryLoading: Boolean = false,
    val summaryError: DataError? = null,
)

private data class SummaryState(val loading: Boolean = false, val error: DataError? = null)

@HiltViewModel
class CountryDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeCountryItem: ObserveCountryItemUseCase,
    private val loadSummary: LoadCountrySummaryUseCase,
    private val toggleStatus: ToggleCountryStatusUseCase,
) : ViewModel() {

    private val code: String = checkNotNull(savedStateHandle[Destinations.ARG_COUNTRY_CODE])
    private val summaryState = MutableStateFlow(SummaryState())

    val uiState: StateFlow<CountryDetailUiState> =
        combine(observeCountryItem(code), summaryState) { item, summary ->
            CountryDetailUiState(item = item, summaryLoading = summary.loading, summaryError = summary.error)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CountryDetailUiState())

    init {
        retrySummary()
    }

    fun retrySummary() {
        if (summaryState.value.loading) return
        summaryState.update { SummaryState(loading = true) }
        viewModelScope.launch {
            val result = loadSummary(code)
            summaryState.update { SummaryState(error = (result as? LoadResult.Failure)?.error) }
        }
    }

    fun onToggle(status: CountryStatus) {
        viewModelScope.launch { toggleStatus(code, status) }
    }
}
