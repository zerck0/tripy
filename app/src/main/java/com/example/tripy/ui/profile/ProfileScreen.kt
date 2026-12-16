package com.example.tripy.ui.profile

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.domain.model.Progress
import com.example.tripy.domain.model.TripItem
import com.example.tripy.domain.usecase.ProgressRules
import com.example.tripy.ui.components.BackTopBar
import com.example.tripy.ui.components.FlagImage
import com.example.tripy.ui.login.message
import com.example.tripy.ui.theme.TripyTheme

@Composable
fun ProfileRoute(onBack: () -> Unit, onLoggedOut: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(
        uiState = uiState,
        onBack = onBack,
        onRename = viewModel::onRenameStart,
        onLogout = { viewModel.logout(onLoggedOut) },
    )
    uiState.renameForm?.let { form ->
        RenameDialog(form, viewModel::onRenameChange, viewModel::onRenameSubmit, viewModel::onRenameDismiss)
    }
}

@Composable
fun ProfileScreen(uiState: ProfileUiState, onBack: () -> Unit, onRename: () -> Unit, onLogout: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        BackTopBar(onBack = onBack)
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()).padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(uiState.username, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${uiState.visitedCount} pays visités · ${uiState.tripCount} voyages",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onRename) { Icon(Icons.Outlined.Edit, contentDescription = "Modifier le pseudo") }
            }
            GradeCard(uiState.progress)
            Showcase(uiState.showcase, uiState.showcaseMax)
            Card {
                Row {
                    Text("Thème", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Text("Suit le système", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedButton(onClick = onLogout, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Se déconnecter")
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
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

@Composable
private fun GradeCard(progress: Progress) {
    Card {
        Text(progress.grade.label, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
        LinearProgressIndicator(
            progress = { progress.gradeProgress },
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {},
        )
        Text(
            progress.nextGrade?.let { "${progress.xp} XP · encore ${progress.xpToNext} XP avant ${it.label}" }
                ?: "${progress.xp} XP · grade maximal",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun Showcase(trips: List<TripItem>, max: Int) {
    Card {
        Text("Vitrine", style = MaterialTheme.typography.titleSmall)
        repeat(max) { index ->
            val item = trips.getOrNull(index)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (item != null) {
                    FlagImage(item.country?.flagUrl, width = 36.dp, height = 26.dp)
                    Text(item.trip.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                } else {
                    Text(
                        "Emplacement libre : ajoute une étoile dans Mes voyages",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun RenameDialog(form: RenameForm, onChange: (String) -> Unit, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Modifier le pseudo") },
        text = {
            OutlinedTextField(
                value = form.username,
                onValueChange = onChange,
                singleLine = true,
                isError = form.error != null,
                supportingText = form.error?.let { { Text(it.message()) } },
            )
        },
        confirmButton = { TextButton(onClick = onConfirm) { Text("Enregistrer") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Annuler") } },
    )
}

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC, heightDp = 750)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, heightDp = 750, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfilePreview() {
    TripyTheme {
        ProfileScreen(
            ProfileUiState(username = "voyageur", visitedCount = 3, tripCount = 2, progress = ProgressRules.progress(640)),
            {}, {}, {},
        )
    }
}
