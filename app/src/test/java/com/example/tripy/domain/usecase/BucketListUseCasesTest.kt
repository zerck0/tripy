package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class BucketListUseCasesTest {

    private val statusRepository: CountryStatusRepository = mock()

    private fun country(code: String, name: String) =
        Country(code, name, null, Continent.EUROPE, emptyList(), emptyList(), null, null)

    private fun wish(code: String, name: String, priority: Priority) =
        CountryItem(country(code, name), CountryMark(CountryStatus.WISHLIST, priority))

    @Test
    fun `ne garde que les pays à visiter`() {
        val items = listOf(
            wish("DEU", "Allemagne", Priority.MEDIUM),
            CountryItem(country("FRA", "France"), CountryMark(CountryStatus.VISITED)),
            CountryItem(country("ITA", "Italie"), null),
        )
        assertEquals(listOf("DEU"), BucketListOrder.apply(items).map { it.country.code })
    }

    @Test
    fun `trie par priorité puis par nom`() {
        val items = listOf(
            wish("BEL", "Belgique", Priority.LOW),
            wish("DEU", "Allemagne", Priority.MEDIUM),
            wish("NLD", "Pays-Bas", Priority.HIGH),
            wish("AUT", "Autriche", Priority.MEDIUM),
            wish("ESP", "Espagne", Priority.HIGH),
        )
        assertEquals(
            listOf("ESP", "NLD", "DEU", "AUT", "BEL"),
            BucketListOrder.apply(items).map { it.country.code },
        )
    }

    @Test
    fun `les noms accentués sont rangés à leur lettre`() {
        val items = listOf(
            wish("ZAF", "Zambie", Priority.MEDIUM),
            wish("EGY", "Égypte", Priority.MEDIUM),
            wish("EST", "Estonie", Priority.MEDIUM),
        )
        assertEquals(listOf("Égypte", "Estonie", "Zambie"), BucketListOrder.apply(items).map { it.country.name })
    }

    @Test
    fun `liste vide sans pays à visiter`() {
        assertTrue(BucketListOrder.apply(emptyList()).isEmpty())
    }

    @Test
    fun `observe la bucket list depuis les repositories`() = runTest {
        val countryRepository: CountryRepository = mock()
        whenever(countryRepository.observeCountries()).thenReturn(
            flowOf(listOf(country("DEU", "Allemagne"), country("NLD", "Pays-Bas"), country("FRA", "France"))),
        )
        whenever(statusRepository.observeMarks()).thenReturn(
            flowOf(
                mapOf(
                    "DEU" to CountryMark(CountryStatus.WISHLIST, Priority.MEDIUM),
                    "NLD" to CountryMark(CountryStatus.WISHLIST, Priority.HIGH),
                    "FRA" to CountryMark(CountryStatus.VISITED),
                ),
            ),
        )
        val observe = ObserveBucketListUseCase(ObserveCountryItemsUseCase(countryRepository, statusRepository))

        assertEquals(listOf("NLD", "DEU"), observe().first().map { it.country.code })
    }

    @Test
    fun `pose le statut sans bascule`() = runTest {
        SetCountryStatusUseCase(statusRepository)("NLD", CountryStatus.VISITED)
        verify(statusRepository).setStatus("NLD", CountryStatus.VISITED)
    }

    @Test
    fun `change la priorité`() = runTest {
        SetCountryPriorityUseCase(statusRepository)("NLD", Priority.LOW)
        verify(statusRepository).setPriority("NLD", Priority.LOW)
    }
}
