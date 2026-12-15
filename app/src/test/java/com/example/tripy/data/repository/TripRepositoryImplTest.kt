package com.example.tripy.data.repository

import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.local.trip.TripDao
import com.example.tripy.data.local.trip.TripEntity
import com.example.tripy.domain.model.Trip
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

class TripRepositoryImplTest {

    private val dao: TripDao = mock()
    private val session: SessionStore = mock()
    private val clock = Clock.fixed(Instant.ofEpochMilli(1_000), ZoneOffset.UTC)
    private val repository = TripRepositoryImpl(dao, session, clock)

    private val start = LocalDate.of(2025, 10, 3)
    private val end = LocalDate.of(2025, 10, 17)

    @Test
    fun `aucun voyage sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))
        assertEquals(emptyList<Trip>(), repository.observeTrips().first())
    }

    @Test
    fun `voyages de l'utilisateur connecté convertis en dates`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.observeForUser(7)).thenReturn(
            flowOf(listOf(TripEntity(3, 7, "Tokyo et Kyoto", "JPN", start.toEpochDay(), end.toEpochDay(), true, 0))),
        )

        assertEquals(listOf(Trip(3, "Tokyo et Kyoto", "JPN", start, end, true)), repository.observeTrips().first())
    }

    @Test
    fun `création enregistre le voyage pour l'utilisateur connecté`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.insert(any())).thenReturn(12L)

        val id = repository.createTrip("Week-end à Rome", "ITA", start, null)

        assertEquals(12L, id)
        verify(dao).insert(TripEntity(0, 7, "Week-end à Rome", "ITA", start.toEpochDay(), null, false, 1_000))
    }

    @Test
    fun `création impossible sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))

        assertNull(repository.createTrip("Rome", "ITA", start, end))
        verifyBlocking(dao, never()) { insert(any()) }
    }

    @Test
    fun `favori limité aux voyages de l'utilisateur connecté`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        repository.setFavorite(3, true)
        verify(dao).setFavorite(7, 3, true)
    }

    @Test
    fun `favori ignoré sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))
        repository.setFavorite(3, true)
        verifyBlocking(dao, never()) { setFavorite(any(), any(), any()) }
    }
}
