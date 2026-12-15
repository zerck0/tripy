package com.example.tripy.domain.repository

import com.example.tripy.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface JournalRepository {
    fun observeEntries(tripId: Long): Flow<List<JournalEntry>>

    fun observeEntryCounts(): Flow<Map<Long, Int>>

    suspend fun addEntry(tripId: Long, date: LocalDate, text: String): Long?
}
