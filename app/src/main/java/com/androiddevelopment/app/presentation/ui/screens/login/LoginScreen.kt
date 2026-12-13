package com.androiddevelopment.app.presentation.ui.screens.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.androiddevelopment.app.R
import com.androiddevelopment.app.presentation.ui.screens.ScreenContent
import com.androiddevelopment.app.presentation.viewmodel.AuthUiState
import com.androiddevelopment.app.presentation.viewmodel.LoginViewModel

@Composable
fun LoginScreen(
    modifier: Modifier = Modifier,
    viewModel: LoginViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit = {},
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var nickname by rememberSaveable { mutableStateOf("") }
    val loading = uiState is AuthUiState.Loading
    val error = (uiState as? AuthUiState.Error)?.message

    LaunchedEffect(uiState) {
        if (uiState is AuthUiState.Success) {
            onContinue()
            viewModel.resetUiState()
        }
    }

    ScreenContent(
        title = "Entrar como visitante",
        onBack = onBack,
        highlightTitle = true,
        supportingText = "Escolha um apelido (opcional) para começar.",
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.app_icon),
                contentDescription = "Logo do aplicativo.",
                modifier = Modifier
                    .fillMaxWidth(),
                contentScale = ContentScale.Fit
            )
        }

        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            value = nickname,
            onValueChange = { nickname = it },
            label = { Text("Apelido (opcional)") },
            enabled = !loading,
        )

        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text("Entrando…")
        }

        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = { viewModel.loginAsGuest(nickname.trim().ifBlank { null }) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
        ) {
            Text("Entrar como visitante")
        }
    }
}