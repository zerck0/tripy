package com.example.tripy.ui.places

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.example.tripy.domain.model.PlaceError
import com.example.tripy.domain.model.PlaceType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewPlaceSheet(
    form: NewPlaceForm,
    onNameChange: (String) -> Unit,
    onTypeChange: (PlaceType) -> Unit,
    onNoteChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Nouveau lieu", style = MaterialTheme.typography.headlineSmall)
            Text(
                if (form.position != null) "Le lieu sera placé sur la carte à l'endroit choisi."
                else "Sans position, le lieu apparaît seulement dans la liste.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            OutlinedTextField(
                value = form.name,
                onValueChange = onNameChange,
                label = { Text("Nom") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PlaceType.entries.forEach { type ->
                    FilterChip(
                        selected = type == form.type,
                        onClick = { onTypeChange(type) },
                        label = { Text(type.label) },
                        leadingIcon = { Icon(type.icon(), contentDescription = null, tint = type.color()) },
                        shape = CircleShape,
                        modifier = Modifier.height(44.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer),
                    )
                }
            }

            OutlinedTextField(
                value = form.note,
                onValueChange = onNoteChange,
                label = { Text("Note (facultative)") },
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            form.error?.let { Text(it.message(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }

            Button(onClick = onSubmit, shape = CircleShape, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Ajouter le lieu")
            }
        }
    }
}

fun PlaceError.message(): String = when (this) {
    PlaceError.NAME_EMPTY -> "Donne un nom au lieu."
}
