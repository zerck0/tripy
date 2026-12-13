package com.example.tripy.domain.usecase

import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.repository.CountryStatusRepository
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class ToggleCountryStatusUseCaseTest {

    private val repository: CountryStatusRepository = mock()
    private val toggle = ToggleCountryStatusUseCase(repository)

    @Test
    fun `pays sans statut - le statut est posé`() = runTest {
        whenever(repository.observeMarks()).thenReturn(flowOf(emptyMap()))
        toggle("JPN", CountryStatus.VISITED)
        verify(repository).setStatus("JPN", CountryStatus.VISITED)
    }

    @Test
    fun `même statut - il est retiré`() = runTest {
        whenever(repository.observeMarks()).thenReturn(flowOf(mapOf("JPN" to CountryMark(CountryStatus.VISITED))))
        toggle("JPN", CountryStatus.VISITED)
        verify(repository).setStatus("JPN", null)
    }

    @Test
    fun `autre statut - il est remplacé`() = runTest {
        whenever(repository.observeMarks()).thenReturn(flowOf(mapOf("JPN" to CountryMark(CountryStatus.WISHLIST))))
        toggle("JPN", CountryStatus.VISITED)
        verify(repository).setStatus("JPN", CountryStatus.VISITED)
    }
}
