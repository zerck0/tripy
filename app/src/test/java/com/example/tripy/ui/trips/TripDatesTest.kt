package com.example.tripy.ui.trips

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class TripDatesTest {

    @Test
    fun `même mois`() {
        assertEquals("3 – 17 oct. 2025", TripDates.format(LocalDate.of(2025, 10, 3), LocalDate.of(2025, 10, 17)))
    }

    @Test
    fun `mois différents`() {
        assertEquals("28 sept. – 3 oct. 2025", TripDates.format(LocalDate.of(2025, 9, 28), LocalDate.of(2025, 10, 3)))
    }

    @Test
    fun `années différentes`() {
        assertEquals("28 déc. 2025 – 3 janv. 2026", TripDates.format(LocalDate.of(2025, 12, 28), LocalDate.of(2026, 1, 3)))
    }

    @Test
    fun `sans date de fin ou sur une journée`() {
        assertEquals("14 mars 2025", TripDates.format(LocalDate.of(2025, 3, 14), null))
        assertEquals("14 mars 2025", TripDates.format(LocalDate.of(2025, 3, 14), LocalDate.of(2025, 3, 14)))
    }
}
