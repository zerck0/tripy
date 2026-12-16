package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.User
import com.example.tripy.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Règles des identifiants, isolées pour être testées et ajustées facilement. */
object CredentialsRules {
    const val USERNAME_MIN_LENGTH = 3
    const val USERNAME_MAX_LENGTH = 20
    const val PASSWORD_MIN_LENGTH = 6
}

class LoginUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): AuthResult {
        val cleanUsername = username.trim()
        if (cleanUsername.isEmpty() || password.isEmpty()) return AuthResult.Failure(AuthError.EMPTY_FIELDS)
        return repository.login(cleanUsername, password)
    }
}

class RegisterUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): AuthResult {
        val cleanUsername = username.trim()
        return when {
            cleanUsername.isEmpty() || password.isEmpty() -> AuthResult.Failure(AuthError.EMPTY_FIELDS)
            cleanUsername.length !in CredentialsRules.USERNAME_MIN_LENGTH..CredentialsRules.USERNAME_MAX_LENGTH ->
                AuthResult.Failure(AuthError.USERNAME_INVALID)
            password.length < CredentialsRules.PASSWORD_MIN_LENGTH -> AuthResult.Failure(AuthError.PASSWORD_TOO_SHORT)
            else -> repository.register(cleanUsername, password)
        }
    }
}

class RenameUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String): AuthResult {
        val cleanUsername = username.trim()
        return when {
            cleanUsername.isEmpty() -> AuthResult.Failure(AuthError.EMPTY_FIELDS)
            cleanUsername.length !in CredentialsRules.USERNAME_MIN_LENGTH..CredentialsRules.USERNAME_MAX_LENGTH ->
                AuthResult.Failure(AuthError.USERNAME_INVALID)
            else -> repository.rename(cleanUsername)
        }
    }
}

class LogoutUseCase @Inject constructor(private val repository: AuthRepository) {
    suspend operator fun invoke() = repository.logout()
}

class ObserveCurrentUserUseCase @Inject constructor(private val repository: AuthRepository) {
    operator fun invoke(): Flow<User?> = repository.currentUser
}
