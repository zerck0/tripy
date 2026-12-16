package com.example.tripy.data.repository

import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.local.user.UserDao
import com.example.tripy.data.local.user.UserEntity
import com.example.tripy.data.local.user.toDomain
import com.example.tripy.data.security.PasswordHasher
import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.User
import com.example.tripy.domain.repository.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val sessionStore: SessionStore,
    private val passwordHasher: PasswordHasher,
) : AuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<User?> = sessionStore.userId.flatMapLatest { id ->
        if (id == null) flowOf(null) else userDao.observeById(id).map { it?.toDomain() }
    }

    override suspend fun register(username: String, password: String): AuthResult {
        if (userDao.findByUsername(username) != null) return AuthResult.Failure(AuthError.USERNAME_TAKEN)
        val salt = passwordHasher.newSalt()
        val entity = UserEntity(
            username = username,
            passwordHash = passwordHasher.hash(password, salt),
            salt = salt,
            createdAt = System.currentTimeMillis(),
        )
        val id = userDao.insert(entity)
        sessionStore.save(id)
        return AuthResult.Success(entity.copy(id = id).toDomain())
    }

    override suspend fun login(username: String, password: String): AuthResult {
        val entity = userDao.findByUsername(username)
        // Même erreur pour un pseudo inconnu ou un mauvais mot de passe : on ne révèle pas quels comptes existent.
        if (entity == null || !passwordHasher.verify(password, entity.salt, entity.passwordHash)) {
            return AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        }
        sessionStore.save(entity.id)
        return AuthResult.Success(entity.toDomain())
    }

    override suspend fun logout() = sessionStore.clear()

    override suspend fun rename(username: String): AuthResult {
        val id = sessionStore.userId.first() ?: return AuthResult.Failure(AuthError.INVALID_CREDENTIALS)
        val existing = userDao.findByUsername(username)
        if (existing != null && existing.id != id) return AuthResult.Failure(AuthError.USERNAME_TAKEN)
        userDao.updateUsername(id, username)
        return AuthResult.Success(User(id, username))
    }
}
