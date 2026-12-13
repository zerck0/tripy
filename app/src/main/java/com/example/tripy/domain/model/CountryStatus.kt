package com.example.tripy.domain.model

enum class CountryStatus { VISITED, WISHLIST }

enum class Priority(val label: String) {
    HIGH("Priorité haute"),
    MEDIUM("Priorité moyenne"),
    LOW("Priorité basse"),
}

/** Statut d'un pays pour l'utilisateur connecté. La priorité ne sert que pour la bucket list. */
data class CountryMark(
    val status: CountryStatus,
    val priority: Priority = Priority.MEDIUM,
)
