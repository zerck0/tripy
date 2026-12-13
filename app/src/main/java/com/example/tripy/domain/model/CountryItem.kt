package com.example.tripy.domain.model

/** Un pays et son statut pour l'utilisateur connecté (null si aucun). */
data class CountryItem(
    val country: Country,
    val mark: CountryMark?,
)
