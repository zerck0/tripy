package com.example.tripy.ui.bucketlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import com.example.tripy.domain.usecase.ObserveBucketListUseCase
import com.example.tripy.domain.usecase.SetCountryPriorityUseCase
import com.example.tripy.domain.usecase.SetCountryStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class BucketListUiState(
    val countries: List<CountryItem> = emptyList(),
    /** Vrai tant que Room n'a pas répondu : évite d'afficher l'état vide une fraction de seconde. */
    val loading: Boolean = true,
    /** Pays qui vient d'être marqué visité : le snackbar « Annuler » s'affiche tant qu'il n'est pas null. */
    val justVisited: Country? = null,
)

@HiltViewModel
class BucketListViewModel @Inject constructor(
    observeBucketList: ObserveBucketListUseCase,
    private val setStatus: SetCountryStatusUseCase,
    private val setPriority: SetCountryPriorityUseCase,
) : ViewModel() {

    private val justVisited = MutableStateFlow<Country?>(null)

    val uiState: StateFlow<BucketListUiState> =
        combine(observeBucketList(), justVisited) { countries, visited ->
            BucketListUiState(countries = countries, loading = false, justVisited = visited)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BucketListUiState())

    fun onMarkVisited(country: Country) {
        justVisited.value = country
        viewModelScope.launch { setStatus(country.code, CountryStatus.VISITED) }
    }

    /** Remet le pays dans la bucket list ; le repository a gardé sa priorité. */
    fun onUndo() {
        val country = justVisited.value ?: return
        justVisited.value = null
        viewModelScope.launch { setStatus(country.code, CountryStatus.WISHLIST) }
    }

    fun onUndoDismissed() {
        justVisited.value = null
    }

    fun onPriorityChange(code: String, priority: Priority) {
        viewModelScope.launch { setPriority(code, priority) }
    }
}
