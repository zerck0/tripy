package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceError
import com.example.tripy.domain.model.PlaceType
import com.example.tripy.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePlacesUseCase @Inject constructor(private val repository: PlaceRepository) {
    operator fun invoke(tripId: Long): Flow<List<Place>> = repository.observePlaces(tripId)
}

/** Ajoute un lieu au voyage. Renvoie l'erreur à afficher, ou null si le lieu est enregistré. */
class AddPlaceUseCase @Inject constructor(private val repository: PlaceRepository) {
    suspend operator fun invoke(tripId: Long, name: String, type: PlaceType, position: GeoPoint?, note: String): PlaceError? {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return PlaceError.NAME_EMPTY
        repository.addPlace(tripId, cleanName, type, position, note.trim())
        return null
    }
}

/** Filtre Tout / Lieux / Restaurants / Activités (null = tout). */
object PlaceFilter {
    fun apply(places: List<Place>, type: PlaceType?): List<Place> =
        if (type == null) places else places.filter { it.type == type }
}
