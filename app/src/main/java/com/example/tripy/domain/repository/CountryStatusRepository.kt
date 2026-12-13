package com.example.tripy.domain.repository

import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import kotlinx.coroutines.flow.Flow

/** Statuts « visité » / « à visiter » de l'utilisateur connecté. */
interface CountryStatusRepository {
    /** Statuts par code pays ; vide si personne n'est connecté. */
    fun observeMarks(): Flow<Map<String, CountryMark>>

    /** [status] null retire le pays des listes. */
    suspend fun setStatus(code: String, status: CountryStatus?)

    suspend fun setPriority(code: String, priority: Priority)
}
