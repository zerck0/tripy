package com.example.tripy.data.local.journal

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalEntryDao {

    @Query("SELECT * FROM journal_entry WHERE userId = :userId AND tripId = :tripId ORDER BY date DESC, id DESC")
    fun observeForTrip(userId: Long, tripId: Long): Flow<List<JournalEntryEntity>>

    @Query("SELECT tripId, COUNT(*) AS count FROM journal_entry WHERE userId = :userId GROUP BY tripId")
    fun observeCounts(userId: Long): Flow<List<TripEntryCount>>

    @Insert
    suspend fun insert(entry: JournalEntryEntity): Long
}
