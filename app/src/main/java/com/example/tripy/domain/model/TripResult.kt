package com.example.tripy.domain.model

enum class TripError {
    TITLE_EMPTY,
    COUNTRY_MISSING,
    END_BEFORE_START,
    SHOWCASE_FULL,
    NO_SESSION,
}

sealed interface TripResult {
    data class Success(val tripId: Long) : TripResult
    data class Failure(val error: TripError) : TripResult
}
