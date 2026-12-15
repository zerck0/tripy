package com.example.tripy.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.ui.bucketlist.BucketListRoute
import com.example.tripy.ui.country.CountryDetailRoute
import com.example.tripy.ui.explorer.ExplorerRoute
import com.example.tripy.ui.journal.TripJournalScreen
import com.example.tripy.ui.login.LoginRoute
import com.example.tripy.ui.profile.ProfileRoute
import com.example.tripy.ui.stats.StatsScreen
import com.example.tripy.ui.trips.TripsScreen

@Composable
fun TripyNavHost(
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = hiltViewModel(),
) {
    val sessionState by sessionViewModel.sessionState.collectAsStateWithLifecycle()
    if (sessionState == SessionState.LOADING) {
        // Le temps de lire la session (quelques ms) : fond seul, pas d'écran de connexion qui clignote.
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        return
    }
    // Choisi une seule fois : la session qui change ensuite (connexion, déconnexion) passe par la navigation.
    val startDestination = rememberSaveable {
        if (sessionState == SessionState.LOGGED_IN) Destinations.EXPLORER else Destinations.LOGIN
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    // La barre du bas n'apparaît que sur les 4 onglets (pas sur connexion, détails, profil).
    val showBottomBar = TopLevelTab.entries.any { it.route == currentDestination?.route }

    val selectTab: (TopLevelTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            // Explorer est toujours la racine une fois connecté.
            popUpTo(Destinations.EXPLORER) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    val openProfile: () -> Unit = { navController.navigate(Destinations.PROFILE) }
    val goBack: () -> Unit = { navController.popBackStack() }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    TopLevelTab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
                            onClick = { selectTab(tab) },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            // Maquette : onglet actif en couleur de texte, pastille accentSoft.
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onSurface,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.secondaryContainer,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destinations.LOGIN) {
                LoginRoute(
                    onLoggedIn = {
                        navController.navigate(Destinations.EXPLORER) {
                            popUpTo(Destinations.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Destinations.EXPLORER) {
                ExplorerRoute(
                    onOpenCountry = { code -> navController.navigate(Destinations.countryDetail(code)) },
                    onOpenProfile = openProfile,
                )
            }
            composable(Destinations.BUCKET_LIST) {
                BucketListRoute(
                    onOpenCountry = { code -> navController.navigate(Destinations.countryDetail(code)) },
                    onOpenProfile = openProfile,
                )
            }
            composable(Destinations.TRIPS) {
                TripsScreen(
                    onOpenTrip = { id -> navController.navigate(Destinations.tripJournal(id)) },
                    onOpenProfile = openProfile,
                )
            }
            composable(Destinations.STATS) {
                StatsScreen(onOpenProfile = openProfile)
            }
            composable(
                route = Destinations.COUNTRY_DETAIL,
                arguments = listOf(navArgument(Destinations.ARG_COUNTRY_CODE) { type = NavType.StringType }),
            ) {
                CountryDetailRoute(onBack = goBack)
            }
            composable(
                route = Destinations.TRIP_JOURNAL,
                arguments = listOf(navArgument(Destinations.ARG_TRIP_ID) { type = NavType.LongType }),
            ) { entry ->
                TripJournalScreen(
                    tripId = entry.arguments?.getLong(Destinations.ARG_TRIP_ID) ?: 0L,
                    onBack = goBack,
                )
            }
            composable(Destinations.PROFILE) {
                ProfileRoute(
                    onBack = goBack,
                    onLoggedOut = {
                        navController.navigate(Destinations.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                )
            }
        }
    }
}
