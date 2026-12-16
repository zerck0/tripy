package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.JournalEntry
import com.example.tripy.domain.model.JournalError
import com.example.tripy.domain.model.JournalResult
import com.example.tripy.domain.repository.JournalRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import java.time.LocalDate

class JournalUseCasesTest {

    private val repository: JournalRepository = mock()
    private val day = LocalDate.of(2025, 10, 4)

    @Test
    fun `entrées du voyage transmises telles quelles`() = runTest {
        val entries = listOf(JournalEntry(1, 3, day, "Shibuya"))
        whenever(repository.observeEntries(3)).thenReturn(flowOf(entries))

        assertEquals(entries, ObserveJournalUseCase(repository)(3).first())
    }

    @Test
    fun `texte vide refusé`() = runTest {
        assertEquals(JournalResult.Failure(JournalError.TEXT_EMPTY), AddJournalEntryUseCase(repository)(3, day, "  \n "))
        verifyBlocking(repository, never()) { addEntry(any(), any(), any()) }
    }

    @Test
    fun `texte nettoyé avant l'ajout`() = runTest {
        whenever(repository.addEntry(3, day, "Shibuya")).thenReturn(9L)
        assertEquals(JournalResult.Success(9), AddJournalEntryUseCase(repository)(3, day, "  Shibuya \n"))
    }

    @Test
    fun `ajout sans session refusé`() = runTest {
        whenever(repository.addEntry(3, day, "Shibuya")).thenReturn(null)
        assertEquals(JournalResult.Failure(JournalError.NO_SESSION), AddJournalEntryUseCase(repository)(3, day, "Shibuya"))
    }
}
