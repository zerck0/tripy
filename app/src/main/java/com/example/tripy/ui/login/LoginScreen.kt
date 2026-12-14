package com.example.tripy.ui.login

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripy.domain.model.AuthError
import com.example.tripy.domain.usecase.CredentialsRules
import com.example.tripy.ui.theme.TripyTheme

/** Point d'entrée de la route : récupère le ViewModel et branche l'écran sans état. */
@Composable
fun LoginRoute(onLoggedIn: () -> Unit, viewModel: LoginViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.loggedIn) {
        if (uiState.loggedIn) onLoggedIn()
    }
    LoginScreen(
        uiState = uiState,
        onUsernameChange = viewModel::onUsernameChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLogin = viewModel::login,
        onRegister = viewModel::register,
    )
}

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onUsernameChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLogin: () -> Unit,
    onRegister: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .padding(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(40.dp, alignment = Alignment.CenterVertically),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(40.dp),
                )
            }
            Text("Journal de voyage", style = MaterialTheme.typography.displaySmall)
            Text(
                "Garde la trace de chaque escale, pays après pays.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            LabeledField(
                label = "Pseudo",
                value = uiState.username,
                onValueChange = onUsernameChange,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            LabeledField(
                label = "Mot de passe",
                value = uiState.password,
                onValueChange = onPasswordChange,
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onLogin() }),
            )
            uiState.error?.let { error ->
                Text(error.message(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = onLogin,
                enabled = !uiState.loading,
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) {
                if (uiState.loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                } else {
                    Text("Se connecter")
                }
            }
            TextButton(
                onClick = onRegister,
                enabled = !uiState.loading,
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                Text("Créer un compte", style = MaterialTheme.typography.labelLarge)
            }
            Text(
                "Pour créer un compte, remplis les champs ci-dessus : pseudo de " +
                    "${CredentialsRules.USERNAME_MIN_LENGTH} à ${CredentialsRules.USERNAME_MAX_LENGTH} caractères, " +
                    "mot de passe d'au moins ${CredentialsRules.PASSWORD_MIN_LENGTH} caractères.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LabeledField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    isPassword: Boolean = false,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun AuthError.message(): String = when (this) {
    AuthError.EMPTY_FIELDS -> "Renseigne ton pseudo et ton mot de passe."
    AuthError.USERNAME_INVALID ->
        "Le pseudo doit faire entre ${CredentialsRules.USERNAME_MIN_LENGTH} et ${CredentialsRules.USERNAME_MAX_LENGTH} caractères."
    AuthError.PASSWORD_TOO_SHORT ->
        "Le mot de passe doit faire au moins ${CredentialsRules.PASSWORD_MIN_LENGTH} caractères."
    AuthError.USERNAME_TAKEN -> "Ce pseudo est déjà pris."
    AuthError.INVALID_CREDENTIALS -> "Pseudo ou mot de passe incorrect."
}

@Preview(name = "Clair", showBackground = true, backgroundColor = 0xFFF6F3EC)
@Preview(name = "Sombre", showBackground = true, backgroundColor = 0xFF0F1A1C, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun LoginScreenPreview() {
    TripyTheme {
        LoginScreen(
            uiState = LoginUiState(username = "voyageur", error = AuthError.INVALID_CREDENTIALS),
            onUsernameChange = {},
            onPasswordChange = {},
            onLogin = {},
            onRegister = {},
        )
    }
}
