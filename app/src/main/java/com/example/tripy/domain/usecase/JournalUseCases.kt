package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.JournalEntry
import com.example.tripy.domain.model.JournalError
import com.example.tripy.domain.model.JournalResult
import com.example.tripy.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import javax.inject.Inject

class ObserveJournalUseCase @Inject constructor(private val repository: JournalRepository) {
    operator fun invoke(tripId: Long): Flow<List<JournalEntry>> = repository.observeEntries(tripId)
}

class AddJournalEntryUseCase @Inject constructor(private val repository: JournalRepository) {
    suspend operator fun invoke(tripId: Long, date: LocalDate, text: String): JournalResult {
        val cleanText = text.trim()
        if (cleanText.isEmpty()) return JournalResult.Failure(JournalError.TEXT_EMPTY)
        return repository.addEntry(tripId, date, cleanText)
            ?.let { JournalResult.Success(it) }
            ?: JournalResult.Failure(JournalError.NO_SESSION)
    }
}
