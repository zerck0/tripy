package com.example.tripy.data.local.trip

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TripDao {

    @Query("SELECT * FROM trip WHERE userId = :userId ORDER BY startDate DESC, id DESC")
    fun observeForUser(userId: Long): Flow<List<TripEntity>>

    @Insert
    suspend fun insert(trip: TripEntity): Long

    @Query("UPDATE trip SET favorite = :favorite WHERE id = :id AND userId = :userId")
    suspend fun setFavorite(userId: Long, id: Long, favorite: Boolean)
}
