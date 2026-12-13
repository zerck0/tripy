package com.example.tripy.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.usecase.ObserveCurrentUserUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

enum class SessionState { LOADING, LOGGED_OUT, LOGGED_IN }

/** Décide de l'écran de départ : connexion ou directement les onglets si une session existe. */
@HiltViewModel
class SessionViewModel @Inject constructor(observeCurrentUser: ObserveCurrentUserUseCase) : ViewModel() {
    val sessionState: StateFlow<SessionState> = observeCurrentUser()
        .map { user -> if (user == null) SessionState.LOGGED_OUT else SessionState.LOGGED_IN }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SessionState.LOADING)
}
