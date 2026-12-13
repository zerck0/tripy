package com.example.tripy.domain.repository

import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.LoadResult
import kotlinx.coroutines.flow.Flow

/** Pays : l'écran lit toujours Room, le repository met Room à jour depuis les API. */
interface CountryRepository {
    fun observeCountries(): Flow<List<Country>>
    fun observeCountry(code: String): Flow<Country?>

    /** Télécharge les pays si le cache est vide ou trop vieux (ou si [force]). */
    suspend fun refreshCountries(force: Boolean = false): LoadResult

    /** Charge le résumé Wikipedia du pays s'il n'est pas déjà en cache. */
    suspend fun loadSummary(code: String): LoadResult
}
