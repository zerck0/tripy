package com.example.tripy.data.local.status

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryStatusDao {

    @Query("SELECT * FROM country_status WHERE userId = :userId")
    fun observeForUser(userId: Long): Flow<List<CountryStatusEntity>>

    @Query("SELECT * FROM country_status WHERE userId = :userId AND countryCode = :code")
    suspend fun find(userId: Long, code: String): CountryStatusEntity?

    @Upsert
    suspend fun upsert(status: CountryStatusEntity)

    @Query("DELETE FROM country_status WHERE userId = :userId AND countryCode = :code")
    suspend fun delete(userId: Long, code: String)
}
