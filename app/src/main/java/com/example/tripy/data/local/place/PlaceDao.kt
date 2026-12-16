package com.example.tripy.data.local.place

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaceDao {

    @Query("SELECT * FROM place WHERE tripId = :tripId ORDER BY id DESC")
    fun observeForTrip(tripId: Long): Flow<List<PlaceEntity>>

    @Insert
    suspend fun insert(place: PlaceEntity): Long
}
