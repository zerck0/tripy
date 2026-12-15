package com.example.tripy.domain.model

import java.time.LocalDate

data class Trip(
    val id: Long,
    val title: String,
    val countryCode: String,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val favorite: Boolean,
)
