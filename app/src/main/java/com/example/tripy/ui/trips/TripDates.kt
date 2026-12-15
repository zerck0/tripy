package com.example.tripy.ui.trips

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object TripDates {
    private val day = DateTimeFormatter.ofPattern("d", Locale.FRENCH)
    private val dayMonth = DateTimeFormatter.ofPattern("d MMM", Locale.FRENCH)
    private val full = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.FRENCH)

    fun format(start: LocalDate, end: LocalDate?): String = when {
        end == null || end == start -> start.format(full)
        start.year != end.year -> "${start.format(full)} – ${end.format(full)}"
        start.month != end.month -> "${start.format(dayMonth)} – ${end.format(full)}"
        else -> "${start.format(day)} – ${end.format(full)}"
    }
}
