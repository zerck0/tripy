package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.User
import com.example.tripy.domain.repository.AuthRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever

class AuthUseCasesTest {

    private val repository: AuthRepository = mock()
    private val login = LoginUseCase(repository)
    private val register = RegisterUseCase(repository)
    private val user = User(id = 1, username = "voyageur")

    @Test
    fun `connexion avec un champ vide n'appelle pas le repository`() = runTest {
        assertEquals(AuthResult.Failure(AuthError.EMPTY_FIELDS), login("  ", "motdepasse"))
        assertEquals(AuthResult.Failure(AuthError.EMPTY_FIELDS), login("voyageur", ""))
        verifyBlocking(repository, never()) { login(any(), any()) }
    }

    @Test
    fun `connexion retire les espaces autour du pseudo`() = runTest {
        whenever(repository.login("voyageur", "motdepasse")).thenReturn(AuthResult.Success(user))
        assertEquals(AuthResult.Success(user), login("  voyageur ", "motdepasse"))
    }

    @Test
    fun `création refuse un pseudo trop court ou trop long`() = runTest {
        assertEquals(AuthResult.Failure(AuthError.USERNAME_INVALID), register("ab", "motdepasse"))
        assertEquals(AuthResult.Failure(AuthError.USERNAME_INVALID), register("a".repeat(21), "motdepasse"))
        verifyBlocking(repository, never()) { register(any(), any()) }
    }

    @Test
    fun `création refuse un mot de passe trop court`() = runTest {
        assertEquals(AuthResult.Failure(AuthError.PASSWORD_TOO_SHORT), register("voyageur", "12345"))
    }

    @Test
    fun `création valide délègue au repository avec le pseudo nettoyé`() = runTest {
        whenever(repository.register("voyageur", "123456")).thenReturn(AuthResult.Success(user))
        assertEquals(AuthResult.Success(user), register(" voyageur ", "123456"))
        verify(repository).register("voyageur", "123456")
    }

    @Test
    fun `renommage refuse un pseudo vide ou trop court`() = runTest {
        val renameUseCase = RenameUseCase(repository)
        assertEquals(AuthResult.Failure(AuthError.EMPTY_FIELDS), renameUseCase("  "))
        assertEquals(AuthResult.Failure(AuthError.USERNAME_INVALID), renameUseCase("ab"))
        verifyBlocking(repository, never()) { rename(any()) }
    }

    @Test
    fun `renommage avec pseudo nettoyé`() = runTest {
        whenever(repository.rename("globe")).thenReturn(AuthResult.Success(User(7, "globe")))
        assertEquals(AuthResult.Success(User(7, "globe")), RenameUseCase(repository)(" globe "))
    }
}
