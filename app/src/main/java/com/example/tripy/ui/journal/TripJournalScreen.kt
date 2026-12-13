package com.example.tripy.ui.journal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tripy.ui.components.BackTopBar

// Coquille provisoire (étape Journal) : onglets Journal / Lieux à venir.
@Composable
fun TripJournalScreen(tripId: Long, onBack: () -> Unit) {
    Column {
        BackTopBar(onBack = onBack)
        Text("Voyage n° $tripId", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(horizontal = 20.dp))
    }
}
