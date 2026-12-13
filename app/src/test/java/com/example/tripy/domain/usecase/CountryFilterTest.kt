package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import org.junit.Assert.assertEquals
import org.junit.Test

fun country(code: String, name: String, continent: Continent? = Continent.EUROPE, capital: String? = null) =
    Country(code, name, capital, continent, emptyList(), emptyList(), null, null)

class CountryFilterTest {

    private val items = listOf(
        country("FRA", "France", capital = "Paris"),
        country("EGY", "Égypte", Continent.AFRICA, capital = "Le Caire"),
        country("JPN", "Japon", Continent.ASIA, capital = "Tokyo"),
    ).map { CountryItem(it, null) }

    private fun names(query: String, continent: Continent? = null) =
        CountryFilter.apply(items, query, continent).map { it.country.code }

    @Test
    fun `sans filtre tout est renvoyé`() = assertEquals(listOf("FRA", "EGY", "JPN"), names(""))

    @Test
    fun `recherche sans accents ni casse`() = assertEquals(listOf("EGY"), names("  egy "))

    @Test
    fun `recherche aussi sur la capitale`() = assertEquals(listOf("JPN"), names("tok"))

    @Test
    fun `filtre par continent`() = assertEquals(listOf("JPN"), names("", Continent.ASIA))

    @Test
    fun `recherche et continent combinés`() = assertEquals(emptyList<String>(), names("france", Continent.ASIA))
}

class CountryOfTheDayTest {

    private val countries = (1..50).map { country("C%02d".format(it), "Pays $it") }

    @Test
    fun `liste vide donne null`() = assertEquals(null, CountryOfTheDay.pick(emptyList(), java.time.LocalDate.of(2026, 12, 13)))

    @Test
    fun `même pays toute la journée, quel que soit l'ordre de la liste`() {
        val day = java.time.LocalDate.of(2026, 12, 13)
        assertEquals(CountryOfTheDay.pick(countries, day), CountryOfTheDay.pick(countries.shuffled(), day))
    }

    @Test
    fun `le pays change au fil des jours`() {
        val start = java.time.LocalDate.of(2026, 1, 1)
        val picks = (0L until 30).map { CountryOfTheDay.pick(countries, start.plusDays(it)) }.toSet()
        // Sur 30 jours et 50 pays, on attend une vraie variété.
        assert(picks.size > 10) { "seulement ${picks.size} pays différents" }
    }
}
