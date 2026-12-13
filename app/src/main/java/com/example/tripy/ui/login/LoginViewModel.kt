package com.example.tripy.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.usecase.LoginUseCase
import com.example.tripy.domain.usecase.RegisterUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: AuthError? = null,
    val loggedIn: Boolean = false,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val registerUseCase: RegisterUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onUsernameChange(value: String) = _uiState.update { it.copy(username = value, error = null) }

    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, error = null) }

    fun login() = submit { username, password -> loginUseCase(username, password) }

    fun register() = submit { username, password -> registerUseCase(username, password) }

    private fun submit(action: suspend (String, String) -> AuthResult) {
        val current = _uiState.value
        if (current.loading) return
        _uiState.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val result = action(current.username, current.password)) {
                is AuthResult.Success -> _uiState.update { it.copy(loading = false, loggedIn = true) }
                is AuthResult.Failure -> _uiState.update { it.copy(loading = false, error = result.error) }
            }
        }
    }
}
