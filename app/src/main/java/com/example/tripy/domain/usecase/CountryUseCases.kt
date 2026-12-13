package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.LoadResult
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.text.Normalizer
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random

/** Tous les pays avec le statut de l'utilisateur. */
class ObserveCountryItemsUseCase @Inject constructor(
    private val countries: CountryRepository,
    private val statuses: CountryStatusRepository,
) {
    operator fun invoke(): Flow<List<CountryItem>> =
        combine(countries.observeCountries(), statuses.observeMarks()) { list, marks ->
            list.map { CountryItem(it, marks[it.code]) }
        }
}

/** Un pays avec le statut de l'utilisateur (null tant qu'il n'est pas en cache). */
class ObserveCountryItemUseCase @Inject constructor(
    private val countries: CountryRepository,
    private val statuses: CountryStatusRepository,
) {
    operator fun invoke(code: String): Flow<CountryItem?> =
        combine(countries.observeCountry(code), statuses.observeMarks()) { country, marks ->
            country?.let { CountryItem(it, marks[code]) }
        }
}

class RefreshCountriesUseCase @Inject constructor(private val repository: CountryRepository) {
    suspend operator fun invoke(force: Boolean = false): LoadResult = repository.refreshCountries(force)
}

class LoadCountrySummaryUseCase @Inject constructor(private val repository: CountryRepository) {
    suspend operator fun invoke(code: String): LoadResult = repository.loadSummary(code)
}

/** Bouton « Visité » / « À visiter » : un second appui sur le statut actif le retire. */
class ToggleCountryStatusUseCase @Inject constructor(private val repository: CountryStatusRepository) {
    suspend operator fun invoke(code: String, status: CountryStatus) {
        val current = repository.observeMarks().first()[code]?.status
        repository.setStatus(code, if (current == status) null else status)
    }
}

/** Recherche (nom ou capitale, sans tenir compte des accents ni de la casse) et filtre par continent. */
object CountryFilter {
    fun apply(items: List<CountryItem>, query: String, continent: Continent?): List<CountryItem> {
        val needle = query.normalizeForSearch()
        return items.filter { item ->
            (continent == null || item.country.continent == continent) &&
                (needle.isEmpty() ||
                    item.country.name.normalizeForSearch().contains(needle) ||
                    item.country.capital?.normalizeForSearch()?.contains(needle) == true)
        }
    }

    private fun String.normalizeForSearch(): String =
        Normalizer.normalize(trim(), Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "").lowercase()
}

/**
 * Pays du jour : tiré parmi les pays en cache avec la date comme graine.
 * Même pays toute la journée, rien à stocker, fonctionne hors ligne.
 */
object CountryOfTheDay {
    fun pick(countries: List<Country>, date: LocalDate): Country? {
        if (countries.isEmpty()) return null
        // Tri par code : le résultat ne dépend pas de l'ordre d'affichage.
        val sorted = countries.sortedBy { it.code }
        return sorted[Random(date.toEpochDay()).nextInt(sorted.size)]
    }
}
