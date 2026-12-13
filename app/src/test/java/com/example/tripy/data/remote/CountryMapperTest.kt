package com.example.tripy.data.remote

import com.example.tripy.data.remote.restcountries.CapitalDto
import com.example.tripy.data.remote.restcountries.ClassificationDto
import com.example.tripy.data.remote.restcountries.CodesDto
import com.example.tripy.data.remote.restcountries.CountryDto
import com.example.tripy.data.remote.restcountries.CurrencyDto
import com.example.tripy.data.remote.restcountries.FlagDto
import com.example.tripy.data.remote.restcountries.LanguageDto
import com.example.tripy.data.remote.restcountries.NamesDto
import com.example.tripy.data.remote.restcountries.TranslationDto
import com.example.tripy.data.remote.restcountries.toEntityOrNull
import com.example.tripy.domain.model.Continent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CountryMapperTest {

    private val japan = CountryDto(
        names = NamesDto(common = "Japan", translations = mapOf("fra" to TranslationDto("Japon"))),
        codes = CodesDto(alpha3 = "JPN"),
        capitals = listOf(CapitalDto("Tokyo")),
        region = "Asia",
        languages = listOf(LanguageDto(bcp47 = "ja", iso6391 = "ja", name = "Japanese")),
        currencies = listOf(CurrencyDto(code = "JPY", name = "Japanese yen")),
        flag = FlagDto(urlPng = "https://flags/jp.png"),
        classification = ClassificationDto(sovereign = true),
    )

    @Test
    fun `pays complet converti en français`() {
        val entity = japan.toEntityOrNull(fetchedAt = 42)!!
        assertEquals("JPN", entity.code)
        assertEquals("Japon", entity.name)
        assertEquals("Tokyo", entity.capital)
        assertEquals(Continent.ASIA.name, entity.continent)
        assertEquals(listOf("Japonais"), entity.languages)
        assertEquals(listOf("Yen japonais (JPY)"), entity.currencies)
        assertEquals("https://flags/jp.png", entity.flagUrl)
        assertEquals(42L, entity.fetchedAt)
    }

    @Test
    fun `nom anglais utilisé si pas de traduction française`() {
        val dto = japan.copy(names = NamesDto(common = "Japan", translations = null))
        assertEquals("Japan", dto.toEntityOrNull(0)!!.name)
    }

    @Test
    fun `langue sans code ISO 639-1 traduite grâce au code BCP 47`() {
        val dto = japan.copy(languages = listOf(LanguageDto(bcp47 = "gsw", iso6391 = null, name = "Swiss German")))
        assertEquals(listOf("Suisse allemand"), dto.toEntityOrNull(0)!!.languages)
    }

    @Test
    fun `territoire non souverain ignoré`() {
        assertNull(japan.copy(classification = ClassificationDto(sovereign = false)).toEntityOrNull(0))
        assertNull(japan.copy(classification = null).toEntityOrNull(0))
    }

    @Test
    fun `pays sans code ou sans nom ignoré`() {
        assertNull(japan.copy(codes = null).toEntityOrNull(0))
        assertNull(japan.copy(names = null).toEntityOrNull(0))
    }

    @Test
    fun `région inconnue donne un continent null`() {
        assertNull(japan.copy(region = "Antarctic").toEntityOrNull(0)!!.continent)
    }
}
