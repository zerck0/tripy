package com.example.tripy.data.repository

import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.local.user.UserDao
import com.example.tripy.data.local.user.UserEntity
import com.example.tripy.data.security.PasswordHasher
import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.User
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argThat
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever

class AuthRepositoryImplTest {

    private val userDao: UserDao = mock()
    private val sessionStore: SessionStore = mock()
    private val hasher: PasswordHasher = mock()

    private val stored = UserEntity(id = 7, username = "voyageur", passwordHash = "HASH", salt = "SALT", createdAt = 0)

    private fun repository() = AuthRepositoryImpl(userDao, sessionStore, hasher)

    @Test
    fun `création refusée si le pseudo est déjà pris`() = runTest {
        whenever(userDao.findByUsername("voyageur")).thenReturn(stored)

        assertEquals(AuthResult.Failure(AuthError.USERNAME_TAKEN), repository().register("voyageur", "123456"))
        verifyBlocking(userDao, never()) { insert(any()) }
    }

    @Test
    fun `création stocke le hash et le sel, pas le mot de passe, puis ouvre la session`() = runTest {
        whenever(userDao.findByUsername("voyageur")).thenReturn(null)
        whenever(hasher.newSalt()).thenReturn("SALT")
        whenever(hasher.hash("123456", "SALT")).thenReturn("HASH")
        whenever(userDao.insert(any())).thenReturn(7L)

        val result = repository().register("voyageur", "123456")

        assertEquals(AuthResult.Success(User(7, "voyageur")), result)
        verify(userDao).insert(argThat { passwordHash == "HASH" && salt == "SALT" && username == "voyageur" })
        verify(sessionStore).save(7L)
    }

    @Test
    fun `connexion refusée pour un pseudo inconnu`() = runTest {
        whenever(userDao.findByUsername("inconnu")).thenReturn(null)

        assertEquals(AuthResult.Failure(AuthError.INVALID_CREDENTIALS), repository().login("inconnu", "123456"))
        verifyBlocking(sessionStore, never()) { save(any()) }
    }

    @Test
    fun `connexion refusée pour un mauvais mot de passe`() = runTest {
        whenever(userDao.findByUsername("voyageur")).thenReturn(stored)
        whenever(hasher.verify("faux", "SALT", "HASH")).thenReturn(false)

        assertEquals(AuthResult.Failure(AuthError.INVALID_CREDENTIALS), repository().login("voyageur", "faux"))
        verifyBlocking(sessionStore, never()) { save(any()) }
    }

    @Test
    fun `connexion réussie ouvre la session`() = runTest {
        whenever(userDao.findByUsername("voyageur")).thenReturn(stored)
        whenever(hasher.verify("123456", "SALT", "HASH")).thenReturn(true)

        assertEquals(AuthResult.Success(User(7, "voyageur")), repository().login("voyageur", "123456"))
        verify(sessionStore).save(7L)
    }

    @Test
    fun `déconnexion vide la session`() = runTest {
        repository().logout()
        verify(sessionStore).clear()
    }

    @Test
    fun `utilisateur courant null sans session`() = runTest {
        whenever(sessionStore.userId).thenReturn(flowOf(null))
        assertNull(repository().currentUser.first())
    }

    @Test
    fun `utilisateur courant lu depuis la base quand une session existe`() = runTest {
        whenever(sessionStore.userId).thenReturn(flowOf(7L))
        whenever(userDao.observeById(7L)).thenReturn(flowOf(stored))
        assertEquals(User(7, "voyageur"), repository().currentUser.first())
    }

    @Test
    fun `renommage refusé si le pseudo appartient à un autre compte`() = runTest {
        whenever(sessionStore.userId).thenReturn(flowOf(8L))
        whenever(userDao.findByUsername("voyageur")).thenReturn(stored)

        assertEquals(AuthResult.Failure(AuthError.USERNAME_TAKEN), repository().rename("voyageur"))
        verifyBlocking(userDao, never()) { updateUsername(any(), any()) }
    }

    @Test
    fun `renommage du compte connecté`() = runTest {
        whenever(sessionStore.userId).thenReturn(flowOf(7L))
        whenever(userDao.findByUsername("Voyageur")).thenReturn(stored)

        assertEquals(AuthResult.Success(User(7, "Voyageur")), repository().rename("Voyageur"))
        verify(userDao).updateUsername(7, "Voyageur")
    }

    @Test
    fun `renommage impossible sans session`() = runTest {
        whenever(sessionStore.userId).thenReturn(flowOf(null))

        assertEquals(AuthResult.Failure(AuthError.INVALID_CREDENTIALS), repository().rename("globe"))
        verifyBlocking(userDao, never()) { updateUsername(any(), any()) }
    }
}
