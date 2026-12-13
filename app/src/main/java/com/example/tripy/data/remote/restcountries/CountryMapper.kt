package com.example.tripy.data.remote.restcountries

import com.example.tripy.data.local.country.CountryEntity
import com.example.tripy.domain.model.Continent
import java.util.Currency
import java.util.Locale

private val FRENCH: Locale = Locale.FRENCH

/** Convertit un pays de l'API en entité Room. Null si le pays est incomplet ou n'est pas souverain. */
fun CountryDto.toEntityOrNull(fetchedAt: Long): CountryEntity? {
    if (classification?.sovereign != true) return null
    val code = codes?.alpha3?.takeIf { it.isNotBlank() } ?: return null
    val name = names?.translations?.get("fra")?.common?.takeIf { it.isNotBlank() }
        ?: names?.common?.takeIf { it.isNotBlank() }
        ?: return null
    return CountryEntity(
        code = code,
        name = name,
        capital = capitals?.firstNotNullOfOrNull { it.name?.takeIf(String::isNotBlank) },
        continent = region.toContinent()?.name,
        languages = languages.orEmpty().mapNotNull { it.frenchName() },
        currencies = currencies.orEmpty().mapNotNull { it.frenchName() },
        flagUrl = flag?.urlPng,
        summary = null,
        fetchedAt = fetchedAt,
    )
}

fun String?.toContinent(): Continent? = when (this) {
    "Europe" -> Continent.EUROPE
    "Asia" -> Continent.ASIA
    "Africa" -> Continent.AFRICA
    "Americas" -> Continent.AMERICAS
    "Oceania" -> Continent.OCEANIA
    else -> null
}

/** « ja » -> « Japonais ». L'API donne les noms en anglais, Java les connaît en français. */
private fun LanguageDto.frenchName(): String? {
    val tag = bcp47?.takeIf { it.isNotBlank() } ?: iso6391
    val french = tag?.let { Locale.forLanguageTag(it).getDisplayLanguage(FRENCH) }
        ?.takeIf { it.isNotBlank() && !it.equals(tag, ignoreCase = true) }
    return (french ?: name)?.replaceFirstChar { it.titlecase(FRENCH) }
}

/** « JPY » -> « Yen japonais (JPY) ». */
private fun CurrencyDto.frenchName(): String? {
    val code = code?.takeIf { it.isNotBlank() } ?: return name
    val french = runCatching { Currency.getInstance(code).getDisplayName(FRENCH) }.getOrNull()
        ?.takeIf { !it.equals(code, ignoreCase = true) }
        ?: name
        ?: return code
    return "${french.replaceFirstChar { it.titlecase(FRENCH) }} ($code)"
}
