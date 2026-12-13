package com.example.tripy.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tripy.ui.components.BackTopBar

// Coquille provisoire : grade, XP et vitrine arrivent avec la feature « progression ».
@Composable
fun ProfileScreen(onBack: () -> Unit, onLoggedOut: () -> Unit) {
    Column {
        BackTopBar(onBack = onBack)
        OutlinedButton(onClick = onLoggedOut, modifier = Modifier.padding(20.dp)) {
            Text("Se déconnecter")
        }
    }
}
