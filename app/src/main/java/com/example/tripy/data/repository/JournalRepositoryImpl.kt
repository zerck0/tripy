package com.example.tripy.data.repository

import com.example.tripy.data.local.journal.JournalEntryDao
import com.example.tripy.data.local.journal.JournalEntryEntity
import com.example.tripy.data.local.journal.toDomain
import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.domain.model.JournalEntry
import com.example.tripy.domain.repository.JournalRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
class JournalRepositoryImpl @Inject constructor(
    private val dao: JournalEntryDao,
    private val sessionStore: SessionStore,
    private val clock: Clock,
) : JournalRepository {

    override fun observeEntries(tripId: Long): Flow<List<JournalEntry>> = sessionStore.userId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyList()) else dao.observeForTrip(userId, tripId).map { rows -> rows.map { it.toDomain() } }
    }

    override fun observeEntryCounts(): Flow<Map<Long, Int>> = sessionStore.userId.flatMapLatest { userId ->
        if (userId == null) flowOf(emptyMap()) else dao.observeCounts(userId).map { rows -> rows.associate { it.tripId to it.count } }
    }

    override suspend fun addEntry(tripId: Long, date: LocalDate, text: String): Long? {
        val userId = sessionStore.userId.first() ?: return null
        return dao.insert(
            JournalEntryEntity(userId = userId, tripId = tripId, date = date.toEpochDay(), text = text, createdAt = clock.millis()),
        )
    }
}
