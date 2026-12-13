package com.example.tripy.domain.model

enum class Continent(val label: String) {
    EUROPE("Europe"),
    ASIA("Asie"),
    AFRICA("Afrique"),
    AMERICAS("Amériques"),
    OCEANIA("Océanie"),
}

data class Country(
    /** Code ISO alpha-3 (ex. « JPN »), identifiant stable. */
    val code: String,
    /** Nom en français. */
    val name: String,
    val capital: String?,
    val continent: Continent?,
    val languages: List<String>,
    val currencies: List<String>,
    val flagUrl: String?,
    /** Résumé Wikipedia, chargé à la demande (null tant qu'il n'est pas récupéré). */
    val summary: String?,
)
