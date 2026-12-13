package com.example.tripy.ui.stats

import androidx.compose.runtime.Composable
import com.example.tripy.ui.components.TabTopBar

// Coquille provisoire (étape Journal).
@Composable
fun StatsScreen(onOpenProfile: () -> Unit) {
    TabTopBar(title = "Statistiques", onOpenProfile = onOpenProfile)
}
