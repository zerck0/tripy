package com.example.tripy.navigation

import com.example.tripy.domain.model.User
import com.example.tripy.domain.repository.AuthRepository
import com.example.tripy.domain.usecase.ObserveCurrentUserUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class SessionViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository: AuthRepository = mock()

    private fun viewModel() = SessionViewModel(ObserveCurrentUserUseCase(repository))

    @Test
    fun `chargement tant que la session n'est pas lue`() {
        whenever(repository.currentUser).thenReturn(emptyFlow())

        assertEquals(SessionState.LOADING, viewModel().sessionState.value)
    }

    @Test
    fun `sans utilisateur on va sur la connexion`() {
        whenever(repository.currentUser).thenReturn(MutableStateFlow(null))

        assertEquals(SessionState.LOGGED_OUT, viewModel().sessionState.value)
    }

    @Test
    fun `avec un utilisateur on va directement aux onglets puis déconnexion`() {
        val currentUser = MutableStateFlow<User?>(User(1, "voyageur"))
        whenever(repository.currentUser).thenReturn(currentUser)
        val viewModel = viewModel()

        assertEquals(SessionState.LOGGED_IN, viewModel.sessionState.value)

        currentUser.value = null
        assertEquals(SessionState.LOGGED_OUT, viewModel.sessionState.value)
    }
}
