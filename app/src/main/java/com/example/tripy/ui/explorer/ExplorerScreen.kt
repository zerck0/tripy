package com.example.tripy.ui.explorer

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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.Country
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.DataError
import com.example.tripy.ui.components.CountryRow
import com.example.tripy.ui.components.FlagImage
import com.example.tripy.ui.components.TabTopBar
import com.example.tripy.ui.components.message
import com.example.tripy.ui.components.subtitle
import com.example.tripy.ui.theme.TripyTheme

@Composable
fun ExplorerRoute(
    onOpenCountry: (String) -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: ExplorerViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ExplorerScreen(
        uiState = uiState,
        onQueryChange = viewModel::onQueryChange,
        onContinentSelect = viewModel::onContinentSelect,
        onRetry = viewModel::retry,
        onOpenCountry = onOpenCountry,
        onOpenProfile = onOpenProfile,
    )
}

@Composable
fun ExplorerScreen(
    uiState: ExplorerUiState,
    onQueryChange: (String) -> Unit,
    onContinentSelect: (Continent?) -> Unit,
    onRetry: () -> Unit,
    onOpenCountry: (String) -> Unit,
    onOpenProfile: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TabTopBar(title = "Explorer", onOpenProfile = onOpenProfile)
        when {
            uiState.cacheEmpty && uiState.error != null -> FullScreenError(uiState.error, onRetry)
            uiState.cacheEmpty -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else -> CountryList(uiState, onQueryChange, onContinentSelect, onRetry, onOpenCountry)
        }
    }
}

@Composable
private fun CountryList(
    uiState: ExplorerUiState,
    onQueryChange: (String) -> Unit,
    onContinentSelect: (Continent?) -> Unit,
    onRetry: () -> Unit,
    onOpenCountry: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        uiState.error?.let { error ->
            item(key = "error") { ErrorBanner(error, onRetry) }
        }
        uiState.countryOfTheDay?.let { item ->
            item(key = "day") { CountryOfTheDayCard(item.country, onClick = { onOpenCountry(item.country.code) }) }
        }
        item(key = "search") { SearchField(uiState.query, onQueryChange) }
        item(key = "chips") { ContinentChips(uiState.continent, onContinentSelect) }
        if (uiState.countries.isEmpty()) {
            item(key = "empty") {
                Text(
                    "Aucun pays ne correspond à ta recherche.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }
        items(uiState.countries, key = { it.country.code }) { item ->
            CountryRow(item, onClick = { onOpenCountry(item.country.code) })
        }
    }
}

@Composable
private fun CountryOfTheDayCard(country: Country, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Pays du jour", style = MaterialTheme.typography.labelMedium)
            Text("Nouveau chaque jour", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FlagImage(country.flagUrl, width = 64.dp, height = 46.dp, cornerRadius = 8.dp)
            Column(Modifier.weight(1f)) {
                Text(country.name, style = MaterialTheme.typography.headlineSmall)
                Text(country.subtitle(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null)
        }
        country.summary?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = { Text("Rechercher un pays") },
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
        singleLine = true,
        shape = CircleShape,
        colors = OutlinedTextFieldDefaults.colors(
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun ContinentChips(selected: Continent?, onSelect: (Continent?) -> Unit) {
    val options = listOf<Continent?>(null) + Continent.entries
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(options, key = { it?.name ?: "ALL" }) { continent ->
            val isSelected = continent == selected
            FilterChip(
                selected = isSelected,
                onClick = { onSelect(continent) },
                label = { Text(continent?.label ?: "Tous", style = MaterialTheme.typography.labelMedium) },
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
private fun ErrorBanner(error: DataError, onRetry: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(error.message(), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
        TextButton(onClick = onRetry) { Text("Réessayer") }
    }
}

@Composable
private fun FullScreenError(error: DataError, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("Impossible de charger les pays", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(error.message(), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = onRetry) { Text("Réessayer") }
    }
}

private val previewItems = listOf(
    CountryItem(Country("ESP", "Espagne", "Madrid", Continent.EUROPE, emptyList(), emptyList(), null, null), CountryMark(CountryStatus.VISITED)),
    CountryItem(Country("FRA", "France", "Paris", Continent.EUROPE, emptyList(), emptyList(), null, null), null),
    CountryItem(Country("JPN", "Japon", "Tokyo", Continent.ASIA, emptyList(), emptyList(), null, "Archipel d'Asie de l'Est."), CountryMark(CountryStatus.WISHLIST)),
)

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 800)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExplorerScreenPreview() {
    TripyTheme {
        ExplorerScreen(
            uiState = ExplorerUiState(countryOfTheDay = previewItems[2], countries = previewItems, cacheEmpty = false, error = DataError.NETWORK),
            onQueryChange = {}, onContinentSelect = {}, onRetry = {}, onOpenCountry = {}, onOpenProfile = {},
        )
    }
}
