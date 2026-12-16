package com.example.tripy.ui.profile

import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.model.AuthResult
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Grade
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.User
import com.example.tripy.domain.repository.AuthRepository
import com.example.tripy.domain.repository.CountryRepository
import com.example.tripy.domain.repository.CountryStatusRepository
import com.example.tripy.domain.repository.JournalRepository
import com.example.tripy.domain.repository.TripRepository
import com.example.tripy.domain.usecase.LogoutUseCase
import com.example.tripy.domain.usecase.ObserveCountryItemsUseCase
import com.example.tripy.domain.usecase.ObserveCurrentUserUseCase
import com.example.tripy.domain.usecase.ObserveTripsUseCase
import com.example.tripy.domain.usecase.RenameUseCase
import com.example.tripy.util.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val authRepository: AuthRepository = mock()
    private val countryRepository: CountryRepository = mock()
    private val statusRepository: CountryStatusRepository = mock()
    private val tripRepository: TripRepository = mock()
    private val journalRepository: JournalRepository = mock()

    private val france = Country("FRA", "France", "Paris", Continent.EUROPE, emptyList(), emptyList(), null, null)
    private val japan = Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, null)

    private fun viewModel(): ProfileViewModel {
        whenever(authRepository.currentUser).thenReturn(flowOf(User(7, "voyageur")))
        whenever(countryRepository.observeCountries()).thenReturn(flowOf(listOf(france, japan)))
        whenever(statusRepository.observeMarks()).thenReturn(flowOf(mapOf("FRA" to CountryMark(CountryStatus.VISITED))))
        whenever(tripRepository.observeTrips()).thenReturn(
            flowOf(
                listOf(
                    Trip(1, "Paris", "FRA", LocalDate.of(2025, 1, 1), null, true),
                    Trip(2, "Lyon", "FRA", LocalDate.of(2025, 2, 1), null, false),
                ),
            ),
        )
        whenever(journalRepository.observeEntryCounts()).thenReturn(flowOf(mapOf(1L to 3)))
        return ProfileViewModel(
            ObserveCurrentUserUseCase(authRepository),
            ObserveCountryItemsUseCase(countryRepository, statusRepository),
            ObserveTripsUseCase(tripRepository, countryRepository, journalRepository),
            RenameUseCase(authRepository),
            LogoutUseCase(authRepository),
        )
    }

    private fun TestScope.collect(vm: ProfileViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    @Test
    fun `profil avec compteurs, xp et vitrine`() = runTest {
        val vm = viewModel()
        collect(vm)

        val state = vm.uiState.value
        assertEquals("voyageur", state.username)
        assertEquals(1, state.visitedCount)
        assertEquals(2, state.tripCount)
        assertEquals(100 + 250 + 2 * 50 + 3 * 10, state.progress.xp)
        assertEquals(Grade.BACKPACKER, state.progress.grade)
        assertEquals(listOf(1L), state.showcase.map { it.trip.id })
    }

    @Test
    fun `renommage réussi ferme la fenêtre`() = runTest {
        val vm = viewModel()
        collect(vm)
        whenever(authRepository.rename("globe")).thenReturn(AuthResult.Success(User(7, "globe")))

        vm.onRenameStart()
        assertEquals(RenameForm("voyageur"), vm.uiState.value.renameForm)
        vm.onRenameChange("globe")
        vm.onRenameSubmit()

        verify(authRepository).rename("globe")
        assertNull(vm.uiState.value.renameForm)
    }

    @Test
    fun `renommage refusé garde la fenêtre avec l'erreur`() = runTest {
        val vm = viewModel()
        collect(vm)

        vm.onRenameStart()
        vm.onRenameChange("ab")
        vm.onRenameSubmit()

        assertEquals(AuthError.USERNAME_INVALID, vm.uiState.value.renameForm?.error)
        vm.onRenameDismiss()
        assertNull(vm.uiState.value.renameForm)
    }

    @Test
    fun `déconnexion puis retour à la connexion`() = runTest {
        val vm = viewModel()
        var done = false

        vm.logout { done = true }

        verify(authRepository).logout()
        assertTrue(done)
    }
}
