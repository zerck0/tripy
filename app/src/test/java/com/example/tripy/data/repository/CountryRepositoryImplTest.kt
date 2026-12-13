package com.example.tripy.data.repository

import com.example.tripy.data.local.country.CountryDao
import com.example.tripy.data.local.country.CountryEntity
import com.example.tripy.data.remote.restcountries.ClassificationDto
import com.example.tripy.data.remote.restcountries.CodesDto
import com.example.tripy.data.remote.restcountries.CountriesDataDto
import com.example.tripy.data.remote.restcountries.CountriesResponseDto
import com.example.tripy.data.remote.restcountries.CountryDto
import com.example.tripy.data.remote.restcountries.MetaDto
import com.example.tripy.data.remote.restcountries.NamesDto
import com.example.tripy.data.remote.restcountries.RestCountriesApi
import com.example.tripy.data.remote.wikipedia.WikiSummaryDto
import com.example.tripy.data.remote.wikipedia.WikipediaApi
import com.example.tripy.domain.model.DataError
import com.example.tripy.domain.model.LoadResult
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.argThat
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneOffset

class CountryRepositoryImplTest {

    private val dao: CountryDao = mock()
    private val api: RestCountriesApi = mock()
    private val wiki: WikipediaApi = mock()
    private val now = Instant.parse("2026-12-13T12:00:00Z")
    private val repository = CountryRepositoryImpl(dao, api, wiki, Clock.fixed(now, ZoneOffset.UTC))

    private fun dto(code: String) = CountryDto(
        names = NamesDto(common = code, translations = null), codes = CodesDto(code), capitals = null, region = "Europe",
        languages = null, currencies = null, flag = null, classification = ClassificationDto(sovereign = true),
    )

    private fun page(vararg codes: String, more: Boolean) =
        CountriesResponseDto(CountriesDataDto(codes.map { dto(it) }, MetaDto(total = null, more = more)))

    private fun entity(code: String, name: String = code, summary: String? = null) =
        CountryEntity(code, name, null, null, emptyList(), emptyList(), null, summary, fetchedAt = 0)

    private fun httpError(code: Int) = HttpException(Response.error<Any>(code, "".toResponseBody()))

    @Test
    fun `cache récent - pas d'appel réseau`() = runTest {
        whenever(dao.oldestFetchedAt()).thenReturn(now.minus(Duration.ofDays(1)).toEpochMilli())

        assertEquals(LoadResult.Success, repository.refreshCountries())
        verifyBlocking(api, never()) { getCountries(any(), any(), any()) }
    }

    @Test
    fun `cache vide - télécharge toutes les pages puis remplace le cache`() = runTest {
        whenever(dao.oldestFetchedAt()).thenReturn(null)
        whenever(api.getCountries(100, 0)).thenReturn(page("AAA", "BBB", more = true))
        whenever(api.getCountries(100, 2)).thenReturn(page("CCC", more = false))

        assertEquals(LoadResult.Success, repository.refreshCountries())
        verify(dao).replaceAll(argThat { map { it.code } == listOf("AAA", "BBB", "CCC") && all { it.fetchedAt == now.toEpochMilli() } })
    }

    @Test
    fun `cache de plus de 3 jours - rafraîchi`() = runTest {
        whenever(dao.oldestFetchedAt()).thenReturn(now.minus(Duration.ofDays(4)).toEpochMilli())
        whenever(api.getCountries(100, 0)).thenReturn(page("AAA", more = false))

        assertEquals(LoadResult.Success, repository.refreshCountries())
        verify(dao).replaceAll(any())
    }

    @Test
    fun `pas de réseau - erreur NETWORK et cache conservé`() = runTest {
        whenever(dao.oldestFetchedAt()).thenReturn(null)
        whenever(api.getCountries(any(), any(), any())).doAnswer { throw IOException("hors ligne") }

        assertEquals(LoadResult.Failure(DataError.NETWORK), repository.refreshCountries())
        verifyBlocking(dao, never()) { replaceAll(any()) }
    }

    @Test
    fun `clé refusée - erreur UNAUTHORIZED`() = runTest {
        whenever(api.getCountries(any(), any(), any())).doAnswer { throw httpError(401) }

        assertEquals(LoadResult.Failure(DataError.UNAUTHORIZED), repository.refreshCountries(force = true))
    }

    @Test
    fun `réponse vide - erreur et cache conservé`() = runTest {
        whenever(api.getCountries(100, 0)).thenReturn(page(more = false))

        assertEquals(LoadResult.Failure(DataError.SERVER), repository.refreshCountries(force = true))
        verifyBlocking(dao, never()) { replaceAll(any()) }
    }

    @Test
    fun `résumé déjà en cache - pas d'appel à Wikipedia`() = runTest {
        whenever(dao.findByCode("JPN")).thenReturn(entity("JPN", "Japon", summary = "Déjà là"))

        assertEquals(LoadResult.Success, repository.loadSummary("JPN"))
        verifyBlocking(wiki, never()) { getSummary(any()) }
    }

    @Test
    fun `résumé chargé et enregistré`() = runTest {
        whenever(dao.findByCode("JPN")).thenReturn(entity("JPN", "Japon"))
        whenever(wiki.getSummary("Japon")).thenReturn(WikiSummaryDto("standard", "Le Japon est…"))

        assertEquals(LoadResult.Success, repository.loadSummary("JPN"))
        verify(dao).updateSummary("JPN", "Le Japon est…")
    }

    @Test
    fun `page d'homonymie - on essaie « (pays) »`() = runTest {
        whenever(dao.findByCode("GEO")).thenReturn(entity("GEO", "Géorgie"))
        whenever(wiki.getSummary("Géorgie")).thenReturn(WikiSummaryDto("disambiguation", "Géorgie peut désigner…"))
        whenever(wiki.getSummary("Géorgie (pays)")).thenReturn(WikiSummaryDto("standard", "La Géorgie est…"))

        assertEquals(LoadResult.Success, repository.loadSummary("GEO"))
        verify(dao).updateSummary("GEO", "La Géorgie est…")
    }

    @Test
    fun `résumé hors ligne - erreur NETWORK`() = runTest {
        whenever(dao.findByCode("JPN")).thenReturn(entity("JPN", "Japon"))
        whenever(wiki.getSummary(any())).doAnswer { throw IOException() }

        assertEquals(LoadResult.Failure(DataError.NETWORK), repository.loadSummary("JPN"))
        verifyBlocking(dao, never()) { updateSummary(any(), anyOrNull()) }
    }
}
