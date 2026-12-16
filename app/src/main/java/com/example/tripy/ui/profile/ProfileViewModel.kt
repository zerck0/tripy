package com.example.tripy.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Progress
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.usecase.LogoutUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.ObserveCurrentUserUseCase
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.ProgressRules
import com.example.tripy.domain.usecase.RenameUseCase
import com.example.tripy.domain.usecase.TripRules
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RenameForm(val username: String, val error: AuthError? = null)

data class ProfileUiState(
    val username: String = "",
    val visitedCount: Int = 0,
    val tripCount: Int = 0,
    val progress: Progress = ProgressRules.progress(0),
    val showcase: List<TripItem> = emptyList(),
    val renameForm: RenameForm? = null,
) {
    val showcaseMax: Int get() = TripRules.SHOWCASE_MAX
}

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeCurrentUser: ObserveCurrentUserUseCase,
    observeCountryItems: ObserveCountryItemsUseCase,
    observeTrips: ObserveTripsUseCase,
    private val renameUseCase: RenameUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val renameForm = MutableStateFlow<RenameForm?>(null)

    val uiState: StateFlow<ProfileUiState> =
        combine(observeCurrentUser(), observeCountryItems(), observeTrips(), renameForm) { user, countries, trips, form ->
            val visited = countries.filter { it.mark?.status == CountryStatus.VISITED }.map { it.country }
            ProfileUiState(
                username = user?.username.orEmpty(),
                visitedCount = visited.size,
                tripCount = trips.size,
                progress = ProgressRules.progress(ProgressRules.xp(visited, trips.size, trips.sumOf { it.entryCount })),
                showcase = trips.filter { it.trip.favorite },
                renameForm = form,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun onRenameStart() {
        renameForm.value = RenameForm(uiState.value.username)
    }

    fun onRenameChange(value: String) = renameForm.update { it?.copy(username = value, error = null) }

    fun onRenameDismiss() {
        renameForm.value = null
    }

    fun onRenameSubmit() {
        val current = renameForm.value ?: return
        viewModelScope.launch {
            when (val result = renameUseCase(current.username)) {
                is AuthResult.Success -> renameForm.value = null
                is AuthResult.Failure -> renameForm.update { it?.copy(error = result.error) }
            }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onDone()
        }
    }
}
