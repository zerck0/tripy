package com.example.tripy.domain.model

/** Raisons possibles d'un échec de connexion ou de création de compte. */
enum class AuthError {
    EMPTY_FIELDS,
    USERNAME_INVALID,
    PASSWORD_TOO_SHORT,
    USERNAME_TAKEN,
    INVALID_CREDENTIALS,
}

sealed interface AuthResult {
    data class Success(val user: User) : AuthResult
    data class Failure(val error: AuthError) : AuthResult
}
