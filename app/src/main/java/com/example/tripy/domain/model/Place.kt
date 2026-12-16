package com.example.tripy.domain.model

/** Type d'un lieu : donne la couleur de l'épingle et le filtre de la liste. */
enum class PlaceType(val label: String, val pluralLabel: String) {
    PLACE("Lieu", "Lieux"),
    RESTAURANT("Restaurant", "Restaurants"),
    ACTIVITY("Activité", "Activités"),
}

data class GeoPoint(val latitude: Double, val longitude: Double)

/** Lieu d'un voyage. La position est facultative : un lieu ajouté sans la carte n'a que la liste. */
data class Place(
    val id: Long,
    val tripId: Long,
    val name: String,
    val type: PlaceType,
    val position: GeoPoint?,
    val note: String,
)

enum class PlaceError { NAME_EMPTY }
