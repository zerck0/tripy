package com.example.tripy.domain.repository

import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.User
import kotlinx.coroutines.flow.Flow

/** Comptes locaux : stockés dans Room, session gardée dans DataStore. */
interface AuthRepository {
    /** Utilisateur connecté, ou null si aucune session. */
    val currentUser: Flow<User?>

    suspend fun register(username: String, password: String): AuthResult
    suspend fun login(username: String, password: String): AuthResult
    suspend fun logout()
    suspend fun rename(username: String): AuthResult
}
