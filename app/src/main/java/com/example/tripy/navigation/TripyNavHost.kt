package com.example.tripy.navigation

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
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tripy.ui.bucketlist.BucketListScreen
import com.example.tripy.ui.country.CountryDetailScreen
import com.example.tripy.ui.explorer.ExplorerScreen
import com.example.tripy.ui.journal.TripJournalScreen
import com.example.tripy.ui.login.LoginScreen
import com.example.tripy.ui.profile.ProfileScreen
import com.example.tripy.ui.stats.StatsScreen
import com.example.tripy.ui.trips.TripsScreen

@Composable
fun TripyNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    // La barre du bas n'apparaît que sur les 4 onglets (pas sur connexion, détails, profil).
    val showBottomBar = TopLevelTab.entries.any { it.route == currentDestination?.route }

    val selectTab: (TopLevelTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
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
                            label = { Text(tab.label) },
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
            startDestination = Destinations.LOGIN,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Destinations.LOGIN) {
                LoginScreen(
                    onLoggedIn = {
                        navController.navigate(Destinations.EXPLORER) {
                            popUpTo(Destinations.LOGIN) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                )
            }
            composable(Destinations.EXPLORER) {
                ExplorerScreen(
                    onOpenCountry = { code -> navController.navigate(Destinations.countryDetail(code)) },
                    onOpenProfile = openProfile,
                )
            }
            composable(Destinations.BUCKET_LIST) {
                BucketListScreen(onOpenProfile = openProfile)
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
            ) { entry ->
                CountryDetailScreen(
                    countryCode = entry.arguments?.getString(Destinations.ARG_COUNTRY_CODE).orEmpty(),
                    onBack = goBack,
                )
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
                ProfileScreen(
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
