package com.example.tripy.ui.explorer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tripy.ui.components.TabTopBar

// Coquille provisoire (étape Données).
@Composable
fun ExplorerScreen(onOpenCountry: (String) -> Unit, onOpenProfile: () -> Unit) {
    Column {
        TabTopBar(title = "Explorer", onOpenProfile = onOpenProfile)
        OutlinedButton(onClick = { onOpenCountry("JPN") }, modifier = Modifier.padding(16.dp)) {
            Text("Ouvrir une fiche pays (exemple)")
        }
    }
}
