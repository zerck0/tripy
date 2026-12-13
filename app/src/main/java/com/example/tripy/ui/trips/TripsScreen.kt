package com.example.tripy.ui.trips

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tripy.ui.components.TabTopBar

// Coquille provisoire (étape Journal).
@Composable
fun TripsScreen(onOpenTrip: (Long) -> Unit, onOpenProfile: () -> Unit) {
    Column {
        TabTopBar(title = "Mes voyages", onOpenProfile = onOpenProfile)
        OutlinedButton(onClick = { onOpenTrip(1L) }, modifier = Modifier.padding(16.dp)) {
            Text("Ouvrir un voyage (exemple)")
        }
    }
}
