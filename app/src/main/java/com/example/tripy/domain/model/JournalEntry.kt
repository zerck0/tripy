package com.example.tripy.domain.model

import java.time.LocalDate

data class JournalEntry(
    val id: Long,
    val tripId: Long,
    val date: LocalDate,
    val text: String,
)

enum class JournalError {
    TEXT_EMPTY,
    NO_SESSION,
}

sealed interface JournalResult {
    data class Success(val entryId: Long) : JournalResult
    data class Failure(val error: JournalError) : JournalResult
}
