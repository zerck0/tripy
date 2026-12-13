package com.example.tripy.data.local.country

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country

/** Cache des pays de REST Countries (+ résumé Wikipedia quand il a été chargé). */
@Entity(tableName = "country")
data class CountryEntity(
    @PrimaryKey val code: String,
    val name: String,
    val capital: String?,
    /** Nom de l'enum [Continent], null pour les régions non gérées. */
    val continent: String?,
    val languages: List<String>,
    val currencies: List<String>,
    val flagUrl: String?,
    val summary: String?,
    /** Date du dernier téléchargement (ms), pour savoir quand rafraîchir. */
    val fetchedAt: Long,
)

fun CountryEntity.toDomain() = Country(
    code = code,
    name = name,
    capital = capital,
    continent = continent?.let { value -> Continent.entries.firstOrNull { it.name == value } },
    languages = languages,
    currencies = currencies,
    flagUrl = flagUrl,
    summary = summary,
)
