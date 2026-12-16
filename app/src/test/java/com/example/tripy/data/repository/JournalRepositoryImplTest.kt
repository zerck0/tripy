package com.example.tripy.data.repository

import com.example.tripy.data.local.journal.JournalEntryDao
import com.example.tripy.data.local.journal.JournalEntryEntity
import com.example.tripy.data.local.journal.TripEntryCount
import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.domain.model.JournalEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class JournalRepositoryImplTest {

    private val dao: JournalEntryDao = mock()
    private val session: SessionStore = mock()
    private val clock = Clock.fixed(Instant.ofEpochMilli(1_000), ZoneOffset.UTC)
    private val repository = JournalRepositoryImpl(dao, session, clock)

    private val day = LocalDate.of(2025, 10, 4)

    @Test
    fun `aucune entrée sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))
        assertEquals(emptyList<JournalEntry>(), repository.observeEntries(3).first())
        assertEquals(emptyMap<Long, Int>(), repository.observeEntryCounts().first())
    }

    @Test
    fun `entrées du voyage converties en dates`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.observeForTrip(7, 3)).thenReturn(flowOf(listOf(JournalEntryEntity(5, 7, 3, day.toEpochDay(), "Shibuya", 0))))

        assertEquals(listOf(JournalEntry(5, 3, day, "Shibuya")), repository.observeEntries(3).first())
    }

    @Test
    fun `nombre d'entrées par voyage`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.observeCounts(7)).thenReturn(flowOf(listOf(TripEntryCount(3, 2), TripEntryCount(4, 1))))

        assertEquals(mapOf(3L to 2, 4L to 1), repository.observeEntryCounts().first())
    }

    @Test
    fun `ajout enregistre l'entrée pour l'utilisateur connecté`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.insert(any())).thenReturn(9L)

        assertEquals(9L, repository.addEntry(3, day, "Shibuya"))
        verify(dao).insert(JournalEntryEntity(0, 7, 3, day.toEpochDay(), "Shibuya", 1_000))
    }

    @Test
    fun `ajout impossible sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))

        assertNull(repository.addEntry(3, day, "Shibuya"))
        verifyBlocking(dao, never()) { insert(any()) }
    }
}
