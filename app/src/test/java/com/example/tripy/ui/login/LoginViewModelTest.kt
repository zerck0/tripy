package com.example.tripy.ui.login

import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.User
import com.example.tripy.domain.repository.AuthRepository
import com.example.tripy.domain.usecase.LoginUseCase
import com.example.tripy.domain.usecase.RegisterUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

// Vrais use cases + repository mocké : on teste le ViewModel avec ses règles de validation.
class LoginViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val repository: AuthRepository = mock()
    private val viewModel = LoginViewModel(LoginUseCase(repository), RegisterUseCase(repository))

    @Test
    fun `connexion réussie passe loggedIn à vrai`() = runTest {
        whenever(repository.login("voyageur", "123456")).thenReturn(AuthResult.Success(User(1, "voyageur")))
        viewModel.onUsernameChange("voyageur")
        viewModel.onPasswordChange("123456")

        viewModel.login()

        assertTrue(viewModel.uiState.value.loggedIn)
        assertFalse(viewModel.uiState.value.loading)
    }

    @Test
    fun `identifiants faux affichent l'erreur`() = runTest {
        whenever(repository.login("voyageur", "faux")).thenReturn(AuthResult.Failure(AuthError.INVALID_CREDENTIALS))
        viewModel.onUsernameChange("voyageur")
        viewModel.onPasswordChange("faux")

        viewModel.login()

        assertEquals(AuthError.INVALID_CREDENTIALS, viewModel.uiState.value.error)
        assertFalse(viewModel.uiState.value.loggedIn)
    }

    @Test
    fun `créer un compte avec des champs vides affiche l'erreur`() = runTest {
        viewModel.register()
        assertEquals(AuthError.EMPTY_FIELDS, viewModel.uiState.value.error)
    }

    @Test
    fun `modifier un champ efface l'erreur`() = runTest {
        viewModel.login()
        viewModel.onUsernameChange("v")
        assertNull(viewModel.uiState.value.error)
    }
}
