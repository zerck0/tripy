package com.example.tripy.data.local.country

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryDao {

    @Query("SELECT * FROM country ORDER BY name COLLATE LOCALIZED")
    fun observeAll(): Flow<List<CountryEntity>>

    @Query("SELECT * FROM country WHERE code = :code")
    fun observeByCode(code: String): Flow<CountryEntity?>

    @Query("SELECT * FROM country WHERE code = :code")
    suspend fun findByCode(code: String): CountryEntity?

    /** Plus ancienne date de téléchargement, null si le cache est vide. */
    @Query("SELECT MIN(fetchedAt) FROM country")
    suspend fun oldestFetchedAt(): Long?

    @Query("SELECT code, summary FROM country WHERE summary IS NOT NULL")
    suspend fun summaries(): List<CodeAndSummary>

    @Upsert
    suspend fun upsertAll(countries: List<CountryEntity>)

    @Query("DELETE FROM country WHERE code NOT IN (:codes)")
    suspend fun deleteAllExcept(codes: List<String>)

    @Query("UPDATE country SET summary = :summary WHERE code = :code")
    suspend fun updateSummary(code: String, summary: String)

    /** Remplace le cache par la nouvelle liste en gardant les résumés Wikipedia déjà chargés. */
    @Transaction
    suspend fun replaceAll(countries: List<CountryEntity>) {
        val kept = summaries().associate { it.code to it.summary }
        upsertAll(countries.map { it.copy(summary = kept[it.code]) })
        deleteAllExcept(countries.map { it.code })
    }
}

data class CodeAndSummary(val code: String, val summary: String)
