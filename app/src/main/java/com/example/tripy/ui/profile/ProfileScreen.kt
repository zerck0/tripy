package com.example.tripy.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.ui.components.BackTopBar

@Composable
fun ProfileRoute(onBack: () -> Unit, onLoggedOut: () -> Unit, viewModel: ProfileViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProfileScreen(uiState = uiState, onBack = onBack, onLogout = { viewModel.logout(onLoggedOut) })
}

// Provisoire : grade, XP et vitrine arrivent avec la feature « progression ».
@Composable
fun ProfileScreen(uiState: ProfileUiState, onBack: () -> Unit, onLogout: () -> Unit) {
    Column {
        BackTopBar(onBack = onBack)
        Column(
            modifier = Modifier.padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Text(uiState.username, style = MaterialTheme.typography.headlineSmall)
            OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                Text("Se déconnecter")
            }
        }
    }
}
