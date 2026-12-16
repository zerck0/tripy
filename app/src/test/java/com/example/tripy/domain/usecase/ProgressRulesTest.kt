package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.Grade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressRulesTest {

    private fun country(code: String, continent: Continent?) =
        Country(code, code, null, continent, emptyList(), emptyList(), null, null)

    @Test
    fun `xp des pays, continents, voyages et entrées`() {
        val visited = listOf(country("FRA", Continent.EUROPE), country("ITA", Continent.EUROPE), country("JPN", Continent.ASIA), country("ATA", null))
        assertEquals(4 * 100 + 2 * 250 + 2 * 50 + 3 * 10, ProgressRules.xp(visited, tripCount = 2, entryCount = 3))
    }

    @Test
    fun `aucune activité donne zéro xp`() {
        assertEquals(0, ProgressRules.xp(emptyList(), 0, 0))
    }

    @Test
    fun `grade et xp restante avant le suivant`() {
        val start = ProgressRules.progress(0)
        assertEquals(Grade.TOURIST, start.grade)
        assertEquals(Grade.BACKPACKER, start.nextGrade)
        assertEquals(200, start.xpToNext)
        assertEquals(0f, start.gradeProgress)

        val middle = ProgressRules.progress(350)
        assertEquals(Grade.BACKPACKER, middle.grade)
        assertEquals(150, middle.xpToNext)
        assertEquals(0.5f, middle.gradeProgress)

        assertEquals(Grade.EXPLORER, ProgressRules.progress(1_000).grade)
    }

    @Test
    fun `grade maximal`() {
        val legend = ProgressRules.progress(5_000)
        assertEquals(Grade.LEGEND, legend.grade)
        assertNull(legend.nextGrade)
        assertEquals(0, legend.xpToNext)
        assertEquals(1f, legend.gradeProgress)
    }
}
