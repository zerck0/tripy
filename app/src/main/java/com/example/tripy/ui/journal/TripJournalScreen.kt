package com.example.tripy.ui.journal

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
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
import com.example.tripy.domain.model.JournalEntry
import com.example.tripy.domain.model.Trip
import com.example.tripy.domain.model.TripItem
import com.example.tripy.ui.components.BackTopBar
import com.example.tripy.ui.components.FlagImage
import com.example.tripy.ui.places.PlacesRoute
import com.example.tripy.ui.theme.TripyTheme
import com.example.tripy.ui.theme.tripyColors
import com.example.tripy.ui.trips.TripDates
import com.example.tripy.ui.trips.message
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val entryDateFormat = DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH)

@Composable
fun TripJournalRoute(onBack: () -> Unit, viewModel: TripJournalViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    TripJournalScreen(
        uiState = uiState,
        onBack = onBack,
        onToggleFavorite = viewModel::onToggleFavorite,
        onErrorShown = viewModel::onErrorShown,
        onTabSelect = viewModel::onTabSelect,
        onAddEntry = viewModel::onAddEntry,
        placesContent = { PlacesRoute() },
    )
    uiState.form?.let { form ->
        NewEntrySheet(
            form = form,
            onDateChange = viewModel::onDateChange,
            onTextChange = viewModel::onTextChange,
            onSubmit = viewModel::onSubmit,
            onDismiss = viewModel::onDismissForm,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TripJournalScreen(
    uiState: TripJournalUiState,
    onBack: () -> Unit,
    onToggleFavorite: () -> Unit,
    onErrorShown: () -> Unit,
    onTabSelect: (JournalTab) -> Unit,
    onAddEntry: () -> Unit,
    placesContent: @Composable () -> Unit = {},
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.error) {
        val error = uiState.error ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(error.message())
        onErrorShown()
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            BackTopBar(onBack = onBack) {
                uiState.trip?.let { FavoriteButton(it.trip.favorite, onToggleFavorite) }
            }
            uiState.trip?.let { TripHeader(it) }
            PrimaryTabRow(selectedTabIndex = uiState.tab.ordinal, containerColor = MaterialTheme.colorScheme.background) {
                Tab(selected = uiState.tab == JournalTab.JOURNAL, onClick = { onTabSelect(JournalTab.JOURNAL) }, text = { Text("Journal") })
                Tab(selected = uiState.tab == JournalTab.PLACES, onClick = { onTabSelect(JournalTab.PLACES) }, text = { Text("Lieux") })
            }
            if (!uiState.loading) {
                when (uiState.tab) {
                    JournalTab.JOURNAL -> EntryList(uiState.entries)
                    // Onglet Lieux : carte + liste, avec son propre ViewModel (voir ui/places).
                    JournalTab.PLACES -> placesContent()
                }
            }
        }
        if (uiState.tab == JournalTab.JOURNAL) {
            ExtendedFloatingActionButton(
                onClick = onAddEntry,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nouvelle entrée") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            )
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun FavoriteButton(favorite: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        if (favorite) {
            Icon(Icons.Filled.Star, contentDescription = "Retirer de la vitrine", tint = MaterialTheme.tripyColors.wish)
        } else {
            Icon(Icons.Outlined.StarBorder, contentDescription = "Ajouter à la vitrine", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TripHeader(item: TripItem) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FlagImage(item.country?.flagUrl, width = 56.dp, height = 40.dp)
        Column(Modifier.weight(1f)) {
            Text(item.trip.title, style = MaterialTheme.typography.headlineSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                listOfNotNull(item.country?.name, TripDates.format(item.trip.startDate, item.trip.endDate)).joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EntryList(entries: List<JournalEntry>) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (entries.isEmpty()) {
            item(key = "empty") { Hint("Aucune entrée pour l'instant. Raconte ta première journée avec le bouton ci-dessous.") }
        }
        items(entries, key = { it.id }) { EntryCard(it) }
    }
}

@Composable
private fun EntryCard(entry: JournalEntry) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            entry.date.format(entryDateFormat).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(entry.text, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun Hint(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.padding(horizontal = 4.dp),
    )
}

private val previewState = TripJournalUiState(
    trip = TripItem(
        Trip(1, "Tokyo et Kyoto", "JPN", LocalDate.of(2025, 10, 3), LocalDate.of(2025, 10, 17), true),
        Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, null),
        2,
    ),
    entries = listOf(
        JournalEntry(2, 1, LocalDate.of(2025, 10, 4), "Shibuya de nuit, puis ramen dans une petite échoppe près de la gare."),
        JournalEntry(1, 1, LocalDate.of(2025, 10, 3), "Arrivée à Haneda, premier trajet en métro."),
    ),
    loading = false,
)

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 700)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 700, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TripJournalPreview() {
    TripyTheme {
        TripJournalScreen(previewState, {}, {}, {}, {}, {})
    }
}
