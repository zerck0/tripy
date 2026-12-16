package com.example.tripy.ui.stats

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.domain.model.Continent
import com.example.tripy.domain.model.ContinentStat
import com.example.tripy.domain.model.Stats
import com.example.tripy.ui.components.TabTopBar
import com.example.tripy.ui.theme.TripyTheme

@Composable
fun StatsRoute(onOpenProfile: () -> Unit, viewModel: StatsViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    StatsScreen(uiState, onOpenProfile)
}

@Composable
fun StatsScreen(uiState: StatsUiState, onOpenProfile: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TabTopBar(title = "Statistiques", onOpenProfile = onOpenProfile)
        val stats = uiState.stats ?: return
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Tile(stats.visited, "pays visités", Modifier.weight(1f))
                Tile(stats.trips, "voyages", Modifier.weight(1f))
                Tile(stats.wishlist, "à visiter", Modifier.weight(1f))
            }
            Card {
                Text("Part du monde découverte", style = MaterialTheme.typography.titleSmall)
                Text("${stats.worldPercent} %", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary)
                Bar(stats.worldPercent / 100f)
            }
            Card {
                Text("Pays visités par continent", style = MaterialTheme.typography.titleSmall)
                stats.continents.forEach { ContinentRow(it) }
            }
        }
    }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}

@Composable
private fun Tile(value: Int, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface, MaterialTheme.shapes.medium)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
            .padding(16.dp),
    ) {
        Text("$value", style = MaterialTheme.typography.headlineMedium)
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun ContinentRow(stat: ContinentStat) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            Text(stat.continent.label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Text("${stat.visited} / ${stat.total}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Bar(if (stat.total == 0) 0f else stat.visited.toFloat() / stat.total)
    }
}

@Composable
private fun Bar(progress: Float) {
    LinearProgressIndicator(
        progress = { progress },
        modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
        trackColor = MaterialTheme.colorScheme.surfaceVariant,
        strokeCap = StrokeCap.Round,
        gapSize = 0.dp,
        drawStopIndicator = {},
    )
}

private val previewStats = Stats(
    visited = 12,
    trips = 4,
    wishlist = 9,
    worldPercent = 6,
    continents = listOf(
        ContinentStat(Continent.EUROPE, 7, 53),
        ContinentStat(Continent.ASIA, 3, 50),
        ContinentStat(Continent.AFRICA, 1, 59),
        ContinentStat(Continent.AMERICAS, 1, 56),
        ContinentStat(Continent.OCEANIA, 0, 27),
    ),
)

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 700)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 700, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun StatsPreview() {
    TripyTheme { StatsScreen(StatsUiState(previewStats), {}) }
}
