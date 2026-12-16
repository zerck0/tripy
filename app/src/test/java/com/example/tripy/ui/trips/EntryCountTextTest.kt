package com.example.tripy.ui.trips

import org.junit.Assert.assertEquals
import org.junit.Test

class EntryCountTextTest {

    @Test
    fun `accord du nombre d'entrées`() {
        assertEquals("Aucune entrée", entryCountText(0))
        assertEquals("1 entrée", entryCountText(1))
        assertEquals("3 entrées", entryCountText(3))
    }
}
