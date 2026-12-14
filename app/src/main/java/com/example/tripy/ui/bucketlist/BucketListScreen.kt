package com.example.tripy.ui.bucketlist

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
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
import com.example.tripy.domain.model.CountryItem
import com.example.tripy.domain.model.CountryMark
import com.example.tripy.domain.model.CountryStatus
import com.example.tripy.domain.model.Priority
import com.example.tripy.ui.components.FlagImage
import com.example.tripy.ui.components.PriorityBadge
import com.example.tripy.ui.components.TabTopBar
import com.example.tripy.ui.components.subtitle
import com.example.tripy.ui.theme.TripyTheme

@Composable
fun BucketListRoute(
    onOpenCountry: (String) -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: BucketListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    BucketListScreen(
        uiState = uiState,
        onMarkVisited = viewModel::onMarkVisited,
        onUndo = viewModel::onUndo,
        onUndoDismissed = viewModel::onUndoDismissed,
        onPriorityChange = viewModel::onPriorityChange,
        onOpenCountry = onOpenCountry,
        onOpenProfile = onOpenProfile,
    )
}

@Composable
fun BucketListScreen(
    uiState: BucketListUiState,
    onMarkVisited: (Country) -> Unit,
    onUndo: () -> Unit,
    onUndoDismissed: () -> Unit,
    onPriorityChange: (String, Priority) -> Unit,
    onOpenCountry: (String) -> Unit,
    onOpenProfile: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(uiState.justVisited) {
        val country = uiState.justVisited ?: return@LaunchedEffect
        val result = snackbarHostState.showSnackbar(
            message = "${country.name} marqué comme visité",
            actionLabel = "Annuler",
            duration = SnackbarDuration.Short,
        )
        if (result == SnackbarResult.ActionPerformed) onUndo() else onUndoDismissed()
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TabTopBar(title = "Bucket list", onOpenProfile = onOpenProfile)
            if (!uiState.loading) {
                BucketList(uiState.countries, onMarkVisited, onPriorityChange, onOpenCountry)
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter))
    }
}

@Composable
private fun BucketList(
    countries: List<CountryItem>,
    onMarkVisited: (Country) -> Unit,
    onPriorityChange: (String, Priority) -> Unit,
    onOpenCountry: (String) -> Unit,
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "intro") {
            Hint(
                if (countries.isEmpty()) "Aucun pays à visiter pour l'instant."
                else "${countries.size} pays à visiter, classés par priorité.",
            )
        }
        items(countries, key = { it.country.code }) { item ->
            BucketCard(
                item = item,
                onMarkVisited = { onMarkVisited(item.country) },
                onPriorityChange = { onPriorityChange(item.country.code, it) },
                onClick = { onOpenCountry(item.country.code) },
            )
        }
        item(key = "footer") {
            Hint(
                if (countries.isEmpty()) "Ajoute des pays depuis l'onglet Explorer."
                else "Ajoute d'autres pays depuis l'onglet Explorer.",
                modifier = Modifier.padding(top = 4.dp),
            )
        }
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

/** Carte de la maquette : pays + pastille de priorité, puis bouton « Marquer comme visité ». */
@Composable
private fun BucketCard(
    item: CountryItem,
    onMarkVisited: () -> Unit,
    onPriorityChange: (Priority) -> Unit,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            FlagImage(item.country.flagUrl, width = 48.dp, height = 34.dp)
            Column(Modifier.weight(1f)) {
                Text(item.country.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    item.country.subtitle(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            PriorityBadge(item.mark?.priority ?: Priority.MEDIUM, onPriorityChange)
        }
        OutlinedButton(
            onClick = onMarkVisited,
            shape = CircleShape,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onSurface),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Icon(
                Icons.Outlined.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
            Text("Marquer comme visité", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(start = 8.dp))
        }
    }
}

private val previewItems = listOf(
    CountryItem(
        Country("NLD", "Pays-Bas", "Amsterdam", Continent.EUROPE, emptyList(), emptyList(), null, null),
        CountryMark(CountryStatus.WISHLIST, Priority.HIGH),
    ),
    CountryItem(
        Country("DEU", "Allemagne", "Berlin", Continent.EUROPE, emptyList(), emptyList(), null, null),
        CountryMark(CountryStatus.WISHLIST, Priority.MEDIUM),
    ),
)

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 800)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BucketListScreenPreview() {
    TripyTheme {
        BucketListScreen(
            uiState = BucketListUiState(countries = previewItems, loading = false),
            onMarkVisited = {}, onUndo = {}, onUndoDismissed = {}, onPriorityChange = { _, _ -> },
            onOpenCountry = {}, onOpenProfile = {},
        )
    }
}

@Preview(name = "Vide", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 400)
@Composable
private fun BucketListEmptyPreview() {
    TripyTheme {
        BucketListScreen(
            uiState = BucketListUiState(loading = false),
            onMarkVisited = {}, onUndo = {}, onUndoDismissed = {}, onPriorityChange = { _, _ -> },
            onOpenCountry = {}, onOpenProfile = {},
        )
    }
}
