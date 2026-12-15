package com.example.tripy.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.Stats
import com.example.tripy.domain.usecase.ObserveStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class StatsUiState(val stats: Stats? = null)

@HiltViewModel
class StatsViewModel @Inject constructor(observeStats: ObserveStatsUseCase) : ViewModel() {
    val uiState: StateFlow<StatsUiState> = observeStats()
        .map { StatsUiState(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatsUiState())
}
