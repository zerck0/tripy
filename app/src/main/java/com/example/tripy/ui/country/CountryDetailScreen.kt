package com.example.tripy.ui.country

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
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
import com.example.tripy.ui.components.BackTopBar
import com.example.tripy.ui.components.FlagImage
import com.example.tripy.ui.components.message
import com.example.tripy.ui.components.subtitle
import com.example.tripy.ui.theme.TripyTheme

@Composable
fun CountryDetailRoute(onBack: () -> Unit, viewModel: CountryDetailViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CountryDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onToggle = viewModel::onToggle,
        onRetrySummary = viewModel::retrySummary,
    )
}

@Composable
fun CountryDetailScreen(
    uiState: CountryDetailUiState,
    onBack: () -> Unit,
    onToggle: (CountryStatus) -> Unit,
    onRetrySummary: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        BackTopBar(onBack = onBack)
        val item = uiState.item
        if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return
        }
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Header(item.country)
            StatusButtons(item.mark?.status, onToggle)
            InfoTable(item.country)
            Summary(item.country.summary, item.country.name, uiState.summaryLoading, uiState.summaryError, onRetrySummary)
        }
    }
}

@Composable
private fun Header(country: Country) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(20.dp)) {
        FlagImage(country.flagUrl, width = 96.dp, height = 68.dp, cornerRadius = 10.dp)
        Column {
            Text(country.name, style = MaterialTheme.typography.displaySmall)
            Text(country.subtitle(), style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StatusButtons(current: CountryStatus?, onToggle: (CountryStatus) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatusButton("Visité", Icons.Outlined.Check, active = current == CountryStatus.VISITED) { onToggle(CountryStatus.VISITED) }
        StatusButton("À visiter", Icons.Outlined.BookmarkBorder, active = current == CountryStatus.WISHLIST) { onToggle(CountryStatus.WISHLIST) }
    }
}

/** Bouton plein quand le statut est actif, contour sinon. Un second appui retire le statut. */
@Composable
private fun RowScope.StatusButton(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val modifier = Modifier.weight(1f).height(52.dp)
    val content: @Composable RowScope.() -> Unit = {
        Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        Text(label, modifier = Modifier.padding(start = 8.dp))
    }
    if (active) Button(onClick = onClick, modifier = modifier, content = content)
    else OutlinedButton(onClick = onClick, modifier = modifier, content = content)
}

@Composable
private fun InfoTable(country: Country) {
    val rows = listOf(
        "Capitale" to (country.capital ?: "—"),
        "Langues" to country.languages.joinToString(", ").ifEmpty { "—" },
        (if (country.currencies.size > 1) "Monnaies" else "Monnaie") to country.currencies.joinToString(", ").ifEmpty { "—" },
        "Continent" to (country.continent?.label ?: "—"),
    )
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium),
    ) {
        rows.forEachIndexed { index, (label, value) ->
            if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun Summary(summary: String?, countryName: String, loading: Boolean, error: DataError?, onRetry: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Résumé", style = MaterialTheme.typography.titleLarge)
        when {
            summary != null -> {
                Text(summary, style = MaterialTheme.typography.bodyLarge)
                WikipediaAttribution(countryName)
            }
            loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            else -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (error == DataError.NETWORK) "Résumé indisponible hors ligne." else "Résumé indisponible.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRetry) { Text("Réessayer") }
            }
        }
    }
}

/**
 * Mention exigée par la licence CC BY-SA de Wikipedia : lien vers l'article et nom de la licence.
 * Limite : pour un pays dont le résumé vient de « Nom (pays) », le lien mène à la page d'homonymie.
 */
@Composable
private fun WikipediaAttribution(countryName: String) {
    val linkStyle = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline))
    val articleUrl = "https://fr.wikipedia.org/wiki/" + Uri.encode(countryName.replace(' ', '_'))
    Text(
        buildAnnotatedString {
            append("Source : ")
            withLink(LinkAnnotation.Url(articleUrl, linkStyle)) { append("article Wikipedia") }
            append(", texte sous licence ")
            withLink(LinkAnnotation.Url("https://creativecommons.org/licenses/by-sa/4.0/deed.fr", linkStyle)) { append("CC BY-SA 4.0") }
            append(".")
        },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 800)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CountryDetailPreview() {
    TripyTheme {
        CountryDetailScreen(
            uiState = CountryDetailUiState(
                item = CountryItem(
                    Country(
                        "JPN", "Japon", "Tokyo", Continent.ASIA, listOf("Japonais"), listOf("Yen japonais (JPY)"), null,
                        "Le Japon est un pays insulaire de l'Asie de l'Est.",
                    ),
                    CountryMark(CountryStatus.VISITED),
                ),
            ),
            onBack = {}, onToggle = {}, onRetrySummary = {},
        )
    }
}
