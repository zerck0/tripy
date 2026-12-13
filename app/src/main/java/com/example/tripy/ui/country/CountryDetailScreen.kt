package com.example.tripy.ui.country

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tripy.ui.components.BackTopBar

// Coquille provisoire (étape Données).
@Composable
fun CountryDetailScreen(countryCode: String, onBack: () -> Unit) {
    Column {
        BackTopBar(onBack = onBack)
        Text("Pays $countryCode", style = MaterialTheme.typography.displaySmall, modifier = Modifier.padding(horizontal = 20.dp))
    }
}
