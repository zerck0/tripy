package com.example.tripy.data.repository

import com.example.tripy.data.local.session.SessionStore
import com.example.tripy.data.local.status.CountryStatusDao
import com.example.tripy.data.local.status.CountryStatusEntity
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class CountryStatusRepositoryImplTest {

    private val dao: CountryStatusDao = mock()
    private val session: SessionStore = mock()
    private val clock = Clock.fixed(Instant.ofEpochMilli(1_000), ZoneOffset.UTC)
    private val repository = CountryStatusRepositoryImpl(dao, session, clock)

    private fun row(code: String, status: CountryStatus, priority: Priority = Priority.MEDIUM) =
        CountryStatusEntity(7, code, status.name, priority.name, updatedAt = 0)

    @Test
    fun `aucun statut sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))
        assertEquals(emptyMap<String, CountryMark>(), repository.observeMarks().first())
    }

    @Test
    fun `statuts de l'utilisateur connecté`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.observeForUser(7)).thenReturn(flowOf(listOf(row("FRA", CountryStatus.VISITED), row("JPN", CountryStatus.WISHLIST, Priority.HIGH))))

        assertEquals(
            mapOf("FRA" to CountryMark(CountryStatus.VISITED), "JPN" to CountryMark(CountryStatus.WISHLIST, Priority.HIGH)),
            repository.observeMarks().first(),
        )
    }

    @Test
    fun `nouveau statut avec priorité moyenne par défaut`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.find(7, "JPN")).thenReturn(null)

        repository.setStatus("JPN", CountryStatus.WISHLIST)

        verify(dao).upsert(CountryStatusEntity(7, "JPN", "WISHLIST", "MEDIUM", updatedAt = 1_000))
    }

    @Test
    fun `changer de statut garde la priorité choisie`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        whenever(dao.find(7, "JPN")).thenReturn(row("JPN", CountryStatus.WISHLIST, Priority.HIGH))

        repository.setStatus("JPN", CountryStatus.VISITED)

        verify(dao).upsert(CountryStatusEntity(7, "JPN", "VISITED", "HIGH", updatedAt = 1_000))
    }

    @Test
    fun `statut null supprime la ligne`() = runTest {
        whenever(session.userId).thenReturn(flowOf(7L))
        repository.setStatus("JPN", null)
        verify(dao).delete(7, "JPN")
    }

    @Test
    fun `rien n'est écrit sans session`() = runTest {
        whenever(session.userId).thenReturn(flowOf(null))
        repository.setStatus("JPN", CountryStatus.VISITED)
        verifyBlocking(dao, never()) { upsert(any()) }
    }
}
