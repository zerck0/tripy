package com.example.tripy.ui.explorer

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.DataError
import com.example.tripy.domain.model.LoadResult
import com.example.tripy.domain.usecase.CountryFilter
import com.example.tripy.domain.usecase.CountryOfTheDay
import com.example.tripy.domain.usecase.LoadCountrySummaryUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.RefreshCountriesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

data class ExplorerUiState(
    val countryOfTheDay: CountryItem? = null,
    val countries: List<CountryItem> = emptyList(),
    val query: String = "",
    val continent: Continent? = null,
    /** Téléchargement en cours. */
    val refreshing: Boolean = false,
    val error: DataError? = null,
    /** Aucun pays en cache : on affiche chargement ou erreur plein écran. */
    val cacheEmpty: Boolean = true,
)

private data class RefreshState(val refreshing: Boolean = false, val error: DataError? = null)

@HiltViewModel
class ExplorerViewModel @Inject constructor(
    observeCountryItems: ObserveCountryItemsUseCase,
    private val refreshCountries: RefreshCountriesUseCase,
    private val loadSummary: LoadCountrySummaryUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val continent = MutableStateFlow<Continent?>(null)
    private val refreshState = MutableStateFlow(RefreshState())

    private val allItems = observeCountryItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val countryOfTheDay = allItems.map { items ->
        val day = CountryOfTheDay.pick(items.map { it.country }, LocalDate.now(clock))
        items.firstOrNull { it.country.code == day?.code }
    }

    val uiState: StateFlow<ExplorerUiState> = combine(
        allItems, countryOfTheDay, query, continent, refreshState,
    ) { items, ofTheDay, query, continent, refresh ->
        ExplorerUiState(
            countryOfTheDay = ofTheDay,
            countries = CountryFilter.apply(items, query, continent),
            query = query,
            continent = continent,
            refreshing = refresh.refreshing,
            error = refresh.error,
            cacheEmpty = items.isEmpty(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ExplorerUiState())

    init {
        refresh(force = false)
        // Le résumé Wikipedia du pays du jour est chargé dès qu'on le connaît (sans bloquer l'écran).
        countryOfTheDay
            .map { it?.country?.takeIf { country -> country.summary == null }?.code }
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { loadSummary(it) }
            .launchIn(viewModelScope)
    }

    fun onQueryChange(value: String) = query.update { value }

    fun onContinentSelect(value: Continent?) = continent.update { value }

    fun retry() = refresh(force = true)

    private fun refresh(force: Boolean) {
        if (refreshState.value.refreshing) return
        refreshState.update { RefreshState(refreshing = true) }
        viewModelScope.launch {
            val result = refreshCountries(force)
            refreshState.update { RefreshState(error = (result as? LoadResult.Failure)?.error) }
        }
    }
}
