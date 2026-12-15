package com.example.tripy.domain.model

data class TripItem(
    val trip: Trip,
    val country: Country?,
    val entryCount: Int = 0,
)
