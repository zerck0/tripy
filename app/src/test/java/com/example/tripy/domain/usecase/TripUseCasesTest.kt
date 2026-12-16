package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.model.TripResult
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.JournalRepository
import com.example.tripy.domain.repository.TripRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import java.time.LocalDate

class TripUseCasesTest {

    private val tripRepository: TripRepository = mock()
    private val countryRepository: CountryRepository = mock()
    private val journalRepository: JournalRepository = mock()

    private val start = LocalDate.of(2025, 10, 3)
    private val end = LocalDate.of(2025, 10, 17)

    private fun trip(id: Long, favorite: Boolean = false, code: String = "JPN") = Trip(id, "Voyage $id", code, start, end, favorite)

    private fun country(code: String, name: String) =
        Country(code, name, null, Continent.ASIA, emptyList(), emptyList(), null, null)

    @Test
    fun `chaque voyage est associé à son pays et à son nombre d'entrées`() = runTest {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(listOf(trip(1, code = "JPN"), trip(2, code = "XXX"))))
        whenever(countryRepository.observeCountries()).thenReturn(flowOf(listOf(country("JPN", "Japon"))))
        whenever(journalRepository.observeEntryCounts()).thenReturn(flowOf(mapOf(1L to 4)))

        val items = ObserveTripsUseCase(tripRepository, countryRepository, journalRepository)().first()

        assertEquals(listOf(TripItem(trip(1), country("JPN", "Japon"), 4), TripItem(trip(2, code = "XXX"), null, 0)), items)
    }

    @Test
    fun `titre vide refusé`() = runTest {
        val result = CreateTripUseCase(tripRepository)("   ", "JPN", start, end)
        assertEquals(TripResult.Failure(TripError.TITLE_EMPTY), result)
        verifyBlocking(tripRepository, never()) { createTrip(any(), any(), any(), anyOrNull()) }
    }

    @Test
    fun `pays manquant refusé`() = runTest {
        assertEquals(TripResult.Failure(TripError.COUNTRY_MISSING), CreateTripUseCase(tripRepository)("Japon", null, start, end))
    }

    @Test
    fun `date de fin avant le début refusée`() = runTest {
        assertEquals(
            TripResult.Failure(TripError.END_BEFORE_START),
            CreateTripUseCase(tripRepository)("Japon", "JPN", end, start),
        )
    }

    @Test
    fun `voyage sur une seule journée accepté`() = runTest {
        whenever(tripRepository.createTrip("Kyoto", "JPN", start, start)).thenReturn(4L)
        assertEquals(TripResult.Success(4), CreateTripUseCase(tripRepository)("Kyoto", "JPN", start, start))
    }

    @Test
    fun `création valide avec titre nettoyé et sans date de fin`() = runTest {
        whenever(tripRepository.createTrip("Tokyo et Kyoto", "JPN", start, null)).thenReturn(9L)

        val result = CreateTripUseCase(tripRepository)("  Tokyo et Kyoto ", "JPN", start, null)

        assertEquals(TripResult.Success(9), result)
    }

    @Test
    fun `création sans session`() = runTest {
        whenever(tripRepository.createTrip(any(), any(), any(), anyOrNull())).thenReturn(null)
        assertEquals(TripResult.Failure(TripError.NO_SESSION), CreateTripUseCase(tripRepository)("Rome", "ITA", start, end))
    }

    @Test
    fun `étoile ajoutée tant que la vitrine n'est pas pleine`() = runTest {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(listOf(trip(1, true), trip(2, true), trip(3))))

        assertEquals(TripResult.Success(3), ToggleTripFavoriteUseCase(tripRepository)(3))
        verify(tripRepository).setFavorite(3, true)
    }

    @Test
    fun `quatrième étoile refusée`() = runTest {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(listOf(trip(1, true), trip(2, true), trip(3, true), trip(4))))

        assertEquals(TripResult.Failure(TripError.SHOWCASE_FULL), ToggleTripFavoriteUseCase(tripRepository)(4))
        verifyBlocking(tripRepository, never()) { setFavorite(any(), any()) }
    }

    @Test
    fun `retirer une étoile reste possible quand la vitrine est pleine`() = runTest {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(listOf(trip(1, true), trip(2, true), trip(3, true))))

        assertEquals(TripResult.Success(2), ToggleTripFavoriteUseCase(tripRepository)(2))
        verify(tripRepository).setFavorite(2, false)
    }

    @Test
    fun `voyage inconnu ignoré`() = runTest {
        whenever(tripRepository.observeTrips()).thenReturn(flowOf(emptyList()))
        assertEquals(TripResult.Failure(TripError.NO_SESSION), ToggleTripFavoriteUseCase(tripRepository)(5))
    }

    @Test
    fun `la vitrine contient trois voyages au maximum`() {
        assertEquals(3, TripRules.SHOWCASE_MAX)
    }
}
