package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceError
import com.example.tripy.domain.model.PlaceType
import com.example.tripy.domain.repository.PlaceRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyBlocking

class PlaceUseCasesTest {

    private val repository: PlaceRepository = mock()
    private val addPlace = AddPlaceUseCase(repository)

    @Test
    fun `ajout avec nom et note nettoyés`() = runTest {
        val error = addPlace(3, "  Kayak ", PlaceType.ACTIVITY, GeoPoint(35.0, 135.7), " Super ")

        assertNull(error)
        verify(repository).addPlace(3, "Kayak", PlaceType.ACTIVITY, GeoPoint(35.0, 135.7), "Super")
    }

    @Test
    fun `nom vide refusé`() = runTest {
        assertEquals(PlaceError.NAME_EMPTY, addPlace(3, "   ", PlaceType.PLACE, null, ""))
        verifyBlocking(repository, never()) { addPlace(any(), any(), any(), anyOrNull(), any()) }
    }

    private val places = listOf(
        Place(1, 3, "Fushimi Inari", PlaceType.PLACE, null, ""),
        Place(2, 3, "Ichiran", PlaceType.RESTAURANT, null, ""),
        Place(3, 3, "Kayak", PlaceType.ACTIVITY, null, ""),
    )

    @Test
    fun `filtre tout garde tous les lieux`() {
        assertEquals(places, PlaceFilter.apply(places, null))
    }

    @Test
    fun `filtre par type`() {
        assertEquals(listOf(places[1]), PlaceFilter.apply(places, PlaceType.RESTAURANT))
    }
}
