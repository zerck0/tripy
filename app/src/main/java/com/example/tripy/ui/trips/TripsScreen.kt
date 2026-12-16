package com.example.tripy.ui.trips

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.TripError
import com.example.tripy.domain.model.TripItem
import com.example.tripy.ui.components.FlagImage
import com.example.tripy.ui.components.TabTopBar
import com.example.tripy.ui.theme.TripyTheme
import com.example.tripy.ui.theme.tripyColors
import java.time.LocalDate

@Composable
fun TripsRoute(
    onOpenTrip: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: TripsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TripsScreen(
        uiState = uiState,
        onToggleFavorite = viewModel::onToggleFavorite,
        onErrorShown = viewModel::onErrorShown,
        onOpenTrip = onOpenTrip,
        onOpenProfile = onOpenProfile,
        onAddTrip = viewModel::onAddTrip,
    )
    uiState.form?.let { form ->
        NewTripSheet(
            form = form,
            countryResults = uiState.countryResults,
            onTitleChange = viewModel::onTitleChange,
            onQueryChange = viewModel::onQueryChange,
            onCountrySelect = viewModel::onCountrySelect,
            onCountryClear = viewModel::onCountryClear,
            onStartDateChange = viewModel::onStartDateChange,
            onEndDateChange = viewModel::onEndDateChange,
            onSubmit = viewModel::onSubmit,
            onDismiss = viewModel::onDismissForm,
        )
    }
}

@Composable
fun TripsScreen(
    uiState: TripsUiState,
    onToggleFavorite: (Long) -> Unit,
    onErrorShown: () -> Unit,
    onOpenTrip: (Long) -> Unit,
    onOpenProfile: () -> Unit,
    onAddTrip: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.error) {
        val error = uiState.error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(error.message())
        onErrorShown()
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TabTopBar(title = "Mes voyages", onOpenProfile = onOpenProfile)
            if (!uiState.loading) {
                TripList(uiState, onToggleFavorite, onOpenTrip)
            }
        }
        FloatingActionButton(
            onClick = onAddTrip,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Nouveau voyage")
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun TripList(uiState: TripsUiState, onToggleFavorite: (Long) -> Unit, onOpenTrip: (Long) -> Unit) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "intro") {
            Hint(
                if (uiState.trips.isEmpty()) "Aucun voyage pour l'instant."
                else showcaseText(uiState.showcaseCount, uiState.showcaseMax),
            )
        }
        items(uiState.trips, key = { it.trip.id }) { item ->
            TripCard(item, onToggleFavorite = { onToggleFavorite(item.trip.id) }, onClick = { onOpenTrip(item.trip.id) })
        }
        if (uiState.trips.isEmpty()) {
            item(key = "empty") { Hint("Crée ton premier voyage avec le bouton +.") }
        }
    }
}

fun entryCountText(count: Int): String = when (count) {
    0 -> "Aucune entrée"
    1 -> "1 entrée"
    else -> "$count entrées"
}

private fun showcaseText(count: Int, max: Int): String =
    "$count ${if (count > 1) "voyages" else "voyage"} en vitrine sur $max possibles"

@Composable
private fun Hint(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@Composable
private fun TripCard(item: TripItem, onToggleFavorite: () -> Unit, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(start = 16.dp, top = 16.dp, bottom = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FlagImage(item.country?.flagUrl, width = 48.dp, height = 34.dp)
        Column(Modifier.weight(1f)) {
            Text(item.trip.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(item.country?.name, TripDates.format(item.trip.startDate, item.trip.endDate)).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                entryCountText(item.entryCount),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        IconButton(onClick = onToggleFavorite) {
            if (item.trip.favorite) {
                Icon(Icons.Filled.Star, contentDescription = "Retirer de la vitrine", tint = MaterialTheme.tripyColors.wish)
            } else {
                Icon(Icons.Outlined.StarBorder, contentDescription = "Ajouter à la vitrine", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

fun TripError.message(): String = when (this) {
    TripError.TITLE_EMPTY -> "Donne un titre à ton voyage."
    TripError.COUNTRY_MISSING -> "Choisis un pays."
    TripError.END_BEFORE_START -> "La date de fin doit suivre la date de début."
    TripError.SHOWCASE_FULL -> "Vitrine pleine : retire une étoile pour en ajouter une."
    TripError.NO_SESSION -> "Session expirée, reconnecte-toi."
}

private val previewTrips = listOf(
    TripItem(
        Trip(1, "Tokyo et Kyoto", "JPN", LocalDate.of(2025, 10, 3), LocalDate.of(2025, 10, 17), true),
        Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, null),
    ),
    TripItem(
        Trip(2, "Week-end à Rome", "ITA", LocalDate.of(2025, 3, 14), LocalDate.of(2025, 3, 16), false),
        Country("ITA", "Italie", "Rome", Continent.EUROPE, emptyList(), emptyList(), null, null),
    ),
)

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 600)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 600, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TripsPreview() {
    TripyTheme {
        TripsScreen(TripsUiState(trips = previewTrips, loading = false), {}, {}, {}, {}, {})
    }
}
