package com.example.tripy.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.vector.ImageVector

object Destinations {
    const val LOGIN = "login"
    const val EXPLORER = "explorer"
    const val BUCKET_LIST = "bucket_list"
    const val TRIPS = "trips"
    const val STATS = "stats"
    const val PROFILE = "profile"

    const val ARG_COUNTRY_CODE = "countryCode"
    const val COUNTRY_DETAIL = "country/{$ARG_COUNTRY_CODE}"
    fun countryDetail(countryCode: String) = "country/$countryCode"

    const val ARG_TRIP_ID = "tripId"
    const val TRIP_JOURNAL = "trip/{$ARG_TRIP_ID}"
    fun tripJournal(tripId: Long) = "trip/$tripId"
}

/** Les 4 onglets de la barre du bas, dans l'ordre des maquettes. */
enum class TopLevelTab(val route: String, val label: String, val icon: ImageVector) {
    EXPLORER(Destinations.EXPLORER, "Explorer", Icons.Outlined.Explore),
    BUCKET_LIST(Destinations.BUCKET_LIST, "Bucket list", Icons.Outlined.BookmarkBorder),
    TRIPS(Destinations.TRIPS, "Mes voyages", Icons.Outlined.WorkOutline),
    STATS(Destinations.STATS, "Statistiques", Icons.Outlined.BarChart),
}
