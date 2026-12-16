package com.example.tripy.ui.places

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.LocalActivity
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.domain.model.Place
import com.example.tripy.domain.model.PlaceType
import com.example.tripy.ui.theme.TripyTheme
import com.example.tripy.ui.theme.tripyColors

/** Onglet « Lieux » du Journal du voyage. Le voyage vient de l'argument de navigation tripId. */
@Composable
fun PlacesRoute(viewModel: PlacesViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PlacesScreen(
        uiState = uiState,
        onFilterSelect = viewModel::onFilterSelect,
        onAddPlace = { viewModel.onAddPlace() },
    )
    uiState.form?.let { form ->
        NewPlaceSheet(
            form = form,
            onNameChange = viewModel::onNameChange,
            onTypeChange = viewModel::onTypeChange,
            onNoteChange = viewModel::onNoteChange,
            onSubmit = viewModel::onSubmit,
            onDismiss = viewModel::onDismissForm,
        )
    }
}

@Composable
fun PlacesScreen(
    uiState: PlacesUiState,
    onFilterSelect: (PlaceType?) -> Unit,
    onAddPlace: () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        if (!uiState.loading) {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "filters") { PlaceFilters(uiState.filter, onFilterSelect) }
                items(uiState.places, key = { it.id }) { PlaceRow(it) }
                if (uiState.places.isEmpty()) {
                    item(key = "empty") {
                        Text(
                            if (uiState.allPlaces.isEmpty()) "Aucun lieu pour l'instant. Ajoute-en un avec le bouton +."
                            else "Aucun lieu de ce type.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp),
                        )
                    }
                }
            }
        }
        FloatingActionButton(
            onClick = onAddPlace,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Ajouter un lieu")
        }
    }
}

@Composable
private fun PlaceFilters(selected: PlaceType?, onSelect: (PlaceType?) -> Unit) {
    val options = listOf<PlaceType?>(null) + PlaceType.entries
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options, key = { it?.name ?: "ALL" }) { type ->
            FilterChip(
                selected = type == selected,
                onClick = { onSelect(type) },
                label = { Text(type?.pluralLabel ?: "Tout", style = MaterialTheme.typography.labelMedium) },
                shape = CircleShape,
                modifier = Modifier.height(44.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                ),
            )
        }
    }
}

@Composable
private fun PlaceRow(place: Place) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(
            modifier = Modifier.size(40.dp).background(place.type.color(), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(place.type.icon(), contentDescription = place.type.label, tint = MaterialTheme.colorScheme.surface, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(place.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                listOf(place.type.label, place.note).filter { it.isNotBlank() }.joinToString(" · "),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Couleur des épingles (maquettes) : lieu = accent, restaurant = ambre, activité = bleu. */
@Composable
fun PlaceType.color(): Color = when (this) {
    PlaceType.PLACE -> MaterialTheme.colorScheme.primary
    PlaceType.RESTAURANT -> MaterialTheme.tripyColors.wish
    PlaceType.ACTIVITY -> MaterialTheme.tripyColors.act
}

fun PlaceType.icon(): ImageVector = when (this) {
    PlaceType.PLACE -> Icons.Outlined.Place
    PlaceType.RESTAURANT -> Icons.Outlined.Restaurant
    PlaceType.ACTIVITY -> Icons.Outlined.LocalActivity
}

private val previewPlaces = listOf(
    Place(1, 1, "Fushimi Inari", PlaceType.PLACE, null, "Y aller tôt le matin"),
    Place(2, 1, "Ichiran Shibuya", PlaceType.RESTAURANT, null, "Ramen"),
    Place(3, 1, "Cours de cuisine", PlaceType.ACTIVITY, null, ""),
)

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 600)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 600, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun PlacesPreview() {
    TripyTheme {
        PlacesScreen(PlacesUiState(allPlaces = previewPlaces, places = previewPlaces, loading = false), {}, {})
    }
}
