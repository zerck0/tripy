package com.example.tripy.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.tripy.domain.model.Priority
import com.example.tripy.ui.theme.tripyColors

/** Couleur du point : ambre pour haute (maquette), gris pour moyenne, gris clair pour basse. */
@Composable
fun Priority.dotColor(): Color = when (this) {
    Priority.HIGH -> MaterialTheme.tripyColors.wish
    Priority.MEDIUM -> MaterialTheme.colorScheme.onSurfaceVariant
    Priority.LOW -> MaterialTheme.colorScheme.outline
}

/** Pastille « Priorité … » ; un appui ouvre le choix haute / moyenne / basse. */
@Composable
fun PriorityBadge(priority: Priority, onPriorityChange: (Priority) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .height(28.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClickLabel = "Changer la priorité") { expanded = true }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            PriorityDot(priority)
            Text(priority.label, style = MaterialTheme.typography.labelSmall)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Priority.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option.label) },
                    leadingIcon = { PriorityDot(option) },
                    onClick = {
                        expanded = false
                        if (option != priority) onPriorityChange(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun PriorityDot(priority: Priority) {
    Box(Modifier.size(8.dp).clip(CircleShape).background(priority.dotColor()))
}
