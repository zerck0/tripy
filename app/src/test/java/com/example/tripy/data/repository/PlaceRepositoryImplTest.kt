package com.example.tripy.data.repository

import com.example.tripy.data.local.place.PlaceDao
import com.example.tripy.data.local.place.PlaceEntity
import com.example.tripy.domain.model.GeoPoint
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PlaceRepositoryImplTest {

    private val dao: PlaceDao = mock()
    private val repository = PlaceRepositoryImpl(dao)

    @Test
    fun `lieux du voyage convertis avec ou sans position`() = runTest {
        whenever(dao.observeForTrip(3)).thenReturn(
            flowOf(
                listOf(
                    PlaceEntity(1, 3, "Fushimi Inari", "PLACE", 34.96, 135.77, "Tôt le matin"),
                    PlaceEntity(2, 3, "Ichiran", "RESTAURANT", null, null, ""),
                ),
            ),
        )

        assertEquals(
            listOf(
                Place(1, 3, "Fushimi Inari", PlaceType.PLACE, GeoPoint(34.96, 135.77), "Tôt le matin"),
                Place(2, 3, "Ichiran", PlaceType.RESTAURANT, null, ""),
            ),
            repository.observePlaces(3).first(),
        )
    }

    @Test
    fun `ajout enregistre le type et la position`() = runTest {
        repository.addPlace(3, "Kayak", PlaceType.ACTIVITY, GeoPoint(35.0, 135.7), "Super")

        verify(dao).insert(PlaceEntity(0, 3, "Kayak", "ACTIVITY", 35.0, 135.7, "Super"))
    }

    @Test
    fun `ajout sans position`() = runTest {
        repository.addPlace(3, "Ichiran", PlaceType.RESTAURANT, null, "")

        verify(dao).insert(PlaceEntity(0, 3, "Ichiran", "RESTAURANT", null, null, ""))
    }
}
