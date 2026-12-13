package com.example.tripy.data.repository

import com.example.tripy.data.local.country.CountryDao
import com.example.tripy.data.local.country.toDomain
import com.example.tripy.data.remote.restcountries.RestCountriesApi
import com.example.tripy.data.remote.restcountries.toEntityOrNull
import com.example.tripy.data.remote.wikipedia.WikipediaApi
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.DataError
import com.example.tripy.domain.model.LoadResult
import com.example.tripy.domain.repository.CountryRepository
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.io.IOException
import java.time.Clock
import java.time.Duration
import javax.inject.Inject

class CountryRepositoryImpl @Inject constructor(
    private val countryDao: CountryDao,
    private val restCountriesApi: RestCountriesApi,
    private val wikipediaApi: WikipediaApi,
    private val clock: Clock,
) : CountryRepository {

    override fun observeCountries(): Flow<List<Country>> =
        countryDao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeCountry(code: String): Flow<Country?> =
        countryDao.observeByCode(code).map { it?.toDomain() }

    override suspend fun refreshCountries(force: Boolean): LoadResult {
        val now = clock.millis()
        if (!force) {
            val oldest = countryDao.oldestFetchedAt()
            if (oldest != null && now - oldest < CACHE_MAX_AGE.toMillis()) return LoadResult.Success
        }
        return runCatchingData {
            val entities = fetchAllPages().mapNotNull { it.toEntityOrNull(fetchedAt = now) }
            // Une réponse vide ne doit pas effacer le cache.
            if (entities.isEmpty()) return LoadResult.Failure(DataError.SERVER)
            countryDao.replaceAll(entities)
        }
    }

    private suspend fun fetchAllPages() = buildList {
        var offset = 0
        repeat(MAX_PAGES) {
            val data = restCountriesApi.getCountries(limit = RestCountriesApi.PAGE_SIZE, offset = offset).data
            val page = data?.objects.orEmpty()
            addAll(page)
            if (data?.meta?.more != true || page.isEmpty()) return@buildList
            offset += page.size
        }
    }

    override suspend fun loadSummary(code: String): LoadResult {
        val country = countryDao.findByCode(code) ?: return LoadResult.Failure(DataError.SERVER)
        if (country.summary != null) return LoadResult.Success
        return runCatchingData {
            // « Géorgie » est une page d'homonymie : on tente alors « Géorgie (pays) ».
            for (title in listOf(country.name, "${country.name} (pays)")) {
                val summary = try {
                    wikipediaApi.getSummary(title)
                } catch (e: HttpException) {
                    if (e.code() == 404) continue else throw e
                }
                val extract = summary.extract?.takeIf { it.isNotBlank() }
                if (summary.type == "standard" && extract != null) {
                    countryDao.updateSummary(code, extract)
                    return LoadResult.Success
                }
            }
            return LoadResult.Failure(DataError.SERVER)
        }
    }

    /** Traduit les exceptions réseau en [DataError]. Les autres (dont l'annulation) remontent. */
    private inline fun runCatchingData(block: () -> Unit): LoadResult = try {
        block()
        LoadResult.Success
    } catch (e: IOException) {
        LoadResult.Failure(DataError.NETWORK)
    } catch (e: HttpException) {
        LoadResult.Failure(if (e.code() == 401 || e.code() == 403) DataError.UNAUTHORIZED else DataError.SERVER)
    } catch (e: JsonParseException) {
        LoadResult.Failure(DataError.SERVER)
    }

    companion object {
        /** Les conditions de REST Countries autorisent 3 jours de cache. */
        val CACHE_MAX_AGE: Duration = Duration.ofDays(3)
        private const val MAX_PAGES = 10
    }
}
