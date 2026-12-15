package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.ContinentStat
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class StatsUseCasesTest {

    private fun country(code: String, continent: Continent?) =
        Country(code, code, null, continent, emptyList(), emptyList(), null, null)

    private fun item(code: String, continent: Continent?, status: CountryStatus? = null) =
        CountryItem(country(code, continent), status?.let { CountryMark(it) })

    @Test
    fun `aucun pays en cache`() {
        val stats = StatsCalculator.compute(emptyList(), 0)
        assertEquals(0, stats.worldPercent)
        assertEquals(Continent.entries.map { ContinentStat(it, 0, 0) }, stats.continents)
    }

    @Test
    fun `tuiles, part du monde et continents`() {
        val items = listOf(
            item("FRA", Continent.EUROPE, CountryStatus.VISITED),
            item("ITA", Continent.EUROPE, CountryStatus.WISHLIST),
            item("JPN", Continent.ASIA, CountryStatus.VISITED),
            item("ATA", null, CountryStatus.VISITED),
        )

        val stats = StatsCalculator.compute(items, 2)

        assertEquals(3, stats.visited)
        assertEquals(2, stats.trips)
        assertEquals(1, stats.wishlist)
        assertEquals(75, stats.worldPercent)
        assertEquals(ContinentStat(Continent.EUROPE, 1, 2), stats.continents[0])
        assertEquals(ContinentStat(Continent.ASIA, 1, 1), stats.continents[1])
        assertEquals(ContinentStat(Continent.OCEANIA, 0, 0), stats.continents[4])
    }
}
